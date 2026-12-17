package dev.anilbeesetti.nextplayer.feature.player.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.feature.player.utils.appendSeekAmountDigit
import dev.anilbeesetti.nextplayer.feature.player.utils.deleteLastSeekAmountDigit
import dev.anilbeesetti.nextplayer.feature.player.utils.parseSeekAmount

private const val MinSeconds = PlayerPreferences.MIN_TOP_ZONE_SEEK_INCREMENT
private const val MaxSeconds = PlayerPreferences.MAX_TOP_ZONE_SEEK_INCREMENT
private val KeyHeight = 48.dp
private val KeySpacing = 8.dp

/**
 * Overlay with a built-in numeric keypad for typing an exact number of seconds.
 *
 * The current value is shown dimmed until the first digit is typed. [onConfirm] is only
 * invoked with a value inside the allowed range.
 */
@Composable
internal fun BoxScope.SeekAmountInputView(
    show: Boolean,
    seconds: Int,
    onConfirm: (Int) -> Unit,
    onBack: () -> Unit,
) {
    OverlayView(
        show = show,
        title = null,
    ) {
        SeekAmountInputContent(
            seconds = seconds,
            onConfirm = onConfirm,
            onBack = onBack,
        )
    }
}

@Composable
private fun SeekAmountInputContent(
    seconds: Int,
    onConfirm: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val amount = parseSeekAmount(input, MinSeconds, MaxSeconds)
    val isPortrait = LocalConfiguration.current.isPortrait

    val onDigit = { digit: Int -> input = appendSeekAmountDigit(input, digit, MaxSeconds) }
    val onBackspace = { input = deleteLastSeekAmountDigit(input) }
    val onDone = { if (amount != null) onConfirm(amount) }

    Column(
        modifier = Modifier
            .verticalScroll(state = rememberScrollState())
            .padding(bottom = 16.dp),
    ) {
        OverlayTitle(
            title = stringResource(R.string.seek_amount_input_title),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = input.ifEmpty { seconds.toString() },
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.displaySmall,
                color = if (input.isEmpty()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            Text(
                text = stringResource(R.string.seek_amount_range_hint, MinSeconds, MaxSeconds),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(KeySpacing),
        ) {
            if (isPortrait) {
                // Wide and short overlay: two rows of digits keep the keypad compact.
                DigitRow(digits = listOf(1, 2, 3, 4, 5), onDigit = onDigit)
                DigitRow(digits = listOf(6, 7, 8, 9, 0), onDigit = onDigit)
                Row(horizontalArrangement = Arrangement.spacedBy(KeySpacing)) {
                    BackspaceKey(enabled = input.isNotEmpty(), onClick = onBackspace)
                    ConfirmKey(enabled = amount != null, onClick = onDone, weight = 2f)
                }
            } else {
                // Narrow and tall overlay: classic 3-column phone keypad.
                DigitRow(digits = listOf(1, 2, 3), onDigit = onDigit)
                DigitRow(digits = listOf(4, 5, 6), onDigit = onDigit)
                DigitRow(digits = listOf(7, 8, 9), onDigit = onDigit)
                Row(horizontalArrangement = Arrangement.spacedBy(KeySpacing)) {
                    BackspaceKey(enabled = input.isNotEmpty(), onClick = onBackspace)
                    DigitKey(digit = 0, onClick = { onDigit(0) })
                    ConfirmKey(enabled = amount != null, onClick = onDone)
                }
            }
        }
    }
}

@Composable
private fun DigitRow(digits: List<Int>, onDigit: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(KeySpacing),
    ) {
        digits.forEach { digit ->
            DigitKey(digit = digit, onClick = { onDigit(digit) })
        }
    }
}

@Composable
private fun RowScope.DigitKey(digit: Int, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(KeyHeight)
            .tvFocusRing(),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(
            text = digit.toString(),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun RowScope.BackspaceKey(enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(KeyHeight)
            .tvFocusRing(),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        Icon(
            imageVector = NextIcons.Backspace,
            contentDescription = stringResource(R.string.delete),
        )
    }
}

@Composable
private fun RowScope.ConfirmKey(enabled: Boolean, onClick: () -> Unit, weight: Float = 1f) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(weight)
            .height(KeyHeight)
            .tvFocusRing(),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.done),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}
