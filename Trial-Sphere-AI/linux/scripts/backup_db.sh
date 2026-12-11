#!/usr/bin/env bash
set -euo pipefail
APP_DIR=${APP_DIR:-/opt/trialsphere-ai}
BACKUP_DIR=${BACKUP_DIR:-/var/backups/trialsphere}
TS=$(date +%Y%m%d_%H%M%S)
mkdir -p "$BACKUP_DIR"
cd "$APP_DIR"
docker compose exec -T postgres pg_dump -U "${POSTGRES_USER:-trialsphere}" "${POSTGRES_DB:-trialsphere}" > "$BACKUP_DIR/db_$TS.sql"
find "$BACKUP_DIR" -type f -name 'db_*.sql' -mtime +14 -delete
echo "Backup written to $BACKUP_DIR/db_$TS.sql"
