# Security & Privacy
- Auth: BCrypt password hashing, JWT (Bearer) stateless auth.
- RBAC roles: ADMIN, STUDY_MANAGER, INVESTIGATOR, COORDINATOR, MONITOR, DATA_MANAGER. Protected endpoints require authentication; unauthenticated returns 401 JSON. (Fine-grained per-role endpoint matrix can be tightened per deployment policy.)
- Validation: Jakarta validation + service checks; global exception handler.
- Privacy: demo uses synthetic/de-identified participant data (participantCode, no direct identifiers). No real PHI. Audit log records key actions.
- Transport/ops: CORS configured, Nginx reverse proxy, env-based secrets (.env.example), no hardcoded prod secrets.
- Disclaimer: supports research operations only; not a clinical decision system; no regulatory certification claimed.
