# Implementation Status (honest)

## Verified working now
- Core workspace: auth, dashboard, studies, sites, participants, visits, safety, documents, analytics, audit.
- Enterprise ops backend/UI (real DB + API): recruitment campaigns, supply, quality/CAPA, risks, data queries, budgets, tasks, training, integrations (config + connectivity test), workflow rules (run/history/result; creates notifications/tasks), notifications, intelligence summary.
- Platform backend/UI (real DB + API): eCRF forms/fields/submissions, eTMF artifacts, monitoring visits, contracts, questionnaires + responses (operational capture only), reconciliation cases, resource allocations, network graph endpoint.
- AI service: enrollment forecast, data quality, document classify, feasibility, operational risk, workload (rule-based/explainable; no clinical decisions).
- Tests/builds: backend compile/test pass, AI pytest pass, frontend production build pass.

## Implemented deeper in this pass
- Multi-tenant foundation strengthened: User.organization linked; register/login/me include organizationId; ClinicalService enforces org-scoped reads for org/study/site/participant/visit and org-scoped create defaults; cross-tenant study read blocked (403) with automated test.
- Tenant isolation extended to Ops/Platform study/site-linked records (campaign/supply/quality/risk/query/budget/task + eCRF/TMF/monitoring/contracts/questionnaires/reconciliation/resources + network graph filtering). Cross-org create blocked (403) and list scoping verified by automated test.
- Added Ops/Platform smoke integration test (MockMvc) for /api/ops/summary,/tasks and /api/platform/edc/forms,/network.
- Reporting exports (real DB-backed CSV): /api/reports/studies.csv, /risks.csv, /queries.csv, /tmf.csv; wired into Dashboard/Operations/Platform UI.
- EDC/eTMF depth added: CRF submission lock endpoint (prevents edits after lock) + TMF completeness endpoint/UI (approved/missing/expired/completeness %). Verified by smoke test.
- AI expanded: site-feasibility, retention-risk, bottleneck endpoints (rule-based, explainable, versioned metadata).
- Added `application-prod.properties` for explicit production env config (no silent H2 fallback when prod profile/env used).
- Added non-conflicting Docker staging compose (`docker-compose.staging.yml`, ports 3001/8086/8003/55433/6390) and validated config.

## Partially implemented / foundations (not claimed complete)
- eTMF 2.0 (artifact registry/workflow basics; not full taxonomy/inspection pack/e-sign provider).
- eConsent (consent records exist; no verified e-sign provider/legal claim).
- EDC (dynamic form builder + submissions; no full conditional-logic runtime/query-lock engine/form renderer version migration).
- Monitoring/risk/quality/finance/resource modules (operational records + UI; not full enterprise workflow depth).
- Global network/knowledge graph (data endpoint exists; advanced 3D graph UI not built).
- Integration marketplace (config/test/log metadata; no real provider credentials connected).
- Tenant isolation enforced for core clinical entities and for study/site-linked Ops/Platform records (tested). Remaining gap: entity types without org/study linkage (e.g. training/integration/workflow/notification global records) need tenant ownership fields + filters + tests.

## Not implemented / blocked (honest)
- Full 25-module enterprise depth (all portals as separate products, contract e-sign, live carrier tracking, document AI RAG with authorized retrieval/indexing, SSO/IdP, full reporting studio export engine for every module).
- Row-level tenant isolation across every table/endpoint (study/site-linked covered; global/admin records still need tenant ownership design).
- Playwright E2E browser suite not executed (not installed/configured in this run).
- Docker runtime end-to-end not executed here (Docker daemon/engine available but full stack bring-up not run to avoid disturbing existing containers/ports; compose config validated).

## Safety/compliance
- Synthetic/de-identified demo data only. No diagnosis/treatment/eligibility decisions. No fake "connected" integrations.
