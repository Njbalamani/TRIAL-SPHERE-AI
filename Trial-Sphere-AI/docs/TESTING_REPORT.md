# Testing Report (Actual)

Date: 2026-12-10

| Area | Command / check | Result |
|---|---|---|
| Backend tests (MockMvc, H2) | `mvn test` | PASS (7 tests, 0 failures, 0 errors) |
| Backend compile | `mvn -DskipTests compile` | PASS |
| Backend package | `mvn -DskipTests package` | PASS |
| AI tests | `python -m pytest -q` (`ai-service`) | PASS (7 passed) |
| Frontend production build | `npm run build` (`frontend`) | PASS (Vite build; chunk-size warning only) |
| Docker config (default) | `docker compose config --quiet` | PASS |
| Docker config (staging, non-conflicting ports) | `docker compose -f docker-compose.staging.yml config --quiet` | PASS |
| Docker runtime staging bring-up | `docker compose -f docker-compose.staging.yml up -d --build` | BLOCKED in this environment: Docker/containerd error `write /var/lib/desktop-containerd/daemon/io.containerd.metadata.v1.bolt/meta.db: read-only file system` (no unrelated containers stopped) |
| Isolated local runtime smoke (no Docker, non-conflicting ports) | AI on 8003 + backend jar on 8086 (H2) + API flow | PASS: login returned orgId; created study/form/field; invalid submission missing required field returned 400; valid submission saved; lock returned LOCKED; locked submission edit rejected 400; TMF completeness endpoint returned data; `/api/reports/studies.csv` returned 200 |

## Notes
- Existing occupied ports observed (not disrupted): 80/5432/8001 (chainproof/wasteloop containers, wslrelay) and 8080 (java pid 31924).
- Playwright browser E2E: NOT EXECUTED (Playwright not installed/configured in project).
- Postgres/Redis runtime not verified via Docker due environment Docker daemon/containerd FS error; H2 used for local smoke.
- Provider-dependent live integrations (real e-sign/SSO/carrier/email/storage) not live-verified (no credentials/sandbox configured).
