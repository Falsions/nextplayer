package dev.anilbeesetti.nextplayer.feature.player.utils

import dev.anilbeesetti.nextplayer.core.model.SkipInterval
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SkipIntervalsTest {

    private val opening = SkipInterval(startMs = 0, endMs = 80_000)

    @Test
    fun positionInsideIntervalJumpsToItsEnd() {
        assertEquals(80_000L, resolveSkipTarget(0, listOf(opening)))
        assertEquals(80_000L, resolveSkipTarget(79_999, listOf(opening)))
    }

    @Test
    fun endIsExclusiveAndOutsideIsLeftAlone() {
        assertNull(resolveSkipTarget(80_000, listOf(opening)))
        assertNull(resolveSkipTarget(500_000, listOf(opening)))
    }

    @Test
    fun touchingAndOverlappingIntervalsAreFollowed() {
        val touching = listOf(SkipInterval(0, 10_000), SkipInterval(10_000, 25_000))
        assertEquals(25_000L, resolveSkipTarget(5_000, touching))
        val overlapping = listOf(SkipInterval(0, 30_000), SkipInterval(10_000, 20_000))
        assertEquals(30_000L, resolveSkipTarget(12_000, overlapping))
    }

    @Test
    fun nextStartAndPollDelay() {
        assertEquals(1_000L, millisUntilNextSkipStart(9_000, listOf(SkipInterval(10_000, 20_000))))
        assertNull(millisUntilNextSkipStart(15_000, listOf(SkipInterval(10_000, 20_000))))
        assertEquals(250L, skipPollDelayMs(null, 1f))
        assertEquals(15L, skipPollDelayMs(5, 1f))
        assertEquals(100L, skipPollDelayMs(200, 2f))
    }

    @Test
    fun listEditingKeepsOrderLimitAndUniqueness() {
        val late = SkipInterval(100_000, 110_000)
        val list = listOf(late).withInterval(opening, replacingIndex = null, maxCount = 50)
        assertEquals(listOf(opening, late), list)
        assertEquals(list, list.withInterval(opening, replacingIndex = null, maxCount = 50))
        assertEquals(1, listOf(late).withInterval(opening, replacingIndex = null, maxCount = 1).size)
        val replaced = list.withInterval(SkipInterval(1_000, 2_000), replacingIndex = 1, maxCount = 50)
        assertEquals(listOf(opening, SkipInterval(1_000, 2_000)), replaced.sortedBy { it.startMs }.reversed().reversed())
        assertEquals(false, list.withEnabled(0, false)[0].enabled)
        assertEquals(listOf(late), list.withoutIndex(0))
    }

    @Test
    fun timeDigitsAreTypedFromTheRight() {
        assertEquals("", appendSkipTimeDigit("", 0))
        assertEquals("120", appendSkipTimeDigit("12", 0))
        assertEquals("123456", appendSkipTimeDigit("123456", 7))
        assertEquals("13", deleteLastSkipTimeDigit("130"))
        assertEquals(90_000L, skipTimeDigitsToMillis("130"))
        assertEquals(630_000L, skipTimeDigitsToMillis("1030"))
        assertEquals(3_723_000L, skipTimeDigitsToMillis("10203"))
        assertNull(skipTimeDigitsToMillis("175"))
    }

    @Test
    fun timeDigitsRoundTripAndFormat() {
        assertEquals("130", millisToSkipTimeDigits(90_000))
        assertEquals("10203", millisToSkipTimeDigits(3_723_000))
        assertEquals("", millisToSkipTimeDigits(0))
        assertEquals("00:00", formatSkipTimeDigits(""))
        assertEquals("01:30", formatSkipTimeDigits("130"))
        assertEquals("1:02:03", formatSkipTimeDigits("10203"))
    }

    @Test
    fun markingStartsThenCompletesAndIgnoresMistakes() {
        assertEquals(SkipMarkResult.StartMarked(5_000), markSkipPosition(null, 5_000))
        assertEquals(SkipMarkResult.StartMarked(2_000), markSkipPosition(5_000, 2_000))
        assertEquals(SkipMarkResult.StartMarked(5_000), markSkipPosition(5_000, 5_500))
        assertEquals(
            SkipMarkResult.Completed(SkipInterval(5_000, 95_000)),
            markSkipPosition(5_000, 95_000),
        )
    }
}
