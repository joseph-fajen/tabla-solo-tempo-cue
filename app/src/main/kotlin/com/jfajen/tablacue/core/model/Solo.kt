package com.jfajen.tablacue.core.model

/**
 * Represents a complete tabla solo with its tempo sequence.
 *
 * @property id Unique identifier
 * @property name Solo name
 * @property tempos Ordered list of tempos (max 6)
 */
data class Solo(
    val tempos: List<Tempo>
) {
    init {
        require(tempos.isNotEmpty()) { "Solo must have at least one tempo" }
        require(tempos.size <= MAX_TEMPOS) { "Solo cannot have more than $MAX_TEMPOS tempos" }
    }

    companion object {
        const val MAX_TEMPOS = 6
    }
}
