package com.jfajen.tablacue.core.logic

import com.jfajen.tablacue.core.model.Solo
import com.jfajen.tablacue.core.model.Tempo
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for solo state management logic.
 *
 * Note: The state machine logic was moved into Compose UI (PerformanceScreen).
 * These tests verify model-level behavior only.
 */
class SoloStateMachineTest {

    @Test
    fun `Solo with multiple tempos is valid`() {
        val solo = Solo(
            tempos = listOf(
                Tempo(120, "Intro"),
                Tempo(140, "Build"),
                Tempo(160, "Peak")
            )
        )

        assertEquals(3, solo.tempos.size)
        assertEquals(120, solo.tempos[0].bpm)
        assertEquals(140, solo.tempos[1].bpm)
        assertEquals(160, solo.tempos[2].bpm)
    }

    @Test
    fun `Tempo labels are preserved`() {
        val solo = Solo(
            tempos = listOf(
                Tempo(120, "Intro"),
                Tempo(140, "Build"),
                Tempo(160, "Peak")
            )
        )

        assertEquals("Intro", solo.tempos[0].label)
        assertEquals("Build", solo.tempos[1].label)
        assertEquals("Peak", solo.tempos[2].label)
    }

    @Test
    fun `Tempo with empty label is valid`() {
        val tempo = Tempo(120, "")
        assertEquals("", tempo.label)
    }

    @Test
    fun `Tempo copy preserves data`() {
        val original = Tempo(120, "Test")
        val modified = original.copy(bpm = 140)

        assertEquals(140, modified.bpm)
        assertEquals("Test", modified.label)
    }
}
