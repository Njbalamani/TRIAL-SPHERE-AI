# Environment Configuration
## Backend
- SERVER_PORT (8080)
- SPRING_DATASOURCE_URL / USERNAME / PASSWORD
- SPRING_JPA_HIBERNATE_DDL_AUTO
- APP_JWT_SECRET (required strong value in prod)
- APP_JWT_EXPIRATION_MS
- APP_CORS_ALLOWED_ORIGINS
- APP_AI_BASE_URL
- MANAGEMENT_HEALTH_REDIS_ENABLED

## Frontend
- VITE_API_BASE (default /api)

## AI
- Runs on port 8001 by default.

## Docker
See `.env.example` and `infrastructure/docker/*.env.example`.
