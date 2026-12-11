#!/usr/bin/env bash
set -euo pipefail
APP_DIR=${APP_DIR:-/opt/trialsphere-ai}
cd "$APP_DIR"
docker compose pull || true
docker compose up -d --build
docker compose ps
