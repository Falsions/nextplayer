package dev.anilbeesetti.nextplayer.feature.player.service

import android.content.Context
import android.util.Log
import java.io.File

/**
 * Fonts that libass uses when a subtitle font or glyph is missing.
 *
 * nextlib asks libass for the "sans-serif" family, which no system font is guaranteed to provide, so
 * the bundled fonts carry that family name. Fonts attached to the video still take priority.
 */
internal object SubtitleFallbackFonts {
    private val names = listOf("subtitle_fallback_regular.ttf", "subtitle_fallback_bold.ttf")

    fun directory(context: Context): File? = runCatching {
        // Android clears the code cache on app updates, so updated fonts are copied again.
        val directory = File(context.codeCacheDir, "subtitle-fonts").apply { mkdirs() }
        names.forEach { name ->
            val target = File(directory, name)
            if (target.exists()) return@forEach
            val partial = File(context.codeCacheDir, "$name.part")
            context.assets.open(name).use { input -> partial.outputStream().use { input.copyTo(it) } }
            check(partial.renameTo(target))
        }
        directory
    }.onFailure { Log.w("SubtitleFallbackFonts", "Unable to prepare fallback fonts", it) }.getOrNull()
}
