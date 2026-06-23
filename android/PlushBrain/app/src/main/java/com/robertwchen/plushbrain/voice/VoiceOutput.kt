package com.robertwchen.plushbrain.voice

/** Speaks text aloud. */
interface VoiceOutput {
    /** Speaks [text] and suspends until playback finishes (or is cancelled). */
    suspend fun speak(text: String)

    /** Stop any in-progress speech. */
    fun stop() {}

    /** Release engine resources. */
    fun shutdown() {}
}
