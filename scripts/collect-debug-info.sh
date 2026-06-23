#!/usr/bin/env bash
#
# PlushBrain — collect debug info for bug reports.
# Prints device props, app install state, and recent app logcat to stdout.
#
# Usage: scripts/collect-debug-info.sh > plushbrain-debug.txt
#
# ⚠️  Review the output before sharing — logs can contain personal info.

set -uo pipefail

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
[ -z "$ADB" ] && { echo "adb not found." >&2; exit 1; }
[ "$("$ADB" get-state 2>/dev/null || true)" != "device" ] && { echo "No authorized device." >&2; exit 1; }

echo "===== PlushBrain debug info ($(date)) ====="

echo
echo "----- Device -----"
for p in ro.product.manufacturer ro.product.model ro.product.device \
         ro.build.version.release ro.build.version.sdk ro.build.display.id \
         ro.product.cpu.abi ro.boot.verifiedbootstate ro.boot.flash.locked; do
  printf "%s = %s\n" "$p" "$("$ADB" shell getprop "$p" 2>/dev/null | tr -d '\r')"
done
"$ADB" shell cat /proc/meminfo 2>/dev/null | tr -d '\r' | grep MemTotal || true

echo
echo "----- App install -----"
"$ADB" shell dumpsys package "$PKG" 2>/dev/null | tr -d '\r' \
  | grep -E "versionName|versionCode|firstInstallTime|lastUpdateTime|targetSdk|minSdk" || \
  echo "(app not installed)"

echo
echo "----- TTS engines -----"
"$ADB" shell pm list packages 2>/dev/null | tr -d '\r' | grep -i tts || echo "(none detected)"

echo
echo "----- Recent logcat (PlushBrain tags) -----"
"$ADB" logcat -d -t 500 2>/dev/null | tr -d '\r' \
  | grep -E "PlushBrain|PlushController|PlushStateMachine|PlushViewModel|StubLlmEngine|LlamaCppEngine|JsonConfigRepository|AndroidRuntime|FATAL" \
  || echo "(no matching log lines — open the app, reproduce, then re-run)"

echo
echo "===== end ====="
