# PlushBrain Roadmap

PlushBrain turns a retired Android phone into a local-LLM brain for a talking
plush companion. This roadmap is intentionally honest about what works today
and what is still ahead.

## Status legend

- ✅ Done / works in the current MVP
- 🚧 In progress / partially wired
- ⛔ Not started / planned

## v0.1 — MVP (current)

The goal of v0.1 is a phone you can put inside a plush that holds a short,
in-character conversation entirely offline, with a clean path to swap in a real
local LLM.

- ✅ Kotlin Android app, package `com.robertwchen.plushbrain`
- ✅ Fullscreen immersive UI with a state machine: `IDLE → LISTENING → THINKING → TALKING → ERROR`
- ✅ Animated "face" that reflects the current state
- ✅ Personality config (name, species, system prompt, model params) loaded from JSON
- ✅ Hidden admin screen (long-press) to edit personality + runtime settings
- ✅ Stub LLM engine so the app demos instantly with no model download
- ✅ Text "debug" input so the full conversation loop works before STT exists
- ✅ Android `TextToSpeech` output (phone speaker by default)
- ✅ Launcher-capable (`HOME`/`DEFAULT` intent filters) for appliance use
- ✅ `PlushController` abstraction + BLE skeleton for ESP32 eyes/mouth
- ✅ ESP32 firmware with a BLE JSON command protocol (WS2812B eyes, SG90 mouth)
- ✅ Setup scripts (device check, APK install, launcher setup, debug capture)

## v0.2 — Real local inference

- 🚧 `LlamaCppEngine` adapter (interface + integration notes shipped; native bridge TODO)
- ⛔ Bundle `llama.cpp` via JNI / prebuilt `.so` and run GGUF models on-device
- ⛔ Streaming token output wired into the TTS pipeline (speak as it generates)
- ⛔ Model picker in admin screen that lists GGUF files in app storage
- ⛔ Benchmark table (tokens/sec) for common phones and models

## v0.3 — Real voice

- ⛔ Wake word ("Hey Mochi") via a lightweight on-device keyword spotter
- ⛔ Offline STT via `whisper.cpp` or `sherpa-onnx` (replace debug text input)
- ⛔ Barge-in / interrupt handling while talking
- ⛔ Neural TTS option for a warmer voice than the platform default

## v0.4 — Embodiment

- ⛔ Production BLE GATT client wired to the ESP32 protocol
- ⛔ Servo "mouth" amplitude driven by TTS audio envelope (lip-sync)
- ⛔ Expression mapping (happy / sleepy / curious) tied to conversation sentiment
- ⛔ Battery + thermal awareness (throttle when hot, sleep when idle)

## v1.0 — Appliance polish

- ⛔ First-run setup wizard (Wi-Fi, personality, model) on the phone itself
- ⛔ Device-owner kiosk provisioning guide with a tested flow
- ⛔ OTA-style config sync from a companion device
- ⛔ Power-loss-safe boot straight into the plush experience

## Ideas / maybe

- ⛔ Multiple personalities with hot-swap
- ⛔ Local memory ("remember my name is...") with on-device vector store
- ⛔ Optional companion web UI on the LAN for parents/makers
- ⛔ Energy-aware "naps" synced to a child's bedtime

Have an idea? Open an issue — see [CONTRIBUTING.md](CONTRIBUTING.md).
