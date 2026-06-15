package com.jfajen.tablacue.core.model

import org.junit.Assert.*
import org.junit.Test

class TempoTest {

    @Test
    fun `Tempo with valid BPM and label creates successfully`() {
        val tempo = Tempo(120, "Intro")

        assertEquals(120, tempo.bpm)
        assertEquals("Intro", tempo.label)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `Tempo with BPM below range throws exception`() {
        Tempo(29, "Too Slow")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `Tempo with BPM above range throws exception`() {
        Tempo(301, "Too Fast")
    }

    @Test
    fun `Tempo with BPM at lower boundary is valid`() {
        val tempo = Tempo(30, "Min")
        assertEquals(30, tempo.bpm)
    }

    @Test
    fun `Tempo with BPM at upper boundary is valid`() {
        val tempo = Tempo(300, "Max")
        assertEquals(300, tempo.bpm)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `Tempo with blank label throws exception`() {
        Tempo(120, "")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `Tempo with whitespace-only label throws exception`() {
        Tempo(120, "   ")
    }

    @Test
    fun `DEFAULT_LABELS contains expected values`() {
        assertTrue(Tempo.DEFAULT_LABELS.contains("Intro"))
        assertTrue(Tempo.DEFAULT_LABELS.contains("Build"))
        assertTrue(Tempo.DEFAULT_LABELS.contains("Peak"))
        assertTrue(Tempo.DEFAULT_LABELS.contains("Climax"))
        assertTrue(Tempo.DEFAULT_LABELS.contains("Resolution"))
        assertTrue(Tempo.DEFAULT_LABELS.contains("Outro"))
        assertEquals(6, Tempo.DEFAULT_LABELS.size)
    }
}
