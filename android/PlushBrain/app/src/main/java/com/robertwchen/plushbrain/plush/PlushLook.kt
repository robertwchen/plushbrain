package com.robertwchen.plushbrain.plush

import com.robertwchen.plushbrain.core.PlushState

/**
 * The default eyes + mouth "look" for each conversation state.
 * Mirrors the state→look table in docs/esp32-protocol.md.
 */
data class PlushLook(val eyes: String, val mouth: Int) {
    companion object {
        fun forState(state: PlushState): PlushLook = when (state) {
            PlushState.IDLE -> PlushLook("sleepy", 0)
            PlushState.LISTENING -> PlushLook("open", 0)
            PlushState.THINKING -> PlushLook("blink", 0)
            PlushState.TALKING -> PlushLook("happy", 60)
            PlushState.ERROR -> PlushLook("sad", 0)
        }
    }
}
