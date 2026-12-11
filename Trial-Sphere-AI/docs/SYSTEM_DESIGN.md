# System Design

## Design Principles
- Layered backend (controller -> service -> repository -> entity).
- Stateless auth (JWT) and role-based route authorization.
- Tenant/org scoping in services for organization-owned records.
- Explainable rule-based AI (no clinical decision automation).

## Key Flows
### Authentication
```mermaid
sequenceDiagram
  participant U as User
  participant FE as Frontend
  participant BE as Spring Boot
  participant DB as DB
  U->>FE: Login
  FE->>BE: POST /api/auth/login
  BE->>DB: verify user/password hash
  BE-->>FE: JWT + roles + organizationId
  FE->>BE: Authorized API calls (Bearer)
```

### eCRF Submission Validation
```mermaid
flowchart TD
  A[Save Submission] --> B[Load form/fields]
  B --> C{JSON valid?}
  C -->|No| X[400]
  C -->|Yes| D{Required/Type/Option rules pass?}
  D -->|No| X
  D -->|Yes| E{Locked?}
  E -->|Yes| Y[400 Locked]
  E -->|No| F[Persist + Audit]
```

## Deployment Design
![Deployment](./images/deployment.svg)
