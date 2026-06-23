package com.robertwchen.plushbrain.voice

/** Captures one user utterance (or typed line) and returns it as text. */
interface VoiceInput {
    /** Suspends until a single utterance is available, then returns it. */
    suspend fun listenOnce(): String
}
