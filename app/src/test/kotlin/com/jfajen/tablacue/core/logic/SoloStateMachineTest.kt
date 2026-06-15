package com.jfajen.tablacue.core.logic

import com.jfajen.tablacue.core.model.Solo
import com.jfajen.tablacue.core.model.Tempo
import org.junit.Assert.*
import org.junit.Test

class SoloStateMachineTest {

    private val testSolo = Solo(
        id = "test-id",
        name = "Test Solo",
        tempos = listOf(
            Tempo(120, "Intro"),
            Tempo(140, "Build"),
            Tempo(160, "Peak")
        )
    )

    @Test
    fun `arm() creates armed state at index 0`() {
        val state = arm(testSolo)

        assertFalse(state.isRunning)
        assertEquals(0, state.currentIndex)
        assertEquals(testSolo, state.solo)
        assertEquals(120, state.currentTempo.bpm)
    }

    @Test
    fun `tap() on armed state starts running at same index`() {
        val armed = arm(testSolo)
        val running = armed.tap()

        assertTrue(running.isRunning)
        assertEquals(0, running.currentIndex)
        assertEquals(120, running.currentTempo.bpm)
    }

    @Test
    fun `tap() on running state advances to next tempo`() {
        val armed = arm(testSolo)
        val running = armed.tap()
        val advanced = running.tap()

        assertTrue(advanced.isRunning)
        assertEquals(1, advanced.currentIndex)
        assertEquals(140, advanced.currentTempo.bpm)
    }

    @Test
    fun `tap() wraps around at end of tempos`() {
        val armed = arm(testSolo)
        val running = armed.tap()
        val second = running.tap()
        val third = second.tap()
        val wrapped = third.tap()

        assertTrue(wrapped.isRunning)
        assertEquals(0, wrapped.currentIndex)
        assertEquals(120, wrapped.currentTempo.bpm)
    }

    @Test
    fun `stop() resets to armed state`() {
        val armed = arm(testSolo)
        val running = armed.tap().tap().tap() // Advance a few times
        val stopped = running.stop()

        assertFalse(stopped.isRunning)
        assertEquals(0, stopped.currentIndex)
        assertEquals(120, stopped.currentTempo.bpm)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `arm() throws when solo has no tempos`() {
        val emptySolo = Solo(id = "empty", name = "Empty", tempos = emptyList())
        arm(emptySolo)
    }
}
