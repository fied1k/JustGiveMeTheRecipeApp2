package com.justgivemetherecipe.app.model

import androidx.annotation.FontRes
import com.justgivemetherecipe.app.R

enum class CardFormat(
    val id: String,
    val shortLabel: String,
    val fullLabel: String,
    val widthInches: Float,
    val heightInches: Float,
    val maxFsPt: Float,
    val minFsPt: Float,
    val multiFsPt: Float,
    val leftColFraction: Float,
    val isSingleColumn: Boolean,
    val isFixedIndexCard: Boolean
) {
    PHONE_COOK(
        id = "size-phone",
        shortLabel = "Phone Cook",
        fullLabel = "Phone Cook View",
        widthInches = 4.06f,
        heightInches = 7.08f,
        maxFsPt = 16f,
        minFsPt = 16f,
        multiFsPt = 16f,
        leftColFraction = 1f,
        isSingleColumn = true,
        isFixedIndexCard = false
    ),
    US_LETTER(
        id = "size-letter",
        shortLabel = "US Letter",
        fullLabel = "US Letter (8.5\" x 11\")",
        widthInches = 8.5f,
        heightInches = 11.0f,
        maxFsPt = 20f,
        minFsPt = 9.5f,
        multiFsPt = 11f,
        leftColFraction = 0.33f,
        isSingleColumn = false,
        isFixedIndexCard = false
    ),
    INDEX_4X6(
        id = "size-4x6",
        shortLabel = "4x6 Card",
        fullLabel = "4x6 Index Card (6\" x 4\")",
        widthInches = 6.0f,
        heightInches = 4.0f,
        maxFsPt = 13f,
        minFsPt = 10f,
        multiFsPt = 10.5f,
        leftColFraction = 0.36f,
        isSingleColumn = false,
        isFixedIndexCard = true
    ),
    INDEX_3X5(
        id = "size-3x5",
        shortLabel = "3x5 Card",
        fullLabel = "3x5 Index Card (5\" x 3\")",
        widthInches = 5.0f,
        heightInches = 3.0f,
        maxFsPt = 11.5f,
        minFsPt = 9f,
        multiFsPt = 9.5f,
        leftColFraction = 0.38f,
        isSingleColumn = false,
        isFixedIndexCard = true
    ),
    INDEX_5X7(
        id = "size-5x7",
        shortLabel = "5x7 Card",
        fullLabel = "5x7 Index Card (7\" x 5\")",
        widthInches = 7.0f,
        heightInches = 5.0f,
        maxFsPt = 15f,
        minFsPt = 11f,
        multiFsPt = 12f,
        leftColFraction = 0.34f,
        isSingleColumn = false,
        isFixedIndexCard = true
    );

    companion object {
        fun fromId(id: String?): CardFormat = entries.find { it.id == id } ?: PHONE_COOK
    }
}

enum class RecipeTheme(
    val id: String,
    val displayName: String,
    val badge: String,
    val cardBgHex: Long,
    val inkHex: Long,
    val mutedInkHex: Long,
    val accentHex: Long,
    val borderHex: Long,
    val isDark: Boolean = false
) {
    CLASSIC_CREAM(
        id = "theme-classic",
        displayName = "Classic Cream",
        badge = "Warm Paper",
        cardBgHex = 0xFFFFFDF9,
        inkHex = 0xFF1F2421,
        mutedInkHex = 0xFF555555,
        accentHex = 0xFF9E3B24,
        borderHex = 0xFFD8CFC0
    ),
    EDITORIAL_CLEAN(
        id = "theme-editorial",
        displayName = "Editorial Clean",
        badge = "Crisp White",
        cardBgHex = 0xFFFFFFFF,
        inkHex = 0xFF1F2421,
        mutedInkHex = 0xFF4E5959,
        accentHex = 0xFF1D4E4E,
        borderHex = 0xFFCFD8D8
    ),
    SOFT_OAT(
        id = "theme-soft-oat",
        displayName = "Soft Oat (Low-Glare)",
        badge = "Low-Glare / Dyslexia",
        cardBgHex = 0xFFF8F1E3,
        inkHex = 0xFF1C1E1C,
        mutedInkHex = 0xFF4D4A42,
        accentHex = 0xFF24527A,
        borderHex = 0xFFDCD2BE
    ),
    BOTANICAL_SAGE(
        id = "theme-sage",
        displayName = "Botanical Sage",
        badge = "Soft Green",
        cardBgHex = 0xFFF4F7F4,
        inkHex = 0xFF1D2822,
        mutedInkHex = 0xFF495950,
        accentHex = 0xFF2D6A4F,
        borderHex = 0xFFC9D8CD
    ),
    HEIRLOOM_TERRACOTTA(
        id = "theme-terracotta",
        displayName = "Heirloom Terracotta",
        badge = "Parchment",
        cardBgHex = 0xFFFBF5EE,
        inkHex = 0xFF2B1E1A,
        mutedInkHex = 0xFF5E4C45,
        accentHex = 0xFFA44227,
        borderHex = 0xFFE0CBB9
    ),
    MIDNIGHT_KITCHEN(
        id = "theme-midnight",
        displayName = "Midnight Kitchen",
        badge = "Dark Mode",
        cardBgHex = 0xFF1B2024,
        inkHex = 0xFFECEFF1,
        mutedInkHex = 0xFFB0BEC5,
        accentHex = 0xFFE08E6D,
        borderHex = 0xFF323B42,
        isDark = true
    ),
    INK_SAVER_MONO(
        id = "theme-mono",
        displayName = "Ink-Saver Mono",
        badge = "High Contrast",
        cardBgHex = 0xFFFFFFFF,
        inkHex = 0xFF000000,
        mutedInkHex = 0xFF222222,
        accentHex = 0xFF000000,
        borderHex = 0xFFBBBBBB
    );

    companion object {
        fun fromId(id: String?): RecipeTheme = entries.find { it.id == id } ?: CLASSIC_CREAM
    }
}

