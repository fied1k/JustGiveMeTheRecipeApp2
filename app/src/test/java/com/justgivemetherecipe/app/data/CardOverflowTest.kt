package com.justgivemetherecipe.app.data

import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.CardPage
import com.justgivemetherecipe.app.model.PaginatedCardResult
import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeStepItem
import com.justgivemetherecipe.app.model.RecipeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.ceil

/** Every word of a recipe has to land on a card, and every card has to have room for what is on it. */
class CardOverflowTest {

    private val bread = RecipeData(
        title = "Basic Homemade Bread",
        times = "Prep: 20 mins | Cook: 40 mins | Total: 60 mins",
        yieldText = "24",
        ingredientsText = """
            2 cups warm water (105° F)
            ¼ cup white sugar
            1 ½ TBSP active dry yeast
            5-6 cups flour (all-purpose flour OR bread flour)
            1 ½ tsp salt
            ¼ cup vegetable oil
        """.trimIndent(),
        stepsText = listOf(
            "In a large bowl, or a stand mixer, dissolve 2 TBSP of the sugar in the warm water. I just combine the " +
                "two and whisk slightly to dissolve the sugar. Stir in yeast. Allow to proof until yeast resembles a " +
                "creamy foam, about 5 minutes.",
            "Add in remaining sugar, salt, oil and 1 cup of the flour. Begin to mix, using a rubber scraper or the " +
                "dough hook on your stand mixer. Add the remaining flour one cup at a time, reserving the last cup of " +
                "flour to see if you need it. You might not use all of the flour. The dough should pull away and " +
                "clean the bowl, sticking on the bottom in a small circle about the size of a quarter. If your dough " +
                "does this with just 5 cups of flour, do not add more. However, if your dough still sticks to the " +
                "bowl, add more a couple tablespoons at a time until it cleans the bowl, sticking in just a small " +
                "circle on the bottom.",
            "Now knead dough for 7 minutes. Set a timer as a full knead is important! Place in a well oiled bowl, " +
                "and turn dough to coat. Cover with a damp cloth. Allow to rise in a warm area until doubled in bulk, " +
                "about 1 hour.",
            "Punch dough down. Knead for 1 minute and divide dough in half. Shape into loaves and place into two " +
                "greased 9x5 inch loaf pans. Allow to rise for 30 minutes, or until dough has risen 1 inch above pans.",
            "Bake at 350° F (175° C) for 30-40 minutes. Cool, brush with butter and enjoy!"
        ).joinToString("\n")
    )

    private fun words(count: Int, word: String) =
        (1..count).joinToString(" ") { "$word$it" + if (it % 13 == 0) "." else "" }

    @Test
    fun breadRecipeFitsOnEveryCardSize() = assertNothingLost(bread)

    @Test
    fun stepLongerThanACardContinuesOnTheNextOne() {
        val recipe = bread.copy(stepsText = "Preheat the oven.\n${words(420, "stir")}\nServe warm.")
        assertNothingLost(recipe)

        val steps = paginate(recipe, CardFormat.INDEX_4X6).pages.flatMap { it.steps }
        val parts = steps.filterIsInstance<RecipeStepItem.NumberedStep>().filter { it.number == 2 }
        assertTrue("Expected step 2 on more than one card", parts.size > 1)
        assertTrue(parts.drop(1).all { it.text.startsWith("(cont.)") })
    }

    @Test
    fun longIngredientListsAndNotesFit() {
        val ingredients = (1..40).joinToString("\n") { "$it tablespoons of ingredient number $it, toasted and ground" }
        assertNothingLost(bread.copy(ingredientsText = ingredients))
        assertNothingLost(bread.copy(ingredientsText = "1 cup flour\n${words(200, "grain")}"))
        assertNothingLost(bread.copy(notes = "Freezes well.\n${words(300, "note")}"))
    }

    @Test
    fun recipesWithAMissingPartFit() {
        assertNothingLost(bread.copy(ingredientsText = ""))
        assertNothingLost(bread.copy(stepsText = ""))
        assertNothingLost(RecipeData(title = ""))
    }

    @Test
    fun oversizedTitleMovesToTheNotes() {
        val recipe = bread.copy(title = words(80, "Title"), times = words(80, "time"))
        listOf(CardFormat.INDEX_3X5, CardFormat.INDEX_4X6, CardFormat.INDEX_5X7).forEach { format ->
            val pages = paginate(recipe, format).pages
            assertTrue(pages.first().title.endsWith("…"))
            val shown = pages.bodyText()
            assertTrue(squash(shown).contains(squash(recipe.displayTitle)))
            assertTrue(squash(shown).contains(squash(recipe.metaLine)))
        }
    }

