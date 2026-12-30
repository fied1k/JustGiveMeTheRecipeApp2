package com.justgivemetherecipe.app.data

import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.CardHeaderDecoration
import com.justgivemetherecipe.app.model.CardPage
import com.justgivemetherecipe.app.model.PaginatedCardResult
import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeStepItem
import com.justgivemetherecipe.app.model.RecipeTheme
import java.util.Locale
import kotlin.math.max

/**
 * Computes layout typography and multi-card pagination matching extension v1.3.0:
 * - Phone view: continuous single column at 16 pt.
 * - Index cards (3×5, 4×6, 5×7): fixed font size and exact landscape size; overflow auto-splits onto Card 2 of N.
 * - 8½×11 page: auto-fits 20 pt down to 9.5 pt, falling back to multi-page at 11 pt.
 * - Red Gingham and Blue Enamel deduct header decoration vertical space from usable page height.
 *
 * A step, ingredient or note that fits on no single card is split, and the rest starts the next card with "(cont.)".
 * RecipeCardView and RecipePrintAdapter draw from the same page list, so [CardLayout] allows for whichever
 * of the two needs more room.
 */
object CardPaginator {

    fun paginate(
        recipe: RecipeData,
        format: CardFormat,
        font: RecipeFont,
        theme: RecipeTheme = RecipeTheme.SOFT_OAT,
        measurer: CardTextMeasurer = ApproximateTextMeasurer
    ): PaginatedCardResult {
        if (format == CardFormat.PHONE_COOK) {
            val page = buildSingleCardPage(recipe, isSingleCol = true)
            return PaginatedCardResult(
                pages = listOf(page),
                fontSizePt = 16f,
                lineHeightMultiplier = 1.50f,
                itemGapDp = 6f,
                readoutText = "16 pt • Phone view"
            )
        }

        if (format == CardFormat.US_LETTER) {
            var chosenSize: Float? = null
            var s = format.maxFsPt
            while (s >= format.minFsPt - 0.01f) {
                if (CardLayout(format, font, theme, s, measurer).fitsOnOneCard(recipe)) {
                    chosenSize = s
                    break
                }
                s = ((s - 0.5f) * 10f).toInt() / 10f
            }

            if (chosenSize != null) {
                val lineH = computeLineHeight(format, chosenSize)
                val gapDp = computeItemGap(format, chosenSize)
                return PaginatedCardResult(
                    pages = listOf(buildSingleCardPage(recipe, isSingleCol = false)),
                    fontSizePt = chosenSize,
                    lineHeightMultiplier = lineH,
                    itemGapDp = gapDp,
                    readoutText = "${formatPt(chosenSize)} pt • 1 page"
                )
            }

            val multiFs = format.multiFsPt
            val lineH = computeLineHeight(format, multiFs)
            val gapDp = computeItemGap(format, multiFs)
            val splitPages = buildPaginatedCards(recipe, CardLayout(format, font, theme, multiFs, measurer))
            val unit = if (splitPages.size == 1) "page" else "pages"
            return PaginatedCardResult(
                pages = splitPages,
                fontSizePt = multiFs,
                lineHeightMultiplier = lineH,
                itemGapDp = gapDp,
                readoutText = "${formatPt(multiFs)} pt • ${splitPages.size} $unit"
            )
        }

        // Fixed index cards (3×5, 4×6, 5×7): never shrink text; auto-split across exact-size landscape cards.
        val fixedFs = format.maxFsPt
        val lineH = computeLineHeight(format, fixedFs)
        val gapDp = computeItemGap(format, fixedFs)
        val layout = CardLayout(format, font, theme, fixedFs, measurer)

        val pages = if (layout.fitsOnOneCard(recipe)) {
            listOf(buildSingleCardPage(recipe, isSingleCol = false))
        } else {
            buildPaginatedCards(recipe, layout)
        }

        val unit = if (pages.size == 1) "card" else "cards"
        return PaginatedCardResult(
            pages = pages,
            fontSizePt = fixedFs,
            lineHeightMultiplier = lineH,
            itemGapDp = gapDp,
            readoutText = "${formatPt(fixedFs)} pt • ${pages.size} $unit"
        )
    }

