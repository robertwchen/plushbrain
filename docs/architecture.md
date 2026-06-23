# Architecture

PlushBrain is a small, offline-first Android app organized around one idea: a
**conversation state machine** that drives a set of clean, swappable interfaces.
Everything else — the UI, the LLM, the voice, the plush hardware — plugs into
those interfaces.

## Why this shape

A talking plush is really just a loop:

> listen → think → talk → wait → repeat

Modeling that loop as an explicit state machine keeps the app honest. The UI is
a pure function of state, hardware reactions are a side effect of state changes,
and each capability (inference, speech, embodiment) hides behind an interface so
it can start as a stub and grow into the real thing without touching callers.

## State machine

```mermaid
stateDiagram-v2
    [*] --> IDLE
    IDLE --> LISTENING: wake / tap / text
    LISTENING --> THINKING: utterance captured
    THINKING --> TALKING: response ready
    TALKING --> IDLE: finished speaking
    LISTENING --> IDLE: timeout / cancel
    IDLE --> ERROR: failure
    LISTENING --> ERROR: failure
    THINKING --> ERROR: failure
    TALKING --> ERROR: failure
    ERROR --> IDLE: recover
```

| State | Meaning | UI | Plush (ESP32) |
|---|---|---|---|
| `IDLE` | Resting, waiting to be addressed | Slow-breathing sleepy face | eyes `sleepy`, mouth `0` |
| `LISTENING` | Capturing user speech/text | Alert, open face + listening ring | eyes `open`, mouth `0` |
| `THINKING` | Running the LLM | Thinking shimmer | eyes `blink`, mouth `0` |
| `TALKING` | Speaking the reply via TTS | Happy face, mouth animates | eyes `happy`, mouth `~60` |
| `ERROR` | Something failed | Gentle error face + message | eyes `sad`, mouth `0` |

The single source of truth is `PlushStateMachine`, observed by the UI via a
`StateFlow` in `PlushViewModel`.

## Component diagram

```mermaid
flowchart TB
    subgraph Phone["📱 Android phone (fully offline)"]
        UI["Compose UI<br/>FaceScreen + AdminScreen"]
        VM["PlushViewModel"]
        SM["PlushStateMachine"]
        VI["VoiceInput"]
        LLM["LlmEngine"]
        VO["VoiceOutput"]
        CFG["ConfigRepository"]
        PC["PlushController"]
        UI <--> VM
        VM --> SM
        SM --> VI
        SM --> LLM
        SM --> VO
        SM --> PC
        CFG --> VM
    end
    PC -.BLE.-> ESP["ESP32 controller"]
```

## Core interfaces

These five interfaces are the contract of the whole app. They live in the
`engine`, `voice`, `plush`, and `config` packages.

```kotlin
interface LlmEngine {
    suspend fun loadModel(path: String, config: LlmConfig)
    suspend fun generate(messages: List<ChatMessage>): Flow<String>  // streams tokens
    fun unload()
}

interface VoiceInput {
    suspend fun listenOnce(): String
}

interface VoiceOutput {
    suspend fun speak(text: String)
}

interface PlushController {
    suspend fun connect()
    suspend fun setState(state: PlushState)
    suspend fun setEyes(expression: String)
    suspend fun setMouth(level: Int)
    suspend fun disconnect()
}

interface ConfigRepository {
    fun load(): PlushConfig
    fun save(config: PlushConfig)
}
```

### Current implementations

| Interface | MVP implementation | Next |
|---|---|---|
| `LlmEngine` | `StubLlmEngine` — charming canned Mochi replies, streamed word-by-word | `LlamaCppEngine` (GGUF via JNI) |
| `VoiceInput` | `TextDebugVoiceInput` — type to talk | `AndroidSttVoiceInput` → whisper.cpp / sherpa-onnx |
| `VoiceOutput` | `AndroidTtsVoiceOutput` — platform `TextToSpeech` | neural TTS option |
| `PlushController` | `NoopPlushController` — logs intended actions | `BlePlushController` (GATT) |
| `ConfigRepository` | `JsonConfigRepository` — asset default + `/sdcard` override | companion-device sync |

This is the **strategy pattern**: the state machine never knows which concrete
class it's talking to, so swapping the stub LLM for real inference is a one-line
change in `PlushApp`.

## A single turn

```mermaid
sequenceDiagram
    participant U as User
    participant V as VoiceInput
    participant S as StateMachine
    participant L as LlmEngine
    participant T as VoiceOutput
    participant P as PlushController
    U->>V: speaks / types
    V->>S: transcript
    S->>P: setState(THINKING)
    S->>L: generate(history + system prompt)
    L-->>S: streamed reply tokens
    S->>P: setState(TALKING)
    S->>T: speak(reply)
    T-->>U: audio out
    S->>P: setState(IDLE)
```

## Configuration flow

1. On first launch the app reads the bundled default
   (`assets/seal_config.example.json` baked into the APK).
2. If `/sdcard/Download/plushbrain/seal_config.json` exists, it **overrides** the
   default (deep-merged).
3. The **Admin screen** (long-press the face) edits the live config and writes
   it back via `ConfigRepository.save()`.

The config carries the personality (name, species, system prompt), LLM params
(model path, max tokens, temperature), voice settings (TTS voice/speed/pitch,
mic mode), and ESP32 settings.

## Threading & lifecycle

- All capability calls are `suspend` functions on Kotlin coroutines.
- The state machine runs on a `viewModelScope`; long work (inference, speech)
  happens off the main thread.
- TTS and STT are wrapped in `suspendCancellableCoroutine` so they cooperate
  with cancellation (e.g. user interrupts).

## Design principles

- **Offline by default.** No network calls in the conversation path.
- **Degrade gracefully.** No model? Stub engine. No ESP32? Noop controller.
  No mic? Text debug input. The app always runs.
- **Honest stubs over broken integrations.** Where the real thing isn't wired
  yet (native inference, BLE GATT), ship a clean adapter with a documented TODO
  rather than half-working code.

See [setup-android.md](setup-android.md) to build it and
[esp32-protocol.md](esp32-protocol.md) for the hardware command protocol.
