package com.jfajen.tablacue.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jfajen.tablacue.core.model.Tempo
import com.jfajen.tablacue.ui.theme.ActiveRing
import com.jfajen.tablacue.ui.theme.InactiveCard

/**
 * Displays a single tempo with BPM and label.
 * Shows a pulsing ring when active and running.
 *
 * @param tempo The tempo to display
 * @param isActive Whether this tempo is currently active
 * @param isRunning Whether the performance is running (pulsing)
 * @param modifier Modifier to apply
 */
@Composable
fun TempoCard(
    tempo: Tempo,
    isActive: Boolean,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.surface else InactiveCard
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Show pulsing ring if active and running
            if (isActive && isRunning) {
                PulsingRing(
                    bpm = tempo.bpm,
                    color = ActiveRing,
                    modifier = Modifier.matchParentSize()
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                // BPM in large text
                Text(
                    text = tempo.bpm.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = if (isActive) ActiveRing else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Label
                Text(
                    text = tempo.label,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