    private fun buildSingleCardPage(recipe: RecipeData, isSingleCol: Boolean): CardPage {
        return CardPage(
            pageIndex = 1,
            totalPages = 1,
            title = recipe.displayTitle,
            metaText = recipe.metaLine,
            isSingleColumn = isSingleCol,
            ingredientsHeading = "Ingredients",
            ingredients = recipe.ingredientList,
            stepsHeading = "Instructions",
            steps = recipe.parsedSteps,
            notesFooter = recipe.notes.trim().takeIf { it.isNotEmpty() }
        )
    }

    private class MutableCard(val title: String, val metaText: String, val bodyHeightPt: Float, var isSingleCol: Boolean) {
        val ingredients = mutableListOf<String>()
        val steps = mutableListOf<RecipeStepItem>()
        val notesSectionItems = mutableListOf<String>()
        var ingredientsHeading = INGREDIENTS
        var stepsHeading = INSTRUCTIONS
        var notesHeading = NOTES
        var notesFooter: String? = null
    }

    private fun buildPaginatedCards(recipe: RecipeData, layout: CardLayout): List<CardPage> {
        // A title or times line that would crowd out the recipe is shortened, and its full text goes in the notes.
        val overflowNotes = mutableListOf<String>()
        val title = layout.shorten(recipe.displayTitle, layout.title, layout.headerWidthPt)
        if (title != recipe.displayTitle) overflowNotes += recipe.displayTitle
        val metaText = layout.shorten(recipe.metaLine, layout.meta, layout.headerWidthPt)
        if (metaText != recipe.metaLine) overflowNotes += recipe.metaLine
        val contTitle = layout.shorten(recipe.displayTitle, layout.title, layout.headerWidthPt, suffix = " (cont.)")
        val contBodyPt = layout.bodyHeightPt(contTitle, "")

        val hasIngredients = recipe.ingredientList.isNotEmpty()
        val cards = mutableListOf(
            MutableCard(title, metaText, layout.bodyHeightPt(title, metaText), isSingleCol = !hasIngredients)
        )
        fun addCard(isSingleCol: Boolean): MutableCard =
            MutableCard(contTitle, "", contBodyPt, isSingleCol).also { cards.add(it) }

        placeIngredients(recipe.ingredientList, layout, cards.first(), contBodyPt) { addCard(isSingleCol = false) }
        cards.forEach { if (it.ingredients.isEmpty()) it.isSingleCol = true }
        placeSteps(recipe.parsedSteps, layout, cards, contBodyPt) { addCard(isSingleCol = true) }
        // Collapse any card left with only one section to single column.
        cards.forEach { if (it.steps.isEmpty()) it.isSingleCol = true }

        val noteText = (overflowNotes + recipe.notes.trim()).filter { it.isNotEmpty() }.joinToString("\n")
        if (noteText.isNotEmpty()) {
            val last = cards.last()
            if (layout.bodyUsedPt(last) + layout.footerHeightPt(noteText) <= last.bodyHeightPt) {
                last.notesFooter = noteText
            } else {
                placeNotes(noteText, layout) { addCard(isSingleCol = true) }
            }
        }

        return cards.mapIndexed { idx, c ->
            CardPage(
                pageIndex = idx + 1,
                totalPages = cards.size,
                title = c.title,
                metaText = c.metaText,
                isSingleColumn = c.isSingleCol,
                ingredientsHeading = c.ingredientsHeading.takeIf { c.ingredients.isNotEmpty() },
                ingredients = c.ingredients.toList(),
                stepsHeading = c.stepsHeading.takeIf { c.steps.isNotEmpty() },
                steps = c.steps.toList(),
                notesFooter = c.notesFooter,
                notesHeading = c.notesHeading.takeIf { c.notesSectionItems.isNotEmpty() },
                notesSectionItems = c.notesSectionItems.toList()
            )
        }
    }

