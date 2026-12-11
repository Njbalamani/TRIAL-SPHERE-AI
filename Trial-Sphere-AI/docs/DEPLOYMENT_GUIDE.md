# Deployment Guide
## Local
- AI: `cd ai-service && pip install -r requirements.txt && python -m uvicorn app.main:app --host 0.0.0.0 --port 8001`
- Backend: `cd backend && mvn spring-boot:run` (or run jar) envs: APP_JWT_SECRET, APP_CORS_ALLOWED_ORIGINS, APP_AI_BASE_URL, DB envs.
- Frontend: `cd frontend && npm install && npm run dev` (VITE_API_BASE=/api via proxy).

## Docker
- `cp .env.example .env` (set strong secrets) then `docker compose up --build`.
- Frontend served by Nginx on 3000; proxies /api to backend.

## Linux
- Use `linux/scripts/bootstrap_ubuntu.sh`, `deploy.sh`, `backup_db.sh`, `monitoring/healthcheck.sh`, systemd/nginx templates. Run on Ubuntu; verify health endpoints.
