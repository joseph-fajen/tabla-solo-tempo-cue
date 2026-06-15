package com.jfajen.tablacue

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.jfajen.tablacue.audio.ClickPlayer
import com.jfajen.tablacue.data.DataStoreSoloRepository
import com.jfajen.tablacue.ui.navigation.NavGraph
import com.jfajen.tablacue.ui.theme.TablaCueTheme
import com.jfajen.tablacue.ui.viewmodel.SoloViewModel

/**
 * Main activity for Tabla Cue app.
 */
class MainActivity : ComponentActivity() {

    private lateinit var viewModel: SoloViewModel
    private lateinit var clickPlayer: ClickPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize repository and view model
        val repository = DataStoreSoloRepository(applicationContext)
        viewModel = SoloViewModel(repository)

        // Initialize click player
        clickPlayer = ClickPlayer()

        setContent {
            TablaCueTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        viewModel = viewModel,
                        clickPlayer = clickPlayer
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        clickPlayer.release()
    }
}
