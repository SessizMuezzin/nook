#!/usr/bin/env bash
# Recovery rehearsal used by .github/workflows/rollback-drill.yml (can also run locally with Docker).
#   tools/rollback_drill.sh <previous-image> <current-image>
set -u
PREV="$1"; CURR="$2"
BASE=http://localhost:8080
DAY=$(TZ=Europe/Istanbul date -d '+3 days' +%F)
step() { echo; echo "=== $* ($(date -u +%H:%M:%S))"; }
check() { if "$@"; then echo "OK"; else echo "DRILL FAILED"; exit 1; fi; }
booking_visible() { curl -fsS -u desk:nook-demo "$BASE/api/admin/day?date=$DAY" | grep -q '"roomCode":"A-2"'; }
revision() { curl -fsS "$BASE/actuator/info"; echo; }

rm -rf .deploy
step "1. deploy previous release $PREV"
check tools/deploy.sh "$PREV"
revision
curl -fsS -u ayse:nook-demo -H 'Content-Type: application/json' \
  -d "{\"roomCode\":\"A-2\",\"start\":\"${DAY}T10:00\",\"end\":\"${DAY}T11:00\"}" "$BASE/api/reservations"; echo
check booking_visible

step "2. upgrade to current release $CURR (data must survive)"
check tools/deploy.sh "$CURR"
revision
check booking_visible

step "3. CONTROLLED FAILURE: deploy current release with a broken database URL"
t0=$(date +%s)
if NOOK_DB_URL=jdbc:postgresql://db:5432/does_not_exist HEALTH_TIMEOUT=60 tools/deploy.sh "$CURR"; then
  echo "DRILL FAILED: broken deployment was reported healthy"; exit 1
fi
echo "deploy.sh reported the failure and rolled back after $(( $(date +%s) - t0 )) s"
check curl -fsS "$BASE/actuator/health"
echo; check booking_visible

step "4. manual rollback to previous release $PREV (older code on the newer schema)"
check tools/deploy.sh "$PREV"
revision
check booking_visible
echo; echo "ROLLBACK DRILL PASSED"
