package com.robertwchen.plushbrain.engine

import android.util.Log
import com.robertwchen.plushbrain.core.LlmSettings

/** Builds the configured [LlmEngine], degrading gracefully to the stub. */
object LlmEngineFactory {
    private const val TAG = "LlmEngineFactory"

    fun create(settings: LlmSettings): LlmEngine = when (settings.engine.lowercase()) {
        "llamacpp" ->
            if (LlamaCppEngine.isAvailable()) {
                LlamaCppEngine()
            } else {
                Log.w(TAG, "engine='llamacpp' but native bridge unavailable; using StubLlmEngine.")
                StubLlmEngine()
            }
        else -> StubLlmEngine()
    }
}
