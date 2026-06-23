package com.robertwchen.plushbrain.config

import com.robertwchen.plushbrain.core.PlushConfig

/** Loads and persists the [PlushConfig]. */
interface ConfigRepository {
    fun load(): PlushConfig
    fun save(config: PlushConfig)

    /** Filesystem path where the active config is persisted (shown in Admin). */
    val activePath: String
}
