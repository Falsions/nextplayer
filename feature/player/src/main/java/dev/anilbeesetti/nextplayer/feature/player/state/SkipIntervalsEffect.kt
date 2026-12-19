package dev.anilbeesetti.nextplayer.feature.player.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import dev.anilbeesetti.nextplayer.core.model.SkipInterval
import dev.anilbeesetti.nextplayer.feature.player.utils.millisUntilNextSkipStart
import dev.anilbeesetti.nextplayer.feature.player.utils.resolveSkipTarget
import dev.anilbeesetti.nextplayer.feature.player.utils.skipPollDelayMs
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private const val SKIP_SEEK_COOLDOWN_MS = 200L

/**
 * Jumps over the given [intervals] while the video is playing.
 *
 * Two mechanisms work together: player events react at once when playback starts, resumes or is
 * moved into an interval, and a timer fires exactly when playback reaches the start of the next
 * interval.
 */
@Composable
fun SkipIntervalsEffect(player: Player, intervals: List<SkipInterval>) {
    if (intervals.isEmpty()) return

    DisposableEffect(player, intervals) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                player.skipIfInside(intervals)
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                player.skipIfInside(intervals)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                player.skipIfInside(intervals)
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int,
            ) {
                player.skipIfInside(intervals)
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(player, intervals) {
        while (isActive) {
            val position = player.currentPosition
            val skipped = player.skipIfInside(intervals)
            delay(
                if (skipped) {
                    SKIP_SEEK_COOLDOWN_MS
                } else {
                    skipPollDelayMs(
                        untilNextStartMs = millisUntilNextSkipStart(position, intervals),
                        playbackSpeed = player.playbackParameters.speed,
                    )
                },
            )
        }
    }
}

/** Seeks past the interval the current position is in. Returns `true` if a seek was made. */
private fun Player.skipIfInside(intervals: List<SkipInterval>): Boolean {
    // Only skip when playback is wanted; scrubbing around while paused is left alone.
    if (!playWhenReady || playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED) {
        return false
    }
    val position = currentPosition
    val target = resolveSkipTarget(position, intervals) ?: return false
    val mediaDuration = duration
    val destination = if (mediaDuration != C.TIME_UNSET) minOf(target, mediaDuration) else target
    // Nothing to do when the interval runs past the end and we are already there.
    if (destination <= position) return false
    seekTo(destination)
    return true
}
