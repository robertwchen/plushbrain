package com.robertwchen.plushbrain.plush

import android.util.Log
import com.robertwchen.plushbrain.core.PlushState

/**
 * Default controller used when no ESP32 is configured. It logs the actions it
 * *would* send so the app runs fully without any hardware.
 */
class NoopPlushController : PlushController {

    override suspend fun connect() {
        Log.d(TAG, "connect()")
    }

    override suspend fun setState(state: PlushState) {
        val look = PlushLook.forState(state)
        Log.d(TAG, "setState($state) -> eyes=${look.eyes} mouth=${look.mouth}")
    }

    override suspend fun setEyes(expression: String) {
        Log.d(TAG, "setEyes($expression)")
    }

    override suspend fun setMouth(level: Int) {
        Log.d(TAG, "setMouth($level)")
    }

    override suspend fun disconnect() {
        Log.d(TAG, "disconnect()")
    }

    private companion object {
        const val TAG = "PlushController"
    }
}
