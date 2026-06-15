package com.jfajen.tablacue

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.jfajen.tablacue.core.model.Solo
import com.jfajen.tablacue.core.model.Tempo
import com.jfajen.tablacue.ui.PerformanceScreen

/**
 * Main activity for Tabla Cue app.
 * Simple single-activity architecture with no ViewModel or navigation.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Hardcoded default solo (same as HTML prototype)
        val defaultSolo = Solo(
            tempos = listOf(
                Tempo(bpm = 70, label = "Peshkar"),
                Tempo(bpm = 85, label = "Kaida"),
                Tempo(bpm = 110, label = "Rela"),
                Tempo(bpm = 170, label = "Tihai")
            )
        )

        setContent {
            PerformanceScreen(
                solo = defaultSolo,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
