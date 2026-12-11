# Installation

## Prerequisites
- Java 21+
- Maven 3.9+
- Node.js 20+ and npm
- Python 3.12+

## Local Setup
```bash
# from Trial-Sphere-AI/Trial-Sphere-AI
cd ai-service
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --host 127.0.0.1 --port 8001

cd ../backend
mvn spring-boot:run

cd ../frontend
npm install
npm run dev
```

## Environment
- Frontend dev proxy targets `http://localhost:8080` (`frontend/vite.config.ts`).
- Backend CORS/DB/AI/JWT configured via `backend/src/main/resources/application*.properties` and env vars.
- Copy `.env.example` where needed; do not commit secrets.

## Docker
```bash
docker compose up --build
# or non-conflicting staging
docker compose -f docker-compose.staging.yml up --build
```
