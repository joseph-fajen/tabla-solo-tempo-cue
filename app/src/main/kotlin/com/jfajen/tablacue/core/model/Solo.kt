package com.jfajen.tablacue.core.model

import java.util.UUID

/**
 * Represents a complete tabla solo with its tempo sequence.
 *
 * @property id Unique identifier
 * @property name Solo name
 * @property tempos Ordered list of tempos (max 6)
 */
data class Solo(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val tempos: List<Tempo>
) {
    init {
        require(name.isNotBlank()) { "Solo name cannot be blank" }
        require(tempos.size <= MAX_TEMPOS) { "Solo cannot have more than $MAX_TEMPOS tempos" }
    }

    companion object {
        const val MAX_TEMPOS = 6
    }
}
