# Reference device: OnePlus 7 Pro

The primary development/target device for PlushBrain. This page records the safe
ADB properties used to confirm the device, its boot/lock state, and its
suitability as a plush brain.

> **How to (re)generate the captured values below:** enable USB debugging
> (see [setup-android.md](setup-android.md#enable-usb-debugging-one-time-on-the-phone)),
> connect the phone, and run:
> ```bash
> scripts/check-device.sh
> ```
> It runs only **read-only** `getprop` commands and writes the results into the
> "Captured values" table here.

## Captured values

_Status: ✅ **Captured 2026-06-22** from the connected device (serial
`fcca8366`) using only read-only `getprop` commands. Re-run
`scripts/check-device.sh` to refresh._

| Property | Command | Value |
|---|---|---|
| Manufacturer | `adb shell getprop ro.product.manufacturer` | `OnePlus` |
| Model | `adb shell getprop ro.product.model` | `GM1917` |
| Device codename | `adb shell getprop ro.product.device` | `OnePlus7Pro` |
| Android version | `adb shell getprop ro.build.version.release` | `11` |
| SDK / API level | `adb shell getprop ro.build.version.sdk` | `30` |
| Build (OxygenOS) | `adb shell getprop ro.build.display.id` | `GM1917_21_210816` |
| CPU ABI | `adb shell getprop ro.product.cpu.abi` | `arm64-v8a` |
| ABI list | `adb shell getprop ro.product.cpu.abilist` | `arm64-v8a, armeabi-v7a, armeabi` |
| RAM | `adb shell cat /proc/meminfo` | `MemTotal 11734720 kB` (~12 GB) |
| Screen | `adb shell wm size` / `wm density` | `1440x3120 @ density 600` |
| Verified boot state | `adb shell getprop ro.boot.verifiedbootstate` | `green` ✅ stock/untampered |
| Bootloader locked | `adb shell getprop ro.boot.flash.locked` | `1` ✅ locked (stock) |

> **Interpretation:** `verifiedbootstate=green` + `flash.locked=1` confirm a
> **stock, locked, unrooted** device — exactly PlushBrain's supported baseline.
> `arm64-v8a` + ~12 GB RAM means this unit can run a 1–3B Q4 GGUF model on-device
> once the `LlamaCppEngine` native bridge lands.

**How to read the boot/lock fields:**

- `ro.boot.verifiedbootstate` → `green` = stock + locked (untampered),
  `orange`/`yellow` = unlocked/custom. **We expect `green` (stock).**
- `ro.boot.flash.locked` → `1` = bootloader locked, `0` = unlocked.
  **We expect `1` (locked).** PlushBrain runs fully on a stock, locked device.

## Reference specs (typical OnePlus 7 Pro — not a live capture)

These are the publicly known specs for the model family, for context. Your unit's
exact `ro.product.model` and Android version are filled in above by the script.

| Field | Typical value |
|---|---|
| Codename (`ro.product.device`) | `guacamole` |
| Regional models (`ro.product.model`) | `GM1910` (CN), `GM1911` (IN), `GM1913` (EU/Global), `GM1915` (US unlocked), `GM1917` (T-Mobile) |
| Shipped OS | OxygenOS on Android 9; upgradable to **Android 11 (API 30)** and **Android 12 (API 31)** |
| SoC | Qualcomm Snapdragon 855 |
| RAM | 6 / 8 / 12 GB |
| Storage | 128 / 256 GB |
| Display | 6.67" 1440×3120 90 Hz AMOLED |
| Headphone jack | ❌ **None** (use built-in mic / USB-C mic; phone speaker out) |
| Battery | 4000 mAh, Warp Charge 30 |

## Why it's a great plush brain

- **Snapdragon 855 + 6–12 GB RAM** comfortably runs a 1–1.5B Q4 GGUF model.
- **Big, bright AMOLED** makes a vivid on-screen face (and AMOLED black = true
  off pixels, so a dark face sips power in `IDLE`).
- **API 30/31** is well within our `minSdk 26` floor — full feature support.
- **Common, affordable secondhand** — exactly the "retired phone" PlushBrain is
  built for.

## Device-specific notes

- **No headphone jack:** the MVP uses the **phone speaker** for output and the
  **built-in mic** (or a **USB-C lavalier**) for input. See
  [hardware-guide.md](hardware-guide.md#microphone--speaker-oneplus-7-pro-note).
- **Stock OxygenOS is fine** — no root, no unlock, no custom ROM needed. For the
  appliance experience, use the non-destructive launcher mode in
  [kiosk-mode.md](kiosk-mode.md). Optional flashing is documented (but not
  required or performed) in [flashing-optional.md](flashing-optional.md).
- **Heat:** inside a sealed plush, keep to a 1B model, cap `maxTokens`, and leave
  a small vent — see [hardware-guide.md](hardware-guide.md#heat--power).
