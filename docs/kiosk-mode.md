# Kiosk / appliance mode

PlushBrain is meant to live inside a stuffed animal and *be* the device — boot
into the face, stay there, survive reboots. This guide describes three levels of
"dedicated device" behavior, from totally safe to full appliance.

> **Default = Level 1.** It is non-destructive, needs no root, and is reversible
> in seconds. Only move up if you want a stricter appliance.

## Level comparison

| Level | What it does | Reset required? | Reversible | Good for |
|---|---|---|---|---|
| **1 — Default launcher** | App becomes the Home screen; boots into the face | ❌ No | ✅ Instantly | Everyone (start here) |
| **2 — Lock task (screen pinning)** | Pins the app so casual taps can't leave it | ❌ No | ✅ Yes | Demos, kids |
| **3 — Device owner** | True kiosk: silent install, disabled buttons, auto-relaunch | ✅ **Yes (factory reset)** | ⚠️ Hard | Permanent builds |

## Level 1 — Default launcher (non-destructive, recommended)

The app already declares the launcher intent filters in its manifest:

```xml
<intent-filter>
    <action android:name="android.intent.action.MAIN" />
    <category android:name="android.intent.category.HOME" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.LAUNCHER" />
</intent-filter>
```

To enable:

1. Install the app (see [setup-android.md](setup-android.md)).
2. Press the phone's **Home** button.
3. Android asks which launcher to use → pick **PlushBrain** → **Always**.

Now the phone boots into the seal. The app runs **fullscreen immersive** (no
status/nav bars). To leave, open **Settings** (swipe to the notification shade →
gear, or `adb shell am start -a android.settings.SETTINGS`) and set a different
Home app.

The helper `scripts/setup-device-launcher.sh` prints these steps and the exact
ADB commands, and can resolve PlushBrain's launcher component for you. It is
**non-destructive** — it does not change the Home app for you, it just guides.

## Level 2 — Lock task mode (screen pinning)

Lock task ("screen pinning") keeps the app in the foreground so a curious child
can't wander into Settings.

**Without a computer:**
- Settings → Security → **App pinning** → on. Open PlushBrain, open Recents,
  tap the app icon → **Pin**.

**With ADB (allowlist so the app can self-pin without a PIN to exit):**
```bash
# Requires device-owner OR the app calling startLockTask after being allowlisted.
adb shell dpm set-lock-task-packages com.robertwchen.plushbrain   # device-owner only
```

This is still non-destructive and reversible.

## Level 3 — Device owner (true kiosk)

Device-owner is the real appliance mode: the app can be auto-launched on boot,
pin itself, disable the status bar, and relaunch on crash — like a kiosk or
digital photo frame.

> ⚠️ **Becoming device owner requires a factory-reset / freshly-set-up phone
> with no Google account added.** PlushBrain will **not** do this for you. The
> steps are documented here so you can choose to do it deliberately, with a phone
> you've already wiped.

Outline (do this on a wiped phone, at your own risk):

1. Factory reset the phone (**you do this manually** — wipes all data).
2. Skip adding any Google/Samsung account during setup.
3. Enable USB debugging.
4. Install PlushBrain.
5. Set it as device owner:
   ```bash
   adb shell dpm set-device-owner com.robertwchen.plushbrain/.admin.PlushDeviceAdminReceiver
   ```
   *(A `DeviceAdminReceiver` is required for this; it is on the roadmap and not
   shipped in the MVP — see [ROADMAP](../ROADMAP.md).)*

If `dpm set-device-owner` fails with "not allowed because there are already some
accounts on the device", an account exists → it needs a fresh reset. We do not
automate the reset.

### Safer alternative to Level 3

For most plush builds, **Level 1 + "auto-start on boot"** is enough. You get a
phone that powers on into the seal without any reset. Level 3 only matters if you
need to truly lock people out.

## Reverting

- **Level 1:** Settings → Apps → Default apps → Home app → pick another launcher.
- **Level 2:** Unpin from Recents, or Settings → Security → App pinning → off.
- **Level 3:** `adb shell dpm remove-active-admin ...` then factory reset.

See [troubleshooting.md](troubleshooting.md) if you get stuck in an app and can't
get out.
