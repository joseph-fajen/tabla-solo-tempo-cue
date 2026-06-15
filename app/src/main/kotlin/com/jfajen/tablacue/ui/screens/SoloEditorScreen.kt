package com.jfajen.tablacue.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jfajen.tablacue.core.model.Solo
import com.jfajen.tablacue.core.model.Tempo
import com.jfajen.tablacue.ui.viewmodel.SoloViewModel

/**
 * Solo editor screen - create or edit a solo with its tempos.
 *
 * @param soloId Solo ID to edit (null for new solo)
 * @param viewModel ViewModel
 * @param onBack Navigate back callback
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoloEditorScreen(
    soloId: String?,
    viewModel: SoloViewModel,
    onBack: () -> Unit
) {
    val editorSolo by viewModel.editorSolo.collectAsState()
    var soloName by remember { mutableStateOf("") }
    var tempos by remember { mutableStateOf<List<Tempo>>(emptyList()) }
    var showAddTempoDialog by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // Load solo for edit
    LaunchedEffect(soloId) {
        viewModel.loadSoloForEdit(soloId)
    }

    // Update local state when editor solo loads
    LaunchedEffect(editorSolo) {
        editorSolo?.let {
            soloName = it.name
            tempos = it.tempos
        }
    }

    fun saveSolo() {
        when {
            soloName.isBlank() -> {
                errorMessage = "Please enter a solo name"
                showError = true
            }
            tempos.isEmpty() -> {
                errorMessage = "Please add at least one tempo"
                showError = true
            }
            else -> {
                val solo = if (soloId != null) {
                    // Editing existing solo - preserve ID
                    Solo(
                        id = soloId,
                        name = soloName,
                        tempos = tempos
                    )
                } else {
                    // Creating new solo - let Solo generate UUID
                    Solo(
                        name = soloName,
                        tempos = tempos
                    )
                }
                viewModel.saveSolo(solo)
                onBack()
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(showError) {
        if (showError) {
            snackbarHostState.showSnackbar(errorMessage)
            showError = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (soloId != null) "Edit Solo" else "New Solo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { saveSolo() }) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                    }
                }
            )
        },
        floatingActionButton = {
            if (tempos.size < Solo.MAX_TEMPOS) {
                FloatingActionButton(onClick = { showAddTempoDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Tempo")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Solo name input - always visible at top
            OutlinedTextField(
                value = soloName,
                onValueChange = { soloName = it },
                label = { Text("Solo Name") },
                placeholder = { Text("Enter a name for this solo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Tempos section header
            Text(
                "Tempos (${tempos.size}/${Solo.MAX_TEMPOS})",
                style = MaterialTheme.typography.titleMedium
            )

            // Tempos list - takes remaining space
            if (tempos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No tempos yet. Tap + to add one.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tempos) { index, tempo ->
                        TempoListItem(
                            tempo = tempo,
                            onDelete = { tempos = tempos.filterIndexed { i, _ -> i != index } }
                        )
                    }
                }
            }
        }

        if (showAddTempoDialog) {
            AddTempoDialog(
                onDismiss = { showAddTempoDialog = false },
                onAdd = { tempo ->
                    tempos = tempos + tempo
                    showAddTempoDialog = false
                }
            )
        }
    }
}

@Composable
private fun TempoListItem(
    tempo: Tempo,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${tempo.bpm} BPM",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = tempo.label,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

@Composable
private fun AddTempoDialog(
    onDismiss: () -> Unit,
    onAdd: (Tempo) -> Unit
) {
    var bpm by remember { mutableStateOf(120) }
    var label by remember { mutableStateOf(Tempo.DEFAULT_LABELS[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Tempo", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                // BPM control with +/- buttons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("BPM", style = MaterialTheme.typography.titleMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Minus button
                        FilledTonalButton(
                            onClick = { if (bpm > 30) bpm -= 1 },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Text("−", style = MaterialTheme.typography.headlineMedium)
                        }

                        // BPM display
                        Text(
                            text = "$bpm",
                            style = MaterialTheme.typography.displaySmall,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        // Plus button
                        FilledTonalButton(
                            onClick = { if (bpm < 300) bpm += 1 },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Text("+", style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                }

                // Label presets
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Label", style = MaterialTheme.typography.titleMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Tempo.DEFAULT_LABELS.forEach { defaultLabel ->
                            FilterChip(
                                selected = label == defaultLabel,
                                onClick = { label = defaultLabel },
                                label = { Text(defaultLabel) }
                            )
                        }
                    }

                    // Custom label input
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("Custom") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (label.isNotBlank()) {
                        onAdd(Tempo(bpm, label))
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
