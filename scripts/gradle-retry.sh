#!/usr/bin/env bash
set -euo pipefail

if [[ $# -eq 0 ]]; then
  echo "Usage: $0 <Gradle task and arguments...>" >&2
  exit 2
fi

LOG="${RUNNER_TEMP:-${TMPDIR:-/tmp}}/gradle-retry.log"
MAX_ATTEMPTS="${GRADLE_RETRY_MAX_ATTEMPTS:-5}"

for attempt in $(seq 1 "$MAX_ATTEMPTS"); do
  status=0
  ./gradlew "$@" --no-daemon --stacktrace >"$LOG" 2>&1 || status=$?
  cat "$LOG"

  if [[ "$status" -eq 0 ]]; then
    exit 0
  fi

  if grep -Eqi 'status code 403|Forbidden|status code 429|Too Many Requests|status code 5[0-9][0-9]|HTTP 5[0-9][0-9]|temporarily unavailable|Connection reset|Read timed out|Connect timed out|UnknownHostException|Temporary failure in name resolution' "$LOG" &&
    [[ "$attempt" -lt "$MAX_ATTEMPTS" ]]; then
    delay=$((attempt * 45))
    echo "::warning::Transient dependency repository/network failure; retrying Gradle in ${delay}s (attempt ${attempt}/${MAX_ATTEMPTS})."
    sleep "$delay"
    continue
  fi

  echo "::error::Gradle task failed after attempt ${attempt}; see Gradle output above."
  exit "$status"
done

echo "::error::Gradle retry budget exhausted."
exit 1
