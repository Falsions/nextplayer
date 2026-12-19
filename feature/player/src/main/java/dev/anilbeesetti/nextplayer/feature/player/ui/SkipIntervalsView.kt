package dev.anilbeesetti.nextplayer.feature.player.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences
import dev.anilbeesetti.nextplayer.core.model.SkipInterval
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.feature.player.extensions.formatted
import kotlin.time.Duration.Companion.milliseconds

/** Everything the "Skip interval" overlays need from the outside: the data and the ways to change it. */
internal class SkipIntervalsControls(
    val enabled: Boolean,
    val intervals: List<SkipInterval>,
    val onEnabledChange: (Boolean) -> Unit,
    val ask: Boolean,
    val onAskChange: (Boolean) -> Unit,
    /** Saves [SkipInterval] in place of the item at the given index, or adds it when the index is `null`. */
    val onSave: (index: Int?, interval: SkipInterval) -> Unit,
    val onToggle: (index: Int, enabled: Boolean) -> Unit,
    val onDelete: (index: Int) -> Unit,
)

/**
 * Overlay that lists the intervals skipped during playback and lets the user switch skipping on
 * and off, and add, edit, disable or delete intervals.
 */
@Composable
internal fun BoxScope.SkipIntervalsView(
    show: Boolean,
    enabled: Boolean,
    intervals: List<SkipInterval>,
    onEnabledChange: (Boolean) -> Unit,
    ask: Boolean,
    onAskChange: (Boolean) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onIntervalEnabledChange: (Int, Boolean) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onBack: () -> Unit,
) {
    OverlayView(
        show = show,
        title = null,
    ) {
        OverlayTitle(
            title = stringResource(R.string.skip_intervals_title),
            onBack = onBack,
        )
        val limitReached = intervals.size >= PlayerPreferences.MAX_SKIP_INTERVALS
        LazyColumn(
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        ) {
            item(key = "enabled") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tvFocusRing(shape = RoundedCornerShape(4.dp))
                        .clip(RoundedCornerShape(4.dp))
                        .toggleable(
                            value = enabled,
                            role = Role.Switch,
                            onValueChange = onEnabledChange,
                        )
                        .heightIn(min = 48.dp)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = stringResource(R.string.skip_intervals_enable))
                    Switch(
                        checked = enabled,
                        onCheckedChange = null,
                    )
                }
            }
            item(key = "ask") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tvFocusRing(shape = RoundedCornerShape(4.dp))
                        .clip(RoundedCornerShape(4.dp))
                        .toggleable(
                            value = ask,
                            role = Role.Switch,
                            onValueChange = onAskChange,
                        )
                        .heightIn(min = 48.dp)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = stringResource(R.string.skip_intervals_ask))
                        Text(
                            text = stringResource(R.string.skip_intervals_ask_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = ask,
                        onCheckedChange = null,
                    )
                }
            }
            item(key = "add") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    FilledTonalButton(
                        onClick = onAddClick,
                        enabled = !limitReached,
                        modifier = Modifier
                            .fillMaxWidth()
                            .tvFocusRing(),
                    ) {
                        Icon(
                            imageVector = NextIcons.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.skip_intervals_add))
                    }
                    if (limitReached) {
                        Text(
                            text = stringResource(
                                R.string.skip_intervals_limit,
                                PlayerPreferences.MAX_SKIP_INTERVALS,
                            ),
                            modifier = Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (intervals.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.skip_intervals_empty),
                        modifier = Modifier.padding(vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            itemsIndexed(
                items = intervals,
                key = { index, interval -> "$index:${interval.startMs}:${interval.endMs}" },
            ) { index, interval ->
                SkipIntervalRow(
                    interval = interval,
                    onEnabledChange = { onIntervalEnabledChange(index, it) },
                    onEditClick = { onEditClick(index) },
                    onDeleteClick = { onDeleteClick(index) },
                )
            }
        }
    }
}

@Composable
private fun SkipIntervalRow(
    interval: SkipInterval,
    onEnabledChange: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val titleColor = if (interval.enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${interval.startMs.milliseconds.formatted()} – ${interval.endMs.milliseconds.formatted()}",
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    R.string.skip_interval_duration,
                    interval.durationMs.milliseconds.formatted(),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = interval.enabled,
            onCheckedChange = onEnabledChange,
            modifier = Modifier.tvFocusRing(),
        )
        IconButton(
            onClick = onEditClick,
            modifier = Modifier.tvFocusRing(),
        ) {
            Icon(
                imageVector = NextIcons.Edit,
                contentDescription = stringResource(R.string.skip_interval_edit),
            )
        }
        IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.tvFocusRing(),
        ) {
            Icon(
                imageVector = NextIcons.Delete,
                contentDescription = stringResource(R.string.skip_interval_delete),
            )
        }
    }
}
