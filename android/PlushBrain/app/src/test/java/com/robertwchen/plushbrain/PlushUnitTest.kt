package com.robertwchen.plushbrain

import com.robertwchen.plushbrain.core.ChatMessage
import com.robertwchen.plushbrain.core.PlushState
import com.robertwchen.plushbrain.core.Role
import com.robertwchen.plushbrain.engine.StubLlmEngine
import com.robertwchen.plushbrain.plush.PlushLook
import com.robertwchen.plushbrain.state.PlushStateMachine
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlushStateMachineTest {

    @Test
    fun validTransitionsAreAllowed() {
        assertTrue(PlushStateMachine.canTransition(PlushState.IDLE, PlushState.LISTENING))
        assertTrue(PlushStateMachine.canTransition(PlushState.LISTENING, PlushState.THINKING))
        assertTrue(PlushStateMachine.canTransition(PlushState.THINKING, PlushState.TALKING))
        assertTrue(PlushStateMachine.canTransition(PlushState.TALKING, PlushState.IDLE))
        assertTrue(PlushStateMachine.canTransition(PlushState.ERROR, PlushState.IDLE))
        // ERROR is reachable from any state.
        assertTrue(PlushStateMachine.canTransition(PlushState.THINKING, PlushState.ERROR))
    }

    @Test
    fun invalidTransitionsAreRejected() {
        assertFalse(PlushStateMachine.canTransition(PlushState.IDLE, PlushState.TALKING))
        assertFalse(PlushStateMachine.canTransition(PlushState.TALKING, PlushState.THINKING))
        assertFalse(PlushStateMachine.canTransition(PlushState.THINKING, PlushState.LISTENING))
    }

    @Test
    fun transitionToAppliesLegalAndIgnoresIllegal() {
        val machine = PlushStateMachine()
        assertEquals(PlushState.IDLE, machine.current)

        assertTrue(machine.transitionTo(PlushState.LISTENING))
        assertEquals(PlushState.LISTENING, machine.current)

        // Illegal: LISTENING cannot jump straight to TALKING.
        assertFalse(machine.transitionTo(PlushState.TALKING))
        assertEquals(PlushState.LISTENING, machine.current)
    }
}

class StubLlmEngineTest {

    @Test
    fun greetingYieldsWarmNonBlankReply() = runTest {
        val engine = StubLlmEngine()
        val messages = listOf(
            ChatMessage(Role.SYSTEM, "You are Mochi."),
            ChatMessage(Role.USER, "hi Mochi!"),
        )
        val text = engine.generate(messages).toList().joinToString("").trim()
        assertTrue("expected a non-blank reply", text.isNotBlank())
    }

    @Test
    fun staysInCharacterAboutBeingSoftware() = runTest {
        val engine = StubLlmEngine()
        val messages = listOf(ChatMessage(Role.USER, "are you an AI app?"))
        val text = engine.generate(messages).toList().joinToString("").lowercase()
        assertFalse(text.contains("model"))
        assertFalse(text.contains(" app"))
    }
}

class PlushLookTest {

    @Test
    fun talkingOpensTheMouth() {
        assertEquals("happy", PlushLook.forState(PlushState.TALKING).eyes)
        assertTrue(PlushLook.forState(PlushState.TALKING).mouth > 0)
    }

    @Test
    fun idleIsSleepyAndClosed() {
        assertEquals("sleepy", PlushLook.forState(PlushState.IDLE).eyes)
        assertEquals(0, PlushLook.forState(PlushState.IDLE).mouth)
    }
}
