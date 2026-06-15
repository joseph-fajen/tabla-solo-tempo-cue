package com.jfajen.tablacue.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jfajen.tablacue.core.logic.PerformanceState
import com.jfajen.tablacue.core.logic.arm
import com.jfajen.tablacue.core.logic.stop
import com.jfajen.tablacue.core.logic.tap
import com.jfajen.tablacue.core.model.Solo
import com.jfajen.tablacue.core.repository.SoloRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for all solo-related screens.
 */
class SoloViewModel(
    private val repository: SoloRepository
) : ViewModel() {

    // All solos from repository
    val allSolos: StateFlow<List<Solo>> = repository.observeAllSolos()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Lazily, emptyList())

    // Performance mode state
    private val _performanceState = MutableStateFlow<PerformanceState?>(null)
    val performanceState: StateFlow<PerformanceState?> = _performanceState.asStateFlow()

    // Solo editor state
    private val _editorSolo = MutableStateFlow<Solo?>(null)
    val editorSolo: StateFlow<Solo?> = _editorSolo.asStateFlow()

    /**
     * Enters performance mode with the given solo.
     */
    fun enterPerformanceMode(soloId: String) {
        viewModelScope.launch {
            val solo = repository.getSolo(soloId)
            if (solo != null && solo.tempos.isNotEmpty()) {
                _performanceState.value = arm(solo)
            }
        }
    }

    /**
     * Handles a tap in performance mode.
     */
    fun tap() {
        _performanceState.value = _performanceState.value?.tap()
    }

    /**
     * Stops performance and exits performance mode.
     */
    fun stopPerformance() {
        _performanceState.value = _performanceState.value?.stop()
    }

    /**
     * Exits performance mode completely.
     */
    fun exitPerformanceMode() {
        _performanceState.value = null
    }

    /**
     * Loads a solo for editing.
     */
    fun loadSoloForEdit(soloId: String?) {
        viewModelScope.launch {
            _editorSolo.value = if (soloId != null) {
                repository.getSolo(soloId)
            } else {
                null
            }
        }
    }

    /**
     * Saves a solo.
     */
    fun saveSolo(solo: Solo) {
        viewModelScope.launch {
            repository.saveSolo(solo)
        }
    }

    /**
     * Deletes a solo.
     */
    fun deleteSolo(soloId: String) {
        viewModelScope.launch {
            repository.deleteSolo(soloId)
        }
    }
}

// Extension function to convert Flow to StateFlow
private fun <T> kotlinx.coroutines.flow.Flow<T>.stateIn(
    scope: kotlinx.coroutines.CoroutineScope,
    started: kotlinx.coroutines.flow.SharingStarted,
    initialValue: T
): StateFlow<T> {
    val stateFlow = MutableStateFlow(initialValue)
    scope.launch {
        collect { value ->
            stateFlow.value = value
        }
    }
    return stateFlow.asStateFlow()
}
