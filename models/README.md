# Models

This folder is a placeholder for **local LLM weights in GGUF format**. Weights
are large and license-bound, so they are **git-ignored and never committed**.

> 📖 The full, step-by-step guide lives in
> [docs/setup-models.md](../docs/setup-models.md). This file is just the quick
> reference.

## Where models actually go

On the phone, PlushBrain looks for models in:

```
/sdcard/Download/plushbrain/models/
```

(equivalently `/storage/emulated/0/Download/plushbrain/models/`)

You can also point the `llm.modelPath` config field anywhere the app can read.

## Recommended models (small, fast, on-device friendly)

| Model | Params | Quant | Approx size | Use |
|---|---|---|---|---|
| Llama 3.2 1B Instruct | 1B | Q4_K_M | ~0.8 GB | **Recommended default** |
| Qwen2.5 1.5B Instruct | 1.5B | Q4_K_M | ~1.0 GB | Slightly smarter |
| Qwen2.5 3B Instruct | 3B | Q4_K_M | ~2.0 GB | Stretch (needs a stronger phone) |

> ⚠️ PlushBrain does **not** auto-download gated models. Download them yourself
> from the official source (e.g. Hugging Face), accept the model license, then
> push the `.gguf` to the device. See the guide for exact `adb push` commands.

## Status

Real on-device inference (`LlamaCppEngine`) is **in progress** — see the
[ROADMAP](../ROADMAP.md). Until the native bridge lands, the app ships a built-in
**stub engine** so it runs and demos with no model at all.
