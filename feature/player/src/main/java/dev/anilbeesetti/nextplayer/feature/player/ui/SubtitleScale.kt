package dev.anilbeesetti.nextplayer.feature.player.ui

import android.graphics.Bitmap
import androidx.annotation.OptIn
import androidx.media3.common.text.Cue
import androidx.media3.common.util.UnstableApi

// Text starting in this part of the frame (from the top) counts as dialogue. Signs above stay as is.
private const val DIALOGUE_AREA_TOP = 0.6f

// Ignores the faint edges of shadows, which could join separate lines into one block.
private const val PAINTED_MIN_ALPHA = 16

/**
 * Resizes subtitles by [scale], where 1 leaves them unchanged.
 *
 * Text cues follow the text size of the subtitle view; only sizes set by the file are changed here.
 * libass draws everything on screen into one image, so only its lower part, where the dialogue is,
 * gets resized, keeping its bottom edge in place.
 */
@OptIn(UnstableApi::class)
internal fun List<Cue>.scaled(scale: Float): List<Cue> {
    if (scale == 1f) return this
    return flatMap { cue ->
        val image = cue.bitmap
        when {
            image != null -> cue.scaledImage(image, scale)
            cue.textSize != Cue.DIMEN_UNSET ->
                listOf(cue.buildUpon().setTextSize(cue.textSize * scale, cue.textSizeType).build())
            else -> listOf(cue)
        }
    }
}

@OptIn(UnstableApi::class)
private fun Cue.scaledImage(image: Bitmap, scale: Float): List<Cue> {
    // Only images placed by fractions of the frame, as libass and PGS ones are, can be resized.
    val placedByFractions = lineType == Cue.LINE_TYPE_FRACTION &&
        lineAnchor == Cue.ANCHOR_TYPE_START &&
        positionAnchor == Cue.ANCHOR_TYPE_START &&
        position != Cue.DIMEN_UNSET &&
        size != Cue.DIMEN_UNSET &&
        bitmapHeight != Cue.DIMEN_UNSET
    if (!placedByFractions) return listOf(this)

    // The first and last painted column of every row, or null for an empty row.
    val pixels = IntArray(image.width)
    val rows = Array(image.height) { y ->
        image.getPixels(pixels, 0, image.width, 0, y, image.width, 1)
        val first = pixels.indexOfFirst { it ushr 24 > PAINTED_MIN_ALPHA }
        if (first < 0) null else first..pixels.indexOfLast { it ushr 24 > PAINTED_MIN_ALPHA }
    }
    val dialogueTop = firstDialogueRow(
        painted = BooleanArray(rows.size) { rows[it] != null },
        top = line,
        height = bitmapHeight,
    ) ?: return listOf(this)

    val dialogueBottom = rows.indexOfLast { it != null } + 1
    val dialogue = rows.copyOfRange(dialogueTop, dialogueBottom).filterNotNull()
    val left = dialogue.minOf { it.first }
    val right = dialogue.maxOf { it.last } + 1

    val width = (right - left) * size / image.width
    val height = (dialogueBottom - dialogueTop) * bitmapHeight / image.height
    val center = position + left * size / image.width + width / 2
    val bottom = line + dialogueBottom * bitmapHeight / image.height
    // Do not enlarge a long line beyond the width of the frame.
    val factor = if (scale > 1f) minOf(scale, maxOf(1f, 1f / width)) else scale
    val newWidth = width * factor
    val newLeft = (center - newWidth / 2).coerceAtMost(1f - newWidth).coerceAtLeast(0f)

    val resized = buildUpon()
        .setBitmap(
            Bitmap.createBitmap(image, left, dialogueTop, right - left, dialogueBottom - dialogueTop),
        )
        .setPosition(newLeft)
        .setLine(bottom - height * factor, Cue.LINE_TYPE_FRACTION)
        .setSize(newWidth)
        .setBitmapHeight(height * factor)
        .build()
    if (rows.take(dialogueTop).all { it == null }) return listOf(resized)

    val signs = buildUpon()
        .setBitmap(Bitmap.createBitmap(image, 0, 0, image.width, dialogueTop))
        .setBitmapHeight(dialogueTop * bitmapHeight / image.height)
        .build()
    return listOf(signs, resized)
}

/**
 * The row where the dialogue starts: the first block of painted rows whose middle is in the lower
 * part of the frame. [top] and [height] place the image in the frame, as fractions of its height.
 */
internal fun firstDialogueRow(painted: BooleanArray, top: Float, height: Float): Int? {
    var row = 0
    while (row < painted.size) {
        if (!painted[row]) {
            row++
            continue
        }
        val start = row
        while (row < painted.size && painted[row]) row++
        val middle = top + (start + row) / 2f / painted.size * height
        if (middle >= DIALOGUE_AREA_TOP) return start
    }
    return null
}
