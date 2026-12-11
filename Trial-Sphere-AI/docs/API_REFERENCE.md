# API Documentation (summary)
Base: `/api` (JWT Bearer for protected endpoints). Swagger UI available when enabled: `/swagger-ui.html`.

## Auth
- POST /api/auth/register {fullName,email,password,organizationName,roles[]} -> AuthResponse(token,user)
- POST /api/auth/login {email,password} -> AuthResponse
- GET /api/auth/me -> current user

## Core
- GET/POST /api/organizations
- GET/POST/PUT /api/studies, GET /api/studies/{id}
- GET/POST /api/studies/{id}/protocols, /api/studies/{id}/milestones
- GET/POST/PUT /api/sites
- GET/POST /api/investigators
- GET/POST /api/participants?studyId=, PATCH /api/participants/{id}/status
- GET/POST /api/participants/{id}/consents
- GET/POST /api/participants/{id}/eligibility
- GET/POST/PUT /api/visits
- GET/POST /api/observations?visitId=
- GET/POST/PUT /api/safety/adverse-events
- GET/POST /api/safety/deviations
- GET/POST /api/documents (multipart), GET /api/documents/{id}/download
- GET /api/dashboard/summary
- GET /api/audit
- POST /api/ai/forecast?studyId=, POST /api/ai/data-quality?studyId=, POST /api/ai/classify-document

Errors: JSON `{ "message": "..." }` with appropriate 400/401/403/404/500.

## AI
- POST /api/ai/forecast?studyId=
- POST /api/ai/data-quality?studyId=
- POST /api/ai/classify-document {name,content}

## Notes
All protected endpoints require `Authorization: Bearer <JWT>`. Errors return `{message}`.
