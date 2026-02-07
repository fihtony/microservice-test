#!/usr/bin/env bash
#
# 1. Build the app and run all unit tests.
# 2. Optionally start the app, run trigger-errors.sh, and verify log contains expected exceptions.
#
# Usage:
#   ./scripts/build-test-and-verify.sh              # build + test only
#   ./scripts/build-test-and-verify.sh --with-log   # build + test + start app + trigger + verify log

set -e
cd "$(dirname "$0")/.."
PROJECT_ROOT="$PWD"

echo "=== 1. Build and run unit tests ==="
mvn -q clean compile test
echo ""

if [ "$1" != "--with-log" ]; then
  echo "Done. To also validate error logs: start the app, run ./scripts/trigger-errors.sh, then ./scripts/verify-log-errors.sh"
  exit 0
fi

echo "=== 2. Start app in background (port 8484) ==="
mkdir -p logs
mvn -q spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8484" &
APP_PID=$!
echo "App PID: $APP_PID"
# Wait for app to be up
for i in $(seq 1 30); do
  if curl -s -o /dev/null -w "%{http_code}" http://localhost:8484/check?os=11 2>/dev/null | grep -q 200; then
    echo "App is up."
    break
  fi
  if [ $i -eq 30 ]; then
    echo "App did not start in time."
    kill $APP_PID 2>/dev/null || true
    exit 1
  fi
  sleep 1
done
echo ""

echo "=== 3. Trigger error cases (exceptions logged to logs/microservice.log) ==="
./scripts/trigger-error.sh all http://localhost:8484
echo ""

echo "=== 4. Verify log contains expected exception types ==="
./scripts/verify-log-errors.sh
VERIFY_EXIT=$?

echo ""
echo "Stopping app (PID $APP_PID)..."
kill $APP_PID 2>/dev/null || true
wait $APP_PID 2>/dev/null || true

exit $VERIFY_EXIT
