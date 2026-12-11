# Deployment

## Options
- Local dev (H2): run AI + backend + frontend separately.
- Docker Compose: `docker-compose.yml` (default ports) / `docker-compose.staging.yml` (non-conflicting host ports 3001/8086/8003/55433/6390).
- Linux: scripts under `linux/` and Nginx/systemd examples.

## Staging Ports (non-conflicting)
- Frontend: 3001
- Backend: 8086
- AI: 8003
- PostgreSQL: 55433
- Redis: 6390

## Production Notes
- Use PostgreSQL (`application-prod.properties` / env vars), strong `APP_JWT_SECRET`, HTTPS, and managed secrets.
- Do not use demo credentials.
- Validate migrations/backups/monitoring before production use.

## Verified in this workspace
- Backend tests, AI tests, frontend build passed.
- Docker compose config validated.
- Docker runtime staging bring-up was blocked by local Docker/containerd filesystem error (environment issue), documented in `docs/TESTING_REPORT.md`.