    private fun placeIngredients(
        ingredients: List<String>,
        layout: CardLayout,
        firstCard: MutableCard,
        contBodyPt: Float,
        addCard: () -> MutableCard
    ) {
        val queue = ArrayDeque(ingredients)
        var card = firstCard
        fun nextCard() {
            card = addCard().apply { ingredientsHeading = "$INGREDIENTS (cont.)" }
        }
        while (queue.isNotEmpty()) {
            val item = queue.removeFirst()
            val width = layout.bulletTextWidthPt(layout.leftWidthPt)
            val roomPt = card.bodyHeightPt - layout.ingredientsHeightPt(card)
            if (layout.itemHeightPt(item, width) <= roomPt) {
                card.ingredients.add(item)
                continue
            }
            val isFresh = card.ingredients.isEmpty()
            val freshRoomPt = contBodyPt - layout.headingHeightPt("$INGREDIENTS (cont.)", layout.leftWidthPt)
            val lines = layout.bodyLinesThatFit(roomPt)
            if (isFresh || (lines >= MIN_SPLIT_LINES && layout.itemHeightPt(item, width) > freshRoomPt)) {
                val (head, rest) = layout.split(item, layout.body, width, lines)
                card.ingredients.add(head)
                if (rest != null) queue.addFirst(rest)
            } else {
                queue.addFirst(item)
            }
            if (queue.isNotEmpty()) nextCard()
        }
    }

    private fun placeSteps(
        steps: List<RecipeStepItem>,
        layout: CardLayout,
        cards: List<MutableCard>,
        contBodyPt: Float,
        addCard: () -> MutableCard
    ) {
        val queue = ArrayDeque(steps)
        var index = 0
        var hasStartedSteps = false
        while (queue.isNotEmpty()) {
            val card = if (index < cards.size) cards[index] else addCard()
            if (card.steps.isEmpty()) {
                card.stepsHeading = if (hasStartedSteps) "$INSTRUCTIONS (cont.)" else INSTRUCTIONS
            }
            val columnPt = layout.stepsColumnPt(card)
            val roomPt = card.bodyHeightPt - layout.stepsHeightPt(card)
            val isFresh = card.steps.isEmpty() && card.ingredients.isEmpty()

            // A subhead stays with the start of the step under it, unless even an empty card can't hold both.
            val neededPt = if (isFresh) {
                layout.stepHeightPt(queue.first(), columnPt)
            } else {
                heightWithFollowingStepPt(queue, layout, columnPt)
            }
            if (neededPt <= roomPt) {
                card.steps.add(queue.removeFirst())
                hasStartedSteps = true
                continue
            }

            val item = queue.removeFirst()
            val next = cards.getOrNull(index + 1)
            val nextColumnPt = next?.let { layout.stepsColumnPt(it) } ?: layout.contentWidthPt
            val nextRoomPt = contBodyPt - layout.headingHeightPt("$INSTRUCTIONS (cont.)", nextColumnPt)
            val fitsOnNext = layout.stepHeightPt(item, nextColumnPt) <= nextRoomPt
            val lines = layout.bodyLinesThatFit(roomPt)
            val isStep = item is RecipeStepItem.NumberedStep
            val isUnderSubhead = card.steps.lastOrNull() is RecipeStepItem.Subhead
            if (isFresh || (isStep && lines >= MIN_SPLIT_LINES && (isUnderSubhead || !fitsOnNext))) {
                val (head, rest) = layout.splitStep(item, columnPt, lines)
                card.steps.add(head)
                hasStartedSteps = true
                if (rest != null) queue.addFirst(rest)
            } else {
                queue.addFirst(item)
            }
            index++
        }
    }

    private fun heightWithFollowingStepPt(queue: List<RecipeStepItem>, layout: CardLayout, columnPt: Float): Float {
        var height = 0f
        for (item in queue) {
            val itemHeight = layout.stepHeightPt(item, columnPt)
            if (item is RecipeStepItem.Subhead) {
                height += itemHeight
            } else {
                return height + if (height == 0f) itemHeight else minOf(itemHeight, layout.bodyLinesHeightPt(MIN_SPLIT_LINES))
            }
        }
        return height
    }

    private fun placeNotes(noteText: String, layout: CardLayout, addCard: () -> MutableCard) {
        var remaining: String? = noteText
        var heading = NOTES
        while (remaining != null) {
            val card = addCard().apply { notesHeading = heading }
            val roomPt = card.bodyHeightPt - layout.headingHeightPt(heading, layout.contentWidthPt)
            val width = layout.bulletTextWidthPt(layout.contentWidthPt)
            val (head, rest) = layout.split(remaining, layout.body, width, layout.bodyLinesThatFit(roomPt))
            card.notesSectionItems.add(head)
            remaining = rest
            heading = "$NOTES (cont.)"
        }
    }

    /** Text size, line height and weight of one kind of card text. */
    private class TextRole(val sizePt: Float, val lineHeight: Float, val bold: Boolean)

