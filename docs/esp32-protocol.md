# ESP32 BLE protocol

The optional ESP32 controller gives the plush a body: glowing **WS2812B eyes**
and a servo **mouth**. The phone (BLE central) sends simple JSON commands to the
ESP32 (BLE peripheral) which animates the hardware.

This document is the contract between the Android `PlushController` and the
firmware in [`firmware/esp32-plush-controller`](../firmware/esp32-plush-controller).

## Transport

- **BLE GATT**, using the **Nordic UART Service (NUS)** UUIDs so you can also
  test with any generic BLE terminal app (nRF Connect, Serial Bluetooth).

| Role | UUID |
|---|---|
| Service | `6e400001-b5a3-f393-e0a9-e50e24dcca9e` |
| RX (phone → ESP32, **Write**) | `6e400002-b5a3-f393-e0a9-e50e24dcca9e` |
| TX (ESP32 → phone, **Notify**) | `6e400003-b5a3-f393-e0a9-e50e24dcca9e` |

- Advertised name: `PlushBrain-Seal` (configurable in firmware + app config).
- Commands are **UTF-8 JSON objects, one per write**, optionally newline-
  terminated. Keep each command ≤ 180 bytes to fit a single BLE packet.

## Command schema

The phone writes a JSON object to the **RX** characteristic:

```jsonc
{
  "state": "idle | listening | thinking | talking | error",  // optional
  "eyes":  "sleepy | open | blink | happy | sad | rainbow",   // optional
  "mouth": 0-100                                              // optional, % open
}
```

All fields are optional; send only what changes. `state` is a convenient macro —
the firmware maps each state to a default `eyes`/`mouth` look, which explicit
`eyes`/`mouth` fields then override.

### Canonical examples

```json
{"state":"idle","eyes":"sleepy","mouth":0}
{"state":"listening","eyes":"open","mouth":0}
{"state":"thinking","eyes":"blink","mouth":0}
{"state":"talking","eyes":"happy","mouth":60}
```

### State → look mapping (firmware default)

| state | eyes | mouth | LED behavior |
|---|---|---|---|
| `idle` | `sleepy` | 0 | dim, slow breathing |
| `listening` | `open` | 0 | steady soft white/blue |
| `thinking` | `blink` | 0 | gentle pulse |
| `talking` | `happy` | ~60 | warm color, mouth servo animates |
| `error` | `sad` | 0 | dim red |

### Eye expressions

| expression | look |
|---|---|
| `sleepy` | dim, warm, slow breathing |
| `open` | bright, steady |
| `blink` | periodic blink animation |
| `happy` | warm color, slight sparkle |
| `sad` | dim, cool/red |
| `rainbow` | playful cycle (easter egg) |

## Status notifications (ESP32 → phone)

The ESP32 may notify the **TX** characteristic with small JSON status messages:

```json
{"ok":true,"state":"talking"}
{"ok":false,"err":"bad_json"}
{"hello":"PlushBrain-Seal","fw":"0.1.0"}
```

The Android side treats these as best-effort telemetry; the protocol is
fire-and-forget and tolerant of dropped packets.

## Mouth animation

`mouth` is a target openness 0–100 (%). During `talking`, the phone can either:

- **Simple:** send `mouth` pulses (e.g. alternate 60/10) while TTS plays, or
- **Better (roadmap):** drive `mouth` from the TTS audio envelope for crude
  lip-sync.

The firmware smooths between mouth targets so movement looks natural and to
protect the servo.

## Versioning

The firmware reports `fw` in its `hello`. Breaking protocol changes bump the
first digit. The MVP is `0.1.0`. Keep additions backward-compatible: unknown
fields must be ignored on both ends.

## Wiring

See [hardware-guide.md](hardware-guide.md) for pinout, power, and the all-
important **common-ground / external-5V** notes (do **not** power the servo from
the phone).
