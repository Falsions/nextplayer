package dev.anilbeesetti.nextplayer.feature.player.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons

private val KeyHeight = 48.dp
private val KeySpacing = 8.dp

/**
 * Built-in numeric keypad used by the overlays that ask for a number.
 *
 * With [compact] (or in portrait, where the overlay is wide and short) the digits are laid out in
 * two rows of five; otherwise as a classic 3-column phone keypad.
 */
@Composable
internal fun NumericKeypad(
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onConfirm: () -> Unit,
    confirmLabel: String,
    modifier: Modifier = Modifier,
    backspaceEnabled: Boolean = true,
    confirmEnabled: Boolean = true,
    compact: Boolean = false,
) {
    val useCompactLayout = compact || LocalConfiguration.current.isPortrait
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(KeySpacing),
    ) {
        if (useCompactLayout) {
            DigitRow(digits = listOf(1, 2, 3, 4, 5), onDigit = onDigit)
            DigitRow(digits = listOf(6, 7, 8, 9, 0), onDigit = onDigit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(KeySpacing),
            ) {
                BackspaceKey(enabled = backspaceEnabled, onClick = onBackspace)
                ConfirmKey(
                    label = confirmLabel,
                    enabled = confirmEnabled,
                    onClick = onConfirm,
                    weight = 2f,
                )
            }
        } else {
            DigitRow(digits = listOf(1, 2, 3), onDigit = onDigit)
            DigitRow(digits = listOf(4, 5, 6), onDigit = onDigit)
            DigitRow(digits = listOf(7, 8, 9), onDigit = onDigit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(KeySpacing),
            ) {
                BackspaceKey(enabled = backspaceEnabled, onClick = onBackspace)
                DigitKey(digit = 0, onClick = { onDigit(0) })
                ConfirmKey(label = confirmLabel, enabled = confirmEnabled, onClick = onConfirm)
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
private fun RowScope.ConfirmKey(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    weight: Float = 1f,
) {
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
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}
