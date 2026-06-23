# PlushBrain — Diagram sources

These Mermaid diagrams are the source of truth for the diagrams embedded in the
[README](../../README.md) and [docs/architecture.md](../../docs/architecture.md).
GitHub renders Mermaid natively, so they stay live with no image export step.

## System architecture

```mermaid
flowchart TB
    subgraph Plush["🧸 Plush companion"]
        subgraph Phone["📱 Retired Android phone (offline)"]
            UI["Fullscreen face UI<br/>(Compose, state-driven)"]
            SM["State machine<br/>IDLE → LISTENING → THINKING → TALKING"]
            VI["VoiceInput<br/>(text-debug / Android STT)"]
            LLM["LlmEngine<br/>(stub today · llama.cpp next)"]
            VO["VoiceOutput<br/>(Android TextToSpeech)"]
            CFG["ConfigRepository<br/>(personality + params JSON)"]
            PC["PlushController<br/>(BLE client)"]
            UI <--> SM
            SM --> VI
            SM --> LLM
            SM --> VO
            SM --> PC
            CFG --> LLM
            CFG --> VO
            CFG --> SM
        end
        subgraph ESP["🔌 ESP32 controller (optional)"]
            BLE["BLE service<br/>(JSON commands)"]
            EYES["WS2812B LED eyes"]
            MOUTH["SG90 servo mouth"]
            BLE --> EYES
            BLE --> MOUTH
        end
        Speaker["🔊 Phone speaker"]
        Mic["🎤 Phone / USB-C mic"]
    end

    Mic -.audio.-> VI
    VO -.audio.-> Speaker
    PC -.BLE.-> BLE

    classDef phone fill:#1f2937,stroke:#60a5fa,color:#e5e7eb;
    classDef esp fill:#1f2937,stroke:#f59e0b,color:#e5e7eb;
    class UI,SM,VI,LLM,VO,CFG,PC phone;
    class BLE,EYES,MOUTH esp;
```

## Conversation state machine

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

## A single turn (sequence)

```mermaid
sequenceDiagram
    participant U as User
    participant V as VoiceInput
    participant S as StateMachine
    participant L as LlmEngine
    participant T as VoiceOutput (TTS)
    participant P as PlushController
    U->>V: speaks / types
    V->>S: transcript
    S->>P: setState(THINKING) → eyes "blink"
    S->>L: generate(messages)
    L-->>S: streamed reply
    S->>P: setState(TALKING) → eyes "happy", mouth moves
    S->>T: speak(reply)
    T-->>U: audio out (speaker)
    S->>P: setState(IDLE) → eyes "sleepy"
```
