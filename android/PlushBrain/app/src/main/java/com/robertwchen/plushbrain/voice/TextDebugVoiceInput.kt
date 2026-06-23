package com.robertwchen.plushbrain.voice

import kotlinx.coroutines.channels.Channel

/**
 * Debug "voice" input: the user types instead of speaking, so the full
 * conversation loop works before real STT exists. The UI calls [submit] when the
 * user sends a line; [listenOnce] delivers it to the conversation loop.
 */
class TextDebugVoiceInput : VoiceInput {

    private val channel = Channel<String>(Channel.UNLIMITED)

    /** Push a typed line from the UI into the conversation loop. */
    fun submit(text: String) {
        channel.trySend(text)
    }

    override suspend fun listenOnce(): String = channel.receive()
}
