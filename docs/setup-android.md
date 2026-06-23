# Android setup

This guide gets the PlushBrain app building and running on a phone. There are
two paths: **Android Studio** (easiest) and **command line** (for CI / power
users).

## Prerequisites

- [Android Studio](https://developer.android.com/studio) (Hedgehog or newer).
  It bundles a JDK and the Android SDK — nothing else to install.
- A phone running **Android 8.0+ (API 26+)**. The reference device is a
  OnePlus 7 Pro on stock OxygenOS — see [device-oneplus-7-pro.md](device-oneplus-7-pro.md).
- A USB cable and **USB debugging** enabled (instructions below).

Toolchain pinned by this project:

| Tool | Version |
|---|---|
| Android Gradle Plugin | 8.7.2 |
| Gradle | 8.9 |
| Kotlin | 2.0.21 |
| compileSdk / targetSdk | 35 / 34 |
| minSdk | 26 (Android 8.0) |
| JDK | 17+ (21 recommended; Android Studio's bundled JBR works) |

## Option A — Android Studio (recommended)

1. **Open the project**: `File → Open` → select `android/PlushBrain`.
2. Let Gradle sync (first sync downloads dependencies — needs internet).
3. Plug in your phone, accept the *Allow USB debugging?* prompt on the device.
4. Pick your device in the toolbar dropdown and press **Run ▶**.

The app launches straight into the **Mochi** face. Tap the face (or the text
field) and type — Mochi replies with the stub engine and speaks via TTS.

## Option B — Command line

```bash
cd android/PlushBrain

# Build a debug APK
./gradlew assembleDebug
#   → app/build/outputs/apk/debug/app-debug.apk

# Lint + unit tests
./gradlew lintDebug testDebugUnitTest

# Install to a connected device
./gradlew installDebug
# or use the helper:  ../../scripts/install-apk.sh
```

On Windows use `gradlew.bat` instead of `./gradlew`.

> The Gradle **wrapper** pins the exact Gradle version, so you do not need Gradle
> installed globally — `./gradlew` downloads it on first run.

### Pointing the build at your SDK

If you build outside Android Studio, create `android/PlushBrain/local.properties`:

```properties
sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk      # Windows
# sdk.dir=/home/<you>/Android/Sdk                            # Linux
# sdk.dir=/Users/<you>/Library/Android/sdk                   # macOS
```

This file is git-ignored. Android Studio writes it for you automatically.

## Enable USB debugging (one-time, on the phone)

1. **Settings → About phone**, tap **Build number** 7 times → "You are now a
   developer".
2. **Settings → System → Developer options** → turn on **USB debugging**.
3. Plug into the computer; on the phone accept **Allow USB debugging?** (tick
   "always allow from this computer").
4. Verify from the computer:
   ```bash
   adb devices          # should list your device as "device", not "unauthorized"
   ```
   Or run `scripts/check-device.sh`, which prints all the key device properties
   and saves them to `docs/device-oneplus-7-pro.md`.

> If the device shows `unauthorized`, re-check the prompt on the phone. If it
> shows nothing, see [troubleshooting.md](troubleshooting.md#device-not-detected).

## Installing without a computer (sideload)

You don't actually need `adb` to get the app on the phone:

1. Build the APK (Option A/B) or grab the artifact from GitHub Actions / a
   release.
2. Copy `app-debug.apk` to the phone (USB, Drive, etc.).
3. On the phone, open the APK and allow "install from this source".

## First run

- The app opens fullscreen in **immersive** mode (no status/nav bars).
- **Long-press the face** (about 1.5s) to open the hidden **Admin screen**.
- In Admin you can edit the seal name, personality/system prompt, model path,
  max tokens, temperature, TTS voice/speed, mic mode, and the ESP32 pairing
  placeholder.
- Changes are saved to `/sdcard/Download/plushbrain/seal_config.json`.

## Making it the launcher (appliance mode)

To make the phone boot straight into PlushBrain, see
[kiosk-mode.md](kiosk-mode.md). The default, non-destructive option is to set
PlushBrain as the **Home app** in Android settings — no root, no reset.

## Next

- Put a real model on the device → [setup-models.md](setup-models.md)
- Wire up LED eyes and a servo mouth → [hardware-guide.md](hardware-guide.md)
- Run the demo → [demo-script.md](demo-script.md)
