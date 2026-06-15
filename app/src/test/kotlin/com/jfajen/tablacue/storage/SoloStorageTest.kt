package com.jfajen.tablacue.storage

import com.jfajen.tablacue.core.model.Tempo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for SoloStorage.
 * Note: JSON serialization tests require Android instrumented tests
 * since org.json is only available at Android runtime.
 */
class SoloStorageTest {

    @Test
    fun `default tempos has 4 entries`() {
        assertEquals(4, SoloStorage.DEFAULT_TEMPOS.size)
    }

    @Test
    fun `default tempos match expected values`() {
        val defaults = SoloStorage.DEFAULT_TEMPOS
        assertEquals(70, defaults[0].bpm)
        assertEquals("Peshkar", defaults[0].label)
        assertEquals(85, defaults[1].bpm)
        assertEquals("Kaida", defaults[1].label)
        assertEquals(110, defaults[2].bpm)
        assertEquals("Rela", defaults[2].label)
        assertEquals(170, defaults[3].bpm)
        assertEquals("Tihai", defaults[3].label)
    }

    @Test
    fun `default tempos are valid`() {
        // All default tempos should be within valid BPM range
        SoloStorage.DEFAULT_TEMPOS.forEach { tempo ->
            assertTrue(
                "BPM ${tempo.bpm} should be in range ${Tempo.BPM_RANGE}",
                tempo.bpm in Tempo.BPM_RANGE
            )
        }
    }

    @Test
    fun `default tempos all have labels`() {
        SoloStorage.DEFAULT_TEMPOS.forEach { tempo ->
            assertTrue(
                "Tempo at ${tempo.bpm} should have a non-empty label",
                tempo.label.isNotEmpty()
            )
        }
    }
}
