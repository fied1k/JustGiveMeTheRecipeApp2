package com.justgivemetherecipe.app.data

import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.UnitMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Port of Chrome extension tests/unit-conversions.test.js plus 95-ingredient,
 * butter-variation, yeast, black pepper, and priority collision tests.
 */
class UnitConverterTest {

    @Test
    fun usesUsCustomaryVolumeConstants() {
        assertEquals(236.5882365, UnitConverter.volumeToMilliliters(1.0, "cup")!!, 1e-9)
        assertEquals(14.78676478125, UnitConverter.volumeToMilliliters(1.0, "tbsp")!!, 1e-9)
        assertEquals(4.92892159375, UnitConverter.volumeToMilliliters(1.0, "tsp")!!, 1e-9)
    }

    @Test
    fun usesStandardAvoirdupoisWeightConstants() {
        assertEquals(28.349523125, UnitConverter.weightToGrams(1.0, "oz")!!, 1e-9)
        assertEquals(453.59237, UnitConverter.weightToGrams(1.0, "lb")!!, 1e-9)
    }

    @Test
    fun formatNumberAndParseQuantity() {
        assertEquals("120", UnitConverter.formatNumber(120.0))
        assertEquals("8.7", UnitConverter.formatNumber(8.7))
        assertEquals("1 1/2", UnitConverter.formatUsQuantity(1.5).replace("½", "1/2"))
        assertEquals(1.5, UnitConverter.parseQuantity("1 1/2")!!, 1e-9)
        assertEquals(0.5, UnitConverter.parseQuantity("½")!!, 1e-9)
        assertEquals(1.25, UnitConverter.parseQuantity("1¼")!!, 1e-9)
        assertEquals(0.75, UnitConverter.parseQuantity("0.75")!!, 1e-9)
        assertNull(UnitConverter.parseQuantity("abc"))
        assertNull(UnitConverter.parseQuantity(""))
        assertNull(UnitConverter.parseQuantity("1/0"))
    }

    @Test
    fun convertsVolumeToIngredientSpecificWeight() {
        assertEquals("≈ 120 g all-purpose flour", UnitConverter.convertLine("1 cup all-purpose flour", UnitMode.METRIC))
        assertEquals("≈ 237 g water", UnitConverter.convertLine("1 cup water", UnitMode.METRIC))
        assertEquals("≈ 28 g butter", UnitConverter.convertLine("2 tbsp butter", UnitMode.METRIC))
        assertEquals("≈ 213 g packed brown sugar", UnitConverter.convertLine("1 cup packed brown sugar", UnitMode.METRIC))
        assertEquals("≈ 200 g granulated sugar", UnitConverter.convertLine("1 cup granulated sugar", UnitMode.METRIC))
        assertEquals(
            "≈ 8.7 g Diamond Crystal kosher salt",
            UnitConverter.convertLine("1 tbsp Diamond Crystal kosher salt", UnitMode.METRIC)
        )
        assertEquals(
            "≈ 14 g Morton kosher salt",
            UnitConverter.convertLine("1 tbsp Morton kosher salt", UnitMode.METRIC)
        )
    }

    @Test
    fun recognizesMortonBrandAfterKosherSalt() {
        for (name in listOf(
            "kosher salt (Morton's)",
            "kosher salt (Morton\u2019s)",
            "kosher salt (Morton)",
            "kosher salt, Morton",
            "Morton\u2019s kosher salt"
        )) {
            assertEquals("≈ 4.8 g $name", UnitConverter.convertLine("1 tsp $name", UnitMode.METRIC))
        }
        assertEquals("≈ 2.9 g kosher salt", UnitConverter.convertLine("1 tsp kosher salt", UnitMode.METRIC))
        assertEquals(
            "≈ 2.9 g kosher salt (Diamond Crystal)",
            UnitConverter.convertLine("1 tsp kosher salt (Diamond Crystal)", UnitMode.METRIC)
        )
    }

