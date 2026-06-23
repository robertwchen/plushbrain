# Flashing & custom ROMs (optional, advanced)

> 🛑 **You do not need any of this.** PlushBrain is designed to run on **stock,
> unrooted Android**. This page exists only for makers who *deliberately* want a
> more locked-down or longer-lived appliance and accept the risks. The project's
> tooling and scripts never perform any of these actions for you.

## Do you actually need to flash?

Almost certainly **no**. Here's the honest decision tree:

| You want… | Do you need to flash/root? |
|---|---|
| Boot into the plush face | ❌ No — [Level 1 launcher](kiosk-mode.md#level-1--default-launcher-non-destructive-recommended) |
| Keep kids out of Settings | ❌ No — [Level 2 lock task](kiosk-mode.md#level-2--lock-task-mode-screen-pinning) |
| Silent install / disabled buttons / auto-relaunch | ⚠️ Device owner needs a **factory reset** (no flash) — [Level 3](kiosk-mode.md#level-3--device-owner-true-kiosk) |
| Newer Android than the OEM ships | ✅ Custom ROM (this page) |
| Remove all Google services / degoogle | ✅ Custom ROM (this page) |
| Maximum battery/thermal control | ⚠️ Sometimes; usually root is enough |

If your row isn't a clean ✅, **stop here** — use the non-destructive
[kiosk modes](kiosk-mode.md) instead.

## ⚠️ Risks (read before doing anything)

- **Bootloader unlock wipes the device** (factory reset) and may **void your
  warranty**.
- **You can brick the phone.** A bad flash, wrong image, or interrupted write can
  leave it unbootable. Some bricks are unrecoverable.
- **Banking/DRM/SafetyNet apps may stop working** after unlock/root.
- **OTA updates may break** on a modified system.
- This is **irreversible enough** that you should only use a phone you're happy to
  lose.

## OnePlus 7 Pro (`guacamole`) — high-level only

The OnePlus 7 Pro is a popular, well-supported device for custom ROMs
(LineageOS, etc.). The *general* sequence — **research the current, device-
specific guide before doing any of it**:

1. **Back up everything.** Unlocking wipes the phone.
2. Enable **Developer options → OEM unlocking** and **USB debugging**.
3. **Unlock the bootloader** (`fastboot oem unlock` / `fastboot flashing unlock`)
   — this **factory-resets** the device.
4. Flash a custom **recovery** (e.g. TWRP/Lineage recovery) for `guacamole`.
5. Flash the **ROM** and (optionally) GApps.
6. Optionally flash **Magisk** for root.

> This project intentionally does **not** provide images, exact commands, or a
> script for these steps — they are device- and version-specific, and a stale
> copy here would be dangerous. Use the official LineageOS / OnePlus community
> guides for the **current** procedure.

## If you only want root (not a new ROM)

Rooting (typically via **Magisk** patching the stock boot image) still requires
**unlocking the bootloader** (and thus a wipe). It can give you finer thermal,
charging, and automation control for an always-on plush — but everything
PlushBrain needs works **without** it.

## What PlushBrain will and won't do

- ✅ Documents these options honestly (this page).
- ✅ Defaults to stock Android + custom launcher + kiosk behavior.
- ❌ Never unlocks, flashes, roots, or wipes your device.
- ❌ Never ships fastboot/recovery images.

If a build step ever *requires* a factory reset (e.g. device-owner mode), the
docs say so explicitly and leave the decision and the action to you.

See [kiosk-mode.md](kiosk-mode.md) for the recommended non-destructive path.
