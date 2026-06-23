package com.robertwchen.plushbrain.state

import android.util.Log
import com.robertwchen.plushbrain.core.PlushState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The single source of truth for the conversation state. Enforces the legal
 * transition graph (illegal transitions are logged and ignored) and exposes the
 * current state as an observable [StateFlow].
 */
class PlushStateMachine(initial: PlushState = PlushState.IDLE) {

    private val _state = MutableStateFlow(initial)
    val state: StateFlow<PlushState> = _state.asStateFlow()

    val current: PlushState get() = _state.value

    /** Apply [next] if the transition is legal. Returns true if it was applied. */
    fun transitionTo(next: PlushState): Boolean {
        val from = _state.value
        if (!canTransition(from, next)) {
            Log.w(TAG, "Illegal transition $from -> $next ignored")
            return false
        }
        _state.value = next
        return true
    }

    companion object {
        private const val TAG = "PlushStateMachine"

        private val allowed: Map<PlushState, Set<PlushState>> = mapOf(
            PlushState.IDLE to setOf(PlushState.LISTENING, PlushState.ERROR),
            PlushState.LISTENING to setOf(PlushState.THINKING, PlushState.IDLE, PlushState.ERROR),
            PlushState.THINKING to setOf(PlushState.TALKING, PlushState.IDLE, PlushState.ERROR),
            PlushState.TALKING to setOf(PlushState.IDLE, PlushState.ERROR),
            PlushState.ERROR to setOf(PlushState.IDLE),
        )

        /** Legal if it's a self-loop or present in the [allowed] table. */
        fun canTransition(from: PlushState, to: PlushState): Boolean =
            from == to || allowed[from]?.contains(to) == true
    }
}
