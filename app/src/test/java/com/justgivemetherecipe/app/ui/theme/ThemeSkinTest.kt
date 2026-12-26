package com.justgivemetherecipe.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.model.RecipeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeSkinTest {

    private fun contrast(a: Color, b: Color): Float {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05f) / (lo + 0.05f)
    }

    @Test
    fun eachThemeUsesItsOwnCounter() {
        val expected = mapOf(
            RecipeTheme.CLASSIC_CREAM to R.drawable.bg_linen,
            RecipeTheme.EDITORIAL_CLEAN to R.drawable.bg_marble,
            RecipeTheme.SOFT_OAT to R.drawable.bg_walnut,
            RecipeTheme.BOTANICAL_SAGE to R.drawable.bg_maple,
            RecipeTheme.HEIRLOOM_TERRACOTTA to R.drawable.bg_terracotta,
            RecipeTheme.MIDNIGHT_KITCHEN to R.drawable.bg_slate,
            RecipeTheme.BLUE_ENAMEL to R.drawable.bg_subway,
            RecipeTheme.RED_GINGHAM to null,
            RecipeTheme.LEMON_BUTTER to R.drawable.bg_linen,
            RecipeTheme.BEET_PINK to R.drawable.bg_terrazzo,
            RecipeTheme.CHALKBOARD to R.drawable.bg_oak
        )
        assertEquals(expected, RecipeTheme.entries.associateWith { it.toSkin().backgroundRes })
    }

    @Test
    fun onlyGinghamAndLemonDrawPatterns() {
        assertEquals(
            mapOf(
                RecipeTheme.RED_GINGHAM to StagePattern.GINGHAM_CHECK,
                RecipeTheme.LEMON_BUTTER to StagePattern.LEMON_STRIPES
            ),
            RecipeTheme.entries.associateWith { it.toSkin().pattern }.filterValues { it != StagePattern.NONE }
        )
    }

    @Test
    fun saveButtonIsRedExceptOnTheRedSidebar() {
        RecipeTheme.entries.forEach {
            val expected = if (it == RecipeTheme.RED_GINGHAM) SatinStyle.NAVY else SatinStyle.RED
            assertEquals(it.name, expected, it.toSkin().saveButton)
        }
    }

    @Test
    fun sidebarTextStaysReadable() {
        RecipeTheme.entries.forEach { theme ->
            val skin = theme.toSkin()
            listOf(skin.sidebarTop, skin.sidebarBottom).forEach { bg ->
                val label = contrast(SkinColors.SidebarLabel.compositeOver(bg), bg)
                assertTrue("${theme.name} label contrast $label", label >= 4f)
            }
        }
    }
}
