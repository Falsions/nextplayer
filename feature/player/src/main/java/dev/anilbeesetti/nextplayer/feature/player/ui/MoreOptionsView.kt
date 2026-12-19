package dev.anilbeesetti.nextplayer.feature.player.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.requestFocusUntilLanded
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.PlayerTopAction

@Composable
fun BoxScope.MoreOptionsView(
    show: Boolean,
    inlineActionCount: Int,
    player: Player,
    showingInfo: Boolean,
    onOptionClick: (OverlayView) -> Unit,
    onShare: (() -> Unit)?,
    onRename: (() -> Unit)?,
    onInfo: (() -> Unit)?,
    onDismissInfo: () -> Unit,
    hdrEnabled: Boolean = false,
    hdrSwitchInProgress: Boolean = false,
    onHdrEnabledChange: ((Boolean) -> Unit)? = null,
    topZoneSeekIncrement: Int? = null,
    onTopZoneSeekIncrementChange: ((Int) -> Unit)? = null,
    showSkipIntervals: Boolean = false,
) {
    val buttonsFocusRequester = remember { FocusRequester() }
    val infoFocusRequester = remember { FocusRequester() }
    val inputModeManager = LocalInputModeManager.current
    LaunchedEffect(
        show,
        showingInfo,
        inlineActionCount,
    ) {
        if (show && inputModeManager.inputMode == InputMode.Keyboard) {
            val requester = if (showingInfo) infoFocusRequester else buttonsFocusRequester
            requester.requestFocusUntilLanded()
        }
    }
    OverlayView(
        show = show,
        title = null,
    ) {
        AnimatedContent(
            targetState = showingInfo,
            modifier = Modifier.fillMaxSize().clipToBounds(),
            transitionSpec = {
                val direction = if (targetState) {
                    SlideDirection.Start
                } else {
                    SlideDirection.End
                }
                val animation = tween<IntOffset>(
                    durationMillis = 220,
                    easing = FastOutSlowInEasing,
                )
                slideIntoContainer(
                    towards = direction,
                    animationSpec = animation,
                ) togetherWith slideOutOfContainer(
                    towards = direction,
                    animationSpec = animation,
                )
            },
            label = "More options",
        ) { infoVisible ->
            val focusModifier = if (infoVisible) {
                Modifier.focusRequester(infoFocusRequester).focusGroup()
            } else {
                Modifier
            }
            Column(modifier = Modifier.fillMaxSize().then(focusModifier)) {
                if (infoVisible) {
                    OverlayTitle(
                        title = stringResource(R.string.info),
                        onBack = onDismissInfo,
                    )
                    PlaybackStatsView(player = player)
                } else {
                    OverlayTitle(title = stringResource(R.string.more))
                    MoreOptionsButtons(
                        modifier = Modifier.focusRequester(buttonsFocusRequester).focusGroup(),
                        inlineActionCount = inlineActionCount,
                        onOptionClick = onOptionClick,
                        onShare = onShare,
                        onRename = onRename,
                        onInfo = onInfo,
                        hdrEnabled = hdrEnabled,
                        hdrSwitchInProgress = hdrSwitchInProgress,
                        onHdrEnabledChange = onHdrEnabledChange,
                        topZoneSeekIncrement = topZoneSeekIncrement,
                        onTopZoneSeekIncrementChange = onTopZoneSeekIncrementChange,
                        showSkipIntervals = showSkipIntervals,
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreOptionsButtons(
    modifier: Modifier,
    inlineActionCount: Int,
    onOptionClick: (OverlayView) -> Unit,
    onShare: (() -> Unit)?,
    onRename: (() -> Unit)?,
    onInfo: (() -> Unit)?,
    hdrEnabled: Boolean,
    hdrSwitchInProgress: Boolean,
    onHdrEnabledChange: ((Boolean) -> Unit)?,
    topZoneSeekIncrement: Int?,
    onTopZoneSeekIncrementChange: ((Int) -> Unit)?,
    showSkipIntervals: Boolean,
) {
    val trackOptions = PlayerTopAction.entries.drop(inlineActionCount)
    val minColumnWidth = 72.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    val columnGap = 8.dp
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        val columns = ((maxWidth + columnGap) / (minColumnWidth + columnGap))
            .toInt()
            .coerceAtLeast(1)
            .coerceAtMost(4)
            .coerceAtMost(trackOptions.size + 3)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(columnGap),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (topZoneSeekIncrement != null && onTopZoneSeekIncrementChange != null) {
                item(
                    key = R.string.top_zone_seek_increment,
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    TopZoneSeekSetting(
                        seconds = topZoneSeekIncrement,
                        onSecondsChange = onTopZoneSeekIncrementChange,
                        onEditClick = { onOptionClick(OverlayView.TOP_ZONE_SEEK_INPUT) },
                    )
                }
            }
            items(
                items = trackOptions,
                key = { it.labelRes },
            ) { option ->
                MoreOptionButton(
                    label = stringResource(option.labelRes),
                    painter = painterResource(option.iconRes),
                    onClick = { onOptionClick(option.overlay) },
                )
            }
            if (showSkipIntervals) {
                item(key = R.string.skip_intervals_title) {
                    MoreOptionButton(
                        label = stringResource(R.string.skip_intervals_title),
                        painter = rememberVectorPainter(NextIcons.SkipNext),
                        onClick = { onOptionClick(OverlayView.SKIP_INTERVALS) },
                    )
                }
            }
            item(key = R.string.share) {
                MoreOptionButton(
                    label = stringResource(R.string.share),
                    painter = rememberVectorPainter(NextIcons.Share),
                    onClick = onShare,
                )
            }
            item(key = R.string.rename) {
                MoreOptionButton(
                    label = stringResource(R.string.rename),
                    painter = rememberVectorPainter(NextIcons.Edit),
                    onClick = onRename,
                )
            }
            item(key = R.string.info) {
                MoreOptionButton(
                    label = stringResource(R.string.info),
                    painter = rememberVectorPainter(NextIcons.Info),
                    onClick = onInfo,
                )
            }
            if (onHdrEnabledChange != null) {
                item(
                    key = R.string.hdr_playback,
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tvFocusRing(shape = RoundedCornerShape(4.dp))
                            .clip(RoundedCornerShape(4.dp))
                            .toggleable(
                                value = hdrEnabled,
                                enabled = !hdrSwitchInProgress,
                                role = Role.Switch,
                                onValueChange = onHdrEnabledChange,
                            )
                            .heightIn(min = 48.dp)
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(text = stringResource(R.string.hdr_playback))
                        Switch(
                            checked = hdrEnabled,
                            enabled = !hdrSwitchInProgress,
                            onCheckedChange = null,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreOptionButton(label: String, painter: Painter, onClick: (() -> Unit)?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalIconButton(
            modifier = Modifier.tvFocusRing(),
            enabled = onClick != null,
            onClick = { onClick?.invoke() },
        ) {
            Icon(
                painter = painter,
                contentDescription = label,
            )
        }
        Text(
            text = label,
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TopZoneSeekSetting(
    seconds: Int,
    onSecondsChange: (Int) -> Unit,
    onEditClick: () -> Unit,
) {
    // Keep the dragged value locally and save it once the finger is lifted.
    var sliderValue by remember(seconds) { mutableFloatStateOf(seconds.toFloat()) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.top_zone_seek_increment),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            // Tapping the value opens the numeric keypad for typing an exact amount.
            FilledTonalButton(
                onClick = onEditClick,
                modifier = Modifier.tvFocusRing(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            ) {
                Text(
                    text = stringResource(R.string.seconds, sliderValue.toInt()),
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = NextIcons.Edit,
                    contentDescription = stringResource(R.string.enter_exact_seconds),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Slider(
            value = sliderValue.coerceIn(TopZoneSeekMin, TopZoneSeekMax),
            onValueChange = { sliderValue = it },
            onValueChangeFinished = { onSecondsChange(sliderValue.toInt()) },
            valueRange = TopZoneSeekMin..TopZoneSeekMax,
            steps = ((TopZoneSeekMax - TopZoneSeekMin) / TopZoneSeekStep).toInt() - 1,
            modifier = Modifier.tvFocusRing(),
        )
    }
}

private const val TopZoneSeekMin = 5f
private val TopZoneSeekMax = PlayerPreferences.MAX_TOP_ZONE_SEEK_INCREMENT.toFloat()
private const val TopZoneSeekStep = 5f
