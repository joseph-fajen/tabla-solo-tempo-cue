package com.jfajen.tablacue

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import com.jfajen.tablacue.core.model.Tempo
import com.jfajen.tablacue.storage.SoloStorage
import com.jfajen.tablacue.ui.EditScreen
import com.jfajen.tablacue.ui.PerformanceScreen

/**
 * Main activity for Tabla Cue app.
 * Simple single-activity architecture with no ViewModel or navigation.
 *
 * Manages mode switching between Performance and Edit screens.
 * Tempos state is lifted here to be shared between both screens.
 * Persistence: loads from storage on launch, saves when exiting edit mode.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Lifted state: tempos loaded from storage (or defaults on first launch)
            val tempos = remember {
                SoloStorage.load(this@MainActivity).toMutableStateList()
            }

            // Mode: false = performance, true = edit
            var isEditMode by remember { mutableStateOf(false) }

            if (isEditMode) {
                EditScreen(
                    tempos = tempos,
                    onDone = {
                        // Save tempos when exiting edit mode
                        SoloStorage.save(this@MainActivity, tempos.toList())
                        isEditMode = false
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                PerformanceScreen(
                    tempos = tempos,
                    onEditClick = { isEditMode = true },
                    onTempoChanged = { SoloStorage.save(this@MainActivity, tempos.toList()) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
