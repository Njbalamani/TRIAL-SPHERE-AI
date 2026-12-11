# Testing
Executed:
- Backend: `mvn test` (JUnit 5, Spring Boot Test, MockMvc) - auth register/login/me + protected endpoint 401, dashboard summary with token. PASS (3 tests).
- AI: `pytest -q` in ai-service - health/forecast/data-quality/classify. PASS (4 tests).
- Frontend: `npm run build` (Vite production build) PASS.
- API smoke: manual PowerShell/Invoke-RestMethod end-to-end flow (register/login, create org/study/site/participant/consent/visit/observation/AE, dashboard, AI proxy) PASS.
- Docker: `docker compose config --quiet` PASS.

Notes: Full Playwright E2E/Testcontainers can be added; core API flows are covered by MockMvc + smoke verification.
