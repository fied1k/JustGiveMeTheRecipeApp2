package com.justgivemetherecipe.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justgivemetherecipe.app.data.CardPaginator
import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.CardHeaderDecoration
import com.justgivemetherecipe.app.model.CardPage
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeStepItem
import com.justgivemetherecipe.app.model.RecipeTheme
import com.justgivemetherecipe.app.ui.theme.NotebookColors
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
    modifier: Modifier = Modifier
) {
    val palette = theme.toCardPalette()
    val fontFamily = font.toComposeFontFamily()
    val fontScale = LocalDensity.current.fontScale

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isFixed = format.isFixedIndexCard
        val physicalWidthDp = (format.widthInches * 96f).dp
        val maxCardWidth = when (format) {
            CardFormat.PHONE_COOK -> 540.dp
            CardFormat.US_LETTER -> 680.dp
            else -> physicalWidthDp
        }

        val cardWidth = if (isFixed) {
            minOf(maxWidth, physicalWidthDp)
        } else {
            minOf(maxWidth, maxCardWidth)
        }
        val fixedHeight = if (isFixed) {
            cardWidth * (format.heightInches / format.widthInches)
        } else {
            Dp.Unspecified
        }

        val ptScale = if (isFixed) {
            cardWidth.value / (format.widthInches * 72f)
        } else if (format == CardFormat.PHONE_COOK) {
            1.0f
        } else {
            (cardWidth.value / 612f).coerceIn(0.56f, 1.0f)
        }

        // Fixed index cards neutralize system fontScale so every card fits its exact physical frame.
        val effectiveBaseSp = if (isFixed) {
            (fontSizePt * ptScale) / fontScale
        } else if (format == CardFormat.PHONE_COOK) {
            fontSizePt
        } else {
            (fontSizePt * ptScale).coerceAtLeast(9.5f)
        }

        val itemSpacing = if (isFixed) {
            (itemGapDp * ptScale).dp
        } else {
            (itemGapDp * ptScale).coerceAtLeast(2f).dp
        }

        val cornerRadius = if (format == CardFormat.PHONE_COOK) 10.dp else 2.dp
        val padH = if (isFixed) {
            (CardPaginator.padHInches(format) * 36f * ptScale).dp
        } else if (format == CardFormat.PHONE_COOK) {
            20.dp
        } else {
            (20f * ptScale).coerceAtLeast(14f).dp
        }
        val padV = if (isFixed) {
            (CardPaginator.padVInches(format) * 36f * ptScale).dp
        } else if (format == CardFormat.PHONE_COOK) {
            20.dp
        } else {
            (18f * ptScale).coerceAtLeast(14f).dp
        }
        val colGap = if (isFixed) {
            (CardPaginator.colGapPt(format) * ptScale).dp
        } else if (format == CardFormat.US_LETTER) {
            14.dp
        } else {
            10.dp
        }
        val ribbonHeight = if (isFixed) {
            (CardPaginator.ginghamStripHeightPt(format) * ptScale).dp
        } else {
            16.dp
        }
        val sectionScale = if (isFixed) ptScale else 1f
        // Without its own line height a heading keeps the app's 22 sp, which takes card space that the page breaks don't count.
        val headingLineHeight = if (isFixed) {
            (effectiveBaseSp * 0.84f * CardPaginator.SECTION_LINE_HEIGHT).sp
        } else {
            TextUnit.Unspecified
        }
        // Unrounded letter widths wrap the same on every screen, so lines match the page breaks.
        val cardTextStyle = if (isFixed) {
            LocalTextStyle.current.copy(textMotion = TextMotion.Animated)
        } else {
            LocalTextStyle.current
        }
        val isBlueBand = palette.headerDecoration == CardHeaderDecoration.FULL_BLEED_HEADER_BAND
        val isGingham = palette.headerDecoration == CardHeaderDecoration.TOP_GINGHAM_STRIP

        val surfaceModifier = if (isFixed) {
            Modifier.size(width = cardWidth, height = fixedHeight)
        } else {
            Modifier.width(cardWidth)
        }

        Surface(
            modifier = surfaceModifier,
            shape = RoundedCornerShape(cornerRadius),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.border),
            shadowElevation = 10.dp
        ) {
            val innerColModifier = if (isFixed) {
                Modifier
                    .fillMaxSize()
                    .background(palette.cardBg)
            } else {
                Modifier
                    .fillMaxWidth()
                    .background(palette.cardBg)
            }

            CompositionLocalProvider(LocalTextStyle provides cardTextStyle) {
                Column(modifier = innerColModifier) {
                    if (isGingham) {
                        GinghamRibbon(
                            height = ribbonHeight,
                            borderColor = palette.border
                        )
                    }

                    // Header: Blue Enamel full-bleed band OR classic underlined header
                    if (isBlueBand) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NotebookColors.BlueEnamelHeaderBg)
                                .padding(
                                    start = padH,
                                    end = padH,
                                    top = padV * 0.8f,
                                    bottom = if (isFixed) (7f * ptScale).dp else 12.dp
                                )
                        ) {
                            CardHeaderText(
                                page = page,
                                fontFamily = fontFamily,
                                effectiveBaseSp = effectiveBaseSp,
                                titleColor = Color.White,
                                metaColor = Color(0xFFEAF2FB),
                                badgeColor = Color.White,
                                metaGap = (2.5f * sectionScale).dp,
                                isFixed = isFixed
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = padH,
                                    end = padH,
                                    top = if (isGingham) (if (isFixed) (5f * ptScale).dp else 12.dp) else padV
                                )
                        ) {
                            CardHeaderText(
                                page = page,
                                fontFamily = fontFamily,
                                effectiveBaseSp = effectiveBaseSp,
                                titleColor = palette.accent,
                                metaColor = palette.mutedInk,
                                badgeColor = palette.accent,
                                metaGap = (2.5f * sectionScale).dp,
                                isFixed = isFixed
                            )
                            Spacer(modifier = Modifier.height(if (isFixed) (4f * ptScale).dp else 6.dp))
                            HorizontalDivider(thickness = 1.5.dp, color = palette.accent)
                        }
                    }

                    val bodyTopPad = if (isFixed) {
                        if (isBlueBand) (7f * ptScale).dp else (6f * ptScale).dp
                    } else {
                        if (isBlueBand) 12.dp else 9.dp
                    }

                    val bodyContent: @Composable () -> Unit = {
                        if (page.notesSectionItems.isNotEmpty()) {
                            IngredientsBlock(
                                heading = page.notesHeading ?: "Notes & Nutrition",
                                items = page.notesSectionItems,
                                palette = palette,
                                fontFamily = fontFamily,
                                baseSp = effectiveBaseSp,
                                lineMult = lineHeightMultiplier,
                                itemSpacing = itemSpacing,
                                scale = sectionScale,
                                headingLineHeight = headingLineHeight
                            )
                        } else if (page.isSingleColumn) {
                            Column(verticalArrangement = Arrangement.spacedBy(if (isFixed) (8f * ptScale).dp else 12.dp)) {
                                if (page.ingredientsHeading != null && page.ingredients.isNotEmpty()) {
                                    IngredientsBlock(
                                        heading = page.ingredientsHeading,
                                        items = page.ingredients,
                                        palette = palette,
                                        fontFamily = fontFamily,
                                        baseSp = effectiveBaseSp,
                                        lineMult = lineHeightMultiplier,
                                        itemSpacing = itemSpacing,
                                        scale = sectionScale,
                                        headingLineHeight = headingLineHeight
                                    )
                                }
                                if (page.stepsHeading != null && page.steps.isNotEmpty()) {
                                    StepsBlock(
                                        heading = page.stepsHeading,
                                        steps = page.steps,
                                        palette = palette,
                                        fontFamily = fontFamily,
                                        baseSp = effectiveBaseSp,
                                        lineMult = lineHeightMultiplier,
                                        itemSpacing = itemSpacing,
                                        scale = sectionScale,
                                        headingLineHeight = headingLineHeight
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(colGap),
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
                                            lineMult = lineHeightMultiplier,
                                            itemSpacing = itemSpacing,
                                            scale = sectionScale,
                                            headingLineHeight = headingLineHeight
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
                                            lineMult = lineHeightMultiplier,
                                            itemSpacing = itemSpacing,
                                            scale = sectionScale,
                                            headingLineHeight = headingLineHeight
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isFixed) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(
                                    start = padH,
                                    end = padH,
                                    top = bodyTopPad,
                                    bottom = if (page.notesFooter.isNullOrBlank()) padV else (4f * ptScale).dp
                                )
                        ) {
                            bodyContent()
                        }
                        if (!page.notesFooter.isNullOrBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = padH, end = padH, bottom = padV)
                            ) {
                                HorizontalDivider(thickness = 1.dp, color = palette.border)
                                Spacer(modifier = Modifier.height((4f * ptScale).dp))
                                Text(
                                    text = page.notesFooter,
                                    fontFamily = fontFamily,
                                    fontSize = (effectiveBaseSp * 0.82f).sp,
                                    lineHeight = (effectiveBaseSp * 0.82f * 1.32f).sp,
                                    color = palette.mutedInk
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = padH,
                                    end = padH,
                                    top = bodyTopPad,
                                    bottom = padV
                                )
                        ) {
                            bodyContent()
                            if (!page.notesFooter.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(thickness = 1.dp, color = palette.border)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = page.notesFooter,
                                    fontFamily = fontFamily,
                                    fontSize = (effectiveBaseSp * 0.82f).sp,
                                    lineHeight = (effectiveBaseSp * 0.82f * 1.35f).sp,
                                    color = palette.mutedInk
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardHeaderText(
    page: CardPage,
    fontFamily: FontFamily,
    effectiveBaseSp: Float,
    titleColor: Color,
    metaColor: Color,
    badgeColor: Color,
    metaGap: Dp,
    isFixed: Boolean
) {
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
                lineHeight = (effectiveBaseSp * 1.38f * 1.15f).sp,
                color = titleColor
            )
            if (page.metaText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(metaGap))
                Text(
                    text = page.metaText,
                    fontFamily = fontFamily,
                    fontSize = (effectiveBaseSp * 0.84f).sp,
                    lineHeight = (effectiveBaseSp * 0.84f * 1.26f).sp,
                    color = metaColor
                )
            }
        }

        if (page.totalPages > 1) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Card ${page.pageIndex} of ${page.totalPages}",
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (effectiveBaseSp * 0.78f).sp,
                lineHeight = if (isFixed) (effectiveBaseSp * 0.78f * 1.2f).sp else TextUnit.Unspecified,
                color = badgeColor,
                modifier = Modifier.padding(top = 1.dp)
            )
        }
    }
}

