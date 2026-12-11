# Run from repo root
set -e
(cd backend && mvn test)
(cd ai-service && python -m pytest -q)
(cd frontend && npm run build)
echo "All tests/builds passed"
