package dev.anilbeesetti.nextplayer.settings.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.anilbeesetti.nextplayer.core.model.DefaultDecoder
import dev.anilbeesetti.nextplayer.core.ui.R

@Composable
fun DefaultDecoder.name(): String = stringResource(
    when (this) {
        DefaultDecoder.AUTO -> R.string.decoder_mode_auto
        DefaultDecoder.HARDWARE -> R.string.decoder_mode_hardware
        DefaultDecoder.HW_PLUS -> R.string.decoder_mode_hardware_plus
        DefaultDecoder.SOFTWARE -> R.string.decoder_mode_app_software
    },
)
