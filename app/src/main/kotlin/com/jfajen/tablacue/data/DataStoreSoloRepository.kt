package com.jfajen.tablacue.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.jfajen.tablacue.AppStateProto
import com.jfajen.tablacue.SoloProto
import com.jfajen.tablacue.TempoProto
import com.jfajen.tablacue.core.model.Solo
import com.jfajen.tablacue.core.model.Tempo
import com.jfajen.tablacue.core.repository.SoloRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DataStore extension for app state.
 */
private val Context.appStateDataStore: DataStore<AppStateProto> by dataStore(
    fileName = "app_state.pb",
    serializer = AppStateSerializer
)

/**
 * SoloRepository implementation using Proto DataStore.
 */
class DataStoreSoloRepository(
    private val context: Context
) : SoloRepository {

    private val dataStore = context.appStateDataStore

    override fun observeAllSolos(): Flow<List<Solo>> {
        return dataStore.data.map { appState ->
            appState.solosList.map { it.toDomain() }
        }
    }

    override suspend fun getSolo(id: String): Solo? {
        val appState = dataStore.data.map { it }.first()
        return appState.solosList.find { it.id == id }?.toDomain()
    }

    override suspend fun saveSolo(solo: Solo) {
        dataStore.updateData { currentState ->
            val updatedSolos = currentState.solosList.toMutableList()
            val existingIndex = updatedSolos.indexOfFirst { it.id == solo.id }

            if (existingIndex >= 0) {
                updatedSolos[existingIndex] = solo.toProto()
            } else {
                updatedSolos.add(solo.toProto())
            }

            currentState.toBuilder()
                .clearSolos()
                .addAllSolos(updatedSolos)
                .build()
        }
    }

    override suspend fun deleteSolo(id: String) {
        dataStore.updateData { currentState ->
            val updatedSolos = currentState.solosList.filter { it.id != id }
            currentState.toBuilder()
                .clearSolos()
                .addAllSolos(updatedSolos)
                .build()
        }
    }

    // Proto <-> Domain mapping
    private fun SoloProto.toDomain(): Solo {
        return Solo(
            id = id,
            name = name,
            tempos = temposList.map { it.toDomain() }
        )
    }

    private fun TempoProto.toDomain(): Tempo {
        return Tempo(
            bpm = bpm,
            label = label
        )
    }

    private fun Solo.toProto(): SoloProto {
        return SoloProto.newBuilder()
            .setId(id)
            .setName(name)
            .addAllTempos(tempos.map { it.toProto() })
            .build()
    }

    private fun Tempo.toProto(): TempoProto {
        return TempoProto.newBuilder()
            .setBpm(bpm)
            .setLabel(label)
            .build()
    }
}

// Extension to get first item from Flow (for suspend functions)
private suspend fun <T> Flow<T>.first(): T {
    var result: T? = null
    collect { value ->
        result = value
        throw StopCollectingException()
    }
    throw IllegalStateException("Flow completed without emitting any value")
}

private class StopCollectingException : Exception()