@Composable
internal fun GinghamRibbon(
    height: Dp,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            drawRect(color = Color.White, size = size)
            val checkSize = height.toPx() / 1.5f
            val half = checkSize / 2f
            val stripeColor = NotebookColors.RedGinghamRed.copy(alpha = 0.60f)

            var x = 0f
            while (x < size.width) {
                drawRect(
                    color = stripeColor,
                    topLeft = Offset(x, 0f),
                    size = Size(minOf(half, size.width - x), size.height)
                )
                x += checkSize
            }
            var y = 0f
            while (y < size.height) {
                drawRect(
                    color = stripeColor,
                    topLeft = Offset(0f, y),
                    size = Size(size.width, minOf(half, size.height - y))
                )
                y += checkSize
            }
        }
        HorizontalDivider(thickness = 1.dp, color = borderColor)
    }
}

@Composable
private fun SectionHeading(
    text: String,
    palette: RecipeCardPalette,
    fontFamily: FontFamily,
    baseSp: Float,
    scale: Float,
    lineHeight: TextUnit
) {
    Text(
        text = text.uppercase(),
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (baseSp * 0.84f).sp,
        lineHeight = lineHeight,
        letterSpacing = (baseSp * 0.05f).sp,
        color = palette.accent
    )
    Spacer(modifier = Modifier.height((2f * scale).dp))
    HorizontalDivider(thickness = 1.dp, color = palette.border)
    Spacer(modifier = Modifier.height((5f * scale).dp))
}