enum class RecipeFont(
    val id: String,
    val displayName: String,
    val badge: String,
    val isDyslexiaFriendly: Boolean,
    @FontRes val fontResId: Int,
    val widthFactor: Float = 1.0f
) {
    SERIF(
        id = "font-serif",
        displayName = "Classic Serif (Lora)",
        badge = "Standard",
        isDyslexiaFriendly = false,
        fontResId = R.font.lora,
        widthFactor = 1.0f
    ),
    SANS(
        id = "font-sans",
        displayName = "Editorial Sans (Jakarta)",
        badge = "Standard",
        isDyslexiaFriendly = false,
        fontResId = R.font.plus_jakarta_sans,
        widthFactor = 1.02f
    ),
    SLAB(
        id = "font-slab",
        displayName = "Modern Slab (Roboto Slab)",
        badge = "Standard",
        isDyslexiaFriendly = false,
        fontResId = R.font.roboto_slab,
        widthFactor = 1.05f
    ),
    ANDIKA(
        id = "font-opendyslexic",
        displayName = "Andika (Dyslexia Literacy)",
        badge = "Dyslexia-Friendly",
        isDyslexiaFriendly = true,
        fontResId = R.font.andika,
        widthFactor = 1.12f
    ),
    ATKINSON(
        id = "font-atkinson",
        displayName = "Atkinson Hyperlegible",
        badge = "Dyslexia-Friendly",
        isDyslexiaFriendly = true,
        fontResId = R.font.atkinson_hyperlegible,
        widthFactor = 1.06f
    ),
    LEXEND(
        id = "font-lexend",
        displayName = "Lexend",
        badge = "Dyslexia-Friendly",
        isDyslexiaFriendly = true,
        fontResId = R.font.lexend,
        widthFactor = 1.10f
    ),
    VERDANA(
        id = "font-verdana",
        displayName = "Open Sans (Wide Sans)",
        badge = "Dyslexia-Friendly",
        isDyslexiaFriendly = true,
        fontResId = R.font.open_sans,
        widthFactor = 1.04f
    );

    companion object {
        fun fromId(id: String?): RecipeFont = entries.find { it.id == id } ?: SERIF
    }
}

sealed interface RecipeStepItem {
    data class Subhead(val title: String) : RecipeStepItem
    data class NumberedStep(val number: Int, val text: String) : RecipeStepItem
}

data class RecipeData(
    val id: String = java.util.UUID.randomUUID().toString(),
    val folder: String = "All Recipes",
    val title: String = "",
    val times: String = "",
    val yieldText: String = "",
    val ingredientsText: String = "",
    val stepsText: String = "",
    val notes: String = "",
    val sourceUrl: String = ""
) {
    val displayTitle: String
        get() = title.trim().ifEmpty { "Untitled Recipe" }

    val metaLine: String
        get() = buildList {
            if (times.isNotBlank()) add(times.trim())
            if (yieldText.isNotBlank()) add("Yield: ${yieldText.trim()}")
        }.joinToString("  |  ")

    val ingredientList: List<String>
        get() = ingredientsText
            .lines()
            .map { it.trim().replace(Regex("^[-•*▪▫]\\s*"), "") }
            .filter { it.isNotEmpty() }

    val parsedSteps: List<RecipeStepItem>
        get() {
            val result = mutableListOf<RecipeStepItem>()
            var stepNum = 1
            for (raw in stepsText.lines().map { it.trim() }.filter { it.isNotEmpty() }) {
                if (raw.startsWith("**") && raw.endsWith("**") && raw.length > 4) {
                    result.add(RecipeStepItem.Subhead(raw.removeSurrounding("**").trim()))
                } else {
                    val cleaned = raw.replace(Regex("^\\d+[.)]\\s*"), "")
                    result.add(RecipeStepItem.NumberedStep(stepNum, cleaned))
                    stepNum++
                }
            }
            return result
        }
}

data class CardPage(
    val pageIndex: Int,
    val totalPages: Int,
    val title: String,
    val metaText: String,
    val isSingleColumn: Boolean,
    val ingredientsHeading: String? = null,
    val ingredients: List<String> = emptyList(),
    val stepsHeading: String? = null,
    val steps: List<RecipeStepItem> = emptyList(),
    val notesFooter: String? = null,
    val notesSectionItems: List<String> = emptyList()
)

data class PaginatedCardResult(
    val pages: List<CardPage>,
    val fontSizePt: Float,
    val lineHeightMultiplier: Float,
    val itemGapDp: Float,
    val readoutText: String
)

sealed interface UrlImportState {
    data object Idle : UrlImportState
    data object Loading : UrlImportState
    data class Success(val message: String) : UrlImportState
    data class FallbackToRaw(val message: String) : UrlImportState
    data class Error(val message: String) : UrlImportState
}

enum class GalleryViewMode {
    ALL_FONTS,
    ALL_THEMES,
    SINGLE
}

enum class StudioTab {
    CARD,
    EDIT,
    GALLERY,
    SAVED
}
