# Contributing to PlushBrain

Thanks for your interest! PlushBrain is a maker-friendly, hardware-meets-LLM
project, and contributions of all sizes are welcome — code, docs, firmware,
hardware notes, or just a great bug report.

## Ways to contribute

- 🐛 **Report bugs** — open an issue with logs (`scripts/collect-debug-info.sh`)
- 💡 **Suggest features** — see the [ROADMAP](ROADMAP.md) first
- 📱 **Add device support** — tested a new phone? Add it to the support table
- 🧠 **Wire up inference** — the `LlamaCppEngine` adapter needs a native bridge
- 🔊 **Voice** — offline STT (whisper.cpp / sherpa-onnx) is high-impact
- 🤖 **Firmware** — new expressions, servos, sensors for the ESP32 controller
- 📖 **Docs** — clarity fixes are some of the most valuable PRs

## Project layout

```
android/PlushBrain/   Kotlin app (Gradle, Jetpack Compose)
firmware/             ESP32 plush controller (PlatformIO)
docs/                 Architecture, setup, hardware, troubleshooting
scripts/              ADB helpers (device check, install, launcher, debug)
assets/               Example config + diagram sources
models/               Where you place GGUF weights (gitignored)
```

## Development setup

### Android app

1. Install [Android Studio](https://developer.android.com/studio) (bundles JDK + SDK).
2. Open `android/PlushBrain` in Android Studio, or build from the CLI:
   ```bash
   cd android/PlushBrain
   ./gradlew assembleDebug        # produces app/build/outputs/apk/debug/app-debug.apk
   ./gradlew lintDebug testDebugUnitTest
   ```
3. See [docs/setup-android.md](docs/setup-android.md) for the full walkthrough.

### ESP32 firmware

1. Install [PlatformIO](https://platformio.org/) (CLI or the VS Code extension).
2. ```bash
   cd firmware/esp32-plush-controller
   pio run                 # compile
   pio run -t upload       # flash a connected ESP32
   pio device monitor      # view serial logs
   ```

## Coding guidelines

- **Kotlin**: follow the official style guide. Keep the state machine and the
  `LlmEngine` / `VoiceInput` / `VoiceOutput` / `PlushController` interfaces clean
  — they are the contract the whole app is built on.
- **Simplicity first**: prefer the minimum code that solves the problem. No
  speculative abstractions or config for single-use code.
- **Surgical changes**: touch only what your change requires; match surrounding
  style; don't refactor unrelated code in the same PR.
- **Firmware**: keep `main.cpp` readable and log generously over Serial.

## Pull request checklist

- [ ] The app builds (`./gradlew assembleDebug`) and unit tests pass
- [ ] Lint is clean (`./gradlew lintDebug`) or new warnings are justified
- [ ] Docs updated if behavior or setup changed
- [ ] Commit messages use [Conventional Commits](https://www.conventionalcommits.org/)
      (e.g. `feat(android): ...`, `fix(firmware): ...`, `docs: ...`)
- [ ] No model weights, keystores, or secrets committed

## Safety note

PlushBrain is designed to be **non-destructive to your phone**. The default path
is stock Android + a custom launcher + kiosk behavior. Anything that requires a
factory reset, bootloader unlock, or flashing lives in
[docs/flashing-optional.md](docs/flashing-optional.md) and is strictly opt-in.
Please keep that boundary intact in contributions.

## Code of conduct

Be kind and constructive. This is a friendly project about putting a tiny AI
seal inside a stuffed animal — let's keep it fun.
