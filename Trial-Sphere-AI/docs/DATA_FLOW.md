# Data Flow

## Primary Data Flow
```mermaid
flowchart LR
  User --> UI[React UI]
  UI --> API[Spring Boot API]
  API --> V[Validation + RBAC + Org scope]
  V --> DB[(Relational DB)]
  V --> AI[FastAPI rule-based AI]
  V --> FS[(File storage)]
  DB --> API
  AI --> API
  API --> UI
```

## Data Classes
- Identity/org: users, roles, organizations.
- Clinical ops: studies, sites, investigators, participants, consent, visits, observations, safety.
- eCRF/eTMF: forms, fields, submissions, TMF artifacts, monitoring/contracts/questionnaires.
- Ops: recruitment/supply/quality/risk/query/budget/task/training/integration/workflow/notification.
- Audit/report outputs: audit logs, CSV exports.

## Data Protection Notes
- Demo uses synthetic/de-identified data.
- No secrets committed; env vars used for runtime config.
- Do not expose real PHI/credentials in logs or commits.

![Data Flow](./images/data-flow.svg)
