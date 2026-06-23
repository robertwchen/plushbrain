#!/usr/bin/env bash
#
# PlushBrain — build (if needed) and install the debug APK, then launch it.
#
# Usage: scripts/install-apk.sh [--launch]

set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$SCRIPT_DIR/../android/PlushBrain"
APK="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"
PKG="com.robertwchen.plushbrain"

find_adb() {
  if command -v adb >/dev/null 2>&1; then echo "adb"; return; fi
  for c in \
    "$HOME/Android/Sdk/platform-tools/adb" \
    "$HOME/Library/Android/sdk/platform-tools/adb" \
    "${LOCALAPPDATA:-}/Android/Sdk/platform-tools/adb.exe" \
    "$HOME/AppData/Local/Android/Sdk/platform-tools/adb.exe"; do
    [ -x "$c" ] && { echo "$c"; return; }
  done
  echo ""
}

ADB="$(find_adb)"
[ -z "$ADB" ] && { echo "❌ adb not found." >&2; exit 1; }

if [ "$("$ADB" get-state 2>/dev/null || true)" != "device" ]; then
  echo "❌ No authorized device. Enable USB debugging (see docs/setup-android.md)." >&2
  exit 1
fi

# Build if the APK is missing.
if [ ! -f "$APK" ]; then
  echo "🔨 APK not found — building with Gradle…"
  if [ -x "$PROJECT_DIR/gradlew" ]; then
    ( cd "$PROJECT_DIR" && ./gradlew assembleDebug )
  else
    ( cd "$PROJECT_DIR" && ./gradlew.bat assembleDebug )
  fi
fi

[ -f "$APK" ] || { echo "❌ Build did not produce $APK" >&2; exit 1; }

echo "📦 Installing $APK"
"$ADB" install -r "$APK"

if [ "${1:-}" = "--launch" ]; then
  echo "🚀 Launching $PKG"
  "$ADB" shell am start -n "$PKG/.MainActivity"
fi

echo "✅ Done."
