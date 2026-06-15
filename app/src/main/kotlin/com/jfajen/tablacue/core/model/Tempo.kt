package com.jfajen.tablacue.core.model

/**
 * Represents a single tempo in a tabla solo sequence.
 *
 * @property bpm Beats per minute (30-300)
 * @property label Section label (e.g., "Intro", "Build", "Peak")
 */
data class Tempo(
    val bpm: Int,
    val label: String
) {
    init {
        require(bpm in BPM_RANGE) { "BPM must be between ${BPM_RANGE.first} and ${BPM_RANGE.last}" }
        require(label.isNotBlank()) { "Label cannot be blank" }
    }

    companion object {
        val BPM_RANGE = 30..300

        val DEFAULT_LABELS = listOf(
            "Intro",
            "Build",
            "Peak",
            "Climax",
            "Resolution",
            "Outro"
        )
    }
}
