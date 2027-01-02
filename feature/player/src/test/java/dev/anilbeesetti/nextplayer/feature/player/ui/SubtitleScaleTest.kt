package dev.anilbeesetti.nextplayer.feature.player.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SubtitleScaleTest {
    private fun rows(vararg painted: IntRange) = BooleanArray(100) { row -> painted.any { row in it } }

    @Test
    fun signAboveDialogueIsLeftOut() {
        assertEquals(80, firstDialogueRow(rows(0..10, 80..99), top = 0f, height = 1f))
    }

    @Test
    fun linesOfDialogueStayTogether() {
        assertEquals(70, firstDialogueRow(rows(70..80, 85..99), top = 0f, height = 1f))
    }

    @Test
    fun signsAloneAreNotDialogue() {
        assertNull(firstDialogueRow(rows(0..99), top = 0.1f, height = 0.2f))
    }
}
