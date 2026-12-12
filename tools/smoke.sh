#!/usr/bin/env bash
# Operational smoke test for a running Nook (local, compose or CI test environment).
#   tools/smoke.sh [base-url]     default http://localhost:8080
set -eu
base="${1:-http://localhost:8080}"
pass() { echo "PASS  $*"; }
fail() { echo "FAIL  $*"; exit 1; }

curl -fsS "$base/actuator/health" | grep -q '"status":"UP"' && pass "health is UP" || fail "health"
curl -fsS "$base/actuator/health/readiness" | grep -q '"status":"UP"' && pass "readiness is UP" || fail "readiness"
curl -fsS "$base/" | grep -q "Nook" && pass "demo page served" || fail "demo page"
code=$(curl -s -o /dev/null -w '%{http_code}' "$base/api/rooms")
[ "$code" = "401" ] && pass "API refuses anonymous access (401)" || fail "anonymous API access returned $code"
rooms=$(curl -fsS -u desk:nook-demo "$base/api/rooms")
echo "$rooms" | grep -q '"code":"A-1"' && pass "signed-in user lists rooms" || fail "room list"
curl -fsS "$base/actuator/info"; echo
echo "smoke test passed for $base"
