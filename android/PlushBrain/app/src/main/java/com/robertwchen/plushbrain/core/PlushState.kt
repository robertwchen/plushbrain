package com.robertwchen.plushbrain.core

/**
 * The five states of the plush conversation loop.
 *
 * IDLE → LISTENING → THINKING → TALKING → IDLE, with ERROR reachable from any
 * state and recovering back to IDLE.
 */
enum class PlushState {
    IDLE,
    LISTENING,
    THINKING,
    TALKING,
    ERROR,
}
