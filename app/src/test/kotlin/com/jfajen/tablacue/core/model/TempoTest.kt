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

    @Test
    fun `Tempo with empty label is valid`() {
        val tempo = Tempo(120, "")
        assertEquals("", tempo.label)
    }

    @Test
    fun `Tempo with default label parameter is valid`() {
        val tempo = Tempo(120)
        assertEquals("", tempo.label)
    }

    @Test
    fun `DEFAULT_LABELS contains tabla-specific values`() {
        assertTrue(Tempo.DEFAULT_LABELS.contains("Peshkar"))
        assertTrue(Tempo.DEFAULT_LABELS.contains("Kaida"))
        assertTrue(Tempo.DEFAULT_LABELS.contains("Rela"))
        assertTrue(Tempo.DEFAULT_LABELS.contains("Gat"))
        assertEquals(4, Tempo.DEFAULT_LABELS.size)
    }
}
