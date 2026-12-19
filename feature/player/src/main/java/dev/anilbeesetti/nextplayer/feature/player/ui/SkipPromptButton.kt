package dev.anilbeesetti.nextplayer.feature.player.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons

/**
 * "Skip" button shown above the controls while playback is inside a skip interval and the user
 * chose to be asked instead of skipping automatically. [targetMs] is where a tap jumps to.
 */
@Composable
internal fun BoxScope.SkipPromptButton(
    targetMs: Long?,
    onSkip: (Long) -> Unit,
) {
    if (targetMs == null) return
    Button(
        onClick = { onSkip(targetMs) },
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .navigationBarsPadding()
            .padding(end = 24.dp, bottom = 112.dp)
            .tvFocusRing(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Black.copy(alpha = 0.7f),
            contentColor = Color.White,
        ),
    ) {
        Icon(
            imageVector = NextIcons.SkipNext,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.skip_prompt_button))
    }
}
