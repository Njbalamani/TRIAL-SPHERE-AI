# Architecture

## Actual Components
- **Frontend (React/TypeScript/Vite):** `frontend/src` pages for dashboard, studies/sites/participants/visits/safety/documents/analytics, operations, platform (eCRF/eTMF/monitoring/etc.), intelligence, audit.
- **Backend (Spring Boot):** controllers/services/repositories/domain entities; JWT security; CSV report endpoints; audit logging.
- **AI Service (FastAPI):** rule-based/heuristic endpoints for operational predictions and document/data-quality analysis.
- **Database:** H2 default for dev/tests; PostgreSQL configured for container/prod.
- **Storage:** local upload directory for document records.

## System Diagram
```mermaid
flowchart LR
  Browser[Browser] --> UI[React SPA]
  UI -->|REST /api + JWT| API[Spring Boot]
  API --> DB[(PostgreSQL/H2)]
  API --> AI[FastAPI AI]
  API --> Store[(File Storage)]
```

![Architecture](./images/architecture.svg)

## Module Map
- Auth/org: `AuthController`, `AuthService`, `User`, `Role`, `ResearchOrganization`.
- Clinical: studies/sites/investigators/participants/consent/visits/observations/adverse events/deviations/milestones.
- Platform: eCRF forms/fields/submissions, TMF artifacts, monitoring/contracts/questionnaires/reconciliation/resources.
- Operations: campaigns/supply/quality/risk/queries/budgets/tasks/training/integrations/workflows/notifications.
- Reporting: `ReportController` CSV exports.