    /**
     * Room available on one card, in points. The screen and the printer use slightly different margins and
     * spacing, so each value here is the larger of the two.
     */
    private class CardLayout(
        private val format: CardFormat,
        private val font: RecipeFont,
        private val theme: RecipeTheme,
        fontSizePt: Float,
        private val measurer: CardTextMeasurer
    ) {
        val title = TextRole(fontSizePt * 1.40f, 1.15f, bold = true)
        val meta = TextRole(fontSizePt * 0.84f, 1.26f, bold = false)
        val body = TextRole(fontSizePt * 0.96f, computeLineHeight(format, fontSizePt), bold = false)
        private val subhead = TextRole(body.sizePt, body.lineHeight, bold = true)
        private val heading = TextRole(fontSizePt * 0.85f, SECTION_LINE_HEIGHT, bold = true)
        private val badge = TextRole(fontSizePt * 0.78f, 1.2f, bold = true)
        private val footer = TextRole(fontSizePt * 0.82f, 1.32f, bold = false)
        private val gapPt = computeItemGap(format, fontSizePt)

        private val marginVPt = max(padVInches(format) * 36f, printMarginVPt(format))
        val contentWidthPt = format.widthInches * 72f - 2f * max(padHInches(format) * 36f, printMarginHPt(format))
        val leftWidthPt = (contentWidthPt - colGapPt(format)) * format.leftColFraction
        private val rightWidthPt = (contentWidthPt - colGapPt(format)) * (1f - format.leftColFraction)

        /** Leaves room for the "Card 1 of 2" badge beside the title. */
        val headerWidthPt = contentWidthPt - textWidthPt("Card 88 of 88", badge) - 11f

        private fun textWidthPt(text: String, role: TextRole): Float =
            measurer.widthEm(text, font, role.bold) * role.sizePt

        private fun lineEnds(text: String, role: TextRole, widthPt: Float): List<Int> =
            LineWrapper.lineEnds(text, widthPt * WIDTH_SAFETY / role.sizePt) { measurer.widthEm(it, font, role.bold) }

        private fun linesHeightPt(lines: Int, role: TextRole): Float =
            ((lines - 1) * role.lineHeight + max(role.lineHeight, measurer.naturalLineHeightEm(font, role.bold))) * role.sizePt

        private fun textHeightPt(text: String, role: TextRole, widthPt: Float): Float =
            linesHeightPt(lineEnds(text, role, widthPt).size, role)

        /** Height between the header and the bottom margin. */
        fun bodyHeightPt(titleText: String, metaText: String, widthPt: Float = headerWidthPt): Float {
            val textPt = textHeightPt(titleText, title, widthPt) +
                if (metaText.isEmpty()) 0f else textHeightPt(metaText, meta, widthPt) + 3f
            val spacingPt = when (theme.headerDecoration) {
                CardHeaderDecoration.NONE -> marginVPt + 13f
                CardHeaderDecoration.FULL_BLEED_HEADER_BAND -> marginVPt * 0.8f + 20f
                CardHeaderDecoration.TOP_GINGHAM_STRIP ->
                    ginghamStripHeightPt(format) + 0.5f + max(7f, printMarginVPt(format) * 0.75f) + 13f
            }
            return format.heightInches * 72f - spacingPt - textPt - marginVPt - 1f
        }

        fun headingHeightPt(text: String, columnPt: Float): Float {
            // Headings are drawn in capitals with a little letter spacing.
            val spacedWidthPt = columnPt / (1f + 0.06f / 0.6f)
            return textHeightPt(text.uppercase(), heading, spacedWidthPt) + 9f
        }

        fun bulletTextWidthPt(columnPt: Float): Float =
            columnPt - max(textWidthPt("•", body) + 5f, body.sizePt * PRINT_BULLET_INDENT_EM)

        private fun stepTextWidthPt(number: Int, columnPt: Float): Float =
            columnPt - max(max(16f, body.sizePt * PRINT_NUMBER_INDENT_EM), textWidthPt("$number.", subhead) + 3.5f)

        fun itemHeightPt(text: String, widthPt: Float): Float = textHeightPt(text, body, widthPt) + gapPt

        fun stepHeightPt(item: RecipeStepItem, columnPt: Float): Float = when (item) {
            is RecipeStepItem.Subhead -> textHeightPt(item.title, subhead, columnPt) + gapPt + 2.5f
            is RecipeStepItem.NumberedStep -> itemHeightPt(item.text, stepTextWidthPt(item.number, columnPt))
        }

        fun stepsColumnPt(card: MutableCard): Float = if (card.isSingleCol) contentWidthPt else rightWidthPt

        fun ingredientsHeightPt(card: MutableCard): Float {
            val width = bulletTextWidthPt(leftWidthPt)
            return headingHeightPt(card.ingredientsHeading, leftWidthPt) +
                card.ingredients.fold(0f) { sum, item -> sum + itemHeightPt(item, width) }
        }

        fun stepsHeightPt(card: MutableCard): Float = stepsHeightPt(card.stepsHeading, card.steps, stepsColumnPt(card))

        private fun stepsHeightPt(headingText: String, steps: List<RecipeStepItem>, columnPt: Float): Float =
            headingHeightPt(headingText, columnPt) + steps.fold(0f) { sum, item -> sum + stepHeightPt(item, columnPt) }

        fun bodyUsedPt(card: MutableCard): Float = max(
            if (card.ingredients.isEmpty()) 0f else ingredientsHeightPt(card),
            if (card.steps.isEmpty()) 0f else stepsHeightPt(card)
        )

        fun footerHeightPt(text: String): Float = textHeightPt(text, footer, contentWidthPt) + 14f

        fun bodyLinesHeightPt(lines: Int): Float = linesHeightPt(lines, body) + gapPt

        /** Lines of body text that fit in [heightPt], counting at least one so that every card makes progress. */
        fun bodyLinesThatFit(heightPt: Float): Int {
            var lines = 1
            while (bodyLinesHeightPt(lines + 1) <= heightPt) lines++
            return lines
        }

        fun fitsOnOneCard(recipe: RecipeData): Boolean {
            val ingredientWidth = bulletTextWidthPt(leftWidthPt)
            val leftPt = headingHeightPt(INGREDIENTS, leftWidthPt) +
                recipe.ingredientList.fold(0f) { sum, item -> sum + itemHeightPt(item, ingredientWidth) }
            val rightPt = stepsHeightPt(INSTRUCTIONS, recipe.parsedSteps, rightWidthPt)
            val notes = recipe.notes.trim()
            val footerPt = if (notes.isEmpty()) 0f else footerHeightPt(notes)
            return max(leftPt, rightPt) + footerPt <= bodyHeightPt(recipe.displayTitle, recipe.metaLine, contentWidthPt)
        }

        /** Cuts [text] so it fits in [maxLines], at a sentence end when one is close enough. */
        fun split(text: String, role: TextRole, widthPt: Float, maxLines: Int): Pair<String, String?> {
            val ends = lineEnds(text, role, widthPt)
            if (ends.size <= maxLines) return text to null
            // Don't leave a single short line for the next card.
            val lines = if (ends.size - maxLines == 1 && maxLines > MIN_SPLIT_LINES) maxLines - 1 else maxLines
            val lineCut = ends[lines - 1]
            val sentenceCut = SENTENCE_END.findAll(text.substring(0, lineCut)).lastOrNull()?.let { it.range.last + 1 }
            val cut = sentenceCut?.takeIf { it * 2 >= lineCut } ?: lineCut
            return text.substring(0, cut).trimEnd() to CONT_PREFIX + text.substring(cut).removePrefix(CONT_PREFIX).trimStart()
        }

        fun splitStep(item: RecipeStepItem, columnPt: Float, maxLines: Int): Pair<RecipeStepItem, RecipeStepItem?> =
            when (item) {
                is RecipeStepItem.Subhead -> split(item.title, subhead, columnPt, maxLines).let { (head, rest) ->
                    RecipeStepItem.Subhead(head) to rest?.let { RecipeStepItem.Subhead(it) }
                }
                is RecipeStepItem.NumberedStep ->
                    split(item.text, body, stepTextWidthPt(item.number, columnPt), maxLines).let { (head, rest) ->
                        item.copy(text = head) to rest?.let { item.copy(text = it) }
                    }
            }

        /** Returns [text] plus [suffix], ended early with an ellipsis if it needs more than [MAX_HEADER_LINES]. */
        fun shorten(text: String, role: TextRole, widthPt: Float, suffix: String = ""): String {
            if (lineEnds(text + suffix, role, widthPt).size <= MAX_HEADER_LINES) return text + suffix
            var end = lineEnds(text, role, widthPt).let { it[minOf(MAX_HEADER_LINES, it.size) - 1] }
            while (end > 1 && lineEnds(text.take(end).trimEnd() + "…" + suffix, role, widthPt).size > MAX_HEADER_LINES) end--
            if (text[end - 1].isHighSurrogate()) end--
            return text.take(end).trimEnd() + "…" + suffix
        }
    }

