package com.robertwchen.plushbrain.voice

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Optional, experimental STT using Android's [SpeechRecognizer]. Depending on
 * the device's recognizer this may require a network connection — the offline
 * default mic mode is `text_debug`. Planned offline replacement: whisper.cpp /
 * sherpa-onnx (see ROADMAP). Must be invoked on the main thread.
 */
class AndroidSttVoiceInput(private val context: Context) : VoiceInput {

    override suspend fun listenOnce(): String {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            Log.w(TAG, "RECORD_AUDIO not granted; STT unavailable.")
            delay(IDLE_BACKOFF_MS)
            return ""
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Log.w(TAG, "No speech recognition service available.")
            delay(IDLE_BACKOFF_MS)
            return ""
        }
        return recognize()
    }

    private suspend fun recognize(): String = suspendCancellableCoroutine { cont ->
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            )
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }

        fun finish(result: String) {
            runCatching { recognizer.destroy() }
            if (cont.isActive) cont.resume(result)
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                finish(text)
            }

            override fun onError(error: Int) = finish("")
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        cont.invokeOnCancellation { runCatching { recognizer.destroy() } }
        recognizer.startListening(intent)
    }

    private companion object {
        const val TAG = "AndroidSttVoiceInput"
        const val IDLE_BACKOFF_MS = 1500L
    }
}
