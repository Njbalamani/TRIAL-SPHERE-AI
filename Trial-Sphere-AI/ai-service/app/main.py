from fastapi import FastAPI
from pydantic import BaseModel
from typing import List, Optional
from datetime import datetime, timezone
import math

app = FastAPI(title="TrialSphere AI Service", version="1.0.0")

class StudyPayload(BaseModel):
    studyId: Optional[int] = None
    code: Optional[str] = None
    targetEnrollment: int = 0
    enrolled: int = 0
    status: Optional[str] = None
    startDate: Optional[str] = None
    endDate: Optional[str] = None

class ForecastRequest(BaseModel):
    studies: List[StudyPayload]

class ObservationPayload(BaseModel):
    id: Optional[int] = None
    type: Optional[str] = None
    valueText: Optional[str] = None
    flagged: bool = False
    flagReason: Optional[str] = None

class DataQualityRequest(BaseModel):
    observations: List[ObservationPayload]

class DocRequest(BaseModel):
    name: str = ""
    content: str = ""


def parse_date(s: Optional[str]):
    if not s: return None
    try:
        dt = datetime.fromisoformat(s)
        if dt.tzinfo is None:
            dt = dt.replace(tzinfo=timezone.utc)
        return dt
    except Exception:
        return None


@app.get("/health")
def health():
    return {"status": "ok", "service": "trialsphere-ai", "model": "rule-based+heuristic-v1", "timestamp": datetime.now(timezone.utc).isoformat()}


@app.post("/predict/enrollment")
def predict_enrollment(req: ForecastRequest):
    results = []
    for s in req.studies:
        target = max(0, int(s.targetEnrollment or 0))
        enrolled = max(0, int(s.enrolled or 0))
        start = parse_date(s.startDate)
        end = parse_date(s.endDate)
        now = datetime.now(timezone.utc)
        elapsed_days = max(1, (now - start).days) if start else 30
        total_days = max(elapsed_days + 1, (end - start).days) if (start and end) else max(elapsed_days + 30, 120)
        rate_per_day = enrolled / elapsed_days
        projected_total = min(target, int(round(enrolled + rate_per_day * max(0, (end - now).days if end else 60))))
        remaining = max(0, target - enrolled)
        days_to_target = int(math.ceil(remaining / rate_per_day)) if rate_per_day > 0 else None
        progress = (enrolled / target * 100.0) if target > 0 else 0.0
        expected_by_now = target * min(1.0, elapsed_days / total_days)
        risk = "ON_TRACK"
        if target > 0 and enrolled < expected_by_now * 0.7:
            risk = "AT_RISK"
        elif target > 0 and enrolled < expected_by_now * 0.9:
            risk = "WATCH"
        if target > 0 and enrolled >= target:
            risk = "TARGET_MET"
        results.append({
            "studyId": s.studyId, "code": s.code, "targetEnrollment": target, "enrolled": enrolled,
            "progressPercent": round(progress, 2), "enrollmentRatePerDay": round(rate_per_day, 4),
            "projectedEnrollmentByEnd": projected_total, "estimatedDaysToTarget": days_to_target,
            "risk": risk, "confidence": "medium" if start else "low",
            "note": "Deterministic enrollment-rate heuristic on de-identified operational counts; not a clinical prediction."
        })
    overall = "ON_TRACK"
    if any(r["risk"] == "AT_RISK" for r in results): overall = "AT_RISK"
    elif any(r["risk"] == "WATCH" for r in results): overall = "WATCH"
    return {"status": "ok", "generatedAt": datetime.now(timezone.utc).isoformat(), "overallRisk": overall, "results": results}


@app.post("/analyze/data-quality")
def analyze_data_quality(req: DataQualityRequest):
    issues = []
    missing = out_of_range = flagged = 0
    for o in req.observations:
        val = (o.valueText or "").strip()
        if o.flagged: flagged += 1
        if val == "":
            missing += 1
            issues.append({"observationId": o.id, "type": "MISSING_VALUE", "severity": "medium", "detail": "Observation value is empty."})
            continue
        try:
            num = float(val)
            if num < 0 or num > 1000:
                out_of_range += 1
                issues.append({"observationId": o.id, "type": "OUT_OF_RANGE", "severity": "high", "detail": f"Numeric value {num} outside expected demo range [0,1000]."})
        except ValueError:
            if len(val) > 500:
                issues.append({"observationId": o.id, "type": "SUSPICIOUS_LENGTH", "severity": "low", "detail": "Value is unusually long."})
    total = len(req.observations)
    completeness = round(((total - missing) / total) * 100, 2) if total else 100.0
    score = max(0, round(100 - (missing * 10) - (out_of_range * 15) - ((max(0, flagged - missing - out_of_range)) * 5), 2))
    return {"status": "ok", "generatedAt": datetime.now(timezone.utc).isoformat(),
            "summary": {"totalObservations": total, "missingValues": missing, "outOfRange": out_of_range, "flaggedRecords": flagged, "completenessPercent": completeness, "qualityScore": score},
            "issues": issues[:200], "note": "Rule-based data quality checks for operational support. No clinical interpretation."}


