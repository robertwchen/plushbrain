package com.robertwchen.plushbrain.plush

import com.robertwchen.plushbrain.core.PlushState

/**
 * Controls the plush "body": LED eyes and an optional servo mouth, typically an
 * ESP32 over BLE. Implementations should be safe to call even with no hardware
 * present (see [NoopPlushController]).
 */
interface PlushController {
    suspend fun connect()
    suspend fun setState(state: PlushState)
    suspend fun setEyes(expression: String)
    suspend fun setMouth(level: Int)
    suspend fun disconnect()
}
