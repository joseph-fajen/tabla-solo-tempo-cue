package com.jfajen.tablacue.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jfajen.tablacue.core.model.Solo
import com.jfajen.tablacue.ui.viewmodel.SoloViewModel

/**
 * Setup screen - displays list of solos with create/edit/delete/play actions.
 *
 * @param viewModel ViewModel
 * @param onCreateSolo Navigate to editor for new solo
 * @param onEditSolo Navigate to editor for existing solo
 * @param onPlaySolo Navigate to performance screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    viewModel: SoloViewModel,
    onCreateSolo: () -> Unit,
    onEditSolo: (String) -> Unit,
    onPlaySolo: (String) -> Unit
) {
    val solos by viewModel.allSolos.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Tabla Cue") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateSolo) {
                Icon(Icons.Default.Add, contentDescription = "Create Solo")
            }
        }
    ) { paddingValues ->
        if (solos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No solos yet. Tap + to create one!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(solos) { solo ->
                    SoloListItem(
                        solo = solo,
                        onPlay = { onPlaySolo(solo.id) },
                        onEdit = { onEditSolo(solo.id) },
                        onDelete = { viewModel.deleteSolo(solo.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SoloListItem(
    solo: Solo,
    onPlay: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = solo.name,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${solo.tempos.size} tempos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onPlay) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play")
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}
