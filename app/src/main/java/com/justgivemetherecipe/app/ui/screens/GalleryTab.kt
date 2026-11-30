package com.justgivemetherecipe.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FormatLineSpacing
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.data.CardPaginator
import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.GalleryViewMode
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeTheme
import com.justgivemetherecipe.app.ui.components.RecipeCardView
import com.justgivemetherecipe.app.ui.viewmodel.StudioUiState

private data class GallerySlot(
    val id: String,
    val label: String,
    val badge: String,
    val theme: RecipeTheme,
    val font: RecipeFont
)

@Composable
fun GalleryTab(
    state: StudioUiState,
    onSelectViewMode: (GalleryViewMode) -> Unit,
    onSelectGalleryFormat: (CardFormat) -> Unit,
    onToggleDyslexiaBoost: (Boolean) -> Unit,
    onApplyStyle: (RecipeTheme, RecipeFont) -> Unit,
    modifier: Modifier = Modifier
) {
    val galleryFormats = remember {
        listOf(CardFormat.INDEX_4X6, CardFormat.PHONE_COOK, CardFormat.US_LETTER)
    }

    val slots = remember(state.galleryViewMode, state.theme, state.font) {
        when (state.galleryViewMode) {
            GalleryViewMode.ALL_FONTS -> {
                val orderedFonts = RecipeFont.entries.sortedByDescending { it.isDyslexiaFriendly }
                orderedFonts.map { f ->
                    GallerySlot(
                        id = "font_${f.id}",
                        label = f.displayName,
                        badge = f.badge,
                        theme = state.theme,
                        font = f
                    )
                }
            }
            GalleryViewMode.ALL_THEMES -> {
                RecipeTheme.entries.map { t ->
                    GallerySlot(
                        id = "theme_${t.id}",
                        label = t.displayName,
                        badge = t.badge,
                        theme = t,
                        font = state.font
                    )
                }
            }
            GalleryViewMode.SINGLE -> {
                listOf(
                    GallerySlot(
                        id = "single_${state.theme.id}_${state.font.id}",
                        label = "${state.theme.displayName} + ${state.font.displayName}",
                        badge = state.font.badge,
                        theme = state.theme,
                        font = state.font
                    )
                )
            }
        }
    }

    val headingText = when (state.galleryViewMode) {
        GalleryViewMode.ALL_FONTS -> "Comparing All Fonts — Theme: ${state.theme.displayName}"
        GalleryViewMode.ALL_THEMES -> "Comparing All Themes — Font: ${state.font.displayName}"
        GalleryViewMode.SINGLE -> "Interactive Preview — ${state.theme.displayName}"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Gallery control toolbar (faithful to mock-themes.html)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // View Mode selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.galleryViewMode == GalleryViewMode.ALL_FONTS,
                        onClick = { onSelectViewMode(GalleryViewMode.ALL_FONTS) },
                        label = { Text(stringResource(R.string.gallery_view_all_fonts)) },
                        modifier = Modifier.testTag("gallery_mode_all_fonts")
                    )
                    FilterChip(
                        selected = state.galleryViewMode == GalleryViewMode.ALL_THEMES,
                        onClick = { onSelectViewMode(GalleryViewMode.ALL_THEMES) },
                        label = { Text(stringResource(R.string.gallery_view_all_themes)) },
                        modifier = Modifier.testTag("gallery_mode_all_themes")
                    )
                    FilterChip(
                        selected = state.galleryViewMode == GalleryViewMode.SINGLE,
                        onClick = { onSelectViewMode(GalleryViewMode.SINGLE) },
                        label = { Text(stringResource(R.string.gallery_view_single)) },
                        modifier = Modifier.testTag("gallery_mode_single")
                    )
                }

                // Format + Dyslexia Spacing Boost toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    galleryFormats.forEach { fmt ->
                        FilterChip(
                            selected = state.galleryFormat == fmt,
                            onClick = { onSelectGalleryFormat(fmt) },
                            label = { Text(fmt.shortLabel) },
                            modifier = Modifier.testTag("gallery_format_${fmt.id}")
                        )
                    }
                    FilterChip(
                        selected = state.dyslexiaBoost,
                        onClick = { onToggleDyslexiaBoost(!state.dyslexiaBoost) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.dyslexiaBoost) {
                                    Icons.Rounded.Check
                                } else {
                                    Icons.Rounded.FormatLineSpacing
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(stringResource(R.string.label_dyslexia_boost)) },
                        modifier = Modifier.testTag("gallery_boost_chip")
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("gallery_card_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "gallery_header") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = headingText.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.gallery_tap_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(items = slots, key = { it.id }) { slot ->
                val paginated = remember(state.recipe, state.galleryFormat, slot.font, state.dyslexiaBoost) {
                    CardPaginator.paginate(
                        recipe = state.recipe,
                        format = state.galleryFormat,
                        font = slot.font,
                        dyslexiaBoost = state.dyslexiaBoost
                    )
                }
                val isCurrent = slot.theme == state.theme && slot.font == state.font
                val previewPage = paginated.pages.first()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onApplyStyle(slot.theme, slot.font) }
                        .testTag("gallery_slot_${slot.id}"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Slot header bar (matching mock-themes.html .slot-label)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(
                            width = if (isCurrent) 1.5.dp else 1.dp,
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = slot.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = slot.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            TextButton(
                                onClick = { onApplyStyle(slot.theme, slot.font) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isCurrent) "Active" else stringResource(R.string.action_apply_style),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    RecipeCardView(
                        page = previewPage,
                        format = state.galleryFormat,
                        theme = slot.theme,
                        font = slot.font,
                        fontSizePt = paginated.fontSizePt,
                        lineHeightMultiplier = paginated.lineHeightMultiplier,
                        itemGapDp = paginated.itemGapDp,
                        dyslexiaBoost = state.dyslexiaBoost,
                        compactPreview = true
                    )
                }
            }

            item { Spacer(modifier = Modifier.width(8.dp)) }
        }
    }
}
