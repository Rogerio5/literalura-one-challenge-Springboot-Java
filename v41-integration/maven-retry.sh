#!/usr/bin/env bash
set -euo pipefail
log="$(mktemp)"
trap 'rm -f "$log"' EXIT
for attempt in 1 2 3 4; do
  if mvn -B --no-transfer-progress -U "$@" >"$log" 2>&1; then
    cat "$log"
    echo V41_MAVEN_BUILD=PASS
    exit 0
  else
    code=$?
  fi
  cat "$log"
  if ! grep -Eiq '(HTTP (Status: |status code: )?429|status (code: )?429|429 Too Many Requests|due to status 429)' "$log"; then
    exit "$code"
  fi
  if [[ "$attempt" == 4 ]]; then exit "$code"; fi
  delay=$((attempt * 60))
  echo "Maven Central rate limit; retry $((attempt+1))/4 in ${delay}s"
  sleep "$delay"
done
