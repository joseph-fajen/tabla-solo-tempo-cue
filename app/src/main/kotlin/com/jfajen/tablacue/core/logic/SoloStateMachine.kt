package com.jfajen.tablacue.core.logic

import com.jfajen.tablacue.core.model.Solo

/**
 * State machine for tabla solo performance mode.
 *
 * @property solo The solo being performed
 * @property currentIndex Index of the current tempo (0-based)
 * @property isRunning Whether the performance is actively running (pulsing)
 */
data class PerformanceState(
    val solo: Solo,
    val currentIndex: Int,
    val isRunning: Boolean
) {
    init {
        require(currentIndex >= 0) { "Current index must be non-negative" }
        require(currentIndex < solo.tempos.size) { "Current index must be within tempos range" }
    }

    val currentTempo get() = solo.tempos[currentIndex]
}

/**
 * Arms the solo for performance (index=0, not running).
 */
fun arm(solo: Solo): PerformanceState {
    require(solo.tempos.isNotEmpty()) { "Cannot arm a solo with no tempos" }
    return PerformanceState(
        solo = solo,
        currentIndex = 0,
        isRunning = false
    )
}

/**
 * Handles a tap event.
 * - If armed (not running), starts running at the same index
 * - If running, advances to the next tempo (wraps around at end)
 */
fun PerformanceState.tap(): PerformanceState {
    return if (!isRunning) {
        // First tap: start running at current index
        copy(isRunning = true)
    } else {
        // Subsequent taps: advance to next tempo (wraparound)
        val nextIndex = (currentIndex + 1) % solo.tempos.size
        copy(currentIndex = nextIndex)
    }
}

/**
 * Stops the performance and resets to armed state (index=0, not running).
 */
fun PerformanceState.stop(): PerformanceState {
    return copy(
        currentIndex = 0,
        isRunning = false
    )
}
