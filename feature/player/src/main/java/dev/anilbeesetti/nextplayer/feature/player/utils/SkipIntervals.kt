package dev.anilbeesetti.nextplayer.feature.player.utils

import dev.anilbeesetti.nextplayer.core.model.SkipInterval

private const val SKIP_MIN_POLL_MS = 15L
private const val SKIP_MAX_POLL_MS = 250L

/** Number of digits in the time entered in the interval editor: HHMMSS. */
internal const val SKIP_TIME_MAX_DIGITS = 6

// ---------------------------------------------------------------------------------------------
// Playback
// ---------------------------------------------------------------------------------------------

/**
 * If [positionMs] lies inside one of [intervals], returns the position playback has to jump to.
 *
 * Intervals that touch or overlap are followed, so the result is never inside another interval.
 * Returns `null` when nothing has to be skipped.
 */
internal fun resolveSkipTarget(positionMs: Long, intervals: List<SkipInterval>): Long? {
    var target = positionMs
    var hops = 0
    // Every hop moves strictly forward, so the loop always ends; the bound only guards bad input.
    while (hops <= intervals.size) {
        val end = intervals
            .filter { target >= it.startMs && target < it.endMs }
            .maxOfOrNull { it.endMs }
            ?: break
        target = end
        hops++
    }
    return target.takeIf { it > positionMs }
}

/** Milliseconds of media time left until the next interval begins, or `null` if none is ahead. */
internal fun millisUntilNextSkipStart(positionMs: Long, intervals: List<SkipInterval>): Long? =
    intervals
        .filter { it.startMs > positionMs }
        .minOfOrNull { it.startMs }
        ?.let { it - positionMs }

/**
 * How long to wait before checking the position again. The check is scheduled so that it happens
 * right when the next interval begins, but never less often than every [SKIP_MAX_POLL_MS].
 */
internal fun skipPollDelayMs(untilNextStartMs: Long?, playbackSpeed: Float): Long {
    if (untilNextStartMs == null) return SKIP_MAX_POLL_MS
    val speed = if (playbackSpeed > 0f) playbackSpeed else 1f
    return (untilNextStartMs / speed).toLong().coerceIn(SKIP_MIN_POLL_MS, SKIP_MAX_POLL_MS)
}

// ---------------------------------------------------------------------------------------------
// Editing the list
// ---------------------------------------------------------------------------------------------

private val skipIntervalOrder = compareBy<SkipInterval>({ it.startMs }, { it.endMs })

/**
 * Returns the list with [interval] added, or put in place of the item at [replacingIndex].
 * The result is sorted by time and free of exact duplicates. Nothing is added beyond [maxCount].
 */
internal fun List<SkipInterval>.withInterval(
    interval: SkipInterval,
    replacingIndex: Int?,
    maxCount: Int,
): List<SkipInterval> {
    val updated = toMutableList()
    if (replacingIndex != null && replacingIndex in updated.indices) {
        updated[replacingIndex] = interval
    } else if (updated.size < maxCount) {
        updated.add(interval)
    }
    return updated.sortedWith(skipIntervalOrder).distinct()
}

internal fun List<SkipInterval>.withEnabled(index: Int, enabled: Boolean): List<SkipInterval> =
    mapIndexed { i, item -> if (i == index) item.copy(enabled = enabled) else item }

internal fun List<SkipInterval>.withoutIndex(index: Int): List<SkipInterval> =
    filterIndexed { i, _ -> i != index }

// ---------------------------------------------------------------------------------------------
// Time entry for the interval editor
//
// The time is typed like on a phone dialer: digits fill the field from the right, so typing
// 1, 3, 0 gives 01:30 and typing 1, 0, 3, 0 gives 10:30. Six digits reach HH:MM:SS.
// ---------------------------------------------------------------------------------------------

/** Adds [digit] to the typed [current] digits. Extra digits beyond [SKIP_TIME_MAX_DIGITS] are ignored. */
internal fun appendSkipTimeDigit(current: String, digit: Int): String {
    require(digit in 0..9) { "digit must be in 0..9, was $digit" }
    if (current.length >= SKIP_TIME_MAX_DIGITS) return current
    return (current + digit).trimStart('0')
}

/** Removes the last typed digit, if any. */
internal fun deleteLastSkipTimeDigit(current: String): String = current.dropLast(1)

/**
 * Converts typed [digits] to milliseconds, or returns `null` when the minutes or the seconds
 * are 60 or more.
 */
internal fun skipTimeDigitsToMillis(digits: String): Long? {
    val padded = digits.takeLast(SKIP_TIME_MAX_DIGITS).padStart(SKIP_TIME_MAX_DIGITS, '0')
    val hours = padded.substring(0, 2).toLong()
    val minutes = padded.substring(2, 4).toLong()
    val seconds = padded.substring(4, 6).toLong()
    if (minutes >= 60 || seconds >= 60) return null
    return ((hours * 60 + minutes) * 60 + seconds) * 1000
}

/** The digits that, typed in order, give [millis] rounded down to whole seconds. */
internal fun millisToSkipTimeDigits(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val hours = (totalSeconds / 3600).coerceAtMost(99)
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return (hours * 10_000 + minutes * 100 + seconds).toString().trimStart('0')
}

/** Shows typed [digits] as `MM:SS`, or `H:MM:SS` once there are hours. */
internal fun formatSkipTimeDigits(digits: String): String {
    val padded = digits.takeLast(SKIP_TIME_MAX_DIGITS).padStart(SKIP_TIME_MAX_DIGITS, '0')
    val hours = padded.substring(0, 2).toInt()
    val minutes = padded.substring(2, 4)
    val seconds = padded.substring(4, 6)
    return if (hours > 0) "$hours:$minutes:$seconds" else "$minutes:$seconds"
}

// ---------------------------------------------------------------------------------------------
// One-tap marking: first tap marks the start, the second tap the end
// ---------------------------------------------------------------------------------------------

private const val MIN_MARKED_INTERVAL_MS = 1_000L

internal sealed interface SkipMarkResult {
    /** The start is (still) marked at [startMs]; the next tap will mark the end. */
    data class StartMarked(val startMs: Long) : SkipMarkResult

    /** Both ends are marked and the finished [interval] can be saved. */
    data class Completed(val interval: SkipInterval) : SkipMarkResult
}

/**
 * Handles a tap on the mark button at [positionMs]. A tap before the marked start (the user went
 * back) begins a new mark there, and a tap less than a second after the start is ignored, so an
 * accidental double tap can never save an empty interval.
 */
internal fun markSkipPosition(pendingStartMs: Long?, positionMs: Long): SkipMarkResult = when {
    pendingStartMs == null || positionMs < pendingStartMs -> SkipMarkResult.StartMarked(positionMs)
    positionMs - pendingStartMs < MIN_MARKED_INTERVAL_MS -> SkipMarkResult.StartMarked(pendingStartMs)
    else -> SkipMarkResult.Completed(SkipInterval(startMs = pendingStartMs, endMs = positionMs))
}