    @Test
    fun usesAllSeventyDensitiesAndLeavesSeaSaltUnconverted() {
        assertEquals(1.0, UnitConverter.densityFor("water")!!, 1e-9)
        assertEquals(0.5368, UnitConverter.densityFor("bread flour")!!, 1e-9)
        assertEquals(0.97384, UnitConverter.densityFor("Morton kosher salt")!!, 1e-9)
        assertEquals("≈ 127 g bread flour", UnitConverter.convertLine("1 cup bread flour", UnitMode.METRIC))
        assertEquals("≈ 245 g buttermilk", UnitConverter.convertLine("1 cup buttermilk", UnitMode.METRIC))
        assertEquals("≈ 258 g peanut butter", UnitConverter.convertLine("1 cup peanut butter", UnitMode.METRIC))
        assertEquals("≈ 288 g salt", UnitConverter.convertLine("1 cup salt", UnitMode.METRIC))
        assertEquals("1 cup sea salt", UnitConverter.convertLine("1 cup sea salt", UnitMode.METRIC))

        assertEquals(95, UnitConverter.densities.size)
        assertEquals("≈ 115 g sifted flour", UnitConverter.convertLine("1 cup sifted flour", UnitMode.METRIC))
        assertEquals("≈ 120 g flour, sifted", UnitConverter.convertLine("1 cup flour, sifted", UnitMode.METRIC))
        assertEquals("≈ 145 g loosely packed brown sugar", UnitConverter.convertLine("1 cup loosely packed brown sugar", UnitMode.METRIC))
        assertEquals("≈ 213 g packed brown sugar", UnitConverter.convertLine("1 cup packed brown sugar", UnitMode.METRIC))
        assertEquals("≈ 244 g milk", UnitConverter.convertLine("8 oz milk", UnitMode.METRIC))
        assertEquals("≈ 227 g cheddar cheese", UnitConverter.convertLine("8 oz cheddar cheese", UnitMode.METRIC))
        assertEquals("≈ 227 g cream cheese", UnitConverter.convertLine("8 oz cream cheese", UnitMode.METRIC))
        assertEquals("14 oz can diced tomatoes", UnitConverter.convertLine("14 oz can diced tomatoes", UnitMode.US))
        for (ingredient in UnitConverter.densities) {
            val resolvedGPerCup = UnitConverter.densityFor(ingredient.label)!! * UnitConverter.CUP_ML
            assertEquals(
                "${ingredient.label} should resolve to its exact density",
                ingredient.gPerCup,
                resolvedGPerCup,
                1e-9
            )
        }
    }

    @Test
    fun convertsBlackPepperYeastAndButterVariations() {
        assertEquals(
            "≈ 2.3 g freshly ground black pepper",
            UnitConverter.convertLine("1 tsp freshly ground black pepper", UnitMode.METRIC)
        )
        assertEquals("≈ 6.9 g black pepper", UnitConverter.convertLine("1 tbsp black pepper", UnitMode.METRIC))

        assertEquals("≈ 7 g active dry yeast", UnitConverter.convertLine("2 1/4 tsp active dry yeast", UnitMode.METRIC))
        assertEquals("≈ 3.1 g instant yeast", UnitConverter.convertLine("1 tsp instant yeast", UnitMode.METRIC))
        assertEquals("1 tbsp nutritional yeast", UnitConverter.convertLine("1 tbsp nutritional yeast", UnitMode.METRIC))

        assertEquals("≈ 227 g melted butter", UnitConverter.convertLine("1 cup melted butter", UnitMode.METRIC))
        assertEquals("≈ 113 g creamed butter", UnitConverter.convertLine("1/2 cup creamed butter", UnitMode.METRIC))
        assertEquals("≈ 227 g salted butter", UnitConverter.convertLine("1 cup salted butter", UnitMode.METRIC))
        assertEquals("≈ 227 g unsalted butter", UnitConverter.convertLine("1 cup unsalted butter", UnitMode.METRIC))
        assertEquals("≈ 227 g softened butter", UnitConverter.convertLine("1 cup softened butter", UnitMode.METRIC))
        assertEquals("≈ 151 g whipped butter", UnitConverter.convertLine("1 cup whipped butter", UnitMode.METRIC))
        assertEquals("≈ 205 g clarified butter", UnitConverter.convertLine("1 cup clarified butter", UnitMode.METRIC))
        assertEquals("≈ 205 g ghee", UnitConverter.convertLine("1 cup ghee", UnitMode.METRIC))
        assertEquals("≈ 205 g browned butter", UnitConverter.convertLine("1 cup browned butter", UnitMode.METRIC))
        assertEquals("≈ 258 g peanut butter", UnitConverter.convertLine("1 cup peanut butter", UnitMode.METRIC))
    }

