package com.robertwchen.plushbrain.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

/**
 * [VoiceOutput] backed by Android's platform [TextToSpeech]. Output goes to the
 * phone speaker by default — perfect for a plush. [speak] suspends until the
 * utterance finishes so the state machine can return to IDLE afterward.
 */
class AndroidTtsVoiceOutput(context: Context) : VoiceOutput {

    private val ready = CompletableDeferred<Boolean>()
    private val tts: TextToSpeech

    @Volatile private var speed = 1.0f
    @Volatile private var pitch = 1.05f

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready.complete(status == TextToSpeech.SUCCESS)
        }
    }

    /** Adjust speech rate and pitch (from config / Admin screen). */
    fun configure(speed: Float, pitch: Float) {
        this.speed = speed
        this.pitch = pitch
    }

    override suspend fun speak(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        if (!ready.await()) return

        tts.language = Locale.getDefault()
        tts.setSpeechRate(speed)
        tts.setPitch(pitch)

        suspendCancellableCoroutine<Unit> { cont ->
            val id = UUID.randomUUID().toString()
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    if (cont.isActive) cont.resume(Unit)
                }

                @Deprecated("Deprecated in API level 21")
                override fun onError(utteranceId: String?) {
                    if (cont.isActive) cont.resume(Unit)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (cont.isActive) cont.resume(Unit)
                }
            })
            cont.invokeOnCancellation { tts.stop() }
            val result = tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, id)
            if (result == TextToSpeech.ERROR && cont.isActive) cont.resume(Unit)
        }
    }

    override fun stop() {
        tts.stop()
    }

    override fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