@Composable
private fun IngredientsBlock(
    heading: String,
    items: List<String>,
    palette: RecipeCardPalette,
    fontFamily: FontFamily,
    baseSp: Float,
    lineMult: Float,
    itemSpacing: Dp,
    scale: Float,
    headingLineHeight: TextUnit
) {
    Column {
        SectionHeading(heading, palette, fontFamily, baseSp, scale, headingLineHeight)
        Column(verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
            items.forEach { ingredient ->
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = "•",
                        fontFamily = fontFamily,
                        fontSize = (baseSp * 0.96f).sp,
                        lineHeight = (baseSp * 0.96f * lineMult).sp,
                        color = palette.accent,
                        modifier = Modifier.padding(end = (5f * scale).dp)
                    )
                    Text(
                        text = ingredient,
                        fontFamily = fontFamily,
                        fontSize = (baseSp * 0.96f).sp,
                        lineHeight = (baseSp * 0.96f * lineMult).sp,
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
    fontFamily: FontFamily,
    baseSp: Float,
    lineMult: Float,
    itemSpacing: Dp,
    scale: Float,
    headingLineHeight: TextUnit
) {
    Column {
        SectionHeading(heading, palette, fontFamily, baseSp, scale, headingLineHeight)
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
                            color = palette.accent,
                            modifier = Modifier.padding(top = (2.5f * scale).dp)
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
                                modifier = Modifier
                                    .widthIn(min = (16f * scale).dp)
                                    .padding(end = (3.5f * scale).dp)
                            )
                            Text(
                                text = step.text,
                                fontFamily = fontFamily,
                                fontSize = (baseSp * 0.96f).sp,
                                lineHeight = (baseSp * 0.96f * lineMult).sp,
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
