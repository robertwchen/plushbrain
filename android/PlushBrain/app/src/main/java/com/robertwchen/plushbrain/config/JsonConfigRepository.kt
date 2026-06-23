package com.robertwchen.plushbrain.config

import android.content.Context
import android.os.Environment
import android.util.Log
import com.robertwchen.plushbrain.core.PlushConfig
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * JSON-backed config repository.
 *
 * - **Default:** the `seal_config.json` bundled in the APK assets.
 * - **Override / saves:** the app's external files dir (always writable, no
 *   permission). On load it also accepts a file at
 *   `/sdcard/Download/plushbrain/seal_config.json` if one is readable.
 */
class JsonConfigRepository(private val context: Context) : ConfigRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val appFile = File(context.getExternalFilesDir(null), CONFIG_NAME)

    private val publicFile = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        "plushbrain/$CONFIG_NAME",
    )

    override val activePath: String get() = appFile.absolutePath

    override fun load(): PlushConfig {
        val base = readAsset() ?: PlushConfig()
        return readFile(appFile) ?: readFile(publicFile) ?: base
    }

    override fun save(config: PlushConfig) {
        val text = json.encodeToString(config)
        runCatching {
            appFile.parentFile?.mkdirs()
            appFile.writeText(text)
            Log.i(TAG, "Saved config to ${appFile.absolutePath}")
        }.onFailure { Log.e(TAG, "Failed saving config to app storage", it) }

        // Best-effort copy to the public Download path (may be blocked by scoped storage).
        runCatching {
            publicFile.parentFile?.mkdirs()
            publicFile.writeText(text)
        }
    }

    private fun readAsset(): PlushConfig? = runCatching {
        context.assets.open(CONFIG_NAME).bufferedReader().use { reader ->
            json.decodeFromString<PlushConfig>(reader.readText())
        }
    }.getOrElse {
        Log.e(TAG, "Failed reading bundled default config", it)
        null
    }

    private fun readFile(file: File): PlushConfig? = runCatching {
        if (file.exists() && file.canRead()) {
            json.decodeFromString<PlushConfig>(file.readText())
        } else {
            null
        }
    }.getOrNull()

    private companion object {
        const val TAG = "JsonConfigRepository"
        const val CONFIG_NAME = "seal_config.json"
    }
}
