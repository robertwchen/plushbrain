# Model setup

PlushBrain runs a **local LLM** on the phone — no cloud, no API key. This guide
covers which models to use and how to get them onto the device.

> **Current status:** on-device inference (`LlamaCppEngine`) is in progress. The
> app ships a built-in **stub engine** so it runs and demos with zero models.
> Everything below prepares you for the GGUF path and is already wired into the
> config + admin screen.

## Recommended models

Pick the smallest model that feels good on your phone. Quantized (Q4) GGUF
builds are the sweet spot for phones.

| Model | Params | Quant | Approx size | Notes |
|---|---|---|---|---|
| **Llama 3.2 1B Instruct** | 1B | Q4_K_M | ~0.8 GB | **Default.** Fast, surprisingly warm. |
| **Qwen2.5 1.5B Instruct** | 1.5B | Q4_K_M | ~1.0 GB | A little smarter, still snappy. |
| **Qwen2.5 3B Instruct** | 3B | Q4_K_M | ~2.0 GB | Stretch goal; needs a stronger phone (6–8 GB RAM). |

A 1–1.5B Q4 model is the right target for a OnePlus 7 Pro / Pixel 6 class device.

## Get the weights (you download, we don't)

PlushBrain **never auto-downloads gated models.** You download them yourself,
accept the model's license, and copy the `.gguf` onto the phone.

Good sources (search on Hugging Face):

- `Llama-3.2-1B-Instruct-GGUF` (e.g. the `bartowski` or official quantizations)
- `Qwen2.5-1.5B-Instruct-GGUF`
- `Qwen2.5-3B-Instruct-GGUF`

Download the `*Q4_K_M.gguf` file. Example filename:
`Llama-3.2-1B-Instruct-Q4_K_M.gguf`.

## Put the model on the phone

PlushBrain looks here by default:

```
/sdcard/Download/plushbrain/models/
```

### Via ADB (computer attached)

```bash
adb shell mkdir -p /sdcard/Download/plushbrain/models
adb push Llama-3.2-1B-Instruct-Q4_K_M.gguf /sdcard/Download/plushbrain/models/
```

### Without a computer

Download the `.gguf` directly on the phone (browser, Drive, etc.) and use a file
manager to move it into `Download/plushbrain/models/`.

## Point the app at it

Open the **Admin screen** (long-press the face) and set:

- **Engine**: `llamacpp` (use `stub` to demo without a model)
- **Model path**: `/sdcard/Download/plushbrain/models/Llama-3.2-1B-Instruct-Q4_K_M.gguf`
- **Max tokens**: `128` (short, snappy replies suit a plush)
- **Temperature**: `0.8` (playful but coherent)

These map directly to the `llm` block in `seal_config.json`:

```json
"llm": {
  "engine": "llamacpp",
  "modelPath": "/sdcard/Download/plushbrain/models/Llama-3.2-1B-Instruct-Q4_K_M.gguf",
  "maxTokens": 128,
  "temperature": 0.8,
  "topP": 0.95,
  "contextLength": 2048
}
```

## How inference will work (developer note)

The `LlmEngine` interface streams tokens as a `Flow<String>`, so the TTS can
start speaking as text arrives. The planned `LlamaCppEngine`:

1. Loads the GGUF with a bundled `llama.cpp` build (JNI / prebuilt `.so`).
2. Formats `ChatMessage`s with the model's chat template (the system prompt is
   the seal's personality).
3. Streams decoded tokens back through the `Flow`.

Until the native bridge lands, selecting `llamacpp` falls back to the stub with
a log warning, so the app never crashes for lack of a model. Track this on the
[ROADMAP](../ROADMAP.md); contributions welcome (see
[CONTRIBUTING.md](../CONTRIBUTING.md)).

## Tips for plush-sized models

- **Keep `maxTokens` low** (96–160). A plush should be pithy, and short replies
  are faster and cooler (less thermal throttling).
- **Short context.** `contextLength` 1024–2048 is plenty for chit-chat and saves
  RAM.
- **Warm the model once** at boot to avoid a long first-reply delay.
- **Mind heat.** Sustained inference warms the phone; a 1B model is much kinder
  than a 3B one inside a stuffed animal. See
  [hardware-guide.md](hardware-guide.md#heat--power).
