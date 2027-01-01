package dev.anilbeesetti.nextplayer.feature.player.model

import dev.anilbeesetti.nextplayer.core.model.DefaultDecoder
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderMode as NextDecoderMode

/** Extraction and decoder preferences presented by Next Player. */
enum class DecoderMode {
    AUTO,
    HARDWARE,
    HW_PLUS,
    FFMPEG,
    ;

    val systemDecoderMode: NextDecoderMode
        get() = when (this) {
            AUTO -> NextDecoderMode.AUTO
            HARDWARE, HW_PLUS -> NextDecoderMode.SYSTEM
            FFMPEG -> NextDecoderMode.FFMPEG
        }
}

/** The mode to force on a newly opened item, or null to keep the automatic choice. */
internal fun DefaultDecoder.forcedMode(): DecoderMode? = when (this) {
    DefaultDecoder.AUTO -> null
    DefaultDecoder.HARDWARE -> DecoderMode.HARDWARE
    DefaultDecoder.HW_PLUS -> DecoderMode.HW_PLUS
    DefaultDecoder.SOFTWARE -> DecoderMode.FFMPEG
}

internal fun NextDecoderMode.playerMode(): DecoderMode = when (this) {
    NextDecoderMode.AUTO -> DecoderMode.AUTO
    NextDecoderMode.FFMPEG -> DecoderMode.FFMPEG
    else -> DecoderMode.HARDWARE
}
