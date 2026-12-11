# API Documentation (Summary)

Base URL: `/api` (frontend proxy) or `http://localhost:8080/api`.

## Auth
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`

## Core Clinical
- `/api/organizations`, `/api/studies`, `/api/sites`, `/api/investigators`, `/api/participants`, `/api/consents`, `/api/visits`, `/api/observations`, `/api/adverse-events`, `/api/deviations`, `/api/documents`, `/api/dashboard/summary`, `/api/audit`

## Platform (eCRF/eTMF/ops support)
- `GET/POST /api/platform/edc/forms`, `/edc/fields`, `/edc/submissions`
- `POST /api/platform/edc/submissions/{id}/lock`
- `POST /api/platform/edc/submissions/{id}/review`
- `POST /api/platform/edc/forms/{id}/publish`
- `GET/POST /api/platform/tmf`, `GET /api/platform/tmf/completeness`
- `GET/POST /api/platform/monitoring`, `/contracts`, `/questionnaires`, `/questionnaire-responses`, `/reconciliation`, `/resources`
- `GET /api/platform/network`

## Operations
- `GET/POST /api/ops/campaigns`, `/supplies`, `/quality`, `/risks`, `/queries`, `/budgets`, `/tasks`, `/training`, `/integrations`, `/workflows`, `/notifications`
- `POST /api/ops/integrations/{id}/test`
- `POST /api/ops/workflows/run`
- `GET /api/ops/summary`

## Reports (CSV)
- `GET /api/reports/studies.csv`
- `GET /api/reports/risks.csv?studyId=`
- `GET /api/reports/queries.csv?studyId=`
- `GET /api/reports/tmf.csv?studyId=`
- `GET /api/reports/submissions.csv?studyId=`

## AI (FastAPI, port 8001)
- `GET /health`
- `POST /predict/enrollment`
- `POST /analyze/data-quality`
- `POST /analyze/document`
- `POST /predict/feasibility`
- `POST /predict/operational-risk`
- `POST /predict/workload`
- `POST /predict/site-feasibility`
- `POST /predict/retention-risk`
- `POST /analyze/bottlenecks`

## Auth/Security
- JWT bearer token required for protected endpoints.
- RBAC enforced by role; org/tenant checks applied in services for scoped records.
