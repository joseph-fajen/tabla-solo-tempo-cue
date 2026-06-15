package com.jfajen.tablacue.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.jfajen.tablacue.ui.theme.Saffron

/**
 * Screen edge glow that indicates Sam (beat one of the tala cycle).
 * Lights up instantly when triggered, then fades out over ~2 seconds.
 *
 * @param samTriggerTimeMs Timestamp when Sam was triggered. Change this value to trigger a new glow.
 */
@Composable
fun SamIndicator(
    samTriggerTimeMs: Long,
    modifier: Modifier = Modifier
) {
    // Animate opacity from 1 to 0 over 2 seconds when triggered
    val opacity = remember { Animatable(0f) }

    LaunchedEffect(samTriggerTimeMs) {
        if (samTriggerTimeMs > 0) {
            // Snap to full brightness, then fade out
            opacity.snapTo(1f)
            opacity.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 2000)
            )
        }
    }

    if (opacity.value > 0f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val glowColor = Saffron.copy(alpha = opacity.value * 0.6f)
            val transparentColor = Color.Transparent
            val edgeWidth = size.minDimension * 0.15f

            // Top edge glow
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(glowColor, transparentColor),
                    startY = 0f,
                    endY = edgeWidth
                )
            )

            // Bottom edge glow
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(transparentColor, glowColor),
                    startY = size.height - edgeWidth,
                    endY = size.height
                )
            )

            // Left edge glow
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(glowColor, transparentColor),
                    startX = 0f,
                    endX = edgeWidth
                )
            )

            // Right edge glow
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(transparentColor, glowColor),
                    startX = size.width - edgeWidth,
                    endX = size.width
                )
            )
        }
    }
}