    private const val INGREDIENTS = "Ingredients"
    private const val INSTRUCTIONS = "Instructions"
    private const val NOTES = "Notes & Nutrition"
    private const val CONT_PREFIX = "(cont.)\u00A0"
    private const val MIN_SPLIT_LINES = 3
    private const val MAX_HEADER_LINES = 3

    /** Wraps slightly early, so small differences between devices never add a line that wasn't counted. */
    private const val WIDTH_SAFETY = 0.98f
    private val SENTENCE_END = Regex("[.!?][\"”')]?[ \\t\\n]")

    internal const val SECTION_LINE_HEIGHT = 1.2f
    internal const val PRINT_BULLET_INDENT_EM = 0.9f
    internal const val PRINT_NUMBER_INDENT_EM = 1.45f

    internal fun printMarginHPt(format: CardFormat): Float = when (format) {
        CardFormat.INDEX_3X5 -> 14f
        CardFormat.INDEX_4X6 -> 18f
        CardFormat.INDEX_5X7 -> 22f
        else -> 28f
    }

    internal fun printMarginVPt(format: CardFormat): Float = when (format) {
        CardFormat.INDEX_3X5 -> 12f
        CardFormat.INDEX_4X6 -> 16f
        CardFormat.INDEX_5X7 -> 20f
        else -> 24f
    }

