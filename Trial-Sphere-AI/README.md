# TRIAL-SPHERE-AI — Technical Documentation

This folder contains the complete TRIAL-SPHERE-AI application (frontend, backend, AI service, infra, docs, tests).

## 1. Introduction
TRIAL-SPHERE-AI is a full-stack clinical research operations platform demo. It centralizes study/site operations, de-identified participant workflows, eCRF/eTMF records, operational risk/quality tracking, and explainable rule-based AI decision support.

## 2. Problem Statement
Trial operations are spread across spreadsheets and disconnected tools, making enrollment tracking, document completeness, query/risk follow-up, and auditability slow and error-prone.

## 3. Objectives
- Provide a single role-aware workspace for trial operations.
- Persist operational records in a relational model with auditable actions.
- Offer explainable AI/rule-based operational insights (no clinical decisions).
- Support deployable local/Docker/Linux runtime configurations.

## 4. Proposed Solution
A React+TypeScript SPA calls a Spring Boot REST API secured by JWT/RBAC. The backend persists to JPA-managed DB (H2 dev/tests, PostgreSQL config/prod), integrates with a FastAPI AI microservice for operational analytics, and exposes CSV report exports.

## 5. Features (actual implementation)
| Area | Implemented |
|---|---|
| Auth & org | Register/login/me, BCrypt passwords, JWT, roles, organization linkage (`organizationId`) |
| Clinical ops | Organizations, studies, sites, investigators, participants (de-identified), consent, visits, observations, adverse events, deviations, milestones |
| eCRF/EDC foundation | Forms, fields, submissions; server-side required/NUMBER/DATE/SELECT/JSON validation; review, lock, publish endpoints |
| eTMF foundation | TMF artifacts, completeness endpoint (approved/missing/expired/%) |
| Monitoring/other platform | Monitoring visits, contracts, questionnaires/responses (operational capture), reconciliation cases, resource allocations, network graph endpoint |
| Operations | Recruitment campaigns, supply, quality/CAPA, risks, data queries, budgets, collaboration tasks, training records, integrations config/test, workflow rules + run, notifications |
| AI (rule-based) | Forecast, data quality, document classify, feasibility, operational risk, workload, site feasibility, retention risk, bottlenecks |
| Reporting | CSV exports: studies, risks, queries, TMF, submissions |
| Audit/security | Audit records, RBAC endpoint rules, tenant/org scoping checks in services, CORS config |

## 6. Technology Stack
- **Frontend:** React 18, TypeScript, Vite, React Router, Axios, Recharts, Framer Motion, Three.js/R3F present for landing visuals.
- **Backend:** Java 21, Spring Boot 3.3.5, Spring Web/Security/Data JPA/Validation/Actuator, JJWT, springdoc OpenAPI, Lombok.
- **AI:** Python FastAPI, Pydantic, pytest. Logic is deterministic/rule-based/heuristic (transparent notes returned by endpoints).
- **DB:** H2 (PostgreSQL mode) default/dev/tests; PostgreSQL driver/config for deployment; Redis dependency/config present.
- **Infra:** Dockerfiles, docker-compose (default + staging), Nginx, Linux scripts/systemd.

## 7. System Architecture
```mermaid
flowchart TB
  subgraph Client
    UI[React SPA]
  end
  subgraph Backend
    API[Spring Boot REST API]
    SEC[JWT + RBAC + Org/Tenant checks]
    SVC[Clinical/Operations/Platform Services]
    REP[CSV Report Controller]
  end
  subgraph Data
    DB[(H2 dev/test or PostgreSQL)]
    STORE[(Local file storage for uploads)]
  end
  subgraph AI
    AIS[FastAPI Rule-Based AI]
  end
  UI -->|HTTPS/HTTP JSON + Bearer JWT| API
  API --> SEC --> SVC
  SVC --> DB
  SVC --> STORE
  SVC -->|HTTP| AIS
  REP --> DB
```

## 8. Frontend Architecture
- Entry: `frontend/src/main.tsx`; routing/auth guard: `frontend/src/App.tsx`, `context/AuthContext.tsx`.
- API client with JWT interceptor: `frontend/src/api/client.ts`.
- Pages: Dashboard, Studies, Sites, Participants, Visits, Safety, Documents, Analytics, Intelligence, Operations, Platform, Audit, Login/Register/Landing.
- Build: Vite (`npm run build`) outputs `dist/`.

## 9. Backend Architecture
- Spring Boot app: `backend/src/main/java/com/trialsphere`.
- Layers: controllers (`controller/`), services (`service/`), repositories (`repository/`), JPA entities (`domain/`), DTOs (`dto/`), security/config (`security/`, `config/`).
- Security: stateless JWT filter, role-based route rules in `SecurityConfig`.
- Persistence: JPA/Hibernate; H2 default; Postgres profile/properties for production.

