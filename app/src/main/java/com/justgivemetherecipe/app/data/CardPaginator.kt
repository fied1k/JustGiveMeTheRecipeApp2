package com.justgivemetherecipe.app.data

import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.CardPage
import com.justgivemetherecipe.app.model.PaginatedCardResult
import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeStepItem
import kotlin.math.ceil
import kotlin.math.max

/**
 * Port of workspace.js renderAndFit() and buildPaginatedIndexCards().
 * Computes optimal font size for US Letter and 1-card index fits, and cleanly splits
 * overflowing 4x6 and 3x5 index cards into "Card 1 of N" pages with preserved step numbering.
 */
object CardPaginator {

    fun paginate(
        recipe: RecipeData,
        format: CardFormat,
        font: RecipeFont,
        dyslexiaBoost: Boolean
    ): PaginatedCardResult {
        if (format == CardFormat.PHONE_COOK) {
            val lineH = if (dyslexiaBoost) 1.62f else 1.50f
            val page = buildSingleCardPage(recipe, isSingleCol = true)
            return PaginatedCardResult(
                pages = listOf(page),
                fontSizePt = 16f,
                lineHeightMultiplier = lineH,
                itemGapDp = if (dyslexiaBoost) 8f else 6f,
                readoutText = "Format: ${format.fullLabel}  |  Font: 16pt"
            )
        }

        if (format == CardFormat.US_LETTER) {
            var chosenSize = format.minFsPt
            var s = format.maxFsPt
            while (s >= format.minFsPt - 0.01f) {
                val estHeightPt = estimateSingleCardHeightPt(recipe, format, font, s, dyslexiaBoost)
                // US Letter usable height ~ 10.45 in = 752 pt
                if (estHeightPt <= 752f) {
                    chosenSize = s
                    break
                }
                s = ((s - 0.5f) * 10f).toInt() / 10f
            }
            val lineH = computeLineHeight(format, chosenSize, dyslexiaBoost)
            val gapDp = computeItemGap(format, chosenSize)
            val sizeDisplay = formatPt(chosenSize)
            return PaginatedCardResult(
                pages = listOf(buildSingleCardPage(recipe, isSingleCol = false)),
                fontSizePt = chosenSize,
                lineHeightMultiplier = lineH,
                itemGapDp = gapDp,
                readoutText = "Format: ${format.fullLabel}  |  1 Page  |  Font: ${sizeDisplay}pt"
            )
        }

        // Index Cards (4x6, 3x5 and 5x7): strive for 1 readable card, auto-split if needed
        val maxContentHeightPt = usableCardHeightPt(format)
        var fitSize: Float? = null
        var s = format.maxFsPt
        while (s >= format.minFsPt - 0.01f) {
            val estHeight = estimateSingleCardHeightPt(recipe, format, font, s, dyslexiaBoost)
            if (estHeight <= maxContentHeightPt) {
                fitSize = s
                break
            }
            s = ((s - 0.5f) * 10f).toInt() / 10f
        }

        if (fitSize != null) {
            val lineH = computeLineHeight(format, fitSize, dyslexiaBoost)
            val gapDp = computeItemGap(format, fitSize)
            return PaginatedCardResult(
                pages = listOf(buildSingleCardPage(recipe, isSingleCol = false)),
                fontSizePt = fitSize,
                lineHeightMultiplier = lineH,
                itemGapDp = gapDp,
                readoutText = "Format: ${format.fullLabel}  |  1 Card  |  Font: ${formatPt(fitSize)}pt"
            )
        }

        // Auto-split across multiple cards at multiFsPt
        val multiFs = format.multiFsPt
        val lineH = computeLineHeight(format, multiFs, dyslexiaBoost)
        val gapDp = computeItemGap(format, multiFs)
        val splitPages = buildPaginatedIndexCards(recipe, format, font, multiFs, lineH, gapDp, dyslexiaBoost)
        return PaginatedCardResult(
            pages = splitPages,
            fontSizePt = multiFs,
            lineHeightMultiplier = lineH,
            itemGapDp = gapDp,
            readoutText = "Format: ${format.fullLabel}  |  ${splitPages.size} Cards (Auto-Split)  |  Font: ${formatPt(multiFs)}pt"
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

    private fun buildPaginatedIndexCards(
        recipe: RecipeData,
        format: CardFormat,
        font: RecipeFont,
        fontSizePt: Float,
        lineH: Float,
        gapPt: Float,
        dyslexiaBoost: Boolean
    ): List<CardPage> {
        val usableWidthPt = usableCardWidthPt(format)
        val usableHeightPt = usableCardHeightPt(format)
        val colGapPt = when (format) {
            CardFormat.INDEX_5X7 -> 12f
            CardFormat.INDEX_4X6 -> 11f
            else -> 9f
        }
        val leftWidthPt = (usableWidthPt - colGapPt) * format.leftColFraction
        val rightWidthPt = (usableWidthPt - colGapPt) * (1f - format.leftColFraction)
        val boostWidthFactor = if (dyslexiaBoost) 1.09f else 1.0f
        val charFactor = font.widthFactor * boostWidthFactor

        val sectionHeaderPt = fontSizePt * 0.85f * 1.35f + 5f

        class MutableCard(
            val isFirst: Boolean,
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
                isFirst = isFirst,
                isSingleCol = singleCol,
                title = if (isFirst) recipe.displayTitle else "${recipe.displayTitle} (cont.)",
                metaText = if (isFirst) recipe.metaLine else ""
            )
            cards.add(c)
            return c
        }

        // Card 1 starts two-column: Ingredients on left, Instructions on right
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

        var hasStartedSteps = false
        for (step in recipe.parsedSteps) {
            active.steps.add(step)
            if (active.totalHeightPt() > usableHeightPt) {
                val canSpill = active.steps.size > 1 || active.ingredients.isNotEmpty()
                if (canSpill) {
                    active.steps.removeAt(active.steps.lastIndex)
                    if (active.steps.isEmpty() && active.ingredients.isNotEmpty()) {
                        active.stepsHeading = null
                        active.isSingleCol = true
                    }
                    active = spawnCard(isFirst = false, singleCol = true)
                    active.stepsHeading = if (!hasStartedSteps) "Instructions" else "Instructions (cont.)"
                    active.steps.add(step)
                }
            }
            if (step is RecipeStepItem.NumberedStep) {
                hasStartedSteps = true
            }
        }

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
        fontSizePt: Float,
        dyslexiaBoost: Boolean
    ): Float {
        val usableW = usableCardWidthPt(format)
        val lineH = computeLineHeight(format, fontSizePt, dyslexiaBoost)
        val gapPt = computeItemGap(format, fontSizePt)
        val boostWidthFactor = if (dyslexiaBoost) 1.09f else 1.0f
        val charFactor = font.widthFactor * boostWidthFactor

        val titleLines = estimateLines(recipe.displayTitle, fontSizePt * 1.40f, usableW * 0.85f, charFactor)
        val headerH = titleLines * fontSizePt * 1.40f * 1.15f +
            (if (recipe.metaLine.isNotEmpty()) {
                estimateLines(recipe.metaLine, fontSizePt * 0.84f, usableW, charFactor) *
                    fontSizePt * 0.84f * 1.28f + 4f
            } else 0f) + 10f

        val colGap = when (format) {
            CardFormat.US_LETTER -> 14f
            CardFormat.INDEX_4X6 -> 11f
            CardFormat.INDEX_3X5 -> 9f
            CardFormat.INDEX_5X7 -> 12f
            CardFormat.PHONE_COOK -> 0f
        }
        val leftW = (usableW - colGap) * format.leftColFraction
        val rightW = (usableW - colGap) * (1f - format.leftColFraction)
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

    private fun usableCardWidthPt(format: CardFormat): Float {
        val padHInches = when (format) {
            CardFormat.US_LETTER -> 0.60f
            CardFormat.INDEX_4X6 -> 0.44f
            CardFormat.INDEX_3X5 -> 0.36f
            CardFormat.INDEX_5X7 -> 0.50f
            CardFormat.PHONE_COOK -> 0.42f
        }
        return (format.widthInches - padHInches) * 72f
    }

    private fun usableCardHeightPt(format: CardFormat): Float {
        val padVInches = when (format) {
            CardFormat.US_LETTER -> 0.50f
            CardFormat.INDEX_4X6 -> 0.36f
            CardFormat.INDEX_3X5 -> 0.28f
            CardFormat.INDEX_5X7 -> 0.40f
            CardFormat.PHONE_COOK -> 0.42f
        }
        return (format.heightInches - padVInches) * 72f
    }

    private fun computeLineHeight(format: CardFormat, sizePt: Float, dyslexiaBoost: Boolean): Float {
        val base = when (format) {
            CardFormat.US_LETTER -> when {
                sizePt >= 14.5f -> 1.44f
                sizePt >= 12f -> 1.36f
                else -> 1.26f
            }
            CardFormat.INDEX_4X6 -> if (sizePt >= 11f) 1.32f else 1.26f
            CardFormat.INDEX_3X5 -> if (sizePt >= 10f) 1.28f else 1.22f
            CardFormat.INDEX_5X7 -> if (sizePt >= 12f) 1.34f else 1.28f
            CardFormat.PHONE_COOK -> 1.50f
        }
        return if (dyslexiaBoost) max(base, 1.50f) else base
    }

    private fun computeItemGap(format: CardFormat, sizePt: Float): Float = when (format) {
        CardFormat.US_LETTER -> when {
            sizePt >= 14.5f -> 6f
            sizePt >= 12f -> 4f
            else -> 2f
        }
        CardFormat.INDEX_4X6 -> if (sizePt >= 11f) 3f else 2f
        CardFormat.INDEX_3X5 -> if (sizePt >= 10f) 2.5f else 1.5f
        CardFormat.INDEX_5X7 -> if (sizePt >= 12f) 3.5f else 2.5f
        CardFormat.PHONE_COOK -> 6f
    }

    private fun estimateLines(text: String, fontSizePt: Float, maxWidthPt: Float, charFactor: Float): Int {
        if (text.isEmpty() || maxWidthPt <= 10f) return 1
        val avgCharWidth = fontSizePt * 0.54f * charFactor
        val charsPerLine = max(8f, maxWidthPt / avgCharWidth)
        // Add small 12% word-wrap safety factor
        return max(1, ceil((text.length * 1.12f) / charsPerLine).toInt())
    }

    private fun formatPt(v: Float): String {
        return if (v % 1f == 0f) v.toInt().toString() else String.format("%.1f", v)
    }
}
