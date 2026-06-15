package com.jfajen.tablacue.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jfajen.tablacue.ui.theme.Saffron
import com.jfajen.tablacue.ui.theme.Skin
import com.jfajen.tablacue.ui.theme.SkinDim
import com.jfajen.tablacue.ui.theme.Syahi
import kotlin.math.pow

/**
 * The pulsing drumhead - the signature visual element.
 * Shows a tabla-like drum surface with a ring that pulses in sync with BPM.
 *
 * @param bpm Current beats per minute
 * @param isRunning Whether the pulse animation is active
 * @param beatStartTimeMs Time when the current beat started (from System.currentTimeMillis)
 * @param cycleLength Number of beats in the tala cycle (e.g., 16 for Teental)
 * @param onSam Called when Sam (beat one) is reached
 * @param onBeat Called on every beat (for metronome click)
 */
@Composable
fun Drumhead(
    bpm: Int,
    isRunning: Boolean,
    beatStartTimeMs: Long,
    cycleLength: Int = 16,
    onSam: () -> Unit = {},
    onBeat: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Beat period in milliseconds
    val periodMs = 60_000f / bpm

    // Phase tracks position within the beat cycle (0 to 1)
    var phase by remember { mutableFloatStateOf(0f) }

    // Track which beat we're on to detect Sam
    var lastBeatNumber by remember { mutableIntStateOf(-1) }

    // Current matra for display (1-indexed position within cycle)
    var displayMatra by remember { mutableIntStateOf(1) }

    // Only animate when actually running (isRunning AND valid start time)
    val shouldAnimate = isRunning && beatStartTimeMs > 0

    // Continuous frame loop to update phase based on elapsed time
    LaunchedEffect(shouldAnimate, bpm, beatStartTimeMs, cycleLength) {
        if (shouldAnimate) {
            lastBeatNumber = -1  // Reset on new start
            while (true) {
                withFrameMillis { _ ->
                    val elapsed = System.currentTimeMillis() - beatStartTimeMs
                    val currentBeat = (elapsed / periodMs).toInt()
                    phase = (elapsed % periodMs.toLong()) / periodMs

                    // Detect beat change and check for Sam
                    if (currentBeat != lastBeatNumber) {
                        lastBeatNumber = currentBeat
                        // Update display matra (1-indexed)
                        displayMatra = (currentBeat % cycleLength) + 1
                        onBeat()
                        // Sam occurs when beat number is a multiple of cycle length
                        // (including beat 0, which is the first Sam)
                        if (currentBeat % cycleLength == 0) {
                            onSam()
                        }
                    }
                }
            }
        } else {
            phase = 0f
            lastBeatNumber = -1
            displayMatra = 1
        }
    }

    // Calculate pulse intensity: sharp on beat, smooth decay
    // Uses pow(1 - phase, 2.2) matching the HTML prototype
    val intensity = if (shouldAnimate) {
        (1f - phase).pow(2.2f)
    } else {
        0f  // Armed state: no pulsing
    }

    // Derived animation values (subtle ~10% of original)
    val ringScale = 1f + 0.022f * intensity      // Was 0.22f
    val ringOpacity = if (shouldAnimate) 0.3f + 0.15f * intensity else 0.28f  // Subtle range
    val glowRadius = 1f + 4f * intensity         // Was 10f + 34f

    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        // Draw the drum and pulsing ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val baseRadius = size.minDimension / 2 * 0.95f

            // Drum surface gradient (syahi center, brown edges)
            val drumGradient = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Syahi,
                    0.42f to Syahi,
                    0.58f to Color(0xFF251713),
                    0.84f to Color(0xFF3A261E),
                    1.0f to Color(0xFF4A3025)
                ),
                center = center,
                radius = baseRadius
            )

            // Draw drum surface
            drawCircle(
                brush = drumGradient,
                radius = baseRadius,
                center = center
            )

            // Pulsing ring
            val ringRadius = baseRadius * ringScale
            val ringColor = Saffron.copy(alpha = ringOpacity)

            // Glow effect (larger, more diffuse ring behind)
            if (shouldAnimate && intensity > 0.1f) {
                drawCircle(
                    color = Saffron.copy(alpha = 0.15f + 0.5f * intensity),
                    radius = ringRadius + glowRadius.dp.toPx(),
                    center = center,
                    style = Stroke(width = glowRadius.dp.toPx())
                )
            }

            // Main ring
            drawCircle(
                color = ringColor,
                radius = ringRadius,
                center = center,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // BPM and matra overlay
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$bpm",
                    color = Skin,
                    fontSize = 84.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.02).sp
                )
                Text(
                    text = "BPM",
                    color = SkinDim,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 4.sp
                )
                // Matra display (always visible)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "$displayMatra / $cycleLength",
                    color = SkinDim.copy(alpha = 0.7f),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