@app.post("/analyze/document")
def analyze_document(req: DocRequest):
    name = (req.name or "").lower(); content = (req.content or "").lower(); text = name + " " + content
    category = "OTHER"; confidence = 0.6
    rules = [("PROTOCOL", ["protocol", "amendment", "study design"]), ("CONSENT", ["consent", "informed consent", "icf"]),
             ("SAFETY_REPORT", ["adverse", "safety", "sae", "deviation"]), ("MONITORING", ["monitoring", "visit report", "site visit"]),
             ("DATA", ["dataset", "crf", "case report", "observation"])]
    for cat, kws in rules:
        if any(k in text for k in kws):
            category = cat; confidence = 0.88; break
    keywords = [k for k in ["protocol","consent","adverse","deviation","visit","enrollment","site","monitoring"] if k in text]
    return {"status":"ok","category":category,"confidence":confidence,"keywords":keywords,
            "extracted":{"documentName":req.name,"length":len(req.content or ""),"hasVersionHint":any(x in text for x in ["v1","v2","version","amendment"])},
            "note":"Lightweight keyword-based document classification for operational triage."}


class FeasibilityRequest(BaseModel):
    sites: int = 1
    countries: int = 1
    target_enrollment: int = 100
    monthly_rate_per_site: float = 2.0
    prior_deviation_rate: float = 0.0
    budget_per_participant: float = 0.0

class OperationalRiskRequest(BaseModel):
    overdue_milestones: int = 0
    open_queries: int = 0
    open_safety_events: int = 0
    open_deviations: int = 0
    enrollment_rate_percent: float = 0.0

class WorkloadRequest(BaseModel):
    active_studies: int = 0
    active_sites: int = 0
    open_tasks: int = 0
    upcoming_visits: int = 0
    staff_count: int = 1

@app.post('/predict/feasibility')
def predict_feasibility(req: FeasibilityRequest):
    capacity = max(0.1, req.sites) * max(0.1, req.monthly_rate_per_site)
    months = req.target_enrollment / capacity
    geo = min(1.0, max(0.1, req.countries / 5))
    deviation_penalty = min(0.4, max(0, req.prior_deviation_rate))
    score = max(0, min(100, round((85 - (months * 1.8) - (deviation_penalty*100) + (geo*10)), 1)))
    return {
        'feasibilityScore': score,
        'estimatedEnrollmentMonths': round(months, 1),
        'drivers': [
            {'factor':'Site capacity', 'impact':'high', 'detail': f'{req.sites} sites x {req.monthly_rate_per_site}/month'},
            {'factor':'Geographic spread', 'impact':'medium', 'detail': f'{req.countries} countries'},
            {'factor':'Historical deviation rate', 'impact':'medium', 'detail': f'{round(deviation_penalty*100,1)}% penalty applied'}
        ],
        'recommendation': 'Proceed with monitoring plan' if score>=65 else 'Strengthen sites/recruitment plan before scale-up',
        'note':'Rule-based operational feasibility estimate using provided inputs; not a clinical/regulatory determination.'
    }

@app.post('/predict/operational-risk')
def predict_operational_risk(req: OperationalRiskRequest):
    score = req.overdue_milestones*12 + req.open_queries*2 + req.open_safety_events*8 + req.open_deviations*5
    score += max(0, (50 - req.enrollment_rate_percent)) * 0.5
    score = round(min(100, score), 1)
    level = 'LOW' if score < 25 else 'MEDIUM' if score < 60 else 'HIGH'
    return {
        'riskScore': score,
        'riskLevel': level,
        'drivers': [
            {'factor':'Overdue milestones','value':req.overdue_milestones},
            {'factor':'Open data queries','value':req.open_queries},
            {'factor':'Open safety events','value':req.open_safety_events},
            {'factor':'Open deviations','value':req.open_deviations},
            {'factor':'Enrollment rate percent','value':req.enrollment_rate_percent}
        ],
        'explanation':'Weighted rule-based operational risk indicator. Review source records before action.',
        'note':'Operational support only; not a validated clinical risk model.'
    }

