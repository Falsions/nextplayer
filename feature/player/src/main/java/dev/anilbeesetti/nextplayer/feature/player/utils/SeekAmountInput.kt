package dev.anilbeesetti.nextplayer.feature.player.utils

/**
 * Pure helpers behind the on-screen numeric keypad that lets the user type an exact
 * seek amount. The typed value is kept as a plain string of digits so that an empty
 * input (nothing typed yet) can be told apart from a typed number.
 */

/**
 * Appends [digit] to [current]. Leading zeros are dropped, and a digit that would push
 * the value above [maxValue] is ignored, so the input can never become out of range.
 */
internal fun appendSeekAmountDigit(current: String, digit: Int, maxValue: Int): String {
    require(digit in 0..9) { "digit must be in 0..9, was $digit" }
    val candidate = (current + digit).trimStart('0')
    if (candidate.isEmpty()) return ""
    val value = candidate.toIntOrNull() ?: return current
    return if (value > maxValue) current else candidate
}

/** Removes the last typed digit, if any. */
internal fun deleteLastSeekAmountDigit(current: String): String = current.dropLast(1)

/** Returns the typed amount, or `null` when the input is empty or outside [minValue]..[maxValue]. */
internal fun parseSeekAmount(input: String, minValue: Int, maxValue: Int): Int? =
    input.toIntOrNull()?.takeIf { it in minValue..maxValue }
