package dev.anilbeesetti.nextplayer.feature.player.ui

import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.media3.common.Player
import androidx.media3.extractor.metadata.Chapter
import dev.anilbeesetti.nextplayer.core.model.VideoContentScale
import dev.anilbeesetti.nextplayer.feature.player.extensions.noRippleClickable
import dev.anilbeesetti.nextplayer.feature.player.model.DecoderMode
import dev.anilbeesetti.nextplayer.feature.player.state.SubtitleOptionsEvent

@Composable
internal fun BoxScope.OverlayShowView(
    player: Player,
    overlayView: OverlayView?,
    videoDecoderMode: DecoderMode?,
    audioDecoderMode: DecoderMode?,
    videoContentScale: VideoContentScale,
    chapters: List<Chapter>,
    currentChapterIndex: Int,
    renamedVideoTitles: Map<Uri, String>,
    inlineActionCount: Int,
    onChapterSelected: (Chapter) -> Unit,
    onDismiss: () -> Unit,
    onShowOverlay: (OverlayView) -> Unit,
    onShare: (() -> Unit)?,
    onRename: (() -> Unit)?,
    onVideoDecoderModeSelected: (DecoderMode) -> Unit,
    onAudioDecoderModeSelected: (DecoderMode) -> Unit,
    onSelectSubtitleClick: () -> Unit,
    onSelectAudioClick: () -> Unit,
    onSubtitleOptionEvent: (SubtitleOptionsEvent) -> Unit,
    onVideoContentScaleChanged: (VideoContentScale) -> Unit,
    subtitleScalePercent: Int,
    onSubtitleScaleChange: (Int) -> Unit,
    hdrEnabled: Boolean = false,
    hdrSwitchInProgress: Boolean = false,
    onHdrEnabledChange: ((Boolean) -> Unit)? = null,
    topZoneSeekIncrement: Int? = null,
    onTopZoneSeekIncrementChange: ((Int) -> Unit)? = null,
    skipIntervals: SkipIntervalsControls? = null,
) {
    // Which interval the editor works on: an index into the list, or `null` for a new one.
    var editedSkipIntervalIndex by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = Modifier
            .matchParentSize()
            .then(
                other = if (overlayView != null) {
                    Modifier.noRippleClickable(onClick = onDismiss)
                } else {
                    Modifier
                },
            ),
    )

    AudioTrackSelectorView(
        show = overlayView == OverlayView.AUDIO_SELECTOR,
        player = player,
        onSelectAudioClick = onSelectAudioClick,
        onDismiss = onDismiss,
    )

    DecoderSelectorView(
        show = overlayView == OverlayView.DECODER_SELECTOR,
        videoMode = videoDecoderMode,
        audioMode = audioDecoderMode,
        onVideoModeSelected = onVideoDecoderModeSelected,
        onAudioModeSelected = onAudioDecoderModeSelected,
    )

    SubtitleSelectorView(
        show = overlayView == OverlayView.SUBTITLE_SELECTOR,
        player = player,
        onSelectSubtitleClick = onSelectSubtitleClick,
        onEvent = onSubtitleOptionEvent,
        scalePercent = subtitleScalePercent,
        onScaleChange = onSubtitleScaleChange,
        onDismiss = onDismiss,
    )

    PlaybackSpeedSelectorView(
        show = overlayView == OverlayView.PLAYBACK_SPEED,
        player = player,
    )

    VideoContentScaleSelectorView(
        show = overlayView == OverlayView.VIDEO_CONTENT_SCALE,
        videoContentScale = videoContentScale,
        onVideoContentScaleChanged = onVideoContentScaleChanged,
        onDismiss = onDismiss,
    )

    PlaylistView(
        show = overlayView == OverlayView.PLAYLIST,
        player = player,
        renamedVideoTitles = renamedVideoTitles,
    )

    MoreOptionsView(
        show = overlayView == OverlayView.MORE_OPTIONS || overlayView == OverlayView.PLAYBACK_STATS,
        inlineActionCount = inlineActionCount,
        player = player,
        showingInfo = overlayView == OverlayView.PLAYBACK_STATS,
        onOptionClick = onShowOverlay,
        onShare = onShare,
        onRename = onRename,
        onInfo = if (player.currentMediaItem != null) {
            { onShowOverlay(OverlayView.PLAYBACK_STATS) }
        } else {
            null
        },
        onDismissInfo = { onShowOverlay(OverlayView.MORE_OPTIONS) },
        hdrEnabled = hdrEnabled,
        hdrSwitchInProgress = hdrSwitchInProgress,
        onHdrEnabledChange = onHdrEnabledChange,
        topZoneSeekIncrement = topZoneSeekIncrement,
        onTopZoneSeekIncrementChange = onTopZoneSeekIncrementChange,
    )

    if (skipIntervals != null) {
        SkipIntervalsView(
            show = overlayView == OverlayView.SKIP_INTERVALS,
            enabled = skipIntervals.enabled,
            intervals = skipIntervals.intervals,
            onEnabledChange = skipIntervals.onEnabledChange,
            ask = skipIntervals.ask,
            onAskChange = skipIntervals.onAskChange,
            onAddClick = {
                editedSkipIntervalIndex = null
                onShowOverlay(OverlayView.SKIP_INTERVAL_EDITOR)
            },
            onEditClick = { index ->
                editedSkipIntervalIndex = index
                onShowOverlay(OverlayView.SKIP_INTERVAL_EDITOR)
            },
            onIntervalEnabledChange = skipIntervals.onToggle,
            onDeleteClick = skipIntervals.onDelete,
            onBack = onDismiss,
        )

        SkipIntervalEditorView(
            show = overlayView == OverlayView.SKIP_INTERVAL_EDITOR,
            editing = editedSkipIntervalIndex?.let { skipIntervals.intervals.getOrNull(it) },
            currentPositionMs = { player.currentPosition },
            onSave = { interval ->
                skipIntervals.onSave(editedSkipIntervalIndex, interval)
                onShowOverlay(OverlayView.SKIP_INTERVALS)
            },
            onBack = { onShowOverlay(OverlayView.SKIP_INTERVALS) },
        )
    }

    if (topZoneSeekIncrement != null && onTopZoneSeekIncrementChange != null) {
        SeekAmountInputView(
            show = overlayView == OverlayView.TOP_ZONE_SEEK_INPUT,
            seconds = topZoneSeekIncrement,
            onConfirm = {
                onTopZoneSeekIncrementChange(it)
                onShowOverlay(OverlayView.MORE_OPTIONS)
            },
            onBack = { onShowOverlay(OverlayView.MORE_OPTIONS) },
        )
    }

    ChaptersView(
        show = overlayView == OverlayView.CHAPTERS,
        chapters = chapters,
        currentChapterIndex = currentChapterIndex,
        onChapterSelected = onChapterSelected,
    )
}

val Configuration.isPortrait: Boolean
    get() = orientation == Configuration.ORIENTATION_PORTRAIT

enum class OverlayView {
    DECODER_SELECTOR,
    AUDIO_SELECTOR,
    SUBTITLE_SELECTOR,
    PLAYBACK_SPEED,
    VIDEO_CONTENT_SCALE,
    PLAYLIST,
    CHAPTERS,
    MORE_OPTIONS,
    PLAYBACK_STATS,
    TOP_ZONE_SEEK_INPUT,
    SKIP_INTERVALS,
    SKIP_INTERVAL_EDITOR,
}