@app.post('/predict/workload')
def predict_workload(req: WorkloadRequest):
    load = req.active_studies*5 + req.active_sites*2 + req.open_tasks*1.5 + req.upcoming_visits*1
    per_staff = round(load / max(1, req.staff_count), 1)
    status = 'BALANCED' if per_staff < 25 else 'HIGH' if per_staff < 45 else 'CRITICAL'
    return {
        'workloadIndex': per_staff,
        'status': status,
        'recommendedActions': [
            'Prioritize overdue tasks and visits' if per_staff>=25 else 'Maintain current allocation',
            'Add coordinator coverage' if per_staff>=45 else 'Monitor weekly'
        ],
        'note':'Rule-based workload estimate from operational counts.'
    }


class SiteFeasibilityRequest(BaseModel):
    site_activation_days: int = 30
    historical_enrollment_rate: float = 1.0
    data_query_rate: float = 0.1
    protocol_deviation_rate: float = 0.05
    staff_capacity: int = 3

class RetentionRiskRequest(BaseModel):
    missed_visits: int = 0
    open_queries: int = 0
    adverse_events: int = 0
    days_since_last_visit: int = 0

class BottleneckRequest(BaseModel):
    screening: int = 0
    eligible: int = 0
    consented: int = 0
    enrolled: int = 0
    active: int = 0

@app.post('/predict/site-feasibility')
def predict_site_feasibility(req: SiteFeasibilityRequest):
    score = 100 - (req.site_activation_days*0.3) + (req.historical_enrollment_rate*8) - (req.data_query_rate*100*0.2) - (req.protocol_deviation_rate*100*0.4) + (req.staff_capacity*2)
    score = round(max(0, min(100, score)), 1)
    return {
        'siteFeasibilityScore': score,
        'recommendation': 'Recommended for activation' if score>=65 else 'Needs remediation before activation',
        'drivers': [
            {'factor':'Activation timeline','value':req.site_activation_days,'impact':'medium'},
            {'factor':'Historical enrollment rate','value':req.historical_enrollment_rate,'impact':'high'},
            {'factor':'Data query rate','value':req.data_query_rate,'impact':'medium'},
            {'factor':'Protocol deviation rate','value':req.protocol_deviation_rate,'impact':'high'},
            {'factor':'Staff capacity','value':req.staff_capacity,'impact':'medium'}
        ],
        'model': {'name':'rule-based-site-feasibility','version':'1.0.0','type':'deterministic'},
        'note':'Operational feasibility indicator from provided site metrics; not a clinical or regulatory decision.'
    }

@app.post('/predict/retention-risk')
def predict_retention_risk(req: RetentionRiskRequest):
    score = req.missed_visits*15 + req.open_queries*5 + req.adverse_events*8 + max(0, req.days_since_last_visit-30)*0.3
    score = round(min(100, score),1)
    level = 'LOW' if score < 25 else 'MEDIUM' if score < 60 else 'HIGH'
    return {'retentionRiskScore': score, 'riskLevel': level,
            'drivers':[{'factor':'Missed visits','value':req.missed_visits},{'factor':'Open queries','value':req.open_queries},{'factor':'Adverse events','value':req.adverse_events},{'factor':'Days since last visit','value':req.days_since_last_visit}],
            'model': {'name':'rule-based-retention-risk','version':'1.0.0','type':'deterministic'},
            'note':'Operational retention-risk indicator; not a clinical outcome prediction.'}

@app.post('/analyze/bottlenecks')
def analyze_bottlenecks(req: BottleneckRequest):
    stages = [('Screening', req.screening), ('Eligible', req.eligible), ('Consented', req.consented), ('Enrolled', req.enrolled), ('Active', req.active)]
    bottlenecks = []
    for i in range(len(stages)-1):
        a,b = stages[i], stages[i+1]
        if a[1] > 0:
            drop = round((1 - (b[1]/a[1]))*100,1)
            if drop >= 30:
                bottlenecks.append({'from':a[0],'to':b[0],'dropPercent':drop,'severity':'HIGH' if drop>=50 else 'MEDIUM'})
    return {'stages':[{'name':n,'count':c} for n,c in stages], 'bottlenecks':bottlenecks,
            'model': {'name':'rule-based-funnel-bottleneck','version':'1.0.0','type':'deterministic'},
            'note':'Funnel conversion analysis based on provided operational counts.'}
