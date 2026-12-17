package com.justgivemetherecipe.app.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.CardPage
import com.justgivemetherecipe.app.model.PaginatedCardResult
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeStepItem
import com.justgivemetherecipe.app.model.RecipeTheme
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max

object RecipePrinter {

    fun printRecipe(
        context: Context,
        jobTitle: String,
        format: CardFormat,
        theme: RecipeTheme,
        font: RecipeFont,
        dyslexiaBoost: Boolean,
        paginated: PaginatedCardResult
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val mediaSize = when (format) {
            CardFormat.INDEX_4X6 -> PrintAttributes.MediaSize.NA_INDEX_4X6.asLandscape()
            CardFormat.INDEX_3X5 -> PrintAttributes.MediaSize.NA_INDEX_3X5.asLandscape()
            // No platform constant exists for 5x7, so define it (sizes are in mils: 5000 x 7000)
            CardFormat.INDEX_5X7 -> PrintAttributes.MediaSize("na_index_5x7", "Index 5x7", 5000, 7000).asLandscape()
            CardFormat.US_LETTER, CardFormat.PHONE_COOK -> PrintAttributes.MediaSize.NA_LETTER
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(mediaSize)
            .setMinMargins(PrintAttributes.Margins(180, 180, 180, 180))
            .setColorMode(
                if (theme == RecipeTheme.INK_SAVER_MONO || theme == RecipeTheme.MIDNIGHT_KITCHEN) {
                    PrintAttributes.COLOR_MODE_MONOCHROME
                } else {
                    PrintAttributes.COLOR_MODE_COLOR
                }
            )
            .build()

        val safeTitle = jobTitle.ifBlank { "JustGiveMeTheRecipe" }
        printManager.print(
            safeTitle,
            RecipePrintAdapter(context, safeTitle, format, theme, font, dyslexiaBoost, paginated),
            attrs
        )
    }
}

private class RecipePrintAdapter(
    private val context: Context,
    private val documentTitle: String,
    private val format: CardFormat,
    private val theme: RecipeTheme,
    private val font: RecipeFont,
    private val dyslexiaBoost: Boolean,
    private val paginated: PaginatedCardResult
) : PrintDocumentAdapter() {

    private var pdfDocument: PrintedPdfDocument? = null

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?
    ) {
        pdfDocument = PrintedPdfDocument(context, newAttributes)
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }
        val pageCount = paginated.pages.size.coerceAtLeast(1)
        val info = PrintDocumentInfo.Builder("$documentTitle.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(pageCount)
            .build()
        callback.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        val doc = pdfDocument ?: run {
            callback.onWriteFailed("PDF document was not initialized.")
            return
        }

        // Midnight Kitchen switches to Ink-Saver white/black in @media print (matching workspace.html)
        val printTheme = if (theme == RecipeTheme.MIDNIGHT_KITCHEN) {
            RecipeTheme.INK_SAVER_MONO
        } else {
            theme
        }

        val regularTf = runCatching {
            ResourcesCompat.getFont(context, font.fontResId)
        }.getOrNull() ?: Typeface.SERIF
        val boldTf = Typeface.create(regularTf, Typeface.BOLD)

        try {
            paginated.pages.forEachIndexed { idx, cardPage ->
                if (cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    doc.close()
                    pdfDocument = null
                    return
                }
                if (isPageInRanges(idx, pages)) {
                    val pdfPage = doc.startPage(idx)
                    drawCardPage(
                        canvas = pdfPage.canvas,
                        pageWidth = pdfPage.info.pageWidth.toFloat(),
                        pageHeight = pdfPage.info.pageHeight.toFloat(),
                        cardPage = cardPage,
                        printTheme = printTheme,
                        regularTf = regularTf,
                        boldTf = boldTf
                    )
                    doc.finishPage(pdfPage)
                }
            }

            FileOutputStream(destination.fileDescriptor).use { out ->
                doc.writeTo(out)
            }
            callback.onWriteFinished(pages)
        } catch (e: IOException) {
            callback.onWriteFailed(e.localizedMessage ?: "Failed writing recipe PDF.")
        } finally {
            doc.close()
            pdfDocument = null
        }
    }

