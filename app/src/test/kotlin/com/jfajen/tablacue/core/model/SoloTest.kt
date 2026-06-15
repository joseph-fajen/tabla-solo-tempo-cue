package com.jfajen.tablacue.core.model

import org.junit.Assert.*
import org.junit.Test

class SoloTest {

    @Test
    fun `Solo with valid tempos creates successfully`() {
        val solo = Solo(
            tempos = listOf(Tempo(120, "Intro"))
        )

        assertEquals(1, solo.tempos.size)
        assertEquals(120, solo.tempos[0].bpm)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `Solo with empty tempos throws exception`() {
        Solo(tempos = emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `Solo with more than MAX_TEMPOS throws exception`() {
        val tempos = (1..7).map { Tempo(120, "Tempo $it") }
        Solo(tempos = tempos)
    }

    @Test
    fun `Solo with MAX_TEMPOS is valid`() {
        val tempos = (1..Solo.MAX_TEMPOS).map { Tempo(120, "Tempo $it") }
        val solo = Solo(tempos = tempos)

        assertEquals(Solo.MAX_TEMPOS, solo.tempos.size)
    }

    @Test
    fun `Solo with single tempo is valid`() {
        val solo = Solo(tempos = listOf(Tempo(100, "Single")))

        assertEquals(1, solo.tempos.size)
    }
}
