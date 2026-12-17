package dev.anilbeesetti.nextplayer.feature.player.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SeekAmountInputTest {

    @Test
    fun digitsAreAppendedInOrder() {
        var input = ""
        input = appendSeekAmountDigit(input, 1, maxValue = 300)
        input = appendSeekAmountDigit(input, 3, maxValue = 300)
        input = appendSeekAmountDigit(input, 0, maxValue = 300)
        assertEquals("130", input)
    }

    @Test
    fun leadingZerosAreIgnored() {
        assertEquals("", appendSeekAmountDigit("", 0, maxValue = 300))
        assertEquals("5", appendSeekAmountDigit("", 5, maxValue = 300))
    }

    @Test
    fun digitThatExceedsTheMaximumIsIgnored() {
        assertEquals("300", appendSeekAmountDigit("30", 0, maxValue = 300))
        assertEquals("30", appendSeekAmountDigit("30", 1, maxValue = 300))
        assertEquals("99", appendSeekAmountDigit("99", 9, maxValue = 300))
    }

    @Test
    fun backspaceRemovesLastDigitAndIsSafeOnEmptyInput() {
        assertEquals("13", deleteLastSeekAmountDigit("130"))
        assertEquals("", deleteLastSeekAmountDigit(""))
    }

    @Test
    fun parseReturnsNullWhenEmptyOrOutOfRange() {
        assertNull(parseSeekAmount("", minValue = 1, maxValue = 300))
        assertNull(parseSeekAmount("0", minValue = 1, maxValue = 300))
        assertNull(parseSeekAmount("301", minValue = 1, maxValue = 300))
        assertEquals(130, parseSeekAmount("130", minValue = 1, maxValue = 300))
    }
}