    @Test
    fun subheadStaysWithTheStepUnderIt() {
        val steps = (1..14).joinToString("\n") { "**Part $it**\n${words(5 + it * 3, "mix")}" }
        listOf(CardFormat.INDEX_3X5, CardFormat.INDEX_4X6, CardFormat.INDEX_5X7).forEach { format ->
            val pages = paginate(bread.copy(stepsText = steps), format).pages
            pages.forEach { assertTrue(it.steps.lastOrNull() !is RecipeStepItem.Subhead) }
        }
    }

    @Test
    fun lineWrapperKeepsEveryCharacterAndBreaksLongWords() {
        val oneEmPerChar = { s: String -> s.length.toFloat() }
        assertEquals(listOf(4, 8, 12), LineWrapper.lineEnds("aaa bbb cccc", 5f, oneEmPerChar))
        assertEquals(listOf(5, 10, 12), LineWrapper.lineEnds("abcdefghijkl", 5f, oneEmPerChar))
        assertEquals(listOf(2, 3, 4), LineWrapper.lineEnds("a\n\nb", 5f, oneEmPerChar))
        assertEquals(listOf(0), LineWrapper.lineEnds("", 5f, oneEmPerChar))
    }

    private fun paginate(recipe: RecipeData, format: CardFormat): PaginatedCardResult =
        CardPaginator.paginate(recipe, format, RecipeFont.SERIF, RecipeTheme.CHALKBOARD)

    private fun assertNothingLost(recipe: RecipeData) {
        for (format in CardFormat.entries.filter { it != CardFormat.PHONE_COOK }) {
            for (font in RecipeFont.entries) {
                for (theme in RecipeTheme.entries) {
                    val result = CardPaginator.paginate(recipe, format, font, theme)
                    val label = "${format.name} ${font.name} ${theme.name}"
                    result.pages.forEach { page ->
                        val needed = page.leastHeightPt(format, font, result)
                        val available = format.heightInches * 72f
                        assertTrue(
                            "$label card ${page.pageIndex} of ${page.totalPages} needs $needed pt of $available pt",
                            needed <= available
                        )
                    }
                    assertEquals(label, squash(recipe.allText()), squash(result.pages.bodyText()))
                }
            }
        }
    }

    /** A deliberately low estimate that shares no code with the paginator: narrow letters and the least possible spacing. */
    private fun CardPage.leastHeightPt(format: CardFormat, font: RecipeFont, result: PaginatedCardResult): Float {
        val width = format.widthInches * 72f - 24f
        val body = result.fontSizePt * 0.96f
        fun height(text: String, columnPt: Float, sizePt: Float, lineHeight: Float): Float =
            ceil(text.length * 0.44f * font.widthFactor * sizePt / columnPt) * sizePt * lineHeight
        val bodyIndent = 14f
        val left = (if (isSingleColumn) width else width * format.leftColFraction) - bodyIndent
        val right = (if (isSingleColumn) width else width * (1f - format.leftColFraction)) - bodyIndent
        val ingredientsPt = ingredients.fold(0f) { h, it -> h + height(it, left, body, result.lineHeightMultiplier) }
        val stepsPt = steps.fold(0f) { h, it -> h + height(it.text(), right, body, result.lineHeightMultiplier) }
        val notesPt = notesSectionItems.fold(0f) { h, it -> h + height(it, width, body, result.lineHeightMultiplier) } +
            height(notesFooter.orEmpty(), width, result.fontSizePt * 0.82f, 1.3f)
        val titlePt = height(title, width, result.fontSizePt * 1.38f, 1.15f)
        val sectionHeadingPt = if (ingredients.isEmpty() && steps.isEmpty()) 0f else result.fontSizePt + 7f
        val marginsPt = CardPaginator.padVInches(format) * 72f + 12f
        return marginsPt + titlePt + sectionHeadingPt + maxOf(ingredientsPt, stepsPt) + notesPt
    }

    private fun RecipeStepItem.text(): String = when (this) {
        is RecipeStepItem.Subhead -> title
        is RecipeStepItem.NumberedStep -> text
    }

    /** All ingredients, then all steps, then the notes, as they are in the recipe. */
    private fun List<CardPage>.bodyText(): String = listOf(
        flatMap { it.ingredients },
        flatMap { page -> page.steps.map { it.text() } },
        flatMap { it.notesSectionItems + listOfNotNull(it.notesFooter) }
    ).flatten().joinToString(" ")

    private fun RecipeData.allText(): String =
        (ingredientList + parsedSteps.map { it.text() } + notes).joinToString(" ")

    private fun squash(text: String): String =
        text.replace("(cont.)", "").filterNot { it.isWhitespace() || it == '\u00A0' }
}
