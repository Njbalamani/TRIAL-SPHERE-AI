# TRIAL-SPHERE-AI

![Project](https://img.shields.io/badge/project-TRIAL--SPHERE--AI-0f766e) ![Backend](https://img.shields.io/badge/backend-Spring%20Boot%203.3-2f855a) ![AI](https://img.shields.io/badge/AI-FastAPI-0ea5a4) ![Frontend](https://img.shields.io/badge/frontend-React%20%2B%20TypeScript-2563eb) ![License](https://img.shields.io/badge/license-MIT-111827)

Enterprise-oriented clinical research operations and trial intelligence workspace (demo). The full application source lives in [`Trial-Sphere-AI/`](./Trial-Sphere-AI/).

> Research-operations demo only. Not for diagnosis/treatment, not a substitute for clinicians/ethics/regulatory authorities, and not a claim of regulatory certification.

## Overview
TRIAL-SPHERE-AI provides a unified workspace for study operations, de-identified participant workflows, eCRF/eTMF foundations, operational analytics, and auditable administrative actions.

## Problem / Objective / Solution
- **Problem:** clinical trial operations data (studies, sites, visits, documents, queries, risks, tasks) is fragmented and hard to audit.
- **Objective:** deliver a secure, role-aware, API-driven platform for operational tracking and decision support.
- **Solution:** Spring Boot + PostgreSQL-ready backend, FastAPI rule-based AI service, and a React/TypeScript UI with real API integrations.

## Core Features (implemented)
- JWT auth + organization-aware users/roles (RBAC).
- Study/site/investigator/participant (de-identified)/consent/visit/observation/safety/deviation/document workflows.
- eCRF forms/fields/submissions with server-side validation, review, lock, and publish endpoints.
- eTMF artifact records + completeness endpoint.
- Operations: recruitment, supply, quality/CAPA, risk, data queries, budgets, tasks, training, integration config/test, workflow rules/run, notifications.
- Rule-based AI endpoints: forecast, data quality, document classify, feasibility, operational risk, workload, site feasibility, retention risk, bottlenecks (explainable; no clinical decisions).
- DB-backed CSV exports (studies/risks/queries/tmf/submissions).

## Tech Stack
| Layer | Technology |
|---|---|
| Frontend | React 18, TypeScript, Vite, React Router, Recharts, Framer Motion |
| Backend | Java 21, Spring Boot 3.3.5, Spring Security (JWT), Spring Data JPA, Bean Validation |
| AI service | Python 3.12, FastAPI, Pydantic, pytest (rule-based/heuristic) |
| Data | H2 dev/test; PostgreSQL config for runtime/prod; Redis config |
| Infra | Docker/Compose, Nginx, Linux scripts, GitHub-free local deployment artifacts |

## High-Level Architecture
```mermaid
flowchart LR
  U[User Browser] --> FE[React + TypeScript UI]
  FE -->|/api JWT| BE[Spring Boot API]
  BE --> DB[(PostgreSQL/H2)]
  BE -->|/predict,/analyze| AI[FastAPI AI Service]
  BE --> FS[(Document/Artifact Storage)]
  AI --> BE
  BE --> FE
```

## Screenshots
Actual UI assets from the project:
| Landing | Dashboard |
|---|---|
| ![Landing](./Trial-Sphere-AI/frontend/public/screenshots/landing.svg) | ![Dashboard](./Trial-Sphere-AI/frontend/public/screenshots/dashboard.svg) |

| Studies | Visits |
|---|---|
| ![Studies](./Trial-Sphere-AI/frontend/public/screenshots/studies.svg) | ![Visits](./Trial-Sphere-AI/frontend/public/screenshots/visits.svg) |

## Quick Start
```bash
# AI
cd Trial-Sphere-AI/ai-service && python -m pip install -r requirements.txt && python -m uvicorn app.main:app --host 127.0.0.1 --port 8001
# Backend
cd Trial-Sphere-AI/backend && mvn spring-boot:run
# Frontend
cd Trial-Sphere-AI/frontend && npm install && npm run dev
```
Demo users (seeded): `admin@trialsphere.ai / Admin@123`, `manager@trialsphere.ai / Manager@123`.

## Documentation
- Technical docs: [`Trial-Sphere-AI/README.md`](./Trial-Sphere-AI/README.md)
- Architecture: [`Trial-Sphere-AI/docs/ARCHITECTURE.md`](./Trial-Sphere-AI/docs/ARCHITECTURE.md)
- System design: [`Trial-Sphere-AI/docs/SYSTEM_DESIGN.md`](./Trial-Sphere-AI/docs/SYSTEM_DESIGN.md)
- Data flow: [`Trial-Sphere-AI/docs/DATA_FLOW.md`](./Trial-Sphere-AI/docs/DATA_FLOW.md)
- API: [`Trial-Sphere-AI/docs/API_DOCUMENTATION.md`](./Trial-Sphere-AI/docs/API_DOCUMENTATION.md)
- Deployment: [`Trial-Sphere-AI/docs/DEPLOYMENT.md`](./Trial-Sphere-AI/docs/DEPLOYMENT.md)
- Install: [`Trial-Sphere-AI/docs/INSTALLATION.md`](./Trial-Sphere-AI/docs/INSTALLATION.md)

## Author
**N J Bala Manikantan**

## License
MIT — see [LICENSE](./LICENSE). Copyright (c) 2026 N J Bala Manikantan.
