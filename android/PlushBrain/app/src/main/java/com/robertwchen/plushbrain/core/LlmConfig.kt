package com.robertwchen.plushbrain.core

/** Runtime parameters handed to an [com.robertwchen.plushbrain.engine.LlmEngine] when loading a model. */
data class LlmConfig(
    val maxTokens: Int = 128,
    val temperature: Float = 0.8f,
    val topP: Float = 0.95f,
    val contextLength: Int = 2048,
)