    @Test
    fun prioritizesCompoundIngredientsAndExcludesPowdersOrSeeds() {
        assertEquals("≈ 170 g milk chocolate chips", UnitConverter.convertLine("1 cup milk chocolate chips", UnitMode.METRIC))
        assertEquals("≈ 227 g cream cheese", UnitConverter.convertLine("1 cup cream cheese", UnitMode.METRIC))
        assertEquals("≈ 226 g coconut oil", UnitConverter.convertLine("1 cup coconut oil", UnitMode.METRIC))
        assertEquals("≈ 96 g almond flour", UnitConverter.convertLine("1 cup almond flour", UnitMode.METRIC))
        assertEquals("≈ 60 g panko breadcrumbs", UnitConverter.convertLine("1 cup panko breadcrumbs", UnitMode.METRIC))
        assertEquals("≈ 112 g breadcrumbs", UnitConverter.convertLine("1 cup breadcrumbs", UnitMode.METRIC))
        assertEquals("≈ 312 g sweetened condensed milk", UnitConverter.convertLine("1 cup sweetened condensed milk", UnitMode.METRIC))
        assertEquals("1 tsp onion powder", UnitConverter.convertLine("1 tsp onion powder", UnitMode.METRIC))
        assertEquals("1 tsp mustard seed", UnitConverter.convertLine("1 tsp mustard seed", UnitMode.METRIC))
    }

    @Test
    fun parsesMixedFractionsAndMeasurementsInsideInstructions() {
        assertEquals("≈ 355 g water", UnitConverter.convertLine("1 1/2 cups water", UnitMode.METRIC))
        assertEquals(
            "Add ≈ 237 g water and ≈ 14 g olive oil",
            UnitConverter.convertLine("Add 1 cup water and 1 tbsp olive oil", UnitMode.METRIC)
        )
    }

    @Test
    fun convertsWeightBackToIngredientSpecificUsVolume() {
        assertEquals("≈ 1 cup all-purpose flour", UnitConverter.convertLine("120 g all-purpose flour", UnitMode.US))
        assertEquals("≈ 1 cup water", UnitConverter.convertLine("237 mL water", UnitMode.US))
    }

    @Test
    fun convertsVolumeUnitsWithoutRequiringDensity() {
        val mlRes = UnitConverter.convertAmount("1", "cup", "ml", null, decimalPlaces = 1)
        assertTrue(mlRes.ok)
        assertEquals(236.6, mlRes.value!!, 1e-6)
        assertEquals("236.6 mL", mlRes.text)
        assertFalse(mlRes.approximate)

        val tbspRes = UnitConverter.convertAmount("1", "cup", "tbsp", null, decimalPlaces = 1)
        assertTrue(tbspRes.ok)
        assertEquals(16.0, tbspRes.value!!, 1e-6)
        assertEquals("16 tbsp", tbspRes.text)
        assertFalse(tbspRes.approximate)
    }

    @Test
    fun requiresIngredientForCrossDimensionConversion() {
        val missing = UnitConverter.convertAmount("1", "cup", "g", null)
        assertFalse(missing.ok)

        val valid = UnitConverter.convertAmount("1", "cup", "g", "all-purpose-flour")
        assertTrue(valid.ok)
        assertTrue(valid.approximate)
        assertEquals(120.0, valid.value!!, 0.2)
    }

    @Test
    fun rejectsInvalidAndNegativeConverterAmounts() {
        assertFalse(UnitConverter.convertAmount("-1", "cup", "ml", null).ok)
        assertFalse(UnitConverter.convertAmount("0", "cup", "ml", null).ok)
        assertFalse(UnitConverter.convertAmount("oops", "cup", "ml", null).ok)
    }

    @Test
    fun leavesUnsupportedIngredientsRangesTemperaturesAndWordBoundariesUnchanged() {
        assertEquals("1 cup unknown powder", UnitConverter.convertLine("1 cup unknown powder", UnitMode.METRIC))
        assertEquals("1-2 cups flour", UnitConverter.convertLine("1-2 cups flour", UnitMode.METRIC))
        assertEquals(
            "Bake at 350°F for 20 minutes",
            UnitConverter.convertLine("Bake at 350°F for 20 minutes", UnitMode.METRIC)
        )
        assertEquals("1 cupful flour", UnitConverter.convertLine("1 cupful flour", UnitMode.METRIC))
    }

    @Test
    fun applyUnitModeConvertsIngredientsAndStepsButSkipsSubheads() {
        val recipe = RecipeData(
            title = "Test",
            ingredientsText = "1 cup water\n1 cup sea salt",
            stepsText = "**By Hand:**\nAdd 1 cup water and mix.\nBake at 350°F."
        )
        val original = UnitConverter.applyUnitMode(recipe, UnitMode.ORIGINAL)
        assertEquals(recipe, original)

        val metric = UnitConverter.applyUnitMode(recipe, UnitMode.METRIC)
        assertEquals("≈ 237 g water\n1 cup sea salt", metric.ingredientsText)
        assertEquals("**By Hand:**\nAdd ≈ 237 g water and mix.\nBake at 350°F.", metric.stepsText)
        assertEquals("1 cup water\n1 cup sea salt", recipe.ingredientsText)
    }
}
