# Hardware guide

This is the maker side of PlushBrain: the plush, the phone, and the optional
ESP32 + LED eyes + servo mouth. None of the electronics are required for the app
to work — they make the plush come alive.

## Bill of materials

### Minimum (app only)

| Item | Notes | Approx |
|---|---|---|
| Retired Android phone | API 26+ (Android 8+), 4 GB+ RAM ideal | $0 (reuse) |
| Stuffed animal | Big enough for the phone; openable seam | $10–25 |
| USB charger + cable | For "always plugged in" builds | $5 |

### Full embodiment (eyes + mouth)

| Item | Notes | Approx |
|---|---|---|
| ESP32 dev board | Any ESP32 (e.g. DevKitC, WROOM-32) | $5–8 |
| 2× WS2812B LEDs | "NeoPixel" — single LEDs, rings, or jewels for eyes | $3–6 |
| SG90 micro servo | Optional moving mouth/flipper | $2–4 |
| 5 V power supply | 2 A+; powers LEDs + servo (NOT from the phone) | $6 |
| Resistor ~330–470 Ω | In series with WS2812B data line | $0.10 |
| Capacitor ~1000 µF | Across 5 V/GND near the LEDs | $0.30 |
| Dupont wires, heat-shrink | Hookup | $5 |
| Small protoboard (optional) | Tidy the connections | $2 |

## System overview

```mermaid
flowchart LR
    PHONE["📱 Phone<br/>(PlushBrain app)"] -- BLE --> ESP["ESP32"]
    PSU["5V 2A supply"] --> ESP
    PSU --> LEDS["WS2812B eyes"]
    PSU --> SERVO["SG90 mouth"]
    ESP -- "data (330Ω)" --> LEDS
    ESP -- "PWM signal" --> SERVO
    ESP -. common GND .- PSU
```

## Wiring

### WS2812B LED eyes

| WS2812B | Connect to |
|---|---|
| `VCC / 5V` | External **5 V** supply (not the ESP32's 3V3) |
| `GND` | **Common ground** (ESP32 GND **and** supply GND) |
| `DIN` | ESP32 `GPIO 5` **through a 330–470 Ω resistor** |

- Put a **1000 µF capacitor** across 5 V/GND near the first LED to absorb the
  inrush current spike.
- Both eyes share the data line (LED 0 = left, LED 1 = right) — wire `DOUT` of
  the first into `DIN` of the second, or use a 2-LED stick.
- The ESP32 outputs 3.3 V logic; WS2812B usually accepts it. If colors glitch,
  add a level shifter or power the ESP32 from the same 5 V so logic levels track.

### SG90 servo mouth (optional)

| SG90 | Connect to |
|---|---|
| Signal (orange) | ESP32 `GPIO 18` |
| `VCC` (red) | External **5 V** supply |
| `GND` (brown) | **Common ground** |

### Pin summary (firmware defaults)

| Function | ESP32 pin | Change in |
|---|---|---|
| WS2812B data | `GPIO 5` | `firmware/.../src/main.cpp` (`LED_PIN`) |
| Servo PWM | `GPIO 18` | `firmware/.../src/main.cpp` (`SERVO_PIN`) |

## ⚠️ Power & safety — read this

- **Do NOT power the servo or LED strip from the phone.** The phone's USB cannot
  source the current; you'll get brownouts, reboots, or worse. Use a separate
  **5 V supply**.
- **Common ground is mandatory.** The ESP32 GND, LED GND, servo GND, and the 5 V
  supply GND must all connect, or signals float and behave erratically.
- **Servos spike current** when they stall/move. Size the supply for the servo's
  stall current (SG90 ≈ 600 mA peak) plus the LEDs (~60 mA per WS2812B at full
  white).
- **The phone charges on its own.** Run a normal phone charger to the phone and
  the separate 5 V supply to the electronics. They share only GND if you want
  the option of the ESP32 sensing phone state — otherwise keep them independent
  with a common ground only on the ESP32 side.

## Heat & power

A phone running an LLM inside a sealed plush gets warm. Mitigations:

- Prefer a **1B–1.5B Q4 model**; cap `maxTokens`.
- Leave a **vent** or a thin foam gap near the phone; don't wrap it airtight.
- For always-on builds, keep it **plugged in** and consider disabling battery
  charging at 100% if your phone supports it (reduces heat + battery wear).
- The app's `IDLE` state is deliberately low-work (no inference) so the plush
  runs cool between conversations.

## Mounting in the plush

1. Open a seam (usually the back or belly) with a seam ripper.
2. Position the phone **screen-facing-out** if you want the on-screen face
   visible through a mesh/clear panel, or screen-inward if the LEDs are the face.
3. Mount the **WS2812B eyes** behind the plush's eye spots (diffuse with a bit of
   hot glue or a ping-pong ball half for a soft glow).
4. Route the servo to the mouth/flipper with a small linkage.
5. Add Velcro or a small pocket so the phone is removable for charging/updates.
6. Re-close the seam with Velcro (not stitching) so it stays serviceable.

## Microphone & speaker (OnePlus 7 Pro note)

The OnePlus 7 Pro has **no headphone jack**. For the MVP:

- **Output:** the **phone speaker** is the default (loud enough through plush).
- **Input:** use the **built-in mic** or a **USB-C lavalier mic** poked near the
  plush's mouth/nose for better pickup.

See [esp32-protocol.md](esp32-protocol.md) for the command format the firmware
expects, and [device-oneplus-7-pro.md](device-oneplus-7-pro.md) for the
reference phone.
