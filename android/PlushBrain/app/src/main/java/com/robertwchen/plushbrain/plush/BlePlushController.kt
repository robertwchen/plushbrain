package com.robertwchen.plushbrain.plush

import android.util.Log
import com.robertwchen.plushbrain.core.PlushState
import org.json.JSONObject

/**
 * BLE client for the ESP32 plush controller (LED eyes + servo mouth).
 *
 * STATUS: protocol-complete, transport-stubbed. It builds the exact JSON command
 * payloads from docs/esp32-protocol.md and logs them; the GATT scan/connect/write
 * calls are marked TODO. Selected when `esp32.enabled = true`; the default is
 * [NoopPlushController].
 */
class BlePlushController(
    private val deviceName: String,
    private val serviceUuid: String,
) : PlushController {

    override suspend fun connect() {
        // TODO: BLE scan for [deviceName], connect GATT, discover the Nordic UART
        //       service [serviceUuid], and cache the RX (write) characteristic.
        Log.i(TAG, "connect() — TODO BLE GATT to '$deviceName' ($serviceUuid)")
    }

    override suspend fun setState(state: PlushState) {
        val look = PlushLook.forState(state)
        sendCommand(
            JSONObject()
                .put("state", state.name.lowercase())
                .put("eyes", look.eyes)
                .put("mouth", look.mouth),
        )
    }

    override suspend fun setEyes(expression: String) {
        sendCommand(JSONObject().put("eyes", expression))
    }

    override suspend fun setMouth(level: Int) {
        sendCommand(JSONObject().put("mouth", level.coerceIn(0, 100)))
    }

    override suspend fun disconnect() {
        // TODO: close the GATT connection.
        Log.i(TAG, "disconnect()")
    }

    private fun sendCommand(json: JSONObject) {
        val payload = json.toString()
        // TODO: write payload bytes to the RX characteristic (newline-terminated).
        Log.d(TAG, "BLE >> $payload")
    }

    private companion object {
        const val TAG = "BlePlushController"
    }
}
