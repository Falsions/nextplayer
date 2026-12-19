package dev.anilbeesetti.nextplayer.feature.player.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
private const val SKIP_PROMPT_POLL_MS = 250L

/** Holds the position the "Skip" button would jump to, or `null` while there is nothing to skip. */
@Stable
class SkipPromptState {
    var targetMs: Long? by mutableStateOf<Long?>(null)
}

/**
 * Deals with the given [intervals] while the video plays.
 *
 * With [autoSkip] playback jumps over an interval by itself: player events react at once when
 * playback starts, resumes or is moved into an interval, and a timer fires exactly when playback
 * reaches the start of the next one. Without it nothing is skipped; instead [promptState] tells the
 * UI where the "Skip" button should jump to while playback is inside an interval.
 */
@Composable
fun SkipIntervalsEffect(
    player: Player,
    intervals: List<SkipInterval>,
    autoSkip: Boolean = true,
    promptState: SkipPromptState? = null,
) {
    DisposableEffect(promptState, intervals, autoSkip) {
        onDispose { promptState?.targetMs = null }
    }
    if (intervals.isEmpty()) return

    if (autoSkip) {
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
    } else {
        LaunchedEffect(player, intervals) {
            while (isActive) {
                promptState?.targetMs = player.skipDestination(intervals)
                delay(SKIP_PROMPT_POLL_MS)
            }
        }
    }
}

/** Where playback has to jump to leave the interval it is in, or `null` if it is in none. */
private fun Player.skipDestination(intervals: List<SkipInterval>): Long? {
    if (playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED) return null
    val position = currentPosition
    val target = resolveSkipTarget(position, intervals) ?: return null
    val mediaDuration = duration
    val destination = if (mediaDuration != C.TIME_UNSET) minOf(target, mediaDuration) else target
    // Nothing to do when the interval runs past the end and we are already there.
    return destination.takeIf { it > position }
}

/** Seeks past the interval the current position is in. Returns `true` if a seek was made. */
private fun Player.skipIfInside(intervals: List<SkipInterval>): Boolean {
    // Only skip when playback is wanted; scrubbing around while paused is left alone.
    if (!playWhenReady) return false
    val destination = skipDestination(intervals) ?: return false
    seekTo(destination)
    return true
}
