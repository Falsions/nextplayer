package dev.anilbeesetti.nextplayer.feature.player

import kotlin.time.Duration.Companion.milliseconds
import dev.anilbeesetti.nextplayer.feature.player.utils.markSkipPosition
import dev.anilbeesetti.nextplayer.feature.player.utils.SkipMarkResult
import dev.anilbeesetti.nextplayer.feature.player.ui.SkipPromptButton
import dev.anilbeesetti.nextplayer.feature.player.extensions.formatted
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences
import android.content.ContentResolver
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import dev.anilbeesetti.nextplayer.core.common.extensions.getMediaContentUri
import dev.anilbeesetti.nextplayer.core.common.extensions.isTelevision
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.requestFocusUntilLanded
import dev.anilbeesetti.nextplayer.core.ui.components.thenIf
import dev.anilbeesetti.nextplayer.feature.player.state.ControlsVisibilityState
import dev.anilbeesetti.nextplayer.feature.player.state.SeekGestureState
import dev.anilbeesetti.nextplayer.feature.player.state.TapGestureState
import dev.anilbeesetti.nextplayer.feature.player.state.VideoZoomAndContentScaleState
import dev.anilbeesetti.nextplayer.feature.player.state.rememberChaptersState
import dev.anilbeesetti.nextplayer.feature.player.state.rememberMediaPresentationState
import dev.anilbeesetti.nextplayer.feature.player.state.rememberMetadataState
import dev.anilbeesetti.nextplayer.feature.player.state.rememberPlayerKeyInputState
import dev.anilbeesetti.nextplayer.feature.player.state.rememberVisiblePlaybackProgress
import dev.anilbeesetti.nextplayer.feature.player.ui.DpadSeekIndicator
import dev.anilbeesetti.nextplayer.feature.player.ui.OverlayShowView
import dev.anilbeesetti.nextplayer.feature.player.ui.OverlayView
import dev.anilbeesetti.nextplayer.feature.player.ui.SkipIntervalsControls
import dev.anilbeesetti.nextplayer.feature.player.ui.PlayerGestureIndicators
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.inlineTopActionCount
import dev.anilbeesetti.nextplayer.feature.player.utils.createVideoShareIntent
import dev.anilbeesetti.nextplayer.feature.player.utils.isMediaStoreVideo
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Controls and overlays shared by live playback and the previewable content. */
@OptIn(UnstableApi::class)
@Composable
internal fun MediaPlayerControls(
    player: Player,
    state: PlayerUiState,
    onAction: (PlayerAction) -> Unit,
    controlsVisibilityState: ControlsVisibilityState,
    tapGestureState: TapGestureState,
    seekGestureState: SeekGestureState,
    videoZoomAndContentScaleState: VideoZoomAndContentScaleState,
    isPipSupported: Boolean,
    onPictureInPictureClick: () -> Unit,
    modifier: Modifier = Modifier,
    dpadUpDown: Int? = null,
    isInPictureInPicture: Boolean = false,
    dynamicRangeLabelRes: Int? = null,
    skipPromptTargetMs: Long? = null,
    onSkipPromptClick: (Long) -> Unit = {},
    onHdrEnabledChange: ((Boolean) -> Unit)? = null,
) {
    val playerPreferences = state.playerPreferences

    // One-tap marking of an interval: the first tap marks the start, the second the end.
    var skipMarkStartMs by remember { mutableStateOf<Long?>(null) }
    val skipToastContext = LocalContext.current
    val onSkipMarkClick: () -> Unit = {
        when (val result = markSkipPosition(skipMarkStartMs, player.currentPosition)) {
            is SkipMarkResult.StartMarked -> {
                skipMarkStartMs = result.startMs
                Toast.makeText(
                    skipToastContext,
                    skipToastContext.getString(
                        R.string.skip_mark_start_toast,
                        result.startMs.milliseconds.formatted(),
                    ),
                    Toast.LENGTH_SHORT,
                ).show()
            }

            is SkipMarkResult.Completed -> {
                if (playerPreferences.skipIntervals.size >= PlayerPreferences.MAX_SKIP_INTERVALS) {
                    Toast.makeText(
                        skipToastContext,
                        skipToastContext.getString(
                            R.string.skip_intervals_limit,
                            PlayerPreferences.MAX_SKIP_INTERVALS,
                        ),
                        Toast.LENGTH_SHORT,
                    ).show()
                } else {
                    onAction(PlayerAction.SaveSkipInterval(null, result.interval))
                    // A freshly marked interval is meant to be used, so turn skipping on.
                    if (!playerPreferences.skipIntervalsEnabled) {
                        onAction(PlayerAction.SetSkipIntervalsEnabled(true))
                    }
                    skipMarkStartMs = null
                    Toast.makeText(
                        skipToastContext,
                        skipToastContext.getString(
                            R.string.skip_mark_saved_toast,
                            result.interval.startMs.milliseconds.formatted(),
                            result.interval.endMs.milliseconds.formatted(),
                        ),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }
    }
    val onSkipMarkReset: () -> Unit = {
        if (skipMarkStartMs != null) {
            skipMarkStartMs = null
            Toast.makeText(
                skipToastContext,
                skipToastContext.getString(R.string.skip_mark_reset_toast),
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
    val metadataState = rememberMetadataState(player = player)
    val mediaPresentationState = rememberMediaPresentationState(player = player)
    var overlayView by remember { mutableStateOf<OverlayView?>(value = null) }
    val progressState = rememberVisiblePlaybackProgress(
        player = player,
        visible =
            (controlsVisibilityState.controlsVisible && !controlsVisibilityState.controlsLocked) ||
                overlayView == OverlayView.CHAPTERS,
    )
    val chaptersState = rememberChaptersState(
        player = player,
        progressState = progressState,
    )
    val keyInputState = rememberPlayerKeyInputState(
        player = player,
        controls = controlsVisibilityState,
        seekIncrementMs = playerPreferences.seekIncrement.seconds.inWholeMilliseconds,
        dpadUpDown = dpadUpDown,
    )
    LaunchedEffect(metadataState.mediaId) {
        if (overlayView == OverlayView.CHAPTERS) overlayView = null
    }

    LaunchedEffect(isInPictureInPicture) {
        if (isInPictureInPicture && overlayView == OverlayView.PLAYBACK_STATS) overlayView = null
    }

    fun showOverlay(overlay: OverlayView) {
        controlsVisibilityState.hideControls()
        overlayView = overlay
    }

    fun dismissOverlay() {
        overlayView = null
    }

    val context = LocalContext.current
    val videoUri = player.currentMediaItem?.localConfiguration?.uri
    val scope = rememberCoroutineScope()
    fun currentShareUri() = player.currentMediaItem?.localConfiguration?.uri?.takeIf {
        it.scheme == ContentResolver.SCHEME_CONTENT || it.scheme == ContentResolver.SCHEME_FILE
    }

    fun shareCurrentVideo() {
        val uri = currentShareUri() ?: return
        scope.launch {
            val contentUri = if (uri.scheme == ContentResolver.SCHEME_FILE) {
                // shortcut: file URIs need a MediaStore entry until unindexed videos have an export path.
                withContext(Dispatchers.IO) { context.getMediaContentUri(uri) }
            } else {
                uri
            }
            val shared = contentUri?.let {
                runCatching { context.startActivity(createVideoShareIntent(it)) }.isSuccess
            } ?: false
            if (shared) {
                dismissOverlay()
            } else {
                Toast.makeText(
                    context,
                    R.string.error_sharing_video,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }
    val isTv = remember { context.isTelevision }
    val handleDpadKeys = isTv || dpadUpDown != null
    val rootFocusRequester = remember { FocusRequester() }
    val middleControlsFocusRequester = remember { FocusRequester() }
    val unlockFocusRequester = remember { FocusRequester() }
    var isMiddleControlsFocused by remember { mutableStateOf(value = false) }
    var isUnlockFocused by remember { mutableStateOf(value = false) }
    if (handleDpadKeys) {
        LaunchedEffect(
            controlsVisibilityState.controlsVisible,
            controlsVisibilityState.controlsLocked,
            key3 = overlayView,
        ) {
            if (overlayView != null) return@LaunchedEffect
            if (!isTv || !controlsVisibilityState.controlsVisible) {
                runCatching { rootFocusRequester.requestFocus() }
                return@LaunchedEffect
            }
            val locked = controlsVisibilityState.controlsLocked
            val target = if (locked) unlockFocusRequester else middleControlsFocusRequester
            target.requestFocusUntilLanded(attempts = 20) {
                if (locked) isUnlockFocused else isMiddleControlsFocused
            }
        }
    }

    CompositionLocalProvider(
        LocalControlsVisibilityState provides controlsVisibilityState,
        LocalUseMaterialYouControls provides playerPreferences.useMaterialYouControls,
    ) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .thenIf(condition = handleDpadKeys) {
                    focusRequester(focusRequester = rootFocusRequester)
                        .focusable()
                        .onPreviewKeyEvent { keyEvent ->
                            if (overlayView != null ||
                                (
                                    !isTv && keyEvent.key != Key.DirectionUp &&
                                        keyEvent.key != Key.DirectionDown
                                    )
                            ) {
                                false
                            } else {
                                keyInputState.onKeyEvent(keyEvent = keyEvent)
                            }
                        }
                },
        ) {
            val inlineActionCount = inlineTopActionCount(maxWidth)
            if (mediaPresentationState.showBufferingIndicator) {
                CircularProgressIndicator(
                    Modifier
                        .align(Alignment.Center)
                        .size(72.dp),
                )
            }
            PlayerGestureIndicators(tapGestureState = tapGestureState)
            DpadSeekIndicator(
                visible = keyInputState.isSeeking && keyInputState.seekOffsetMs != 0L,
                offsetMs = keyInputState.seekOffsetMs,
                positionMs = keyInputState.seekPositionMs,
            )

            if (controlsVisibilityState.controlsVisible && controlsVisibilityState.controlsLocked) {
                PlayerLockedControls(
                    onUnlockControls = controlsVisibilityState::unlockControls,
                    unlockButtonModifier = Modifier.thenIf(condition = isTv) {
                        focusRequester(focusRequester = unlockFocusRequester)
                            .onFocusChanged { isUnlockFocused = it.hasFocus }
                    },
                )
            } else {
                PlayerControls(
                    player = player,
                    title = state.renamedVideoTitles[videoUri] ?: metadataState.title.orEmpty(),
                    dynamicRangeLabelRes = dynamicRangeLabelRes,
                    playerPreferences = playerPreferences,
                    onSkipIntervalsClick = { showOverlay(OverlayView.SKIP_INTERVALS) },
                    skipMarkStartMs = skipMarkStartMs,
                    onSkipMarkClick = onSkipMarkClick,
                    onSkipMarkLongClick = onSkipMarkReset,
                    videoDecoderMode = state.decoderServiceState.videoMode,
                    inlineActionCount = inlineActionCount,
                    controlsVisibilityState = controlsVisibilityState,
                    seekGestureState = seekGestureState,
                    videoZoomAndContentScaleState = videoZoomAndContentScaleState,
                    progressState = progressState,
                    chaptersState = chaptersState,
                    isPipSupported = isPipSupported,
                    onShowOverlay = ::showOverlay,
                    onBackClick = { onAction(PlayerAction.NavigateUp) },
                    onPlayInBackgroundClick = { onAction(PlayerAction.PlayInBackground) },
                    onToggleTimeDisplay = { onAction(PlayerAction.ToggleTimeDisplay) },
                    onPictureInPictureClick = onPictureInPictureClick,
                    middleControlsModifier = Modifier.thenIf(condition = isTv) {
                        focusRequester(focusRequester = middleControlsFocusRequester)
                            .onFocusChanged { isMiddleControlsFocused = it.hasFocus }
                    },
                )
            }

            SkipPromptButton(
                targetMs = skipPromptTargetMs,
                onSkip = onSkipPromptClick,
            )

            OverlayShowView(
                player = player,
                overlayView = overlayView,
                chapters = chaptersState.chapters,
                currentChapterIndex = chaptersState.currentChapterIndex,
                onChapterSelected = { chapter ->
                    if (player.isCurrentMediaItemSeekable) {
                        player.seekTo(chapter.startTimeMs)
                        overlayView = null
                        controlsVisibilityState.showControls()
                    }
                },
                videoDecoderMode = state.decoderServiceState.videoMode,
                audioDecoderMode = state.decoderServiceState.audioMode,
                hdrEnabled = state.decoderServiceState.hdrEnabled,
                hdrSwitchInProgress = state.decoderServiceState.hdrSwitchInProgress,
                onHdrEnabledChange = onHdrEnabledChange,
                topZoneSeekIncrement = playerPreferences.topZoneSeekIncrement,
                onTopZoneSeekIncrementChange = { onAction(PlayerAction.UpdateTopZoneSeekIncrement(it)) },
                skipIntervals = remember(
                    playerPreferences.skipIntervalsEnabled,
                    playerPreferences.skipIntervalsAsk,
                    playerPreferences.skipIntervals,
                ) {
                    SkipIntervalsControls(
                    enabled = playerPreferences.skipIntervalsEnabled,
                    intervals = playerPreferences.skipIntervals,
                    onEnabledChange = { onAction(PlayerAction.SetSkipIntervalsEnabled(it)) },
                    ask = playerPreferences.skipIntervalsAsk,
                    onAskChange = { onAction(PlayerAction.SetSkipIntervalsAsk(it)) },
                    onSave = { index, interval ->
                        onAction(PlayerAction.SaveSkipInterval(index, interval))
                    },
                    onToggle = { index, enabled ->
                        onAction(PlayerAction.SetSkipIntervalEnabled(index, enabled))
                    },
                    onDelete = { index -> onAction(PlayerAction.DeleteSkipInterval(index)) },
                    )
                },
                videoContentScale = videoZoomAndContentScaleState.videoContentScale,
                subtitleScalePercent = playerPreferences.subtitleScalePercent,
                onSubtitleScaleChange = { onAction(PlayerAction.UpdateSubtitleScale(it)) },
                renamedVideoTitles = state.renamedVideoTitles,
                inlineActionCount = inlineActionCount,
                onDismiss = ::dismissOverlay,
                onShowOverlay = ::showOverlay,
                onShare = (::shareCurrentVideo).takeIf { currentShareUri() != null },
                onRename = if (videoUri?.isMediaStoreVideo() == true) {
                    {
                        dismissOverlay()
                        onAction(PlayerAction.RequestRename)
                    }
                } else {
                    null
                },
                onVideoDecoderModeSelected = {
                    onAction(PlayerAction.SetVideoDecoderMode(mode = it))
                },
                onAudioDecoderModeSelected = {
                    onAction(PlayerAction.SetAudioDecoderMode(mode = it))
                },
                onSelectSubtitleClick = { onAction(PlayerAction.SelectSubtitle) },
                onSelectAudioClick = { onAction(PlayerAction.SelectAudio) },
                onSubtitleOptionEvent = {
                    onAction(PlayerAction.OnSubtitleOptionEvent(event = it))
                },
                onVideoContentScaleChanged =
                    videoZoomAndContentScaleState::onVideoContentScaleChanged,
            )
        }
    }

    BackHandler {
        when {
            overlayView == OverlayView.PLAYBACK_STATS ||
                overlayView == OverlayView.TOP_ZONE_SEEK_INPUT -> showOverlay(OverlayView.MORE_OPTIONS)

            overlayView == OverlayView.SKIP_INTERVAL_EDITOR -> showOverlay(OverlayView.SKIP_INTERVALS)

            overlayView != null -> dismissOverlay()

            isTv && controlsVisibilityState.controlsVisible ->
                controlsVisibilityState.hideControls()

            else -> onAction(PlayerAction.NavigateUp)
        }
    }
}
