#!/usr/bin/env bash
#
# Trigger specific error cases for log verification (logs/microservice.log).
# With no argument: show how many errors can be triggered and a mapping list.
# With argument N (1-8): trigger error #N. With "all": trigger all errors.
#
# Usage:
#   ./scripts/trigger-error.sh                    # show list only
#   ./scripts/trigger-error.sh 1                   # trigger error #1
#   ./scripts/trigger-error.sh all                 # trigger all errors
#   ./scripts/trigger-error.sh 3 http://localhost:8484  # trigger #3, optional BASE_URL

set -e
BASE_URL="${2:-http://localhost:8484}"
LOG_FILE="logs/microservice.log"

show_list() {
  echo "This script can trigger 8 errors."
  echo "Default base URL: http://localhost:8484"
  echo ""
  echo "Mapping: trigger-error.sh [N] → exception type"
  echo ""
  printf "%-4s %-50s %-28s %s\n" "#" "Request" "Expected exception" "Log pattern"
  printf "%-4s %-50s %-28s %s\n" "---" "-------" "--------------------" "-----------"
  printf "%-4s %-50s %-28s %s\n" "1" "GET /check (no os)" "NullPointerException" "NullPointerException"
  printf "%-4s %-50s %-28s %s\n" "2" "GET /check?os=abc" "NumberFormatException" "NumberFormatException"
  printf "%-4s %-50s %-28s %s\n" "3" "GET /tools/calc?x=10&y=0&op=div" "ArithmeticException" "ArithmeticException"
  printf "%-4s %-50s %-28s %s\n" "4" "GET /tools/calc?x=abc&y=2&op=add" "NumberFormatException" "NumberFormatException"
  printf "%-4s %-50s %-28s %s\n" "5" "GET /tools/calc?x=1&y=2 (no op)" "NullPointerException" "NullPointerException"
  printf "%-4s %-50s %-28s %s\n" "6" "GET /tools/item-at?index=99" "IndexOutOfBoundsException" "IndexOutOfBoundsException"
  printf "%-4s %-50s %-28s %s\n" "7" "GET /tools/item-at?index=foo" "NumberFormatException" "NumberFormatException"
  printf "%-4s %-50s %-28s %s\n" "8" "GET /tools/normalize (no id)" "NullPointerException" "NullPointerException"
  echo ""
  echo "Usage: ./scripts/trigger-error.sh [1-8|all] [BASE_URL]"
  echo "  No argument or only BASE_URL: show this list only."
  echo "  Example: ./scripts/trigger-error.sh 1    # trigger error #1"
}

# Request description and expected exception for each error number (delimiter |)
get_expected() {
  case "$1" in
    1) echo "GET /check (no os)|NullPointerException" ;;
    2) echo "GET /check?os=abc|NumberFormatException" ;;
    3) echo "GET /tools/calc?x=10&y=0&op=div|ArithmeticException" ;;
    4) echo "GET /tools/calc?x=abc&y=2&op=add|NumberFormatException" ;;
    5) echo "GET /tools/calc?x=1&y=2 (no op)|NullPointerException" ;;
    6) echo "GET /tools/item-at?index=99|IndexOutOfBoundsException" ;;
    7) echo "GET /tools/item-at?index=foo|NumberFormatException" ;;
    8) echo "GET /tools/normalize (no id)|NullPointerException" ;;
    *) echo "|" ;;
  esac
}

trigger_one() {
  local n="$1"
  local url=""
  local req_desc expected
  case "$n" in
    1) url="$BASE_URL/check" ;;
    2) url="$BASE_URL/check?os=abc" ;;
    3) url="$BASE_URL/tools/calc?x=10&y=0&op=div" ;;
    4) url="$BASE_URL/tools/calc?x=abc&y=2&op=add" ;;
    5) url="$BASE_URL/tools/calc?x=1&y=2" ;;
    6) url="$BASE_URL/tools/item-at?index=99" ;;
    7) url="$BASE_URL/tools/item-at?index=foo" ;;
    8) url="$BASE_URL/tools/normalize" ;;
    *)
      echo "Invalid error number: $n (use 1-8 or 'all')"
      exit 1
      ;;
  esac
  IFS='|' read -r req_desc expected <<< "$(get_expected "$n")"
  echo "Request:   $req_desc"
  echo "Expected:  $expected"
  echo "Response:"
  curl -s -w "\nHTTP %{http_code}\n" "$url" || true
}

if [ $# -eq 0 ]; then
  show_list
  exit 0
fi

arg="$1"
# If first arg is a number, treat as error number (or show list if it's BASE_URL-like)
if [ "$arg" = "all" ]; then
  echo "Using base URL: $BASE_URL"
  echo ""
  for i in 1 2 3 4 5 6 7 8; do
    echo "=== Error #$i ==="
    trigger_one "$i"
    echo ""
  done
  echo "Done. Check $LOG_FILE for exception stack traces."
  if [ -f "$LOG_FILE" ]; then
    echo "Recent ERROR lines:"
    grep -E "ERROR|Exception|at ca\.tarch" "$LOG_FILE" 2>/dev/null | tail -20
  fi
  exit 0
fi

# Single digit 1-8
if [[ "$arg" =~ ^[1-8]$ ]]; then
  trigger_one "$arg"
  exit 0
fi

# Optional: first arg could be BASE_URL if it looks like a URL (e.g. no second arg and first is http://...)
if [[ "$arg" =~ ^https?:// ]]; then
  BASE_URL="$arg"
  show_list
  exit 0
fi

echo "Unknown argument: $arg (use 1-8, 'all', or no argument to show list)"
exit 1
