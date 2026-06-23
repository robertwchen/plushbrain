#!/usr/bin/env bash
#
# PlushBrain — non-destructive helper for "appliance / launcher" setup.
#
# This script does NOT change your Home app, reset, or modify the device. It
# verifies the app is installed, resolves its launcher component, and prints the
# exact manual steps + handy ADB commands. See docs/kiosk-mode.md.
#
# Usage: scripts/setup-device-launcher.sh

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
[ -z "$ADB" ] && { echo "❌ adb not found." >&2; exit 1; }

if [ "$("$ADB" get-state 2>/dev/null || true)" != "device" ]; then
  echo "❌ No authorized device. Enable USB debugging (see docs/setup-android.md)." >&2
  exit 1
fi

installed="$("$ADB" shell pm list packages 2>/dev/null | tr -d '\r' | grep "$PKG" || true)"
if [ -z "$installed" ]; then
  echo "❌ $PKG is not installed. Run: scripts/install-apk.sh" >&2
  exit 1
fi

echo "🦭 PlushBrain — launcher / appliance setup (non-destructive)"
echo "================================================================"
echo "✅ App installed: $PKG"
echo "✅ Current Home app:"
"$ADB" shell cmd shortcut get-default-launcher 2>/dev/null | tr -d '\r' || \
  "$ADB" shell cmd package resolve-activity -c android.intent.category.HOME 2>/dev/null | tr -d '\r' | grep -i packageName || true
echo
echo "LEVEL 1 — Make PlushBrain the Home app (recommended, reversible):"
echo "  On the phone: press Home → choose PlushBrain → Always."
echo "  Or open Home-app settings now with:"
echo "    $ADB shell am start -a android.settings.HOME_SETTINGS"
echo
echo "  To leave kiosk later: same screen, pick your old launcher."
echo
echo "LEVEL 2 — Screen pinning (optional): Settings → Security → App pinning."
echo
echo "LEVEL 3 — Device owner (true kiosk) requires a FACTORY RESET and is NOT"
echo "  performed by this script. See docs/kiosk-mode.md before attempting it."
echo "================================================================"
echo "ℹ️  This script made no changes. Opening Home settings is optional."

read -r -p "Open Home-app settings on the device now? [y/N] " ans || true
if [ "${ans:-N}" = "y" ] || [ "${ans:-N}" = "Y" ]; then
  "$ADB" shell am start -a android.settings.HOME_SETTINGS >/dev/null 2>&1 || true
  echo "→ Opened Home settings on the device."
fi