    internal fun colGapPt(format: CardFormat): Float = when (format) {
        CardFormat.US_LETTER -> 14f
        CardFormat.INDEX_5X7 -> 12f
        CardFormat.INDEX_4X6 -> 11f
        CardFormat.INDEX_3X5 -> 9f
        CardFormat.PHONE_COOK -> 0f
    }

    internal fun padHInches(format: CardFormat): Float = when (format) {
        CardFormat.US_LETTER -> 0.60f
        CardFormat.INDEX_5X7 -> 0.50f
        CardFormat.INDEX_4X6 -> 0.44f
        CardFormat.INDEX_3X5 -> 0.36f
        CardFormat.PHONE_COOK -> 0.42f
    }

    internal fun padVInches(format: CardFormat): Float = when (format) {
        CardFormat.US_LETTER -> 0.50f
        CardFormat.INDEX_5X7 -> 0.40f
        CardFormat.INDEX_4X6 -> 0.36f
        CardFormat.INDEX_3X5 -> 0.28f
        CardFormat.PHONE_COOK -> 0.42f
    }

    internal fun ginghamStripHeightPt(format: CardFormat): Float =
        if (format == CardFormat.INDEX_3X5) 12f else 16f

    private fun computeLineHeight(format: CardFormat, sizePt: Float): Float = when (format) {
        CardFormat.US_LETTER -> when {
            sizePt >= 14.5f -> 1.44f
            sizePt >= 12f -> 1.36f
            else -> 1.26f
        }
        CardFormat.INDEX_5X7 -> if (sizePt >= 12f) 1.34f else 1.28f
        CardFormat.INDEX_4X6 -> if (sizePt >= 11f) 1.32f else 1.26f
        CardFormat.INDEX_3X5 -> if (sizePt >= 10f) 1.28f else 1.22f
        CardFormat.PHONE_COOK -> 1.50f
    }

    private fun computeItemGap(format: CardFormat, sizePt: Float): Float = when (format) {
        CardFormat.US_LETTER -> when {
            sizePt >= 14.5f -> 6f
            sizePt >= 12f -> 4f
            else -> 2f
        }
        CardFormat.INDEX_5X7 -> if (sizePt >= 12f) 3.5f else 2.5f
        CardFormat.INDEX_4X6 -> if (sizePt >= 11f) 3f else 2f
        CardFormat.INDEX_3X5 -> if (sizePt >= 10f) 2.5f else 1.5f
        CardFormat.PHONE_COOK -> 6f
    }

    private fun formatPt(v: Float): String {
        return if (v % 1f == 0f) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
    }
}
