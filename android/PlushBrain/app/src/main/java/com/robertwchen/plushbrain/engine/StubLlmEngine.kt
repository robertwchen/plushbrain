package com.robertwchen.plushbrain.engine

import com.robertwchen.plushbrain.core.ChatMessage
import com.robertwchen.plushbrain.core.LlmConfig
import com.robertwchen.plushbrain.core.Role
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * A tiny, charming offline "LLM" so PlushBrain demos instantly with no model
 * download. It matches keywords in the latest user message to in-character Mochi
 * replies and streams the reply word-by-word to mimic token streaming.
 *
 * Swap this for [LlamaCppEngine] once the native GGUF bridge lands.
 */
class StubLlmEngine : LlmEngine {

    override suspend fun loadModel(path: String, config: LlmConfig) {
        // Nothing to load — the stub is always ready.
    }

    override suspend fun generate(messages: List<ChatMessage>): Flow<String> {
        val lastUser = messages.lastOrNull { it.role == Role.USER }?.content
            ?.lowercase()
            .orEmpty()
        val reply = pickReply(lastUser)
        return flow {
            for (word in reply.split(" ")) {
                emit("$word ")
                delay(WORD_DELAY_MS)
            }
        }
    }

    override fun unload() {}

    private fun pickReply(input: String): String = when {
        input.isBlank() ->
            "Mmm? I'm right here, friend."
        input.containsAny("hi", "hello", "hey", "hiya", "howdy") ->
            "Oh, hello there! I'm so happy you came to see me."
        input.containsAny("robot", "ai", "phone", "app", "computer", "model", "program") ->
            "I'm just a soft little seal who likes you a whole lot. Want to hear something silly?"
        input.containsAny("joke", "funny", "laugh", "silly") ->
            "Why don't seals ever share secrets on the ice? They might crack up!"
        input.containsAny("your name", "who are you", "what are you") ->
            "I'm Mochi! And I already think you're wonderful."
        input.containsAny("how are you", "how r u", "you doing", "how you doing") ->
            "Cozy and happy now that you're here. How are you feeling?"
        input.containsAny("love you", "like you", "best friend", "i love") ->
            "Aww, I love you too. Here's a big flipper hug!"
        input.containsAny("sad", "tired", "bad day", "upset", "lonely", "scared") ->
            "Come snuggle in for a warm flipper hug. I think you're doing just great."
        input.containsAny("sing", "song", "music") ->
            "La-la-laaa! That's my happy seal song, just for you."
        input.containsAny("bye", "goodnight", "good night", "sleep", "bedtime") ->
            "Goodnight, friend. I'll keep your dreams cozy and warm."
        input.containsAny("food", "fish", "hungry", "eat", "snack", "treat") ->
            "Mmm, fish would be lovely... but honestly your company is the best treat."
        input.containsAny("play", "game", "fun") ->
            "Yay, let's play! I love a good giggle with you."
        input.endsWith("?") ->
            "Hmm, good question! What do you think, friend?"
        else ->
            "Tee-hee, tell me more — I love listening to you."
    }

    private fun String.containsAny(vararg keys: String): Boolean = keys.any { contains(it) }

    private companion object {
        const val WORD_DELAY_MS = 45L
    }
}
