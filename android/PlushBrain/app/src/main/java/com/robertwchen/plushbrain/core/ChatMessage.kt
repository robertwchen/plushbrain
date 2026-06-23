package com.robertwchen.plushbrain.core

/** Who authored a chat message. */
enum class Role { SYSTEM, USER, ASSISTANT }

/** A single message in the conversation passed to [com.robertwchen.plushbrain.engine.LlmEngine]. */
data class ChatMessage(
    val role: Role,
    val content: String,
)
