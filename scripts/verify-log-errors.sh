#!/usr/bin/env bash
#
# Verifies that logs/microservice.log contains expected exception types
# after running trigger-errors.sh. Run from project root.
#
# Usage: ./scripts/verify-log-errors.sh [LOG_FILE]

LOG_FILE="${1:-logs/microservice.log}"

if [ ! -f "$LOG_FILE" ]; then
  echo "Log file not found: $LOG_FILE"
  exit 1
fi

echo "Checking $LOG_FILE for exception entries..."
echo ""

check() {
  local name="$1"
  local pattern="$2"
  if grep -q "$pattern" "$LOG_FILE"; then
    echo "  [OK] $name"
    return 0
  else
    echo "  [MISSING] $name (pattern: $pattern)"
    return 1
  fi
}

failed=0
check "NullPointerException" "NullPointerException" || failed=1
check "NumberFormatException" "NumberFormatException" || failed=1
check "ArithmeticException" "ArithmeticException" || failed=1
check "IndexOutOfBoundsException" "IndexOutOfBoundsException" || failed=1
check "ERROR level log" "ERROR" || failed=1

echo ""
if [ $failed -eq 0 ]; then
  echo "All expected error types found in log."
else
  echo "Some expected errors not found. Run trigger-errors.sh with the app running, then run this again."
  exit 1
fi
