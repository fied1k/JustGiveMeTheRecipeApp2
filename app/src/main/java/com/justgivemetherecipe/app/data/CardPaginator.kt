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
import kotlin.math.ceil
import kotlin.math.max

/**
 * Computes layout typography and multi-card pagination matching extension v1.3.0:
 * - Phone view: continuous single column at 16 pt.
 * - Index cards (3×5, 4×6, 5×7): fixed font size and exact landscape size; overflow auto-splits onto Card 2 of N.
 * - 8½×11 page: auto-fits 20 pt down to 9.5 pt, falling back to multi-page at 11 pt.
 * - Red Gingham and Blue Enamel deduct header decoration vertical space from usable page height.
 */
object CardPaginator {

    fun paginate(
        recipe: RecipeData,
        format: CardFormat,
        font: RecipeFont,
        theme: RecipeTheme = RecipeTheme.SOFT_OAT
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
            val maxHeightPt = usableCardHeightPt(format, theme)
            var chosenSize: Float? = null
            var s = format.maxFsPt
            while (s >= format.minFsPt - 0.01f) {
                val estHeightPt = estimateSingleCardHeightPt(recipe, format, font, s)
                if (estHeightPt <= maxHeightPt) {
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
            val splitPages = buildPaginatedCards(recipe, format, font, theme, multiFs, lineH, gapDp)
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
        val singleHeight = estimateSingleCardHeightPt(recipe, format, font, fixedFs)
        val maxContentHeightPt = usableCardHeightPt(format, theme)

        val pages = if (singleHeight <= maxContentHeightPt) {
            listOf(buildSingleCardPage(recipe, isSingleCol = false))
        } else {
            buildPaginatedCards(recipe, format, font, theme, fixedFs, lineH, gapDp)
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

    private fun buildPaginatedCards(
        recipe: RecipeData,
        format: CardFormat,
        font: RecipeFont,
        theme: RecipeTheme,
        fontSizePt: Float,
        lineH: Float,
        gapPt: Float
    ): List<CardPage> {
        val usableWidthPt = usableCardWidthPt(format)
        val usableHeightPt = usableCardHeightPt(format, theme)
        val gap = colGapPt(format)
        val leftWidthPt = (usableWidthPt - gap) * format.leftColFraction
        val rightWidthPt = (usableWidthPt - gap) * (1f - format.leftColFraction)
        val charFactor = font.widthFactor
        val sectionHeaderPt = fontSizePt * 0.85f * 1.35f + 5f

        class MutableCard(
            var isSingleCol: Boolean,
            val title: String,
            val metaText: String
        ) {
            var ingredientsHeading: String? = null
            val ingredients = mutableListOf<String>()
            var stepsHeading: String? = null
            val steps = mutableListOf<RecipeStepItem>()
            var notesFooter: String? = null
            val notesSectionItems = mutableListOf<String>()

            fun headerHeightPt(): Float {
                val titleLines = estimateLines(title, fontSizePt * 1.38f, usableWidthPt * 0.78f, charFactor)
                val titleH = titleLines * fontSizePt * 1.38f * 1.15f
                val metaH = if (metaText.isNotEmpty()) {
                    estimateLines(metaText, fontSizePt * 0.84f, usableWidthPt * 0.82f, charFactor) *
                        fontSizePt * 0.84f * 1.25f + 3f
                } else 0f
                return titleH + metaH + 9f
            }

            fun leftHeightPt(): Float {
                if (ingredients.isEmpty()) return 0f
                val itemsH = ingredients.sumOf { item ->
                    val lines = estimateLines(item, fontSizePt * 0.96f, leftWidthPt - 13f, charFactor)
                    (lines * fontSizePt * 0.96f * lineH + gapPt).toDouble()
                }.toFloat()
                return sectionHeaderPt + itemsH
            }

            fun rightHeightPt(): Float {
                if (steps.isEmpty()) return 0f
                val colW = if (isSingleCol) usableWidthPt else rightWidthPt
                val itemsH = steps.sumOf { item ->
                    val h = when (item) {
                        is RecipeStepItem.Subhead -> {
                            val lines = estimateLines(item.title, fontSizePt * 0.96f, colW, charFactor * 1.04f)
                            lines * fontSizePt * 0.96f * lineH + gapPt + 3f
                        }
                        is RecipeStepItem.NumberedStep -> {
                            val lines = estimateLines(item.text, fontSizePt * 0.96f, colW - 17f, charFactor)
                            lines * fontSizePt * 0.96f * lineH + gapPt
                        }
                    }
                    h.toDouble()
                }.toFloat()
                return sectionHeaderPt + itemsH
            }

            fun footerHeightPt(): Float {
                val note = notesFooter ?: return 0f
                val lines = estimateLines(note, fontSizePt * 0.82f, usableWidthPt, charFactor)
                return lines * fontSizePt * 0.82f * 1.32f + 10f
            }

            fun totalHeightPt(): Float {
                val bodyH = if (isSingleCol) {
                    leftHeightPt() + rightHeightPt()
                } else {
                    max(leftHeightPt(), rightHeightPt())
                }
                return headerHeightPt() + bodyH + footerHeightPt()
            }
        }

        val cards = mutableListOf<MutableCard>()
        fun spawnCard(isFirst: Boolean, singleCol: Boolean): MutableCard {
            val c = MutableCard(
                isSingleCol = singleCol,
                title = if (isFirst) recipe.displayTitle else "${recipe.displayTitle} (cont.)",
                metaText = if (isFirst) recipe.metaLine else ""
            )
            cards.add(c)
            return c
        }

        var active = spawnCard(isFirst = true, singleCol = false)
        active.ingredientsHeading = "Ingredients"
        active.stepsHeading = "Instructions"

        for (ing in recipe.ingredientList) {
            active.ingredients.add(ing)
            if (active.totalHeightPt() > usableHeightPt && active.ingredients.size > 1) {
                active.ingredients.removeAt(active.ingredients.lastIndex)
                active = spawnCard(isFirst = false, singleCol = false)
                active.ingredientsHeading = "Ingredients (cont.)"
                active.stepsHeading = "Instructions"
                active.ingredients.add(ing)
            }
        }

        var stepCardIndex = 0
        var activeStepCard = cards[stepCardIndex]
        activeStepCard.stepsHeading = "Instructions"

        var hasStartedSteps = false
        for (step in recipe.parsedSteps) {
            activeStepCard.steps.add(step)
            if (activeStepCard.totalHeightPt() > usableHeightPt) {
                val canSpill = activeStepCard.steps.size > 1 || activeStepCard.ingredients.isNotEmpty()
                if (canSpill) {
                    activeStepCard.steps.removeAt(activeStepCard.steps.lastIndex)
                    // Avoid leaving an orphaned subhead at the bottom of the card.
                    var carriedSubhead: RecipeStepItem.Subhead? = null
                    if (step is RecipeStepItem.NumberedStep && activeStepCard.steps.lastOrNull() is RecipeStepItem.Subhead) {
                        carriedSubhead = activeStepCard.steps.removeAt(activeStepCard.steps.lastIndex) as RecipeStepItem.Subhead
                    }
                    if (activeStepCard.steps.isEmpty() && activeStepCard.ingredients.isNotEmpty()) {
                        activeStepCard.stepsHeading = null
                        activeStepCard.isSingleCol = true
                    }
                    stepCardIndex += 1
                    activeStepCard = if (stepCardIndex < cards.size) {
                        cards[stepCardIndex]
                    } else {
                        spawnCard(isFirst = false, singleCol = true)
                    }
                    activeStepCard.stepsHeading = if (!hasStartedSteps) "Instructions" else "Instructions (cont.)"
                    if (carriedSubhead != null) activeStepCard.steps.add(carriedSubhead)
                    activeStepCard.steps.add(step)
                }
            }
            if (step is RecipeStepItem.NumberedStep) {
                hasStartedSteps = true
            }
        }

        // Collapse any card left with only one section to single column.
        cards.forEach { c ->
            if (c.ingredients.isEmpty() || c.steps.isEmpty()) {
                c.isSingleCol = true
            }
        }

        active = cards.last()
        val noteText = recipe.notes.trim()
        if (noteText.isNotEmpty()) {
            active.notesFooter = noteText
            if (active.totalHeightPt() > usableHeightPt) {
                active.notesFooter = null
                active = spawnCard(isFirst = false, singleCol = true)
                active.notesSectionItems.add(noteText)
            }
        }

        val total = cards.size
        return cards.mapIndexed { idx, c ->
            CardPage(
                pageIndex = idx + 1,
                totalPages = total,
                title = c.title,
                metaText = c.metaText,
                isSingleColumn = c.isSingleCol,
                ingredientsHeading = c.ingredientsHeading?.takeIf { c.ingredients.isNotEmpty() },
                ingredients = c.ingredients.toList(),
                stepsHeading = c.stepsHeading?.takeIf { c.steps.isNotEmpty() },
                steps = c.steps.toList(),
                notesFooter = c.notesFooter,
                notesSectionItems = c.notesSectionItems.toList()
            )
        }
    }

    private fun estimateSingleCardHeightPt(
        recipe: RecipeData,
        format: CardFormat,
        font: RecipeFont,
        fontSizePt: Float
    ): Float {
        val usableW = usableCardWidthPt(format)
        val lineH = computeLineHeight(format, fontSizePt)
        val gapPt = computeItemGap(format, fontSizePt)
        val charFactor = font.widthFactor

        val titleLines = estimateLines(recipe.displayTitle, fontSizePt * 1.40f, usableW * 0.85f, charFactor)
        val headerH = titleLines * fontSizePt * 1.40f * 1.15f +
            (if (recipe.metaLine.isNotEmpty()) {
                estimateLines(recipe.metaLine, fontSizePt * 0.84f, usableW, charFactor) *
                    fontSizePt * 0.84f * 1.28f + 4f
            } else 0f) + 10f

        val gap = colGapPt(format)
        val leftW = (usableW - gap) * format.leftColFraction
        val rightW = (usableW - gap) * (1f - format.leftColFraction)
        val sectionH = fontSizePt * 0.85f * 1.35f + 5f

        val ingH = sectionH + recipe.ingredientList.sumOf { item ->
            val lines = estimateLines(item, fontSizePt * 0.96f, leftW - 13f, charFactor)
            (lines * fontSizePt * 0.96f * lineH + gapPt).toDouble()
        }.toFloat()

        val stepsH = sectionH + recipe.parsedSteps.sumOf { step ->
            val h = when (step) {
                is RecipeStepItem.Subhead -> {
                    val lines = estimateLines(step.title, fontSizePt * 0.96f, rightW, charFactor * 1.04f)
                    lines * fontSizePt * 0.96f * lineH + gapPt + 3f
                }
                is RecipeStepItem.NumberedStep -> {
                    val lines = estimateLines(step.text, fontSizePt * 0.96f, rightW - 17f, charFactor)
                    lines * fontSizePt * 0.96f * lineH + gapPt
                }
            }
            h.toDouble()
        }.toFloat()

        val footerH = if (recipe.notes.isNotBlank()) {
            val lines = estimateLines(recipe.notes.trim(), fontSizePt * 0.82f, usableW, charFactor)
            lines * fontSizePt * 0.82f * 1.32f + 12f
        } else 0f

        return headerH + max(ingH, stepsH) + footerH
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

    private fun usableCardWidthPt(format: CardFormat): Float =
        (format.widthInches - padHInches(format)) * 72f

    internal fun ginghamStripHeightPt(format: CardFormat): Float =
        if (format == CardFormat.INDEX_3X5) 12f else 16f

    private fun usableCardHeightPt(format: CardFormat, theme: RecipeTheme): Float {
        val base = (format.heightInches - padVInches(format)) * 72f
        val decorationDeduction = if (!format.isSingleColumn) {
            when (theme.headerDecoration) {
                CardHeaderDecoration.TOP_GINGHAM_STRIP -> ginghamStripHeightPt(format) + 5f
                CardHeaderDecoration.FULL_BLEED_HEADER_BAND -> 8f
                CardHeaderDecoration.NONE -> 0f
            }
        } else {
            0f
        }
        val available = base - decorationDeduction
        return if (format.isFixedIndexCard) {
            (available * 0.92f).coerceAtLeast(72f)
        } else {
            available.coerceAtLeast(72f)
        }
    }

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

    private fun estimateLines(text: String, fontSizePt: Float, maxWidthPt: Float, charFactor: Float): Int {
        if (text.isEmpty() || maxWidthPt <= 10f) return 1
        val avgCharWidth = fontSizePt * 0.56f * charFactor
        val charsPerLine = max(8f, maxWidthPt / avgCharWidth)
        return max(1, ceil((text.length * 1.14f) / charsPerLine).toInt())
    }

    private fun formatPt(v: Float): String {
        return if (v % 1f == 0f) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
    }
}
