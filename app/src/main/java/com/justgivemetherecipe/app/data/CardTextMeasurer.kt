package com.justgivemetherecipe.app.data

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.justgivemetherecipe.app.model.RecipeFont
import java.text.BreakIterator

/** Measures card text. Sizes are in ems, so one measurement works at every text size. */
interface CardTextMeasurer {
    fun widthEm(text: String, font: RecipeFont, bold: Boolean): Float

    /** Ascent plus descent of the font. A line never takes less room than this. */
    fun naturalLineHeightEm(font: RecipeFont, bold: Boolean): Float
}

/** Rough widths for Compose previews and plain unit tests, where the real fonts can't be loaded. */
object ApproximateTextMeasurer : CardTextMeasurer {
    override fun widthEm(text: String, font: RecipeFont, bold: Boolean): Float {
        var width = 0f
        for (c in text) {
            width += when {
                c in "iIjl.,;:'|!()[] " -> 0.34f
                c in "mwMW" || c.code > 0x2E80 -> 1.0f
                c.isUpperCase() -> 0.74f
                else -> 0.57f
            }
        }
        return width * font.widthFactor * if (bold) 1.05f else 1f
    }

    override fun naturalLineHeightEm(font: RecipeFont, bold: Boolean): Float = 1.3f
}

/** Measures with the bundled fonts, so page breaks match what the screen and the printer draw. */
class AndroidCardTextMeasurer(private val context: Context) : CardTextMeasurer {

    private data class FontKey(val font: RecipeFont, val bold: Boolean)

    private class MeasuredFont(val paint: TextPaint) {
        val widths = HashMap<String, Float>()
        val naturalLineHeightEm = paint.fontMetrics.let { (it.descent - it.ascent) / MEASURE_SIZE }
    }

    private val fonts = HashMap<FontKey, MeasuredFont>()

    override fun widthEm(text: String, font: RecipeFont, bold: Boolean): Float {
        val measured = measuredFont(font, bold)
        if (measured.widths.size > MAX_CACHED_WORDS) measured.widths.clear()
        return measured.widths.getOrPut(text) { measured.paint.measureText(text) / MEASURE_SIZE }
    }

    override fun naturalLineHeightEm(font: RecipeFont, bold: Boolean): Float =
        measuredFont(font, bold).naturalLineHeightEm

    private fun measuredFont(font: RecipeFont, bold: Boolean): MeasuredFont =
        fonts.getOrPut(FontKey(font, bold)) {
            val regular = runCatching { ResourcesCompat.getFont(context, font.fontResId) }.getOrNull()
                ?: Typeface.SERIF
            MeasuredFont(
                TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.LINEAR_TEXT_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                    textSize = MEASURE_SIZE
                    typeface = if (bold) Typeface.create(regular, Typeface.BOLD) else regular
                }
            )
        }

    private companion object {
        const val MEASURE_SIZE = 200f
        const val MAX_CACHED_WORDS = 5000
    }
}

/** Wraps text the way Android does: greedily at spaces, and inside a word only if it is wider than a line. */
internal object LineWrapper {

    /** Returns the offset just past the end of each line. The last value is always `text.length`. */
    fun lineEnds(text: String, maxWidthEm: Float, widthEm: (String) -> Float): List<Int> {
        val ends = mutableListOf<Int>()
        val spaceEm = widthEm(" ")
        var lineWidth = 0f
        var lineHasText = false
        var pos = 0
        while (pos < text.length) {
            val c = text[pos]
            if (c == '\n') {
                pos++
                ends.add(pos)
                lineWidth = 0f
                lineHasText = false
                continue
            }
            if (isBreakingSpace(c)) {
                // Spaces at the end of a line hang past the edge, as they do on Android.
                lineWidth += spaceEm
                pos++
                continue
            }
            var wordEnd = pos
            while (wordEnd < text.length && text[wordEnd] != '\n' && !isBreakingSpace(text[wordEnd])) wordEnd++
            val word = text.substring(pos, wordEnd)
            val wordWidth = widthEm(word)
            if (lineHasText && lineWidth + wordWidth > maxWidthEm) {
                ends.add(pos)
                lineWidth = 0f
            }
            if (wordWidth <= maxWidthEm) {
                lineWidth += wordWidth
            } else {
                val graphemes = BreakIterator.getCharacterInstance().apply { setText(word) }
                var from = graphemes.first()
                var to = graphemes.next()
                while (to != BreakIterator.DONE) {
                    val w = widthEm(word.substring(from, to))
                    if (lineWidth + w > maxWidthEm && lineWidth > 0f) {
                        ends.add(pos + from)
                        lineWidth = 0f
                    }
                    lineWidth += w
                    from = to
                    to = graphemes.next()
                }
            }
            lineHasText = true
            pos = wordEnd
        }
        if (ends.lastOrNull() != text.length || text.isEmpty()) ends.add(text.length)
        return ends
    }

    private fun isBreakingSpace(c: Char): Boolean =
        c.isWhitespace() && c != '\u00A0' && c != '\u202F' && c != '\u2007'
}
