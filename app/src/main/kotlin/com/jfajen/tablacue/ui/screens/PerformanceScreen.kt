package com.jfajen.tablacue.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jfajen.tablacue.audio.ClickPlayer
import com.jfajen.tablacue.ui.components.KeepScreenOn
import com.jfajen.tablacue.ui.components.TempoCard
import com.jfajen.tablacue.ui.viewmodel.SoloViewModel

/**
 * Performance screen - displays all tempos and handles tap-to-advance.
 *
 * @param soloId The solo to perform
 * @param viewModel ViewModel
 * @param clickPlayer Audio click player
 * @param onBack Navigate back callback
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceScreen(
    soloId: String,
    viewModel: SoloViewModel,
    clickPlayer: ClickPlayer,
    onBack: () -> Unit
) {
    val performanceState by viewModel.performanceState.collectAsState()
    var clickEnabled by remember { mutableStateOf(true) }

    // Load solo on mount
    LaunchedEffect(soloId) {
        viewModel.enterPerformanceMode(soloId)
        clickPlayer.init()
    }

    // Play click when tempo changes
    LaunchedEffect(performanceState?.currentIndex) {
        if (performanceState != null && performanceState?.isRunning == true && clickEnabled) {
            clickPlayer.playClick()
        }
    }

    // Clean up on exit
    DisposableEffect(Unit) {
        onDispose {
            clickPlayer.release()
            viewModel.exitPerformanceMode()
        }
    }

    // Keep screen on during performance
    KeepScreenOn()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(performanceState?.solo?.name ?: "Loading...")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Switch(
                        checked = clickEnabled,
                        onCheckedChange = { clickEnabled = it }
                    )
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            performanceState?.let { state ->
                // Make entire screen clickable
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            viewModel.tap()
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Show "Tap to start" when armed
                        if (!state.isRunning) {
                            Text(
                                text = "Tap to start",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        // Display all tempos in a grid (2 columns)
                        state.solo.tempos.chunked(2).forEach { rowTempos ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                rowTempos.forEach { tempo ->
                                    val index = state.solo.tempos.indexOf(tempo)
                                    TempoCard(
                                        tempo = tempo,
                                        isActive = index == state.currentIndex,
                                        isRunning = state.isRunning,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                // Fill remaining space if odd number
                                if (rowTempos.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            } ?: run {
                // Loading state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
