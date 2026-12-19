package dev.anilbeesetti.nextplayer.core.model

import kotlinx.serialization.Serializable

/**
 * A range of playback time that is skipped automatically.
 *
 * Positions are in milliseconds from the start of the video. A disabled interval stays in the
 * list but is ignored during playback.
 */
@Serializable
data class SkipInterval(
    val startMs: Long,
    val endMs: Long,
    val enabled: Boolean = true,
) {
    /** `true` when the interval starts at or after zero and ends after it begins. */
    val isValid: Boolean
        get() = startMs >= 0 && endMs > startMs

    val durationMs: Long
        get() = endMs - startMs
}
