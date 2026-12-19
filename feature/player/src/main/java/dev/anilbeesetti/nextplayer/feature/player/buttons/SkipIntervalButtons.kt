package dev.anilbeesetti.nextplayer.feature.player.buttons

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons

/** Opens the "Skip interval" list. Sits next to the playback speed button. */
@Composable
fun SkipIntervalsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useBottomRowStyle: Boolean = false,
) {
    PlayerButton(
        modifier = modifier,
        onClick = onClick,
        containerColor = if (useBottomRowStyle) Color.Transparent else PlayerButtonBlackAlpha,
        contentPadding = PaddingValues(if (useBottomRowStyle) 8.dp else 4.dp),
    ) {
        Box(
            modifier = Modifier.size(if (useBottomRowStyle) 24.dp else 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = NextIcons.SkipNext,
                contentDescription = stringResource(R.string.skip_intervals_title),
            )
        }
    }
}

/**
 * One-tap marking of an interval: tap to mark its start, tap again to mark its end. While the
 * start is marked ([pendingStartMs] is not `null`) the icon is highlighted; a long press clears it.
 */
@Composable
fun SkipMarkButton(
    pendingStartMs: Long?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    useBottomRowStyle: Boolean = false,
) {
    PlayerButton(
        modifier = modifier,
        onClick = onClick,
        onLongClick = onLongClick,
        containerColor = if (useBottomRowStyle) Color.Transparent else PlayerButtonBlackAlpha,
        contentPadding = PaddingValues(if (useBottomRowStyle) 8.dp else 4.dp),
    ) {
        Box(
            modifier = Modifier.size(if (useBottomRowStyle) 24.dp else 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = NextIcons.Flag,
                contentDescription = stringResource(R.string.skip_mark_button),
                tint = if (pendingStartMs != null) {
                    MaterialTheme.colorScheme.primary
                } else {
                    LocalContentColor.current
                },
            )
        }
    }
}
