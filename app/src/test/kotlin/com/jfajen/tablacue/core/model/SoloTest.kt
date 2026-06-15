package com.jfajen.tablacue.core.model

import org.junit.Assert.*
import org.junit.Test

class SoloTest {

    @Test
    fun `Solo with valid data creates successfully`() {
        val solo = Solo(
            name = "My Solo",
            tempos = listOf(Tempo(120, "Intro"))
        )

        assertNotNull(solo.id)
        assertEquals("My Solo", solo.name)
        assertEquals(1, solo.tempos.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `Solo with blank name throws exception`() {
        Solo(name = "", tempos = listOf(Tempo(120, "Intro")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `Solo with more than MAX_TEMPOS throws exception`() {
        val tempos = (1..7).map { Tempo(120, "Tempo $it") }
        Solo(name = "Too Many Tempos", tempos = tempos)
    }

    @Test
    fun `Solo with MAX_TEMPOS is valid`() {
        val tempos = (1..Solo.MAX_TEMPOS).map { Tempo(120, "Tempo $it") }
        val solo = Solo(name = "Max Tempos", tempos = tempos)

        assertEquals(Solo.MAX_TEMPOS, solo.tempos.size)
    }

    @Test
    fun `Solo with empty tempos list is valid`() {
        val solo = Solo(name = "No Tempos", tempos = emptyList())

        assertEquals(0, solo.tempos.size)
    }
}
