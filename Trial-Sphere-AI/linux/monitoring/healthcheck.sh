#!/usr/bin/env bash
set -euo pipefail
# TrialSphere health/monitor check (run via cron/systemd timer)
URL_BACKEND=${URL_BACKEND:-http://127.0.0.1:8080/api/public/info}
URL_AI=${URL_AI:-http://127.0.0.1:8001/health}
LOG=${LOG:-/var/log/trialsphere-health.log}
ts=$(date -Is)
backend=$(curl -fsS -o /dev/null -w "%{http_code}" "$URL_BACKEND" || echo "000")
ai=$(curl -fsS -o /dev/null -w "%{http_code}" "$URL_AI" || echo "000")
echo "$ts backend=$backend ai=$ai" >> "$LOG"
[ "$backend" = "200" ] && [ "$ai" = "200" ]
