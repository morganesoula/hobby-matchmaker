#!/bin/bash
# Build, install and launch HobbyMatchMaker (debug) on the plugged-in Android phone.
#
# Usage:
#   ./scripts/run-android.sh          # build + install + launch
#   ./scripts/run-android.sh --logs   # same, then print the app logs (logcat of the app only); Ctrl+C stops the logs, not the app
#
# The phone must be plugged in with USB debugging on and this Mac authorized.
# Override the device with ANDROID_SERIAL=<serial> if several phones are connected (adb reads it).
set -euo pipefail

WITH_LOGS=false
for arg in "$@"; do
    case "$arg" in
        --logs) WITH_LOGS=true ;;
        *) echo "Unknown option: $arg (use --logs)" >&2; exit 1 ;;
    esac
done

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PACKAGE="com.msoula.hobbymatchmaker"
ACTIVITY="$PACKAGE/.MainActivity"

# adb from the SDK set in local.properties (sdk.dir), else from the PATH.
SDK_DIR="$(sed -n 's/^sdk\.dir=//p' "$ROOT/local.properties" 2>/dev/null || true)"
ADB="${SDK_DIR:+$SDK_DIR/platform-tools/adb}"
if [[ -z "$ADB" || ! -x "$ADB" ]]; then
    ADB="$(command -v adb || true)"
fi
if [[ -z "$ADB" ]]; then
    echo "adb not found (expected <sdk.dir>/platform-tools/adb)." >&2
    exit 1
fi

# 1. Check a phone is connected and authorized.
DEVICE_COUNT="$("$ADB" devices | awk 'NR > 1 && $2 == "device"' | wc -l | tr -d ' ')"
if [[ "$DEVICE_COUNT" == "0" ]]; then
    echo "No authorized Android phone found. Plug it in, enable USB debugging and accept this Mac." >&2
    exit 1
fi
if [[ "$DEVICE_COUNT" != "1" && -z "${ANDROID_SERIAL:-}" ]]; then
    echo "Several phones connected: set ANDROID_SERIAL=<serial> (see 'adb devices')." >&2
    exit 1
fi
echo "▸ Phone: $("$ADB" shell getprop ro.product.model | tr -d '\r')"

# The project compiles with Java 21: don't depend on the shell's JAVA_HOME (may be an older JDK).
if JDK21="$(/usr/libexec/java_home -v 21 2>/dev/null)"; then
    export JAVA_HOME="$JDK21"
else
    echo "JDK 21 not found (the project needs Java 21)." >&2
    exit 1
fi

# 2. Build and install the debug app (Gradle compiles the shared Kotlin modules too).
echo "▸ Building and installing the debug app..."
(cd "$ROOT" && ./gradlew :androidApp:installDebug -q)

# 3. Launch (-S stops the running app first).
echo "▸ Launching..."
"$ADB" shell am start -S -n "$ACTIVITY" >/dev/null
echo "✓ HobbyMatchMaker is running on the phone."

# 4. Optional: app logs only.
if [[ "$WITH_LOGS" == true ]]; then
    PID=""
    for _ in $(seq 1 20); do
        PID="$("$ADB" shell pidof -s "$PACKAGE" | tr -d '\r' || true)"
        [[ -n "$PID" ]] && break
        sleep 0.5
    done
    if [[ -z "$PID" ]]; then
        echo "App process not found, can't attach the logs." >&2
        exit 1
    fi
    echo "▸ Logs below, Ctrl+C stops the logs (the app keeps running)."
    "$ADB" logcat -v time --pid="$PID"
fi
