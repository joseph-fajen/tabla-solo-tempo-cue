package com.jfajen.tablacue.core.repository

import com.jfajen.tablacue.core.model.Solo
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for tabla solo persistence.
 *
 * Uses Flow for reactive reads and suspend functions for writes.
 */
interface SoloRepository {
    /**
     * Observes all solos in the repository.
     */
    fun observeAllSolos(): Flow<List<Solo>>

    /**
     * Gets a single solo by ID.
     * Returns null if not found.
     */
    suspend fun getSolo(id: String): Solo?

    /**
     * Saves or updates a solo.
     */
    suspend fun saveSolo(solo: Solo)

    /**
     * Deletes a solo by ID.
     */
    suspend fun deleteSolo(id: String)
}
