# AI Documentation
AI service (`ai-service/`, FastAPI) provides operational intelligence only (no diagnosis/treatment).

Endpoints:
- GET /health
- POST /predict/enrollment {studies:[{studyId,code,targetEnrollment,enrolled,status,startDate,endDate}]} -> per-study progress/rate/projected/risk (ON_TRACK/WATCH/AT_RISK) using deterministic enrollment-rate heuristic.
- POST /analyze/data-quality {observations:[{id,type,valueText,flagged}]} -> missing/out-of-range/length checks, completeness & quality score.
- POST /analyze/document {name,content} -> keyword-based category/confidence/keywords.

Backend proxies via `/api/ai/*` with error handling when AI unavailable. Tests: `python -m pytest -q` (4 passed).
