# ESP32 Plush Controller

Firmware that gives the plush a body: glowing **WS2812B eyes** and an optional
**SG90 servo mouth**, driven over **BLE** by the PlushBrain Android app.

- **Protocol:** [docs/esp32-protocol.md](../../docs/esp32-protocol.md)
- **Wiring:** [docs/hardware-guide.md](../../docs/hardware-guide.md)

## What it does

- Advertises a BLE peripheral named `PlushBrain-Seal` using the Nordic UART
  Service UUIDs (so any BLE terminal app can talk to it too).
- Accepts JSON commands on the RX characteristic, e.g.
  `{"state":"talking","eyes":"happy","mouth":60}`.
- Animates the LED eyes per expression (sleepy / open / blink / happy / sad /
  rainbow) and smoothly drives the servo mouth toward the requested openness.
- Notifies small JSON status messages back to the phone.
- Logs everything over Serial at **115200 baud**.

## Build & flash (PlatformIO)

```bash
cd firmware/esp32-plush-controller
pio run                 # compile
pio run -t upload       # flash a connected ESP32
pio device monitor      # watch serial logs (115200)
```

No PlatformIO? Install the [PlatformIO IDE](https://platformio.org/install) (VS
Code extension) or the CLI (`pip install platformio`). The board is a generic
`esp32dev`; change it in [platformio.ini](platformio.ini) for your module.

## Pins (defaults)

| Function | GPIO | Notes |
|---|---|---|
| WS2812B data | `5` | through a 330–470 Ω resistor |
| SG90 servo | `18` | external 5 V power, common ground |

Change `LED_PIN`, `SERVO_PIN`, `NUM_LEDS`, or `USE_SERVO` at the top of
[src/main.cpp](src/main.cpp).

## ⚠️ Power

Power the LEDs and servo from an **external 5 V supply**, sharing **ground** with
the ESP32. **Do not power the servo from the phone.** See the
[hardware guide](../../docs/hardware-guide.md#-power--safety--read-this).

## Test without the app

1. Flash the firmware and open the serial monitor.
2. Scan with **nRF Connect** for `PlushBrain-Seal` and connect.
3. Write this to the RX characteristic (`6e400002-…`), as UTF-8 / text:
   ```json
   {"state":"talking","eyes":"happy","mouth":60}
   ```
4. The eyes should turn happy-green and the servo should open the mouth.

## Libraries

Resolved automatically by PlatformIO (`lib_deps` in `platformio.ini`):
NimBLE-Arduino, ArduinoJson, Adafruit NeoPixel, ESP32Servo.
