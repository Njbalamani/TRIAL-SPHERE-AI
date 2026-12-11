# Troubleshooting
- Backend 503 health: Redis health disabled for local no-Redis mode (`management.health.redis.enabled=false`); ensure DB reachable.
- 401 on API: login first; send `Authorization: Bearer <token>`.
- CORS errors: set `app.cors.allowed-origins` / VITE proxy.
- AI unavailable: ensure AI service running; backend `/api/ai/*` returns error message gracefully.
- Frontend build: run `npm install` then `npm run build`.
- Docker: `docker compose logs -f backend` / `ai-service`; confirm ports 3000/8080/8001/5432/6379 free.
