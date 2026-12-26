package com.justgivemetherecipe.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.model.CardHeaderDecoration
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeTheme

object NotebookColors {
    val StageBackground = Color(0xFFEFE9DD)
    val SidebarSurface = Color(0xFFFAF7F1)
    val SidebarBorder = Color(0xFFE2D9C8)
    val ControlSurface = Color(0xFFFFFFFF)
    val ControlHover = Color(0xFFF4EFE4)
    val ButtonBorder = Color(0xFFDCD2BF)
    val InputBorder = Color(0xFFCFC4AE)
    val PrimaryTerracotta = Color(0xFF9E3B24)
    val PrimaryTerracottaPressed = Color(0xFF87321E)
    val ActivePillBg = Color(0xFF2A2622)
    val MainInk = Color(0xFF2A2622)
    val BrandTitle = Color(0xFF5B3D22)
    val SectionLabel = Color(0xFF7A6C57)
    val MutedText = Color(0xFF6B5F4B)
    val DisabledBg = Color(0xFFF3EFE6)
    val DisabledText = Color(0xFF766C5B)
    val BlueEnamelHeaderBg = Color(0xFF1B479C)
    val RedGinghamRed = Color(0xFFC4202F)
}

private val LightColors = lightColorScheme(
    primary = NotebookColors.PrimaryTerracotta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFBE7E1),
    onPrimaryContainer = Color(0xFF4A160B),
    secondary = Color(0xFF24527A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8EFF6),
    onSecondaryContainer = Color(0xFF142B40),
    background = NotebookColors.StageBackground,
    onBackground = NotebookColors.MainInk,
    surface = NotebookColors.SidebarSurface,
    onSurface = NotebookColors.MainInk,
    surfaceVariant = NotebookColors.ControlHover,
    onSurfaceVariant = NotebookColors.MutedText,
    outline = NotebookColors.InputBorder,
    outlineVariant = NotebookColors.SidebarBorder,
    error = NotebookColors.PrimaryTerracotta,
    onError = Color.White
)

// Bundled offline FontFamilies
val LoraFontFamily = FontFamily(Font(R.font.lora, FontWeight.Normal))
val PlusJakartaFontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val RobotoSlabFontFamily = FontFamily(Font(R.font.roboto_slab, FontWeight.Normal))
val AndikaFontFamily = FontFamily(Font(R.font.andika, FontWeight.Normal))
val AtkinsonFontFamily = FontFamily(Font(R.font.atkinson_hyperlegible, FontWeight.Normal))
val LexendFontFamily = FontFamily(Font(R.font.lexend, FontWeight.Normal))
val OpenSansFontFamily = FontFamily(Font(R.font.open_sans, FontWeight.Normal))

fun RecipeFont.toComposeFontFamily(): FontFamily = when (this) {
    RecipeFont.SERIF -> LoraFontFamily
    RecipeFont.SANS -> PlusJakartaFontFamily
    RecipeFont.SLAB -> RobotoSlabFontFamily
    RecipeFont.ANDIKA -> AndikaFontFamily
    RecipeFont.ATKINSON -> AtkinsonFontFamily
    RecipeFont.LEXEND -> LexendFontFamily
    RecipeFont.VERDANA -> OpenSansFontFamily
}

data class RecipeCardPalette(
    val cardBg: Color,
    val ink: Color,
    val mutedInk: Color,
    val accent: Color,
    val border: Color,
    val isDark: Boolean,
    val headerDecoration: CardHeaderDecoration,
    val printsMonochrome: Boolean
)

fun RecipeTheme.toCardPalette(): RecipeCardPalette = RecipeCardPalette(
    cardBg = Color(cardBgHex),
    ink = Color(inkHex),
    mutedInk = Color(mutedInkHex),
    accent = Color(accentHex),
    border = Color(borderHex),
    isDark = isDark,
    headerDecoration = headerDecoration,
    printsMonochrome = printsMonochrome
)

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = LoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = LoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = LoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.66.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun JustGiveMeTheRecipeTheme(
    content: @Composable () -> Unit
) {
    // Warm-paper notebook chrome stays light; dark reading themes apply per recipe card.
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
