package dev.anilbeesetti.nextplayer.feature.player.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.model.SkipInterval
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.feature.player.extensions.formatted
import dev.anilbeesetti.nextplayer.feature.player.utils.appendSkipTimeDigit
import dev.anilbeesetti.nextplayer.feature.player.utils.deleteLastSkipTimeDigit
import dev.anilbeesetti.nextplayer.feature.player.utils.formatSkipTimeDigits
import dev.anilbeesetti.nextplayer.feature.player.utils.millisToSkipTimeDigits
import dev.anilbeesetti.nextplayer.feature.player.utils.skipTimeDigitsToMillis
import kotlin.time.Duration.Companion.milliseconds

private enum class SkipTimeField { START, END }

/**
 * Overlay for creating or editing one skip interval.
 *
 * The start and the end are typed on a built-in numeric keypad; "Current time" fills the selected
 * field with the playback position. A new interval starts at the current position.
 *
 * @param editing the interval being edited, or `null` for a new one.
 * @param currentPositionMs reads the current playback position.
 */
@Composable
internal fun BoxScope.SkipIntervalEditorView(
    show: Boolean,
    editing: SkipInterval?,
    currentPositionMs: () -> Long,
    onSave: (SkipInterval) -> Unit,
    onBack: () -> Unit,
) {
    OverlayView(
        show = show,
        title = null,
    ) {
        SkipIntervalEditorContent(
            editing = editing,
            currentPositionMs = currentPositionMs,
            onSave = onSave,
            onBack = onBack,
        )
    }
}

@Composable
private fun SkipIntervalEditorContent(
    editing: SkipInterval?,
    currentPositionMs: () -> Long,
    onSave: (SkipInterval) -> Unit,
    onBack: () -> Unit,
) {
    // The overlay content only exists while it is shown, so these start fresh on every opening.
    var startDigits by remember {
        mutableStateOf(millisToSkipTimeDigits(editing?.startMs ?: currentPositionMs()))
    }
    var endDigits by remember {
        mutableStateOf(editing?.let { millisToSkipTimeDigits(it.endMs) } ?: "")
    }
    var activeField by remember {
        mutableStateOf(if (editing == null) SkipTimeField.END else SkipTimeField.START)
    }
    // The first digit typed after selecting a field replaces its value instead of extending it.
    var replaceOnType by remember { mutableStateOf(true) }

    val start = skipTimeDigitsToMillis(startDigits)
    val end = skipTimeDigitsToMillis(endDigits)
    val range = if (start != null && end != null) start to end else null
    val canSave = range != null && range.second > range.first
    val endIsOutOfOrder = range != null && endDigits.isNotEmpty() && range.second <= range.first
    val message = when {
        range == null -> stringResource(R.string.skip_interval_error_range)
        endDigits.isEmpty() -> null
        range.second <= range.first -> stringResource(R.string.skip_interval_error_order)
        else -> stringResource(
            R.string.skip_interval_duration,
            (range.second - range.first).milliseconds.formatted(),
        )
    }
    val hasError = range == null || endIsOutOfOrder

    Column(
        modifier = Modifier
            .verticalScroll(state = rememberScrollState())
            .padding(bottom = 16.dp),
    ) {
        OverlayTitle(
            title = stringResource(
                if (editing == null) R.string.skip_interval_new else R.string.skip_interval_edit,
            ),
            onBack = onBack,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TimeFieldBox(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.skip_interval_start),
                text = formatSkipTimeDigits(startDigits),
                selected = activeField == SkipTimeField.START,
                isError = start == null,
                onClick = {
                    activeField = SkipTimeField.START
                    replaceOnType = true
                },
            )
            TimeFieldBox(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.skip_interval_end),
                text = formatSkipTimeDigits(endDigits),
                selected = activeField == SkipTimeField.END,
                isError = end == null || endIsOutOfOrder,
                onClick = {
                    activeField = SkipTimeField.END
                    replaceOnType = true
                },
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message ?: "\u00A0",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = if (hasError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            TextButton(
                onClick = {
                    val digits = millisToSkipTimeDigits(currentPositionMs())
                    if (activeField == SkipTimeField.START) startDigits = digits else endDigits = digits
                    replaceOnType = true
                },
                modifier = Modifier.tvFocusRing(),
            ) {
                Icon(
                    imageVector = NextIcons.Timer,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.skip_interval_use_current))
            }
        }
        NumericKeypad(
            modifier = Modifier.padding(horizontal = 24.dp),
            compact = true,
            onDigit = { digit ->
                if (activeField == SkipTimeField.START) {
                    startDigits = appendSkipTimeDigit(if (replaceOnType) "" else startDigits, digit)
                } else {
                    endDigits = appendSkipTimeDigit(if (replaceOnType) "" else endDigits, digit)
                }
                replaceOnType = false
            },
            onBackspace = {
                if (activeField == SkipTimeField.START) {
                    startDigits = deleteLastSkipTimeDigit(startDigits)
                } else {
                    endDigits = deleteLastSkipTimeDigit(endDigits)
                }
                replaceOnType = false
            },
            onConfirm = {
                if (range != null && range.second > range.first) {
                    onSave(
                        SkipInterval(
                            startMs = range.first,
                            endMs = range.second,
                            enabled = editing?.enabled ?: true,
                        ),
                    )
                }
            },
            confirmLabel = stringResource(R.string.save),
            backspaceEnabled = if (activeField == SkipTimeField.START) {
                startDigits.isNotEmpty()
            } else {
                endDigits.isNotEmpty()
            },
            confirmEnabled = canSave,
        )
    }
}

@Composable
private fun TimeFieldBox(
    label: String,
    text: String,
    selected: Boolean,
    isError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        selected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    Column(
        modifier = modifier
            .tvFocusRing(shape = shape)
            .clip(shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.headlineSmall,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}
