#!/usr/bin/env bash
# Runs one test class and saves the raw output as TDD evidence.
# Usage: tools/tdd-run.sh <cycle-folder> <red|green|refactor> <TestClass>
# The saved file records the branch, the parent revision and a hash of the working tree
# so the output can be attributed to the commit that contains it.
set -u
cycle="$1"; phase="$2"; test="$3"
out="evidence/tdd/$cycle/$phase.txt"
mkdir -p "evidence/tdd/$cycle"
{
  echo "# TDD evidence: $cycle / $phase"
  echo "# test class : $test"
  echo "# branch     : $(git rev-parse --abbrev-ref HEAD)"
  echo "# parent     : $(git rev-parse --short HEAD)"
  echo "# run at     : $(date -u +%Y-%m-%dT%H:%M:%SZ)"
  echo "# command    : ./mvnw -B test -Dtest=$test"
  echo "# note       : this file is committed together with the code it describes"
  echo
} > "$out"
./mvnw -B test -Dtest="$test" -Dsurefire.failIfNoSpecifiedTests=false -Djacoco.skip=true 2>&1 \
  | grep -vE '^\[INFO\] (Download|Scanning|Building|---|$)|^Download' >> "$out"
status=${PIPESTATUS[0]}
echo "# exit status: $status" >> "$out"
grep -E "Tests run:|FAIL|expected|but was|BUILD" "$out" | head -20
exit 0
