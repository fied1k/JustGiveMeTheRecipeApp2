package com.justgivemetherecipe.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.CardPage
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeStepItem
import com.justgivemetherecipe.app.model.RecipeTheme
import com.justgivemetherecipe.app.ui.theme.RecipeCardPalette
import com.justgivemetherecipe.app.ui.theme.toCardPalette
import com.justgivemetherecipe.app.ui.theme.toComposeFontFamily

@Composable
fun RecipeCardView(
    page: CardPage,
    format: CardFormat,
    theme: RecipeTheme,
    font: RecipeFont,
    fontSizePt: Float,
    lineHeightMultiplier: Float,
    itemGapDp: Float,
    dyslexiaBoost: Boolean,
    modifier: Modifier = Modifier,
    compactPreview: Boolean = false
) {
    val palette = theme.toCardPalette()
    val fontFamily = font.toComposeFontFamily()

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Compute responsive scale factor so physical paper/index formats look crisp on phones
        val availableWidthDp = maxWidth.value
        val scale = when {
            format == CardFormat.PHONE_COOK -> if (compactPreview) 0.88f else 1.0f
            format == CardFormat.US_LETTER -> {
                val targetW = 612f
                (availableWidthDp / targetW).coerceIn(0.56f, 1.0f)
            }
            format == CardFormat.INDEX_4X6 -> {
                val targetW = 460f
                (availableWidthDp / targetW).coerceIn(0.76f, 1.05f)
            }
            format == CardFormat.INDEX_5X7 -> {
                val targetW = 520f
                (availableWidthDp / targetW).coerceIn(0.72f, 1.05f)
            }
            else -> {
                val targetW = 410f
                (availableWidthDp / targetW).coerceIn(0.80f, 1.05f)
            }
        }

        val effectiveBaseSp = (fontSizePt * scale).coerceAtLeast(if (compactPreview) 9.5f else 10.5f)
        val letterSpaceEm = if (dyslexiaBoost) 0.035f else 0f
        val lineMult = if (dyslexiaBoost) maxOf(lineHeightMultiplier, 1.50f) else lineHeightMultiplier
        val itemSpacing = (itemGapDp * scale).coerceAtLeast(2f).dp

        val cornerRadius = when (format) {
            CardFormat.PHONE_COOK -> 18.dp
            CardFormat.INDEX_4X6, CardFormat.INDEX_3X5, CardFormat.INDEX_5X7 -> 6.dp
            CardFormat.US_LETTER -> 4.dp
        }
        val padH = when (format) {
            CardFormat.PHONE_COOK -> 20.dp
            CardFormat.US_LETTER -> (20f * scale).coerceAtLeast(14f).dp
            CardFormat.INDEX_4X6 -> (16f * scale).coerceAtLeast(12f).dp
            CardFormat.INDEX_3X5 -> (14f * scale).coerceAtLeast(11f).dp
            CardFormat.INDEX_5X7 -> (18f * scale).coerceAtLeast(12f).dp
        }
        val padV = when (format) {
            CardFormat.PHONE_COOK -> 20.dp
            CardFormat.US_LETTER -> (18f * scale).coerceAtLeast(14f).dp
            CardFormat.INDEX_4X6 -> (14f * scale).coerceAtLeast(11f).dp
            CardFormat.INDEX_3X5 -> (12f * scale).coerceAtLeast(10f).dp
            CardFormat.INDEX_5X7 -> (16f * scale).coerceAtLeast(11f).dp
        }

        val maxCardWidth = when (format) {
            CardFormat.PHONE_COOK -> 460.dp
            CardFormat.INDEX_3X5 -> 520.dp
            CardFormat.INDEX_4X6 -> 580.dp
            CardFormat.INDEX_5X7 -> 640.dp
            CardFormat.US_LETTER -> 680.dp
        }

        // Fixed index cards (4x6 / 3x5 / 5x7) keep their true paper aspect ratio so every card in a
        // set renders the same size regardless of how much text it holds.
        val cardWidth = if (maxWidth < maxCardWidth) maxWidth else maxCardWidth
        val fixedMinHeight = if (format.isFixedIndexCard) {
            cardWidth * (format.heightInches / format.widthInches)
        } else {
            0.dp
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxCardWidth)
                .heightIn(min = fixedMinHeight),
            shape = RoundedCornerShape(cornerRadius),
            color = palette.cardBg,
            border = BorderStroke(1.5.dp, palette.border),
            shadowElevation = if (compactPreview) 3.dp else 6.dp
        ) {
            Column(
                modifier = Modifier
                    .background(palette.cardBg)
                    .padding(horizontal = padH, vertical = padV)
            ) {
                // Header: Title + Meta + Optional Page Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = page.title,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (effectiveBaseSp * 1.38f).sp,
                            lineHeight = (effectiveBaseSp * 1.38f * 1.16f).sp,
                            letterSpacing = (effectiveBaseSp * 1.38f * letterSpaceEm).sp,
                            color = palette.accent
                        )
                        if (page.metaText.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = page.metaText,
                                fontFamily = fontFamily,
                                fontSize = (effectiveBaseSp * 0.84f).sp,
                                lineHeight = (effectiveBaseSp * 0.84f * 1.3f).sp,
                                letterSpacing = (effectiveBaseSp * 0.84f * letterSpaceEm).sp,
                                color = palette.mutedInk
                            )
                        }
                    }

                    if (page.totalPages > 1 || (format.isFixedIndexCard && compactPreview)) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Card ${page.pageIndex} of ${page.totalPages}",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (effectiveBaseSp * 0.78f).sp,
                            color = palette.accent,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.5.dp, color = palette.accent)
                Spacer(modifier = Modifier.height(9.dp))

                // Body: Notes overflow section, single-column (Phone Cook / spilled page), or two-column grid
                if (page.notesSectionItems.isNotEmpty()) {
                    IngredientsBlock(
                        heading = "Notes & Nutrition",
                        items = page.notesSectionItems,
                        palette = palette,
                        fontFamily = fontFamily,
                        baseSp = effectiveBaseSp,
                        lineMult = lineMult,
                        letterSpaceEm = letterSpaceEm,
                        itemSpacing = itemSpacing
                    )
                } else if (page.isSingleColumn) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (page.ingredientsHeading != null && page.ingredients.isNotEmpty()) {
                            IngredientsBlock(
                                heading = page.ingredientsHeading,
                                items = page.ingredients,
                                palette = palette,
                                fontFamily = fontFamily,
                                baseSp = effectiveBaseSp,
                                lineMult = lineMult,
                                letterSpaceEm = letterSpaceEm,
                                itemSpacing = itemSpacing
                            )
                        }
                        if (page.stepsHeading != null && page.steps.isNotEmpty()) {
                            StepsBlock(
                                heading = page.stepsHeading,
                                steps = page.steps,
                                palette = palette,
                                fontFamily = fontFamily,
                                baseSp = effectiveBaseSp,
                                lineMult = lineMult,
                                letterSpaceEm = letterSpaceEm,
                                itemSpacing = itemSpacing
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (format == CardFormat.US_LETTER) 14.dp else 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        if (page.ingredientsHeading != null && page.ingredients.isNotEmpty()) {
                            Column(modifier = Modifier.weight(format.leftColFraction)) {
                                IngredientsBlock(
                                    heading = page.ingredientsHeading,
                                    items = page.ingredients,
                                    palette = palette,
                                    fontFamily = fontFamily,
                                    baseSp = effectiveBaseSp,
                                    lineMult = lineMult,
                                    letterSpaceEm = letterSpaceEm,
                                    itemSpacing = itemSpacing
                                )
                            }
                        }
                        if (page.stepsHeading != null && page.steps.isNotEmpty()) {
                            Column(modifier = Modifier.weight(1f - format.leftColFraction)) {
                                StepsBlock(
                                    heading = page.stepsHeading,
                                    steps = page.steps,
                                    palette = palette,
                                    fontFamily = fontFamily,
                                    baseSp = effectiveBaseSp,
                                    lineMult = lineMult,
                                    letterSpaceEm = letterSpaceEm,
                                    itemSpacing = itemSpacing
                                )
                            }
                        }
                    }
                }

                // Footer notes
                if (!page.notesFooter.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(thickness = 1.dp, color = palette.border)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = page.notesFooter,
                        fontFamily = fontFamily,
                        fontSize = (effectiveBaseSp * 0.82f).sp,
                        lineHeight = (effectiveBaseSp * 0.82f * 1.35f).sp,
                        letterSpacing = (effectiveBaseSp * 0.82f * letterSpaceEm).sp,
                        color = palette.mutedInk
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(
    text: String,
    palette: RecipeCardPalette,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    baseSp: Float,
    letterSpaceEm: Float
) {
    Text(
        text = text.uppercase(),
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (baseSp * 0.84f).sp,
        letterSpacing = (baseSp * (0.05f + letterSpaceEm)).sp,
        color = palette.accent
    )
    Spacer(modifier = Modifier.height(2.dp))
    HorizontalDivider(thickness = 1.dp, color = palette.border)
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun IngredientsBlock(
    heading: String,
    items: List<String>,
    palette: RecipeCardPalette,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    baseSp: Float,
    lineMult: Float,
    letterSpaceEm: Float,
    itemSpacing: androidx.compose.ui.unit.Dp
) {
    Column {
        SectionHeading(heading, palette, fontFamily, baseSp, letterSpaceEm)
        Column(verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
            items.forEach { ingredient ->
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = "•",
                        fontFamily = fontFamily,
                        fontSize = (baseSp * 0.96f).sp,
                        lineHeight = (baseSp * 0.96f * lineMult).sp,
                        color = palette.accent,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text(
                        text = ingredient,
                        fontFamily = fontFamily,
                        fontSize = (baseSp * 0.96f).sp,
                        lineHeight = (baseSp * 0.96f * lineMult).sp,
                        letterSpacing = (baseSp * 0.96f * letterSpaceEm).sp,
                        color = palette.ink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepsBlock(
    heading: String,
    steps: List<RecipeStepItem>,
    palette: RecipeCardPalette,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    baseSp: Float,
    lineMult: Float,
    letterSpaceEm: Float,
    itemSpacing: androidx.compose.ui.unit.Dp
) {
    Column {
        SectionHeading(heading, palette, fontFamily, baseSp, letterSpaceEm)
        Column(verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
            steps.forEach { step ->
                when (step) {
                    is RecipeStepItem.Subhead -> {
                        Text(
                            text = step.title,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (baseSp * 0.96f).sp,
                            lineHeight = (baseSp * 0.96f * lineMult).sp,
                            letterSpacing = (baseSp * 0.96f * letterSpaceEm).sp,
                            color = palette.accent,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                    is RecipeStepItem.NumberedStep -> {
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "${step.number}.",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (baseSp * 0.96f).sp,
                                lineHeight = (baseSp * 0.96f * lineMult).sp,
                                color = palette.accent,
                                modifier = Modifier.widthIn(min = 20.dp).padding(end = 4.dp)
                            )
                            Text(
                                text = step.text,
                                fontFamily = fontFamily,
                                fontSize = (baseSp * 0.96f).sp,
                                lineHeight = (baseSp * 0.96f * lineMult).sp,
                                letterSpacing = (baseSp * 0.96f * letterSpaceEm).sp,
                                color = palette.ink,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
