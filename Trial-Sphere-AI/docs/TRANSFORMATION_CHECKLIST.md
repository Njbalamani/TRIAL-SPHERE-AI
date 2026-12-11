# TrialSphere AI 2.0 Transformation Checklist

## Baseline (verified before this pass)
- [x] Auth/JWT/RBAC baseline
- [x] Core CRUD: studies/sites/investigators/participants/consent/visits/observations/safety/documents
- [x] AI forecast/data-quality/document classify (heuristic)
- [x] Frontend workspace + landing 3D scene
- [x] Backend/AI tests pass, frontend build passes, docker compose config passes

## Phase 1 Enterprise Modules (this pass target)
- [x] Intelligence Center API + UI (summary endpoint + /app/intelligence page with real API charts)
- [ ] Network/feasibility intelligence API + UI
- [x] Recruitment intelligence (campaign/pipeline) API + UI (Operations Hub)
- [x] Supply management API + UI
- [~] eTMF/document intelligence enhancements (existing upload/classify retained; workflow depth still partial)
- [x] Quality management (quality/CAPA records) API + UI
- [x] Risk-based monitoring (risk items/mitigations) API + UI
- [x] Data query management records API + UI
- [x] Financial budget records API + UI (basic)
- [x] Collaboration tasks + notifications API + UI
- [~] Knowledge center/search (not fully implemented as separate module; documents/search baseline exists)
- [ ] Investigator portal view
- [x] Training/certification records API + UI
- [ ] Audit/inspection workspace enhancements
- [x] Automation workflow rules + run/history/result + task/notification generation
- [ ] Reporting/export endpoints (CSV/PDF-ready data) + UI
- [x] Integration hub config + connectivity test + logs/status fields + UI
- [ ] Org management/tenant isolation hardening
- [~] System admin/health (actuator + integration status; dedicated full admin dashboard partial)

## Phase 2 AI Expansion
- [x] Added AI endpoints: feasibility, operational-risk, workload (rule-based, explainable) + existing forecast/data-quality/document
- [ ] Prediction history + explainability metadata
- [ ] Data readiness/validation

## Phase 3 Frontend
- [ ] Cinematic landing upgrade
- [ ] Advanced nav (collapsible, command search, notifications, breadcrumbs/profile)
- [x] New module pages/routes: /app/intelligence, /app/operations (real API data)
- [ ] Charts/maps/network visualizations from API data
- [ ] Loading/empty/error states

## Phase 4/5/6 Backend+Security
- [ ] DTO/validation/error consistency
- [x] RBAC tightened for /api/ops/** and audit; delete restricted
- [ ] Tenant isolation filters where applicable
- [ ] Audit logging for mutations
- [ ] No secrets exposed

## Phase 7 Testing
- [~] Backend tests pass (existing suite); new ops-specific tests still limited
- [x] AI tests expanded and passing (7 passed)
- [x] Frontend build passes
- [ ] Playwright smoke (if feasible)
- [ ] Live smoke

## Phase 8 Final
- [ ] Docs updated
- [ ] Checklist reconciled with evidence
