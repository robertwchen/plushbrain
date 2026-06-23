# Troubleshooting

Quick fixes for the most common PlushBrain snags. For anything else, run
`scripts/collect-debug-info.sh` and open an issue with the output.

## Device not detected

`adb devices` shows nothing, or the phone is `unauthorized`.

- **Enable USB debugging** (Settings → System → Developer options). See
  [setup-android.md](setup-android.md#enable-usb-debugging-one-time-on-the-phone).
- **Accept the prompt** on the phone ("Allow USB debugging?"). If you never saw
  it: `adb kill-server && adb start-server`, then replug.
- **Change the USB mode** on the phone from "Charging only" to **File transfer
  (MTP)** — some phones won't expose ADB in charge-only mode.
- **Cable/port:** use a known-good **data** cable (many cables are charge-only)
  and a direct port, not a hub.
- **Windows drivers:** install OEM USB drivers; check Device Manager for a phone
  with a warning icon.
- Status reads `unauthorized` → tap **Revoke USB debugging authorizations** in
  Developer options, replug, accept the new prompt.

## Gradle build fails

- **`SDK location not found`** → create `android/PlushBrain/local.properties`
  with `sdk.dir=...` (see [setup-android.md](setup-android.md#pointing-the-build-at-your-sdk)),
  or just open the project in Android Studio once.
- **`Unsupported class file major version` / JDK errors** → use **JDK 17 or 21**.
  Android Studio's bundled JBR works; point `JAVA_HOME` at it for CLI builds.
- **First sync is slow / fails offline** → the first build downloads Gradle, AGP,
  Kotlin, and AndroidX. It needs internet once; after that it's cached.
- **`Could not resolve ...`** → check your network/proxy; retry
  `./gradlew --refresh-dependencies assembleDebug`.

## App installs but the face doesn't react

- The MVP uses the **stub LLM** and **text-debug input** by default — tap the
  text field, type, and submit. There's no microphone listening yet unless you
  switch `micMode` to `android_stt` in Admin.
- **No speech?** Check media volume is up and a TTS engine is installed:
  Settings → System → Languages & input → Text-to-speech. Install/Update
  **Google Text-to-speech** and set a voice + language.
- Watch logs: `adb logcat -s PlushBrain:* TextToSpeech:*`.

## No sound / TTS silent

- Media volume up; not in silent/DND.
- A TTS engine + voice data must be installed (see above).
- Some phones route TTS oddly over Bluetooth — disconnect BT audio to test the
  speaker.

## Can't open the Admin screen

- **Long-press the face** for ~1.5 seconds (not a tap). If a launcher gesture
  intercepts it, try long-pressing the center of the face.

## Stuck in the app (kiosk) and can't leave

- **Level 1 (launcher):** swipe down for the notification shade → gear →
  Settings → Apps → Default apps → **Home app** → pick another launcher. Or
  `adb shell am start -a android.settings.SETTINGS`.
- **Level 2 (screen pin):** hold **Back + Recents** (or Back + Home) to unpin.
- **Level 3 (device owner):** `adb shell dpm remove-active-admin <component>`
  then factory reset.

## ESP32 won't connect over BLE

- Confirm it's advertising: scan with **nRF Connect** for `PlushBrain-Seal`.
- Check **serial logs**: `pio device monitor` (115200 baud) — the firmware logs
  every connect and command.
- Grant the app **Bluetooth + Location** permissions (Android requires location
  permission for BLE scanning on many versions).
- Make sure only one central is connected; the ESP32 accepts a single link.
- Re-flash if the service UUIDs were changed on only one side — both must match
  [esp32-protocol.md](esp32-protocol.md).

## LEDs flicker / wrong colors / first LED misbehaves

- Add the **330–470 Ω** resistor in series with the data line and the
  **1000 µF** capacitor across 5 V/GND (see [hardware-guide.md](hardware-guide.md#ws2812b-led-eyes)).
- Ensure **common ground** between ESP32 and the 5 V supply.
- 3.3 V data into 5 V LEDs can be marginal → add a level shifter or power the
  ESP32 from the same 5 V rail.

## Servo jitters or resets the board

- **Never power the servo from the phone or the ESP32's 3V3** — use the external
  5 V supply (see [hardware-guide.md](hardware-guide.md#-power--safety--read-this)).
- Add a capacitor across the servo's power; size the supply for stall current.

## Phone gets hot inside the plush

- Use a smaller model (1B Q4), lower `maxTokens`, leave a vent. See
  [hardware-guide.md](hardware-guide.md#heat--power).

## Collecting debug info

```bash
scripts/collect-debug-info.sh > plushbrain-debug.txt
```

Attach `plushbrain-debug.txt` to your issue (it captures device props, the app's
logcat, and install state — review it for anything private before sharing).
