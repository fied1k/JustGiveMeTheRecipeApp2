package com.justgivemetherecipe.app.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.model.RecipeTheme

enum class StagePattern { NONE, GINGHAM_CHECK, LEMON_STRIPES }

/** On-screen surroundings for a theme: sidebar colour and the counter behind the card. Never printed. */
data class ThemeSkin(
    val sidebarTop: Color,
    val sidebarBottom: Color,
    @DrawableRes val backgroundRes: Int?,
    val stageIsDark: Boolean = false,
    val pattern: StagePattern = StagePattern.NONE,
    val saveButton: SatinStyle = SatinStyle.RED
) {
    val sidebarBrush: Brush get() = Brush.verticalGradient(listOf(sidebarTop, sidebarBottom))
}

/** Satin button colours: a vertical sheen, an edge and the label. */
enum class SatinStyle(val top: Color, val bottom: Color, val edge: Color, val content: Color) {
    CREAM(Color(0xFFFFFAF0), Color(0xFFE6DCC4), Color(0xFF8D8269), Color(0xFF241F1A)),
    GOLD(Color(0xFFFFD978), Color(0xFFE3A62C), Color(0xFF8A5F0E), Color(0xFF2F2005)),
    RED(Color(0xFFF0485A), Color(0xFFBF1529), Color(0xFF6E0A16), Color.White),
    NAVY(Color(0xFF31497A), Color(0xFF14203A), Color(0xFF070D1A), Color.White),
    CONFIRM(Color(0xFFF3FAF6), Color(0xFFD3E8DA), Color(0xFF2D6A4F), Color(0xFF24573F))
}

object SkinColors {
    val SidebarText = Color(0xFFE9EDF5)
    val SidebarLabel = Color(0xC7FFFFFF)
    val SidebarError = Color(0xFFFFC9C9)
    val SidebarDivider = Color(0x26FFFFFF)
    val FocusRing = Color(0xFFFFD978)
    val DisabledFill = Color(0x12FFFFFF)
    val DisabledEdge = Color(0x26FFFFFF)
    val DisabledText = Color(0xA8FFFFFF)
    val TrackFill = Color(0xFF0A1220)
    val TrackText = Color(0xFFC3CDE0)
    val GinghamBase = Color(0xFFF6ECE4)
    val GinghamCheck = Color(0x70C4202F)
    val LemonStripe = Color(0x59F6C92F)
}

fun RecipeTheme.toSkin(): ThemeSkin = when (this) {
    RecipeTheme.CLASSIC_CREAM -> ThemeSkin(Color(0xFF5A4636), Color(0xFF3B2D22), R.drawable.bg_linen)
    RecipeTheme.EDITORIAL_CLEAN -> ThemeSkin(Color(0xFF235C5C), Color(0xFF123838), R.drawable.bg_marble)
    RecipeTheme.SOFT_OAT -> ThemeSkin(Color(0xFF1D2C47), Color(0xFF121C30), R.drawable.bg_walnut, stageIsDark = true)
    RecipeTheme.BOTANICAL_SAGE -> ThemeSkin(Color(0xFF2F5A45), Color(0xFF1C3A2C), R.drawable.bg_maple)
    RecipeTheme.HEIRLOOM_TERRACOTTA -> ThemeSkin(Color(0xFF4A2B22), Color(0xFF2E1A14), R.drawable.bg_terracotta, stageIsDark = true)
    RecipeTheme.MIDNIGHT_KITCHEN -> ThemeSkin(Color(0xFF1B1F23), Color(0xFF121417), R.drawable.bg_slate, stageIsDark = true)
    RecipeTheme.BLUE_ENAMEL -> ThemeSkin(Color(0xFF1F4EA8), Color(0xFF12316F), R.drawable.bg_subway)
    RecipeTheme.RED_GINGHAM -> ThemeSkin(
        Color(0xFFC22433), Color(0xFF8F1220),
        backgroundRes = null,
        pattern = StagePattern.GINGHAM_CHECK,
        // Red would disappear into the red gingham sidebar.
        saveButton = SatinStyle.NAVY
    )
    RecipeTheme.LEMON_BUTTER -> ThemeSkin(
        Color(0xFF2B6A43), Color(0xFF17412A), R.drawable.bg_linen,
        pattern = StagePattern.LEMON_STRIPES
    )
    RecipeTheme.BEET_PINK -> ThemeSkin(Color(0xFF6D1240), Color(0xFF420A27), R.drawable.bg_terrazzo)
    RecipeTheme.CHALKBOARD -> ThemeSkin(Color(0xFF2C5346), Color(0xFF19352C), R.drawable.bg_oak, stageIsDark = true)
}
