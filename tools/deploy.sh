#!/usr/bin/env bash
# Deploys a release image to the docker compose test environment with an automatic rollback.
#   tools/deploy.sh <image>        e.g. tools/deploy.sh ghcr.io/owner/nook:v0.1.0
# 1. remembers the image that is running now (.deploy/current)
# 2. starts the new image and waits up to HEALTH_TIMEOUT seconds for /actuator/health = UP
# 3. if the health check fails, starts the previous image again and exits with status 1
# The database volume is kept in both directions; see docs/operations/runbook.md for data compatibility.
set -u
new_image="$1"
base_url="${NOOK_BASE_URL:-http://localhost:${NOOK_PORT:-8080}}"
timeout="${HEALTH_TIMEOUT:-90}"
mkdir -p .deploy
previous="$(cat .deploy/current 2>/dev/null || true)"

wait_healthy() {
  for _ in $(seq 1 "$timeout"); do
    if curl -fsS "$base_url/actuator/health" 2>/dev/null | grep -q '"status":"UP"'; then return 0; fi
    sleep 1
  done
  return 1
}

log() { echo "[deploy $(date -u +%H:%M:%S)] $*"; }

log "deploying $new_image (previous: ${previous:-none})"
NOOK_IMAGE="$new_image" docker compose up -d --no-build --force-recreate app
if wait_healthy; then
  echo "$new_image" > .deploy/current
  [ -n "$previous" ] && echo "$previous" > .deploy/previous
  log "healthy: $new_image"
  exit 0
fi

log "health check FAILED for $new_image; app log tail:"
docker compose logs --tail=40 app || true
if [ -z "$previous" ]; then
  log "no previous release to roll back to"
  exit 1
fi
log "rolling back to $previous"
NOOK_IMAGE="$previous" NOOK_DB_URL= docker compose up -d --no-build --force-recreate app
if wait_healthy; then
  log "rollback healthy: $previous"
else
  log "rollback ALSO FAILED"
fi
exit 1
