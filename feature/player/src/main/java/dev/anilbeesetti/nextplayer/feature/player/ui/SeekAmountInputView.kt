package dev.anilbeesetti.nextplayer.feature.player.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.feature.player.utils.appendSeekAmountDigit
import dev.anilbeesetti.nextplayer.feature.player.utils.deleteLastSeekAmountDigit
import dev.anilbeesetti.nextplayer.feature.player.utils.parseSeekAmount

private const val MinSeconds = PlayerPreferences.MIN_TOP_ZONE_SEEK_INCREMENT
private const val MaxSeconds = PlayerPreferences.MAX_TOP_ZONE_SEEK_INCREMENT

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
        NumericKeypad(
            modifier = Modifier.padding(horizontal = 24.dp),
            onDigit = { digit -> input = appendSeekAmountDigit(input, digit, MaxSeconds) },
            onBackspace = { input = deleteLastSeekAmountDigit(input) },
            onConfirm = { if (amount != null) onConfirm(amount) },
            confirmLabel = stringResource(R.string.done),
            backspaceEnabled = input.isNotEmpty(),
            confirmEnabled = amount != null,
        )
    }
}
