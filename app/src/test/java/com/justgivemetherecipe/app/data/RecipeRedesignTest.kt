package com.justgivemetherecipe.app.data

import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.CardHeaderDecoration
import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeRedesignTest {

    @Test
    fun themesMatchExtensionSpecAndMigration() {
        assertEquals(11, RecipeTheme.entries.size)
        assertEquals(RecipeTheme.SOFT_OAT, RecipeTheme.fromId(null))
        assertEquals(RecipeTheme.SOFT_OAT, RecipeTheme.fromId("unknown-id"))
        assertEquals(RecipeTheme.EDITORIAL_CLEAN, RecipeTheme.fromId("theme-mono"))

        val monoThemes = RecipeTheme.entries.filter { it.printsMonochrome }.toSet()
        assertEquals(setOf(RecipeTheme.MIDNIGHT_KITCHEN, RecipeTheme.CHALKBOARD), monoThemes)

        assertEquals(CardHeaderDecoration.FULL_BLEED_HEADER_BAND, RecipeTheme.BLUE_ENAMEL.headerDecoration)
        assertEquals(CardHeaderDecoration.TOP_GINGHAM_STRIP, RecipeTheme.RED_GINGHAM.headerDecoration)
        assertEquals(
            9,
            RecipeTheme.entries.count { it.headerDecoration == CardHeaderDecoration.NONE }
        )
    }

    @Test
    fun cardFormatOrderWraparoundAndLabels() {
        assertEquals(
            listOf(
                CardFormat.PHONE_COOK,
                CardFormat.INDEX_3X5,
                CardFormat.INDEX_4X6,
                CardFormat.INDEX_5X7,
                CardFormat.US_LETTER
            ),
            CardFormat.entries
        )
        assertEquals("1 of 5", CardFormat.PHONE_COOK.positionLabel)
        assertEquals("2 of 5", CardFormat.INDEX_3X5.positionLabel)
        assertEquals("3 of 5", CardFormat.INDEX_4X6.positionLabel)
        assertEquals("4 of 5", CardFormat.INDEX_5X7.positionLabel)
        assertEquals("5 of 5", CardFormat.US_LETTER.positionLabel)

        assertEquals(CardFormat.INDEX_3X5, CardFormat.PHONE_COOK.next())
        assertEquals(CardFormat.PHONE_COOK, CardFormat.US_LETTER.next())
        assertEquals(CardFormat.US_LETTER, CardFormat.PHONE_COOK.previous())
        assertEquals(CardFormat.INDEX_5X7, CardFormat.US_LETTER.previous())
    }

    @Test
    fun fixedIndexCardsKeepFontSizeAndSplitOverflow() {
        val longIngredients = (1..18).joinToString("\n") { "$it cup ingredient item number $it for testing wrap" }
        val longSteps = (1..14).joinToString("\n") { "Step number $it with detailed cooking instructions to force card pagination." }
        val longRecipe = RecipeData(
            title = "Very Long Test Recipe",
            times = "Prep: 20 mins | Cook: 40 mins",
            yieldText = "8 servings",
            ingredientsText = longIngredients,
            stepsText = longSteps,
            notes = "Store in an airtight container for up to 5 days."
        )

        listOf(CardFormat.INDEX_3X5, CardFormat.INDEX_4X6, CardFormat.INDEX_5X7).forEach { fmt ->
            val result = CardPaginator.paginate(longRecipe, fmt, RecipeFont.SERIF, RecipeTheme.SOFT_OAT)
            assertEquals("Font size must stay fixed for ${fmt.name}", fmt.maxFsPt, result.fontSizePt, 0.001f)
            assertTrue("Expected multi-card split for ${fmt.name}", result.pages.size > 1)
            assertEquals(1, result.pages.first().pageIndex)
            assertEquals(result.pages.size, result.pages.last().totalPages)
        }
    }

    @Test
    fun redGinghamDeductsTopRibbonHeightFromUsableSpace() {
        assertEquals(12f, CardPaginator.ginghamStripHeightPt(CardFormat.INDEX_3X5), 0.001f)
        assertEquals(16f, CardPaginator.ginghamStripHeightPt(CardFormat.INDEX_4X6), 0.001f)
        assertEquals(16f, CardPaginator.ginghamStripHeightPt(CardFormat.INDEX_5X7), 0.001f)
        assertEquals(16f, CardPaginator.ginghamStripHeightPt(CardFormat.US_LETTER), 0.001f)

        val sample = RecipeParser.sampleTortillaRecipe()
        val oatResult = CardPaginator.paginate(sample, CardFormat.INDEX_3X5, RecipeFont.SERIF, RecipeTheme.SOFT_OAT)
        val ginghamResult = CardPaginator.paginate(sample, CardFormat.INDEX_3X5, RecipeFont.SERIF, RecipeTheme.RED_GINGHAM)
        assertEquals(CardFormat.INDEX_3X5.maxFsPt, ginghamResult.fontSizePt, 0.001f)
        assertTrue(ginghamResult.pages.size >= oatResult.pages.size)
    }

    @Test
    fun shareFormatterOutputsExpectedPlainTextLayout() {
        val recipe = RecipeData(
            title = "Simple Toast",
            times = "5 mins",
            yieldText = "2 slices",
            ingredientsText = "2 slices sourdough bread\n1 tbsp butter",
            stepsText = "**Prep:**\nToast bread until golden.\nSpread butter while warm.",
            notes = "Best served hot.",
            sourceUrl = "https://example.com/toast"
        )
        val expected = """
            Simple Toast
            5 mins  |  Yield: 2 slices

            Ingredients:
            • 2 slices sourdough bread
            • 1 tbsp butter

            Instructions:
            Prep:
            1. Toast bread until golden.
            2. Spread butter while warm.

            Notes: Best served hot.

            Source: https://example.com/toast
        """.trimIndent()
        assertEquals(expected, RecipeShareFormatter.format(recipe))
    }
}
