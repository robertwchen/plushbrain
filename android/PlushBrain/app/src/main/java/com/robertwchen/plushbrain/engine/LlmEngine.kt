package com.robertwchen.plushbrain.engine

import com.robertwchen.plushbrain.core.ChatMessage
import com.robertwchen.plushbrain.core.LlmConfig
import kotlinx.coroutines.flow.Flow

/**
 * The pluggable language model behind the seal. Implementations stream tokens so
 * the UI and TTS can react as text is produced.
 */
interface LlmEngine {
    /** Load (or warm) a model. No-op for engines that need no weights. */
    suspend fun loadModel(path: String, config: LlmConfig)

    /** Generate a reply, streamed as a [Flow] of text chunks (tokens/words). */
    suspend fun generate(messages: List<ChatMessage>): Flow<String>

    /** Release any native/model resources. */
    fun unload()
}
