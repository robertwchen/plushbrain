package com.robertwchen.plushbrain.engine

import android.util.Log
import com.robertwchen.plushbrain.core.ChatMessage
import com.robertwchen.plushbrain.core.LlmConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Adapter for on-device GGUF inference via llama.cpp.
 *
 * STATUS: interface-only. The native bridge (JNI + a prebuilt llama.cpp `.so`
 * for arm64-v8a) is **not bundled yet** — see `docs/setup-models.md` and the
 * ROADMAP. [LlmEngineFactory] checks [isAvailable] and falls back to
 * [StubLlmEngine] so the app never breaks for lack of a model.
 *
 * Integration plan (contributions welcome):
 *  1. Add a native module (CMake) wrapping llama.cpp, or vendor a prebuilt AAR.
 *     Target ABI `arm64-v8a` (the OnePlus 7 Pro and most modern phones).
 *  2. Implement `nativeLoad(path, ctxLen)`, `nativeGenerate(promptJson, cb)`
 *     streaming tokens via callback, and `nativeFree()`.
 *  3. Format [ChatMessage]s with the model's chat template (the system prompt is
 *     the seal's personality) before generation.
 *  4. Emit decoded tokens through the returned [Flow] so TTS can speak as text
 *     streams in.
 */
class LlamaCppEngine : LlmEngine {

    override suspend fun loadModel(path: String, config: LlmConfig) {
        Log.w(TAG, "loadModel('$path') — native llama.cpp bridge not bundled yet.")
        throw NotImplementedError(
            "On-device llama.cpp inference is not wired yet. Use llm.engine = \"stub\", " +
                "or contribute the native bridge (see ROADMAP.md).",
        )
    }

    override suspend fun generate(messages: List<ChatMessage>): Flow<String> = flow {
        throw NotImplementedError("LlamaCppEngine.generate: native bridge not bundled yet.")
    }

    override fun unload() {}

    companion object {
        private const val TAG = "LlamaCppEngine"

        /** Whether a loadable native llama.cpp build is present on this device/build. */
        fun isAvailable(): Boolean = false
    }
}
