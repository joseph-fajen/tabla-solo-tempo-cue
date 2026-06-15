package com.jfajen.tablacue.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jfajen.tablacue.core.model.Solo
import com.jfajen.tablacue.core.model.Tempo
import com.jfajen.tablacue.ui.theme.Background
import com.jfajen.tablacue.ui.theme.BackgroundRaised
import com.jfajen.tablacue.ui.theme.Line
import com.jfajen.tablacue.ui.theme.Oxblood
import com.jfajen.tablacue.ui.theme.Saffron
import com.jfajen.tablacue.ui.theme.SaffronSoft
import com.jfajen.tablacue.ui.theme.Skin
import com.jfajen.tablacue.ui.theme.SkinDim

/**
 * Edit screen for modifying the tempo sequence.
 *
 * Allows adding, removing, reordering, and editing tempos.
 * Matches the HTML prototype .edit section.
 */
@Composable
fun EditScreen(
    tempos: SnapshotStateList<Tempo>,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Top bar with Cancel button
        EditTopBar(onCancel = onDone)

        // Scrollable edit content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text(
                text = "Edit solo",
                color = Skin,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                fontStyle = FontStyle.Italic,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 6.dp)
                    .fillMaxWidth()
            )

            Text(
                text = "Up to 6 tempos. Set the BPM, name each section, reorder as needed.",
                color = SkinDim,
                fontSize = 13.sp,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .fillMaxWidth()
            )

            // Tempo rows
            tempos.forEachIndexed { index, tempo ->
                TempoEditorRow(
                    tempo = tempo,
                    index = index,
                    canMoveUp = index > 0,
                    canMoveDown = index < tempos.lastIndex,
                    canDelete = tempos.size > 1,
                    onBpmChange = { newBpm ->
                        tempos[index] = tempo.copy(bpm = newBpm.coerceIn(Tempo.BPM_RANGE))
                    },
                    onLabelChange = { newLabel ->
                        tempos[index] = tempo.copy(label = newLabel)
                    },
                    onMoveUp = {
                        if (index > 0) {
                            val temp = tempos[index - 1]
                            tempos[index - 1] = tempos[index]
                            tempos[index] = temp
                        }
                    },
                    onMoveDown = {
                        if (index < tempos.lastIndex) {
                            val temp = tempos[index + 1]
                            tempos[index + 1] = tempos[index]
                            tempos[index] = temp
                        }
                    },
                    onDelete = {
                        if (tempos.size > 1) {
                            tempos.removeAt(index)
                        }
                    },
                    modifier = Modifier.padding(bottom = 14.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Add tempo button
                val canAdd = tempos.size < Solo.MAX_TEMPOS
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .border(1.dp, Line, RoundedCornerShape(999.dp))
                        .alpha(if (canAdd) 1f else 0.35f)
                        .clickable(enabled = canAdd) {
                            tempos.add(Tempo(bpm = 120, label = "New section"))
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "+ Add tempo",
                        color = Skin,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.3.sp
                    )
                }

                // Done button (primary)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Saffron)
                        .clickable(onClick = onDone)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Done",
                        color = Background,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.3.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

/**
 * Top bar for edit screen with Cancel button.
 */
@Composable
private fun EditTopBar(onCancel: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(999.dp))
                .background(Line.copy(alpha = 0.3f))
                .clickable(onClick = onCancel)
                .padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            Text(
                text = "CANCEL",
                color = SkinDim,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
        }
    }
}

/**
 * A single tempo editor row.
 *
 * Layout: [▲/▼ steppers] [BPM input] [Label input] [↑/↓ order] [✕ delete]
 */
@Composable
private fun TempoEditorRow(
    tempo: Tempo,
    index: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    canDelete: Boolean,
    onBpmChange: (Int) -> Unit,
    onLabelChange: (String) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BackgroundRaised)
            .border(1.dp, Line, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // BPM steppers (▲/▼)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            MiniButton(
                text = "▲",
                onClick = { onBpmChange(tempo.bpm + 1) },
                enabled = tempo.bpm < Tempo.BPM_RANGE.last
            )
            MiniButton(
                text = "▼",
                onClick = { onBpmChange(tempo.bpm - 1) },
                enabled = tempo.bpm > Tempo.BPM_RANGE.first
            )
        }

        // BPM input field
        BasicTextField(
            value = tempo.bpm.toString(),
            onValueChange = { text ->
                text.filter { it.isDigit() }.take(3).toIntOrNull()?.let { onBpmChange(it) }
            },
            textStyle = TextStyle(
                color = Skin,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            cursorBrush = SolidColor(Saffron),
            modifier = Modifier
                .width(64.dp)
                .background(Background.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                .padding(vertical = 8.dp)
        )

        // Label input field (italic, expands to fill)
        BasicTextField(
            value = tempo.label,
            onValueChange = onLabelChange,
            textStyle = TextStyle(
                color = Skin,
                fontSize = 16.sp,
                fontStyle = FontStyle.Italic
            ),
            singleLine = true,
            cursorBrush = SolidColor(Saffron),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                ) {
                    if (tempo.label.isEmpty()) {
                        Text(
                            text = "section name",
                            color = SkinDim.copy(alpha = 0.5f),
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Italic
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier
                .weight(1f)
                .background(Background.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
        )

        // Reorder buttons (↑/↓)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            MiniButton(
                text = "↑",
                onClick = onMoveUp,
                enabled = canMoveUp
            )
            MiniButton(
                text = "↓",
                onClick = onMoveDown,
                enabled = canMoveDown
            )
        }

        // Delete button (✕)
        Box(
            modifier = Modifier
                .size(30.dp, 52.dp)
                .clip(RoundedCornerShape(7.dp))
                .alpha(if (canDelete) 1f else 0.35f)
                .clickable(enabled = canDelete, onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✕",
                color = if (canDelete) Oxblood.copy(alpha = 0.9f) else Oxblood.copy(alpha = 0.4f),
                fontSize = 18.sp
            )
        }
    }
}

/**
 * Mini button used for steppers and reorder.
 */
@Composable
private fun MiniButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(30.dp, 24.dp)
            .clip(RoundedCornerShape(7.dp))
            .border(1.dp, if (enabled) Line else Line.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
            .alpha(if (enabled) 1f else 0.35f)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) SkinDim else SkinDim.copy(alpha = 0.5f),
            fontSize = 14.sp
        )
    }
}
