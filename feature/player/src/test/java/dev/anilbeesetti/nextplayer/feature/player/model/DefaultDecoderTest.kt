package dev.anilbeesetti.nextplayer.feature.player.model

import dev.anilbeesetti.nextplayer.core.model.DefaultDecoder
import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultDecoderTest {

    @Test
    fun onlyExplicitSettingsForceADecoderMode() {
        assertEquals(
            listOf(null, DecoderMode.HARDWARE, DecoderMode.HW_PLUS, DecoderMode.FFMPEG),
            DefaultDecoder.entries.map { it.forcedMode() },
        )
    }
}
