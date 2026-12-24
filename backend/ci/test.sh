#!/usr/bin/env bash
set -euo pipefail
export LC_ALL=C
psql -X -v ON_ERROR_STOP=1 -q -f backend/ci/bootstrap.sql
for migration in backend/migrations/*.sql; do
  echo "Applying $migration"
  psql -X -v ON_ERROR_STOP=1 -q -1 -f "$migration"
done

# Each suite emits its TAP plan and assertions as a final JSON array before rollback.
for suite in backend/tests/*.sql; do
  echo "Testing $suite"
  results=$(psql -X -v ON_ERROR_STOP=1 -qAt -f "$suite" | tail -n 1)
  test -n "$results"
  jq -r '.[]' <<< "$results"
  jq -e '
    (.[0] == ("1.." + (length - 1 | tostring))) and
    (length > 1) and all(.[1:][]; startswith("ok "))
  ' <<< "$results" > /dev/null
done
