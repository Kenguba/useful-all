#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if [[ ! -f .env ]]; then
  echo "ERROR: .env not found. Copy .env.example to .env and fill BACKUP_SIGNING_KEY / MAIL_API_BASE." >&2
  exit 1
fi

set -a
# shellcheck disable=SC1091
source .env
set +a

if [[ -z "${BACKUP_SIGNING_KEY:-}" || ${#BACKUP_SIGNING_KEY} -lt 32 ]]; then
  echo "ERROR: BACKUP_SIGNING_KEY must be set and >= 32 bytes." >&2
  exit 1
fi
if [[ "${MAIL_API_BASE:-}" != https://* ]]; then
  echo "ERROR: MAIL_API_BASE must start with https://" >&2
  exit 1
fi

docker compose up -d --build --remove-orphans

for i in $(seq 1 15); do
  if curl -fsS "http://127.0.0.1:${KV_PORT:-4421}/health" >/dev/null 2>&1; then
    break
  fi
  sleep 1
done

echo "[1/2] Health check:"
curl -fsS "http://127.0.0.1:${KV_PORT:-4421}/health"
echo ""

code="$(curl -s -o /dev/null -w "%{http_code}" "http://127.0.0.1:${KV_PORT:-4421}/api/list?id=test@example.com")"
if [[ "$code" != "401" ]]; then
  echo "ERROR: expected 401 for unauthenticated /api/list, got $code" >&2
  exit 1
fi
echo "[2/2] Unauthenticated /api/list returned 401 as expected. Deploy OK."
