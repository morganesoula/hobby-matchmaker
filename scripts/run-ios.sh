#!/bin/bash
# Build, install and launch HobbyMatchMaker on the plugged-in iPhone, without opening Xcode.
#
# Usage:
#   ./scripts/run-ios.sh            # Swift build + install + launch (uses the XCFramework already on disk)
#   ./scripts/run-ios.sh --kotlin   # rebuild the Kotlin XCFramework first (after shared Kotlin changes)
#   ./scripts/run-ios.sh --logs     # stay attached and print the app logs (like the Xcode console); Ctrl+C stops the app
# Options can be combined: ./scripts/run-ios.sh --kotlin --logs
#
# The iPhone must be plugged in, unlocked, with Developer Mode on.
# Override the device with IOS_DEVICE_ID=<udid> if several iPhones are connected.
set -euo pipefail

WITH_KOTLIN=false
WITH_LOGS=false
for arg in "$@"; do
    case "$arg" in
        --kotlin) WITH_KOTLIN=true ;;
        --logs)   WITH_LOGS=true ;;
        *) echo "Unknown option: $arg (use --kotlin and/or --logs)" >&2; exit 1 ;;
    esac
done

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PROJECT="$ROOT/iosApp/iosApp.xcodeproj"
SCHEME="iosApp"
BUNDLE_ID="com.msoula.hobbymatchmaker"
# Same DerivedData as Xcode, so the compiled Swift packages (Firebase, gRPC...) are reused.
DERIVED_DATA="${IOS_DERIVED_DATA:-$(ls -d /Volumes/OneTouch/iosApp-* 2>/dev/null | head -n 1)}"
APP_PATH="$DERIVED_DATA/Build/Products/Debug-iphoneos/HobbyMatchMaker.app"

if [[ -z "$DERIVED_DATA" ]]; then
    echo "DerivedData folder not found (expected /Volumes/OneTouch/iosApp-*). Set IOS_DERIVED_DATA." >&2
    exit 1
fi

# 1. Find the connected physical iPhone.
DEVICE_ID="${IOS_DEVICE_ID:-}"
if [[ -z "$DEVICE_ID" ]]; then
    DEVICES_JSON="$(mktemp)"
    trap 'rm -f "$DEVICES_JSON"' EXIT
    xcrun devicectl list devices --json-output "$DEVICES_JSON" >/dev/null
    DEVICE_ID="$(python3 -I -c '
import json, sys
devices = json.load(open(sys.argv[1]))["result"]["devices"]
for d in devices:
    hw = d.get("hardwareProperties", {})
    if hw.get("platform") == "iOS" and hw.get("reality") == "physical" \
            and d.get("connectionProperties", {}).get("pairingState") == "paired":
        print(hw.get("udid", ""))
        break
' "$DEVICES_JSON")"
fi
if [[ -z "$DEVICE_ID" ]]; then
    echo "No paired iPhone found. Plug it in, unlock it and trust this Mac." >&2
    exit 1
fi
echo "▸ iPhone: $DEVICE_ID"

# 2. Optional: rebuild the Kotlin XCFramework.
if [[ "$WITH_KOTLIN" == true ]]; then
    echo "▸ Building the Kotlin XCFramework..."
    (cd "$ROOT" && ./gradlew :composeApp:assembleComposeAppDebugXCFramework -PiosDeviceOnly -q)
fi

# 3. Build and sign the iOS app (incremental, no clean).
echo "▸ Building the iOS app..."
xcodebuild build \
    -project "$PROJECT" \
    -scheme "$SCHEME" \
    -configuration Debug \
    -destination "id=$DEVICE_ID" \
    -derivedDataPath "$DERIVED_DATA" \
    -allowProvisioningUpdates \
    -quiet

# 4. Install and launch.
echo "▸ Installing..."
xcrun devicectl device install app --device "$DEVICE_ID" "$APP_PATH" >/dev/null
echo "▸ Launching..."
if [[ "$WITH_LOGS" == true ]]; then
    echo "✓ HobbyMatchMaker is running on the iPhone. Logs below, Ctrl+C stops the app."
    # OS_ACTIVITY_DT_MODE makes NSLog also write to stderr, as under the Xcode debugger.
    xcrun devicectl device process launch --terminate-existing --console \
        --environment-variables '{"OS_ACTIVITY_DT_MODE": "YES"}' \
        --device "$DEVICE_ID" "$BUNDLE_ID"
else
    xcrun devicectl device process launch --terminate-existing --device "$DEVICE_ID" "$BUNDLE_ID" >/dev/null
    echo "✓ HobbyMatchMaker is running on the iPhone."
fi
