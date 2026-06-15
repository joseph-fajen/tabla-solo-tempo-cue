package com.jfajen.tablacue.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.jfajen.tablacue.core.model.Tempo
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jfajen.tablacue.ui.components.ArcStrip
import com.jfajen.tablacue.ui.components.Drumhead
import com.jfajen.tablacue.ui.components.SamIndicator
import com.jfajen.tablacue.ui.theme.Background
import com.jfajen.tablacue.ui.theme.Line
import com.jfajen.tablacue.ui.theme.SaffronSoft
import com.jfajen.tablacue.ui.theme.SkinDim

/**
 * The main performance screen - tap anywhere to advance through tempos.
 *
 * Armed-and-silent until first tap, then pulses in sync with BPM.
 * Wraps around to the first tempo after the last.
 *
 * State is lifted to parent for sharing with EditScreen.
 */
@Composable
fun PerformanceScreen(
    tempos: SnapshotStateList<Tempo>,
    onEditClick: () -> Unit,
    onTempoChanged: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeIndex by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(true) }
    var beatStartTimeMs by remember { mutableLongStateOf(0L) }

    // Tala cycle state
    val cyclePresets = listOf(16, 7, 10, 12, 6, 14)
    var cycleLength by remember { mutableIntStateOf(16) }  // Default: Teental
    var samTriggerTimeMs by remember { mutableLongStateOf(0L) }

    // Guard against index out of bounds if tempos were deleted
    val safeIndex = activeIndex.coerceIn(0, tempos.lastIndex.coerceAtLeast(0))
    if (safeIndex != activeIndex) activeIndex = safeIndex

    val currentTempo = tempos[activeIndex]

    // Cycle through presets when tapping the cycle selector
    fun onCycleClick() {
        val currentIndex = cyclePresets.indexOf(cycleLength)
        val nextIndex = if (currentIndex == -1) 0 else (currentIndex + 1) % cyclePresets.size
        cycleLength = cyclePresets[nextIndex]
    }

    // Tap handler: start if not running, advance if running
    // Each tap resets the beat timing (the tap lands on the beat)
    fun onTap() {
        beatStartTimeMs = System.currentTimeMillis()
        if (!isRunning) {
            isRunning = true
            showHint = false
        } else {
            activeIndex = (activeIndex + 1) % tempos.size
        }
    }

    // Tempo adjustment handlers (±1 BPM, respecting bounds)
    fun onSlower() {
        val current = tempos[activeIndex]
        if (current.bpm > Tempo.BPM_RANGE.first) {
            tempos[activeIndex] = current.copy(bpm = current.bpm - 1)
            onTempoChanged()
        }
    }

    fun onFaster() {
        val current = tempos[activeIndex]
        if (current.bpm < Tempo.BPM_RANGE.last) {
            tempos[activeIndex] = current.copy(bpm = current.bpm + 1)
            onTempoChanged()
        }
    }

    // Reset handler: return to armed state
    fun onReset() {
        activeIndex = 0
        isRunning = false
        showHint = true
        beatStartTimeMs = 0L
        samTriggerTimeMs = 0L
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Top bar
        TopBar(
            onEditClick = onEditClick,
            onResetClick = { onReset() },
            showReset = isRunning,
            cycleLength = cycleLength,
            onCycleClick = { onCycleClick() }
        )

        // Stage: the tap surface (filters out scroll events)
        // Note: ArcStrip is OUTSIDE this Box so its buttons don't trigger tempo advance
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            // Only respond to Press events, ignore Scroll
                            if (event.type == PointerEventType.Press) {
                                // Track initial position
                                val downPosition = event.changes.first().position
                                // Wait for release
                                var released = false
                                while (!released) {
                                    val upEvent = awaitPointerEvent()
                                    if (upEvent.type == PointerEventType.Scroll) {
                                        // Scroll detected - cancel this gesture
                                        break
                                    }
                                    if (upEvent.type == PointerEventType.Release) {
                                        val upPosition = upEvent.changes.first().position
                                        // Check if pointer stayed relatively still (< 20px movement)
                                        val dx = kotlin.math.abs(upPosition.x - downPosition.x)
                                        val dy = kotlin.math.abs(upPosition.y - downPosition.y)
                                        if (dx < 20f && dy < 20f) {
                                            onTap()
                                        }
                                        released = true
                                    }
                                }
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Active label
                Text(
                    text = currentTempo.label.ifEmpty { "—" },
                    color = SaffronSoft,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Medium,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // The drumhead
                Drumhead(
                    bpm = currentTempo.bpm,
                    isRunning = isRunning,
                    beatStartTimeMs = beatStartTimeMs,
                    cycleLength = cycleLength,
                    onSam = { samTriggerTimeMs = System.currentTimeMillis() },
                    modifier = Modifier.widthIn(max = 280.dp)
                )
            }

            // Hint at bottom of tap area
            if (showHint) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text(
                        text = "TAP ANYWHERE TO BEGIN",
                        color = SkinDim.copy(alpha = 0.5f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp
                    )
                }
            }

            // Sam indicator (edge glow on beat one)
            SamIndicator(samTriggerTimeMs = samTriggerTimeMs)
        }

        // Arc strip: OUTSIDE tap surface so buttons work independently
        ArcStrip(
            tempos = tempos,
            activeIndex = activeIndex,
            onSlower = { onSlower() },
            onFaster = { onFaster() },
            modifier = Modifier.padding(bottom = 24.dp)
        )
    }
}

@Composable
private fun TopBar(
    onEditClick: () -> Unit,
    onResetClick: () -> Unit,
    showReset: Boolean,
    cycleLength: Int,
    onCycleClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Edit button - always left
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(999.dp))
                .background(Line.copy(alpha = 0.3f))
                .clickable(onClick = onEditClick)
                .padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            Text(
                text = "EDIT",
                color = SkinDim,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
        }

        // Cycle selector - always center
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .clip(RoundedCornerShape(999.dp))
                .background(Line.copy(alpha = 0.3f))
                .clickable(onClick = onCycleClick)
                .padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            Text(
                text = "$cycleLength",
                color = SaffronSoft,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // Reset button - always right (only visible when running)
        if (showReset) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Line.copy(alpha = 0.3f))
                    .clickable(onClick = onResetClick)
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    text = "RESET",
                    color = SkinDim,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}
