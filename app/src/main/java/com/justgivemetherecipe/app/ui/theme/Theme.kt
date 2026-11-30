package com.justgivemetherecipe.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeTheme

// App Chrome Palette — inspired by Classic Cream editorial kitchen studio
private val TerracottaPrimary = Color(0xFF9E3B24)
private val TerracottaLight = Color(0xFFE08E6D)
private val WarmStageBg = Color(0xFFE9E4D9)
private val WarmCreamSurface = Color(0xFFFFFDF9)
private val WarmOatContainer = Color(0xFFF4F1EA)
private val WarmBorder = Color(0xFFD5CFC2)
private val EditorialInk = Color(0xFF1F2421)
private val EditorialMuted = Color(0xFF555555)
private val SageSecondary = Color(0xFF1D4E4E)
private val SageContainer = Color(0xFFE6EFE9)

private val DarkStageBg = Color(0xFF14181B)
private val DarkCardSurface = Color(0xFF1E2428)
private val DarkContainer = Color(0xFF272F35)
private val DarkBorder = Color(0xFF3A444C)
private val DarkInk = Color(0xFFECEFF1)
private val DarkMuted = Color(0xFFB0BEC5)

private val LightColors = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFBE7E1),
    onPrimaryContainer = Color(0xFF4A160B),
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = Color(0xFF103131),
    background = WarmStageBg,
    onBackground = EditorialInk,
    surface = WarmCreamSurface,
    onSurface = EditorialInk,
    surfaceVariant = WarmOatContainer,
    onSurfaceVariant = EditorialMuted,
    outline = WarmBorder,
    outlineVariant = Color(0xFFE2DDD1)
)

private val DarkColors = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = Color(0xFF3A1308),
    primaryContainer = Color(0xFF5D2315),
    onPrimaryContainer = Color(0xFFFFDBD0),
    secondary = Color(0xFF80CBC4),
    onSecondary = Color(0xFF003734),
    secondaryContainer = Color(0xFF1B4341),
    onSecondaryContainer = Color(0xFFB2DFDB),
    background = DarkStageBg,
    onBackground = DarkInk,
    surface = DarkCardSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkContainer,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    outlineVariant = Color(0xFF2D353C)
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
    val isDark: Boolean
)

fun RecipeTheme.toCardPalette(): RecipeCardPalette = RecipeCardPalette(
    cardBg = Color(cardBgHex),
    ink = Color(inkHex),
    mutedInk = Color(mutedInkHex),
    accent = Color(accentHex),
    border = Color(borderHex),
    isDark = isDark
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
        letterSpacing = 0.4.sp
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
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
