package com.robertwchen.plushbrain

import android.app.Application
import com.robertwchen.plushbrain.config.ConfigRepository
import com.robertwchen.plushbrain.config.JsonConfigRepository
import com.robertwchen.plushbrain.voice.AndroidTtsVoiceOutput

/**
 * Tiny manual dependency container for app-scoped singletons. Kept deliberately
 * small — the engines/controllers that depend on config are built in the
 * ViewModel so they can be rebuilt when the user edits settings.
 */
class ServiceLocator(app: Application) {
    val configRepo: ConfigRepository = JsonConfigRepository(app)
    val voiceOutput: AndroidTtsVoiceOutput = AndroidTtsVoiceOutput(app)
}
