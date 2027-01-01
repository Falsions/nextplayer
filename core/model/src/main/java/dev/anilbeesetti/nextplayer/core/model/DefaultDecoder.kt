package dev.anilbeesetti.nextplayer.core.model

import kotlinx.serialization.Serializable

/** The decoder a video starts with. [AUTO] leaves the choice to the player. */
@Serializable
enum class DefaultDecoder {
    AUTO,
    HARDWARE,

    /** Video only: FFmpeg container reader with system decoders. */
    HW_PLUS,
    SOFTWARE,
}
