package com.jfajen.tablacue.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jfajen.tablacue.core.model.Tempo
import com.jfajen.tablacue.ui.theme.Saffron
import com.jfajen.tablacue.ui.theme.SaffronSoft
import com.jfajen.tablacue.ui.theme.Skin
import com.jfajen.tablacue.ui.theme.SkinDim

/**
 * Arc strip showing all tempos in the solo at a glance.
 *
 * Displays tempo items horizontally with the active one highlighted.
 * SLOWER/FASTER buttons adjust the active tempo's BPM by ±1.
 */
@Composable
fun ArcStrip(
    tempos: List<Tempo>,
    activeIndex: Int,
    onSlower: () -> Unit,
    onFaster: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Arc row: all tempos horizontally
        Row(
            modifier = Modifier.widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Bottom
        ) {
            tempos.forEachIndexed { index, tempo ->
                ArcItem(
                    tempo = tempo,
                    isActive = index == activeIndex
                )
            }
        }

        // Tempo adjustment buttons
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(top = 10.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "SLOWER",
                color = SkinDim.copy(alpha = 0.6f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .clickable(onClick = onSlower)
                    .padding(8.dp)
            )
            Text(
                text = "FASTER",
                color = SkinDim.copy(alpha = 0.6f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .clickable(onClick = onFaster)
                    .padding(8.dp)
            )
        }
    }
}

/**
 * Single tempo item in the arc strip.
 */
@Composable
private fun ArcItem(
    tempo: Tempo,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val alpha = if (isActive) 1f else 0.5f
    val labelColor = if (isActive) SaffronSoft else SkinDim
    val bpmColor = if (isActive) Skin else SkinDim

    Column(
        modifier = modifier.alpha(alpha),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Label (italic)
        Text(
            text = tempo.label.ifEmpty { "—" },
            color = labelColor,
            fontSize = 13.sp,
            fontStyle = FontStyle.Italic,
            letterSpacing = 0.3.sp
        )

        // BPM with underline when active
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${tempo.bpm}",
                color = bpmColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )

            // Saffron underline (only visible when active)
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .width(24.dp)
                    .height(2.dp)
                    .background(if (isActive) Saffron else Saffron.copy(alpha = 0f))
            )
        }
    }
}
