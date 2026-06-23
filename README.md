<div align="center">

# 🦭 PlushBrain

**PlushBrain turns retired Android phones into local-LLM brains for talking plush companions — no cloud backend required.**

[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](docs/setup-android.md)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)](android/PlushBrain)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?logo=jetpackcompose&logoColor=white)](android/PlushBrain)
[![ESP32](https://img.shields.io/badge/ESP32-BLE-E7352C?logo=espressif&logoColor=white)](firmware/esp32-plush-controller)
[![Local LLM](https://img.shields.io/badge/LLM-on--device-FF6F00)](docs/setup-models.md)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Android CI](https://github.com/robertwchen/plushbrain/actions/workflows/android.yml/badge.svg)](https://github.com/robertwchen/plushbrain/actions/workflows/android.yml)

A retired phone, a stuffed animal, and a local LLM. Put the phone inside the
plush and it becomes an offline AI companion — it listens, thinks, and talks
back in character, entirely on-device.

<img src="assets/screenshots/face-sleeping.png" width="230" alt="Mochi sleeping (idle)">
&nbsp;&nbsp;
<img src="assets/screenshots/face-talking.png" width="230" alt="Mochi talking">

<sub>Meet **Mochi** — the default seal personality. Left: idle/sleeping. Right: talking. Real screenshots from a OnePlus 7 Pro.</sub>

</div>

---

## Why this exists

Old phones are the most over-built, under-used computers on earth. A 5-year-old
flagship has a fast CPU, gigabytes of RAM, a microphone, a speaker, a gorgeous
screen, Wi-Fi, Bluetooth, and a battery — all in a sealed package for ~$80 used.
That is a *better* edge-AI board than most dev kits, and you probably have one in
a drawer.

PlushBrain wraps that hardware in a friendly, hackable app so makers can drop a
brain into a plush toy in an afternoon.

> **Status: working MVP.** The app builds, installs, and runs the full
> conversation loop on real hardware today (text → in-character reply → speech →
> animated face) using a built-in **stub engine**, with a clean, documented path
> to swap in a real on-device GGUF model. See the [Roadmap](ROADMAP.md) for
> what's next (native llama.cpp, offline STT, BLE embodiment).

## Why an old Android phone instead of a Raspberry Pi?

| | Old Android phone | Raspberry Pi 4/5 |
|---|---|---|
| Cost (with screen, mic, speaker, battery, Wi-Fi/BT) | ~$60–120 used, **all included** | $60–80 board **+** screen + mic + speaker + battery + case |
| CPU / RAM for a 1–3B LLM | Flagship SoC, 6–12 GB | Capable, 4–8 GB |
| Microphone & speaker | **Built in** | Add-ons |
| Display for a face | **Bright AMOLED built in** | Add-on |
| Battery + charging | **Built in** | Add-on (UPS HAT) |
| Sustainability | **Reuses e-waste** ♻️ | New hardware |
| Setup | Install one APK | Flash OS, wire peripherals |

The Pi is wonderful — but for *this* job the phone is cheaper, more integrated,
and greener.

## Features

- 🧠 **On-device, offline** conversation loop — no servers, no API keys.
- 🎭 **Personality via config** — name, species, and system prompt (default:
  *Mochi*, a warm, playful stuffed seal). Edit it live.
- 😴 **Animated face** that reflects a clean state machine:
  `IDLE → LISTENING → THINKING → TALKING → ERROR`.
- 🗣️ **Text-to-speech** out the phone speaker; **text-debug input** so it demos
  before you wire up a mic (optional Android STT included).
- 🔌 **Swappable brains** — ships with a charming **stub engine**; a documented
  `LlamaCppEngine` adapter is ready for GGUF models.
- 🤖 **Optional ESP32 body** — BLE-controlled WS2812B LED eyes + servo mouth.
- 🏠 **Appliance mode** — can be set as the phone's launcher and run fullscreen,
  non-destructively (no root, no reset).
- 🔒 **Maker-safe** — designed for **stock, unrooted** phones. Nothing flashes,
  roots, or wipes your device.

## Architecture

A conversation state machine drives a set of clean, swappable interfaces
(`LlmEngine`, `VoiceInput`, `VoiceOutput`, `PlushController`, `ConfigRepository`).
Each starts as a simple implementation and can grow into the real thing without
touching callers. Full detail in [docs/architecture.md](docs/architecture.md).

```mermaid
flowchart TB
    subgraph Plush["🧸 Plush companion"]
        subgraph Phone["📱 Retired Android phone (offline)"]
            UI["Fullscreen face UI<br/>(Compose, state-driven)"]
            SM["State machine<br/>IDLE → LISTENING → THINKING → TALKING"]
            VI["VoiceInput<br/>(text-debug / Android STT)"]
            LLM["LlmEngine<br/>(stub today · llama.cpp next)"]
            VO["VoiceOutput<br/>(Android TextToSpeech)"]
            PC["PlushController<br/>(BLE client)"]
            UI <--> SM
            SM --> VI
            SM --> LLM
            SM --> VO
            SM --> PC
        end
        subgraph ESP["🔌 ESP32 controller (optional)"]
            BLE["BLE service (JSON)"] --> EYES["WS2812B eyes"]
            BLE --> MOUTH["SG90 servo mouth"]
        end
        Speaker["🔊 Phone speaker"]
        Mic["🎤 Phone / USB-C mic"]
    end
    Mic -.audio.-> VI
    VO -.audio.-> Speaker
    PC -.BLE.-> BLE
```

## Supported hardware

Any phone on **Android 8.0+ (API 26)** should run the app. These are the
maker-favorite "retired flagship" targets:

| Phone | SoC | RAM | Notes |
|---|---|---|---|
| **OnePlus 7 Pro** ⭐ | Snapdragon 855 | 6–12 GB | **Reference device** — tested. No headphone jack (use mic / USB-C / speaker). |
| Google Pixel 6 | Tensor | 8 GB | Great TTS, on-device speech. |
| LG V60 ThinQ | Snapdragon 865 | 8 GB | Headphone jack + great DAC. |
| Samsung Galaxy S10 / S10+ | Snapdragon 855 / Exynos 9820 | 8–12 GB | Headphone jack, widely available. |

See [docs/device-oneplus-7-pro.md](docs/device-oneplus-7-pro.md) for the captured
reference-device properties.

## Hardware shopping list

**Minimum:** a retired Android phone + a stuffed animal + a USB charger.

**Full embodiment (optional):** ESP32 dev board, 2× WS2812B LEDs (eyes), SG90
servo (mouth), a 5 V supply, a resistor + capacitor, and hookup wire.

Full bill of materials, wiring diagrams, and **power-safety notes** are in
[docs/hardware-guide.md](docs/hardware-guide.md).

## Quickstart

### 1. Build & run the app

```bash
git clone https://github.com/robertwchen/plushbrain.git
cd plushbrain/android/PlushBrain
./gradlew assembleDebug          # Windows: gradlew.bat assembleDebug
```

Open `android/PlushBrain` in Android Studio and press **Run**, or install from
the CLI:

```bash
scripts/install-apk.sh --launch  # builds (if needed), installs, launches
```

The app opens fullscreen as **Mochi**. Type "hi!" and Mochi replies and speaks.
**Long-press the face** to open the hidden Admin screen (personality, model,
voice, ESP32). No microphone or model needed to demo. 🎉

### 2. (Optional) Add a real local model

Drop a small GGUF (e.g. Llama 3.2 1B Instruct Q4) onto the phone and point the
app at it — see [docs/setup-models.md](docs/setup-models.md).

### 3. (Optional) Build the body

Flash the ESP32 and wire the eyes/mouth — see
[firmware/esp32-plush-controller](firmware/esp32-plush-controller) and the
[hardware guide](docs/hardware-guide.md).

## Software stack

- **App:** Kotlin · Jetpack Compose · Coroutines/Flow · kotlinx.serialization
- **LLM:** pluggable `LlmEngine` (stub now, llama.cpp/GGUF next)
- **Speech:** Android `TextToSpeech` (out) · `SpeechRecognizer` (optional in) ·
  whisper.cpp / sherpa-onnx planned
- **Body:** ESP32 (Arduino/PlatformIO) · NimBLE · WS2812B · SG90
- **Build:** Gradle 8.9 · AGP 8.7 · min SDK 26 / target 34

## Demo flow

A tight 3-minute script (works fully offline, airplane mode on) is in
[docs/demo-script.md](docs/demo-script.md).

## Project structure

```
plushbrain/
├── android/PlushBrain/      # Kotlin app (Compose) — the brain
├── firmware/                # ESP32 plush controller (PlatformIO)
├── docs/                    # architecture, setup, hardware, kiosk, troubleshooting
├── scripts/                 # ADB helpers: check-device, install-apk, launcher, debug
├── assets/                  # example config + diagram sources + screenshots
└── models/                  # where GGUF weights go (git-ignored)
```

## Documentation

| Guide | What it covers |
|---|---|
| [Architecture](docs/architecture.md) | State machine, interfaces, data flow |
| [Android setup](docs/setup-android.md) | Build, install, USB debugging |
| [Model setup](docs/setup-models.md) | Recommended GGUF models, how to load them |
| [Hardware guide](docs/hardware-guide.md) | BOM, wiring, power safety |
| [ESP32 protocol](docs/esp32-protocol.md) | BLE JSON command spec |
| [Kiosk mode](docs/kiosk-mode.md) | Launcher / appliance setup (3 levels) |
| [Reference device](docs/device-oneplus-7-pro.md) | OnePlus 7 Pro properties |
| [Flashing (optional)](docs/flashing-optional.md) | Custom ROM/root — *not required* |
| [Troubleshooting](docs/troubleshooting.md) | Common fixes |
| [Demo script](docs/demo-script.md) | How to show it off |

## Safety

PlushBrain is **non-destructive to your phone** by design. The supported path is
**stock Android + a custom launcher + kiosk behavior** — no root, no bootloader
unlock, no factory reset. Anything that *would* require those is documented as
strictly optional in [docs/flashing-optional.md](docs/flashing-optional.md) and
is never performed for you.

⚡ **Hardware:** never power a servo or LED strip from the phone — use an external
5 V supply with a common ground. See the
[power-safety notes](docs/hardware-guide.md#-power--safety--read-this).

## Roadmap

See [ROADMAP.md](ROADMAP.md). Highlights: native llama.cpp GGUF inference,
offline STT (whisper.cpp / sherpa-onnx), wake word, and real BLE lip-sync.

## Contributing

PRs welcome — code, firmware, docs, device reports. See
[CONTRIBUTING.md](CONTRIBUTING.md). High-impact starter tasks: wire the
`LlamaCppEngine` native bridge, add offline STT, or add your phone to the
supported table.

## License

[MIT](LICENSE) © 2026 Robert Chen.

<div align="center"><sub>Made for makers who think a stuffed animal deserves a brain. 🧸🧠</sub></div>
