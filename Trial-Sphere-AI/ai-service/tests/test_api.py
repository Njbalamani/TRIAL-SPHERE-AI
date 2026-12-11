import sys, os
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..'))
from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)

def test_health():
    r = client.get('/health')
    assert r.status_code == 200
    assert r.json()['status'] == 'ok'

def test_forecast():
    r = client.post('/predict/enrollment', json={'studies':[{'studyId':1,'code':'X','targetEnrollment':100,'enrolled':40,'status':'RECRUITING','startDate':'2026-01-01','endDate':'2026-12-31'}]})
    assert r.status_code == 200
    body = r.json()
    assert body['status'] == 'ok'
    assert len(body['results']) == 1

def test_data_quality():
    r = client.post('/analyze/data-quality', json={'observations':[{'id':1,'type':'BP','valueText':'120','flagged':False},{'id':2,'type':'BP','valueText':'','flagged':False}]})
    assert r.status_code == 200
    assert r.json()['summary']['missingValues'] == 1

def test_classify():
    r = client.post('/analyze/document', json={'name':'Protocol Amendment','content':'consent and safety updates'})
    assert r.status_code == 200
    assert r.json()['category'] in ['PROTOCOL','CONSENT','SAFETY_REPORT','MONITORING','DATA','OTHER']


def test_feasibility():
    r = client.post('/predict/feasibility', json={'sites':3,'countries':2,'target_enrollment':120,'monthly_rate_per_site':2.5,'prior_deviation_rate':0.05})
    assert r.status_code == 200
    b=r.json(); assert 'feasibilityScore' in b; assert 'drivers' in b

def test_operational_risk():
    r = client.post('/predict/operational-risk', json={'overdue_milestones':2,'open_queries':5,'open_safety_events':1,'open_deviations':3,'enrollment_rate_percent':40})
    assert r.status_code == 200
    assert r.json()['riskLevel'] in ['LOW','MEDIUM','HIGH']

def test_workload():
    r = client.post('/predict/workload', json={'active_studies':4,'active_sites':8,'open_tasks':12,'upcoming_visits':20,'staff_count':3})
    assert r.status_code == 200
    assert 'workloadIndex' in r.json()
