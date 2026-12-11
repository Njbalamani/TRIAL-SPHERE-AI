# Contributing

1. Fork and create a focused branch.
2. Keep changes scoped; do not remove working functionality.
3. Run relevant checks before opening a PR:
   - `cd backend && mvn test`
   - `cd ai-service && python -m pytest -q`
   - `cd frontend && npm run build`
4. Do not commit secrets, `.env` files, credentials, or private participant data.
5. Describe security/tenant-impacting changes clearly.
