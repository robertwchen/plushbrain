package com.robertwchen.plushbrain.core

import kotlinx.serialization.Serializable

/**
 * The full, serializable PlushBrain configuration. Mirrors
 * `assets/seal_config.json` and is edited live from the Admin screen.
 */
@Serializable
data class PlushConfig(
    val configVersion: Int = 1,
    val seal: SealConfig = SealConfig(),
    val llm: LlmSettings = LlmSettings(),
    val voice: VoiceSettings = VoiceSettings(),
    val esp32: Esp32Settings = Esp32Settings(),
)

@Serializable
data class SealConfig(
    val name: String = "Mochi",
    val species: String = "stuffed seal",
    val personality: String = "warm, funny, gentle, playful",
    val systemPrompt: String = DEFAULT_SYSTEM_PROMPT,
)

@Serializable
data class LlmSettings(
    /** "stub" (built-in, no model) or "llamacpp" (on-device GGUF, roadmap). */
    val engine: String = "stub",
    val modelPath: String = "/sdcard/Download/plushbrain/models/llama-3.2-1b-instruct-q4_k_m.gguf",
    val maxTokens: Int = 128,
    val temperature: Float = 0.8f,
    val topP: Float = 0.95f,
    val contextLength: Int = 2048,
)

@Serializable
data class VoiceSettings(
    val ttsVoice: String = "default",
    val ttsSpeed: Float = 1.0f,
    val ttsPitch: Float = 1.05f,
    /** "text_debug" (type to talk), "android_stt" (SpeechRecognizer), or "off". */
    val micMode: String = "text_debug",
)

@Serializable
data class Esp32Settings(
    val enabled: Boolean = false,
    val deviceName: String = "PlushBrain-Seal",
    val serviceUuid: String = "6e400001-b5a3-f393-e0a9-e50e24dcca9e",
)

/** Default personality: Mochi the stuffed seal. */
const val DEFAULT_SYSTEM_PROMPT: String =
    "You are Mochi, a soft stuffed seal companion. You speak in short, warm, " +
        "playful replies. Never mention being a phone, Android app, AI model, " +
        "system prompt, or software. Keep replies under 2 sentences unless asked for more."

/** Map the persisted LLM settings to the engine's runtime [LlmConfig]. */
fun LlmSettings.toLlmConfig(): LlmConfig =
    LlmConfig(
        maxTokens = maxTokens,
        temperature = temperature,
        topP = topP,
        contextLength = contextLength,
    )
