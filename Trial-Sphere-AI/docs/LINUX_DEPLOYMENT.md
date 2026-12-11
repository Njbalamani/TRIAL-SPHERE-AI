# Linux Deployment (Ubuntu)
Scripts in `linux/scripts/`:
- `bootstrap_ubuntu.sh` - installs Docker/Nginx/UFW, enables firewall (22/80/443).
- `deploy.sh` - `docker compose up -d --build` in APP_DIR.
- `backup_db.sh` - pg_dump backup with 14-day retention.

Manual steps:
1. Copy project to `/opt/trialsphere-ai`.
2. Create `.env` from `.env.example` with strong secrets.
3. Run bootstrap, then deploy.
4. Nginx proxies / to frontend and /api to backend (see frontend/nginx.conf and linux config). Use HTTPS (certbot) in production.
5. Health: `/actuator/health`, `/api/public/info`, AI `/health`.