    private fun drawCardPage(
        canvas: Canvas,
        pageWidth: Float,
        pageHeight: Float,
        cardPage: CardPage,
        printTheme: RecipeTheme,
        regularTf: Typeface,
        boldTf: Typeface
    ) {
        val bgColor = printTheme.cardBgHex.toInt()
        val inkColor = printTheme.inkHex.toInt()
        val mutedColor = printTheme.mutedInkHex.toInt()
        val accentColor = printTheme.accentHex.toInt()
        val borderColor = printTheme.borderHex.toInt()

        val marginH = when (format) {
            CardFormat.INDEX_3X5 -> 12f
            CardFormat.INDEX_5X7 -> 20f
            CardFormat.INDEX_4X6 -> 16f
            else -> 28f
        }
        val marginV = when (format) {
            CardFormat.INDEX_3X5 -> 10f
            CardFormat.INDEX_5X7 -> 18f
            CardFormat.INDEX_4X6 -> 14f
            else -> 24f
        }

        // Card background
        val bgPaint = Paint().apply { color = bgColor; style = Paint.Style.FILL }
        canvas.drawRect(0f, 0f, pageWidth, pageHeight, bgPaint)

        // Subtle card outline for index cards
        if (format.isFixedIndexCard) {
            val borderPaint = Paint().apply {
                color = borderColor
                style = Paint.Style.STROKE
                strokeWidth = 0.75f
            }
            canvas.drawRect(2f, 2f, pageWidth - 2f, pageHeight - 2f, borderPaint)
        }

        val contentW = (pageWidth - marginH * 2f).coerceAtLeast(100f)
        val baseFs = paginated.fontSizePt
        val lineMult = paginated.lineHeightMultiplier
        val itemGap = paginated.itemGapDp
        val letterSpace = if (dyslexiaBoost) 0.035f else 0f

        var y = marginV

        // Header: Title + Page Badge
        val badgeText = if (cardPage.totalPages > 1) {
            "Card ${cardPage.pageIndex} of ${cardPage.totalPages}"
        } else ""

        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = baseFs * 0.78f
            typeface = boldTf
            letterSpacing = letterSpace
        }
        val badgeW = if (badgeText.isNotEmpty()) badgePaint.measureText(badgeText) + 10f else 0f

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = baseFs * 1.4f
            typeface = boldTf
            letterSpacing = letterSpace
        }
        val titleLayout = buildLayout(cardPage.title, titlePaint, (contentW - badgeW).toInt().coerceAtLeast(60), 1.15f)
        drawLayout(canvas, titleLayout, marginH, y)

        if (badgeText.isNotEmpty()) {
            canvas.drawText(
                badgeText,
                pageWidth - marginH - badgePaint.measureText(badgeText),
                y + badgePaint.textSize,
                badgePaint
            )
        }
        y += titleLayout.height.toFloat()

        if (cardPage.metaText.isNotEmpty()) {
            y += 3f
            val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedColor
                textSize = baseFs * 0.84f
                typeface = regularTf
                letterSpacing = letterSpace
            }
            val metaLayout = buildLayout(cardPage.metaText, metaPaint, contentW.toInt(), 1.25f)
            drawLayout(canvas, metaLayout, marginH, y)
            y += metaLayout.height.toFloat()
        }

        y += 5f
        val accentLinePaint = Paint().apply {
            color = accentColor
            strokeWidth = 1.5f
        }
        canvas.drawLine(marginH, y, pageWidth - marginH, y, accentLinePaint)
        y += 8f

        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = baseFs * 0.85f
            typeface = boldTf
            letterSpacing = letterSpace + 0.05f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = baseFs * 0.96f
            typeface = regularTf
            letterSpacing = letterSpace
        }
        val subheadPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = baseFs * 0.96f
            typeface = boldTf
            letterSpacing = letterSpace
        }
        val dividerPaint = Paint().apply {
            color = borderColor
            strokeWidth = 0.8f
        }

        val bodyStartY = y
        var bodyEndY = y

        if (cardPage.notesSectionItems.isNotEmpty()) {
            bodyEndY = drawIngredientsColumn(
                canvas, marginH, bodyStartY, contentW,
                "Notes & Nutrition", cardPage.notesSectionItems,
                sectionPaint, bodyPaint, dividerPaint, lineMult, itemGap
            )
        } else if (cardPage.isSingleColumn) {
            var curY = bodyStartY
            if (cardPage.ingredientsHeading != null && cardPage.ingredients.isNotEmpty()) {
                curY = drawIngredientsColumn(
                    canvas, marginH, curY, contentW,
                    cardPage.ingredientsHeading, cardPage.ingredients,
                    sectionPaint, bodyPaint, dividerPaint, lineMult, itemGap
                ) + 8f
            }
            if (cardPage.stepsHeading != null && cardPage.steps.isNotEmpty()) {
                curY = drawStepsColumn(
                    canvas, marginH, curY, contentW,
                    cardPage.stepsHeading, cardPage.steps,
                    sectionPaint, bodyPaint, subheadPaint, dividerPaint, lineMult, itemGap
                )
            }
            bodyEndY = curY
        } else {
            val colGap = if (format == CardFormat.US_LETTER) 16f else 11f
            val leftW = (contentW - colGap) * format.leftColFraction
            val rightW = (contentW - colGap) * (1f - format.leftColFraction)
            val rightX = marginH + leftW + colGap

            val leftEnd = if (cardPage.ingredientsHeading != null && cardPage.ingredients.isNotEmpty()) {
                drawIngredientsColumn(
                    canvas, marginH, bodyStartY, leftW,
                    cardPage.ingredientsHeading, cardPage.ingredients,
                    sectionPaint, bodyPaint, dividerPaint, lineMult, itemGap
                )
            } else bodyStartY

            val rightEnd = if (cardPage.stepsHeading != null && cardPage.steps.isNotEmpty()) {
                drawStepsColumn(
                    canvas, rightX, bodyStartY, rightW,
                    cardPage.stepsHeading, cardPage.steps,
                    sectionPaint, bodyPaint, subheadPaint, dividerPaint, lineMult, itemGap
                )
            } else bodyStartY

            bodyEndY = max(leftEnd, rightEnd)
        }

        // Footer notes
        val footer = cardPage.notesFooter
        if (!footer.isNullOrBlank()) {
            val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedColor
                textSize = baseFs * 0.82f
                typeface = regularTf
                letterSpacing = letterSpace
            }
            val footerLayout = buildLayout(footer, footerPaint, contentW.toInt(), 1.3f)
            val footerY = (bodyEndY + 8f).coerceAtMost(pageHeight - marginV - footerLayout.height - 6f)
            canvas.drawLine(marginH, footerY - 4f, pageWidth - marginH, footerY - 4f, dividerPaint)
            drawLayout(canvas, footerLayout, marginH, footerY)
        }
    }

    private fun drawIngredientsColumn(
        canvas: Canvas,
        x: Float,
        startY: Float,
        width: Float,
        heading: String,
        items: List<String>,
        sectionPaint: TextPaint,
        bodyPaint: TextPaint,
        dividerPaint: Paint,
        lineMult: Float,
        itemGap: Float
    ): Float {
        var y = startY
        val headLayout = buildLayout(heading.uppercase(), sectionPaint, width.toInt().coerceAtLeast(40), 1.2f)
        drawLayout(canvas, headLayout, x, y)
        y += headLayout.height + 2f
        canvas.drawLine(x, y, x + width, y, dividerPaint)
        y += 5f

        val bulletIndent = bodyPaint.textSize * 0.9f
        for (item in items) {
            canvas.drawText("•", x, y + bodyPaint.textSize * 0.9f, bodyPaint)
            val layout = buildLayout(item, bodyPaint, (width - bulletIndent).toInt().coerceAtLeast(30), lineMult)
            drawLayout(canvas, layout, x + bulletIndent, y)
            y += layout.height + itemGap
        }
        return y
    }

    private fun drawStepsColumn(
        canvas: Canvas,
        x: Float,
        startY: Float,
        width: Float,
        heading: String,
        steps: List<RecipeStepItem>,
        sectionPaint: TextPaint,
        bodyPaint: TextPaint,
        subheadPaint: TextPaint,
        dividerPaint: Paint,
        lineMult: Float,
        itemGap: Float
    ): Float {
        var y = startY
        val headLayout = buildLayout(heading.uppercase(), sectionPaint, width.toInt().coerceAtLeast(40), 1.2f)
        drawLayout(canvas, headLayout, x, y)
        y += headLayout.height + 2f
        canvas.drawLine(x, y, x + width, y, dividerPaint)
        y += 5f

        val numIndent = bodyPaint.textSize * 1.45f
        for (step in steps) {
            when (step) {
                is RecipeStepItem.Subhead -> {
                    y += 2f
                    val layout = buildLayout(step.title, subheadPaint, width.toInt().coerceAtLeast(30), lineMult)
                    drawLayout(canvas, layout, x, y)
                    y += layout.height + itemGap
                }
                is RecipeStepItem.NumberedStep -> {
                    canvas.drawText("${step.number}.", x, y + bodyPaint.textSize * 0.9f, bodyPaint)
                    val layout = buildLayout(step.text, bodyPaint, (width - numIndent).toInt().coerceAtLeast(30), lineMult)
                    drawLayout(canvas, layout, x + numIndent, y)
                    y += layout.height + itemGap
                }
            }
        }
        return y
    }

    private fun buildLayout(text: String, paint: TextPaint, width: Int, lineMult: Float): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width.coerceAtLeast(10))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, lineMult)
            .setIncludePad(false)
            .build()
    }

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun isPageInRanges(pageIndex: Int, ranges: Array<out PageRange>): Boolean {
        return ranges.any { pageIndex in it.start..it.end }
    }
}