## 10. Database Architecture
```mermaid
erDiagram
  RESEARCH_ORGANIZATION ||--o{ RESEARCH_STUDY : owns
  RESEARCH_ORGANIZATION ||--o{ RESEARCH_SITE : manages
  RESEARCH_ORGANIZATION ||--o{ USER : has
  RESEARCH_STUDY ||--o{ STUDY_SITE : includes
  RESEARCH_SITE ||--o{ STUDY_SITE : participates
  RESEARCH_STUDY ||--o{ PARTICIPANT : enrolls
  PARTICIPANT ||--o{ STUDY_VISIT : schedules
  STUDY_VISIT ||--o{ VISIT_OBSERVATION : records
  RESEARCH_STUDY ||--o{ CRF_FORM : defines
  CRF_FORM ||--o{ CRF_FIELD : contains
  CRF_FORM ||--o{ CRF_SUBMISSION : captures
  RESEARCH_STUDY ||--o{ TMF_ARTIFACT : stores
  RESEARCH_STUDY ||--o{ RISK_ASSESSMENT : tracks
  RESEARCH_STUDY ||--o{ DATA_QUERY : manages
```
(See `docs/DATA_MODEL.md` and JPA entities for full model.)

## 11. AI/ML Architecture
- FastAPI service (`ai-service/app/main.py`) exposes rule-based endpoints.
- No trained clinical ML model is claimed. Responses include explanatory notes/model labels where implemented.
- Inputs are validated with Pydantic models; errors handled by FastAPI validation.

## 12. Trial Management / Study Workflow
- Create organization/study/site; assign study-site/investigator; register de-identified participant; record consent/visits/observations/safety/deviations; manage docs/TMF; track risks/queries/tasks; export reports.

## 13. eCRF Workflow (implemented foundation)
```mermaid
flowchart LR
  A[Create Form] --> B[Add Fields]
  B --> C[Save Submission]
  C --> D{Server Validation}
  D -->|invalid| E[400 + message]
  D -->|valid| F[DRAFT/SUBMITTED]
  F --> G[Review/Query]
  G --> H[Lock]
  H --> I[Edits Rejected]
```

## 14. Data Collection / Processing
- UI forms submit JSON to REST endpoints.
- Backend validates DTO/entity constraints and business rules (incl. eCRF field validation).
- Data persisted via JPA repositories; audit actions recorded by audit service.

## 15. Reporting & Analytics
- Dashboard/Intelligence pages consume live APIs.
- CSV exports: `/api/reports/studies.csv`, `/risks.csv`, `/queries.csv`, `/tmf.csv`, `/submissions.csv`.

## 16. User Roles & Permissions
Roles: `ADMIN`, `STUDY_MANAGER`, `MONITOR`, `SITE_COORDINATOR`, `INVESTIGATOR` (seeded/demo). RBAC is enforced in `SecurityConfig`; services also apply org/tenant checks for scoped records.

## 17. External Integrations
- Integration config records and connectivity test endpoint exist.
- Real third-party e-sign/SSO/carrier/email/storage integrations require credentials/endpoints and are not claimed as live-connected.

## 18. Installation Prerequisites
- Java 21, Maven 3.9+
- Node 20+ / npm
- Python 3.12+
- Docker Desktop (optional, for container runtime)

## 19. Environment Configuration
Copy `.env.example` values as needed. Key backend envs: `SERVER_PORT`, `SPRING_DATASOURCE_*`, `APP_JWT_SECRET`, `APP_CORS_ALLOWED_ORIGINS`, `APP_AI_BASE_URL`. Never commit real secrets.

## 20. Run Locally
```bash
# 1) AI service
cd ai-service
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --host 127.0.0.1 --port 8001

# 2) Backend
cd ../backend
mvn spring-boot:run

# 3) Frontend
cd ../frontend
npm install
npm run dev
```
Frontend: http://localhost:5173 (Vite proxies `/api` to `http://localhost:8080`).

## 21. API Documentation
- Swagger UI (when backend running): `http://localhost:8080/swagger-ui.html`
- OpenAPI: `http://localhost:8080/api-docs`
- Project API summary: [`docs/API_DOCUMENTATION.md`](./docs/API_DOCUMENTATION.md)

## 22. Testing
```bash
cd backend && mvn test
cd ../ai-service && python -m pytest -q
cd ../frontend && npm run build
```

## 23. Deployment
See [`docs/DEPLOYMENT.md`](./docs/DEPLOYMENT.md) and [`docs/INSTALLATION.md`](./docs/INSTALLATION.md). Docker staging compose is provided (`docker-compose.staging.yml`) with non-conflicting host ports.

## 24. Security Considerations
- BCrypt password hashing, stateless JWT auth, RBAC route controls.
- Server-side validation; audit logging for key actions.
- Org/tenant scoping in services for study/site-linked and selected global records.
- Use HTTPS, strong secrets, and external secret management in production.
- Demo uses synthetic/de-identified data only.

## 25. Troubleshooting
- 401/403: verify token/role and organization scope.
- CORS errors: set `APP_CORS_ALLOWED_ORIGINS`.
- AI unavailable: ensure AI service running and `APP_AI_BASE_URL` points to it.
- Docker port conflicts: use staging compose or adjust ports.

## 26. Future Enhancements
- Full drag-and-drop eCRF designer UI + conditional logic runtime.
- Complete eTMF taxonomy/workflow and provider-verified e-sign.
- RAG ingestion/vector retrieval with citations.
- Separate hardened role portals and full reporting studio.
- Full tenant isolation across every table/endpoint/file path.

## 27. Contribution
See [CONTRIBUTING.md](./CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](./CODE_OF_CONDUCT.md).

## 28. Author
**N J Bala Manikantan**

## 29. License
MIT — see [LICENSE](./LICENSE). Copyright (c) 2026 N J Bala Manikantan.
