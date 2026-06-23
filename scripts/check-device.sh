#!/usr/bin/env bash
#
# PlushBrain — safe, read-only device check.
# Runs only `adb getprop`/info commands (no writes, no resets) and prints the
# key properties used in docs/device-oneplus-7-pro.md.
#
# Usage: scripts/check-device.sh

set -uo pipefail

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
if [ -z "$ADB" ]; then
  echo "❌ adb not found. Install Android platform-tools or add adb to PATH." >&2
  exit 1
fi

# Is a device connected and authorized?
state="$("$ADB" get-state 2>/dev/null || true)"
if [ "$state" != "device" ]; then
  echo "❌ No authorized device. Got state: '${state:-none}'." >&2
  echo "   Enable USB debugging and accept the 'Allow USB debugging?' prompt." >&2
  echo "   See docs/setup-android.md and docs/troubleshooting.md." >&2
  exit 1
fi

prop() { "$ADB" shell getprop "$1" 2>/dev/null | tr -d '\r'; }

echo "🦭 PlushBrain — device check"
echo "================================================"
printf "%-22s %s\n" "Manufacturer:"      "$(prop ro.product.manufacturer)"
printf "%-22s %s\n" "Model:"             "$(prop ro.product.model)"
printf "%-22s %s\n" "Device codename:"   "$(prop ro.product.device)"
printf "%-22s %s\n" "Android version:"   "$(prop ro.build.version.release)"
printf "%-22s %s\n" "SDK / API level:"   "$(prop ro.build.version.sdk)"
printf "%-22s %s\n" "Build:"             "$(prop ro.build.display.id)"
printf "%-22s %s\n" "CPU ABI:"           "$(prop ro.product.cpu.abi)"
printf "%-22s %s\n" "Verified boot:"     "$(prop ro.boot.verifiedbootstate)"
printf "%-22s %s\n" "Bootloader locked:" "$(prop ro.boot.flash.locked)"
echo "------------------------------------------------"
mem="$("$ADB" shell cat /proc/meminfo 2>/dev/null | tr -d '\r' | grep MemTotal || true)"
printf "%-22s %s\n" "RAM:" "${mem:-unknown}"
printf "%-22s %s\n" "Screen:" "$("$ADB" shell wm size 2>/dev/null | tr -d '\r')"
echo "================================================"
echo "✅ Stock + locked is the supported baseline (verifiedboot=green, locked=1)."
echo "   These values are documented in docs/device-oneplus-7-pro.md."
