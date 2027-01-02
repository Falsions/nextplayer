package dev.anilbeesetti.nextplayer.core.model

import kotlinx.serialization.Serializable

@Serializable
data class PlayerPreferences(
    val resume: Resume = Resume.YES,
    val rememberPlayerBrightness: Boolean = false,
    val playerBrightness: Float = 0.5f,
    val minDurationForFastSeek: Long = 120000L,
    val rememberSelections: Boolean = true,
    val playerScreenOrientation: ScreenOrientation = ScreenOrientation.VIDEO_ORIENTATION,
    val playerVideoZoom: VideoContentScale = VideoContentScale.BEST_FIT,
    val defaultPlaybackSpeed: Float = 1.0f,
    val autoplay: Boolean = true,
    val enableTunneledPlayback: Boolean = false,
    val autoPip: Boolean = true,
    val autoBackgroundPlay: Boolean = false,
    val loopMode: LoopMode = LoopMode.OFF,

    // Controls (Gestures)
    @Deprecated(
        message =
            "Use individual enableVolumeSwipeGesture and enableBrightnessSwipeGesture instead",
    )
    val useSwipeControls: Boolean = true,
    val enableVolumeSwipeGesture: Boolean = true,
    val enableBrightnessSwipeGesture: Boolean = true,
    val useSeekControls: Boolean = true,
    val useZoomControls: Boolean = true,
    val enablePanGesture: Boolean = false,
    val doubleTapGesture: DoubleTapGesture = DoubleTapGesture.BOTH,
    val useLongPressControls: Boolean = false,
    val longPressControlsSpeed: Float = 2.0f,
    val seekIncrement: Int = DEFAULT_SEEK_INCREMENT,
    val topZoneSeekIncrement: Int = DEFAULT_TOP_ZONE_SEEK_INCREMENT,
    val seekSensitivity: Float = DEFAULT_SEEK_SENSITIVITY,
    val volumeGestureSensitivity: Float = DEFAULT_VOLUME_GESTURE_SENSITIVITY,
    val brightnessGestureSensitivity: Float = DEFAULT_BRIGHTNESS_GESTURE_SENSITIVITY,

    // Player Interface
    val controllerAutoHideTimeout: Int = DEFAULT_CONTROLLER_AUTO_HIDE_TIMEOUT,
    val controlButtonsPosition: ControlButtonsPosition = ControlButtonsPosition.LEFT,
    val hidePlayerButtonsBackground: Boolean = false,
    val useMaterialYouControls: Boolean = false,
    val showRemainingTime: Boolean = false,

    // Decoders
    val defaultVideoDecoder: DefaultDecoder = DefaultDecoder.AUTO,
    val defaultAudioDecoder: DefaultDecoder = DefaultDecoder.AUTO,

    // Audio Preferences
    val preferredAudioLanguage: String = "",
    val pauseOnHeadsetDisconnect: Boolean = true,
    val requireAudioFocus: Boolean = true,
    val showSystemVolumePanel: Boolean = true,
    val enableVolumeBoost: Boolean = false,

    // Subtitle Preferences
    val useSystemCaptionStyle: Boolean = false,
    val preferredSubtitleLanguage: String = "",
    val subtitleTextEncoding: String = "",
    val subtitleTextSize: Int = DEFAULT_SUBTITLE_TEXT_SIZE,
    // Size of the subtitles shown in the player, set from its subtitle menu.
    val subtitleScalePercent: Int = DEFAULT_SUBTITLE_SCALE_PERCENT,
    val subtitleBackground: Boolean = false,
    val subtitleFont: Font = Font.DEFAULT,
    val subtitleTextBold: Boolean = true,
    val applyEmbeddedStyles: Boolean = true,
    // Vertical distance from the default subtitle spot, as a fraction of the player height.
    val subtitleOffsetY: Float = 0f,

    // Skip intervals
    val skipIntervalsEnabled: Boolean = false,
    val skipIntervalsAsk: Boolean = false,
    val skipIntervals: List<SkipInterval> = emptyList(),
) {

    /** The intervals that are skipped during playback: none unless skipping is switched on. */
    val activeSkipIntervals: List<SkipInterval>
        get() = if (skipIntervalsEnabled) {
            skipIntervals.filter { it.enabled && it.isValid }
        } else {
            emptyList()
        }

    companion object {
        const val DEFAULT_SEEK_INCREMENT = 10
        const val DEFAULT_TOP_ZONE_SEEK_INCREMENT = 30
        const val MIN_TOP_ZONE_SEEK_INCREMENT = 1
        const val MAX_TOP_ZONE_SEEK_INCREMENT = 300
        const val MAX_SKIP_INTERVALS = 50
        const val DEFAULT_SEEK_SENSITIVITY = 0.50f
        const val DEFAULT_VOLUME_GESTURE_SENSITIVITY = 0.50f
        const val DEFAULT_BRIGHTNESS_GESTURE_SENSITIVITY = 0.50f
        const val DEFAULT_SUBTITLE_TEXT_SIZE = 20
        const val DEFAULT_SUBTITLE_SCALE_PERCENT = 100
        const val MIN_SUBTITLE_SCALE_PERCENT = 50
        const val MAX_SUBTITLE_SCALE_PERCENT = 200
        const val DEFAULT_CONTROLLER_AUTO_HIDE_TIMEOUT = 4
    }
}
