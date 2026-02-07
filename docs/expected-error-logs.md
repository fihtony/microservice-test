# Expected Error Logs

After running `./scripts/trigger-errors.sh` with the app running, `logs/microservice.log` should contain the following exception types (each from GlobalExceptionHandler, with full stack trace).

## Mapping: trigger-errors.sh → exception type

| # | Request | Expected exception | Log pattern |
|---|---------|--------------------|-------------|
| 1 | `GET /check` (no `os`) | NullPointerException | `NullPointerException` |
| 2 | `GET /check?os=abc` | NumberFormatException | `NumberFormatException` |
| 3 | `GET /tools/calc?x=10&y=0&op=div` | ArithmeticException | `ArithmeticException` |
| 4 | `GET /tools/calc?x=abc&y=2&op=add` | NumberFormatException | `NumberFormatException` |
| 5 | `GET /tools/calc?x=1&y=2` (no `op`) | NullPointerException | `NullPointerException` |
| 6 | `GET /tools/item-at?index=99` | IndexOutOfBoundsException | `IndexOutOfBoundsException` |
| 7 | `GET /tools/item-at?index=foo` | NumberFormatException | `NumberFormatException` |
| 8 | `GET /tools/normalize` (no `id`) | NullPointerException | `NullPointerException` |

## Log format

Each error is logged by `GlobalExceptionHandler` as:

```
ERROR ... Unhandled error in request: <ExceptionClass> - <message>
<stack trace>
```

The file appender pattern includes `%ex`, so the full stack trace is written to `logs/microservice.log`.

## Verification

Run from project root:

```bash
./scripts/verify-log-errors.sh
```

This checks that the log file contains at least one occurrence of:

- NullPointerException
- NumberFormatException
- ArithmeticException
- IndexOutOfBoundsException
- ERROR level log line
