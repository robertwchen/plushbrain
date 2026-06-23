package com.robertwchen.plushbrain.plush

import com.robertwchen.plushbrain.core.Esp32Settings

/** Builds the configured [PlushController]: BLE when enabled, else a no-op. */
object PlushControllerFactory {
    fun create(settings: Esp32Settings): PlushController =
        if (settings.enabled) {
            BlePlushController(settings.deviceName, settings.serviceUuid)
        } else {
            NoopPlushController()
        }
}
