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
    onSelectGalleryFormat: (CardFormat) -> Unit,
    onApplyStyle: (RecipeTheme, RecipeFont) -> Unit,
    modifier: Modifier = Modifier
) {
    // In this simplified single-preview screen, the single active slot relies on state.theme and state.font
    val slot = remember(state.theme, state.font) {
        GallerySlot(
            id = "single_${state.theme.id}_${state.font.id}",
            label = "${state.theme.displayName} + ${state.font.displayName}",
            badge = state.font.badge,
            theme = state.theme,
            font = state.font
        )
    }

    val galleryFormats = remember {
        listOf(CardFormat.INDEX_4X6, CardFormat.PHONE_COOK, CardFormat.US_LETTER)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
                // Dropdowns for Font and Color selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick and dirty substitute for a true dropdown to keep it "choice of fonts, choice of colors" 
                    // To do it natively without extra libs we can use horizontal scrolling chips for selection.
                    
                    // Colors
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Color Theme", style = MaterialTheme.typography.labelSmall)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RecipeTheme.entries.forEach { t ->
                                FilterChip(
                                    selected = state.theme == t,
                                    onClick = { onApplyStyle(t, state.font) },
                                    label = { Text(t.displayName) }
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Fonts
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Font Family", style = MaterialTheme.typography.labelSmall)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RecipeFont.entries.forEach { f ->
                                FilterChip(
                                    selected = state.font == f,
                                    onClick = { onApplyStyle(state.theme, f) },
                                    label = { Text(f.displayName) }
                                )
                            }
                        }
                    }
                }

                // Format & Set Default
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
                            label = { Text(fmt.shortLabel) }
                        )
                    }
                    
                    Spacer(Modifier.weight(1f))
                    
                    TextButton(onClick = { /* Could call a save default func if passed */ }) {
                        Text("Set as Default")
                    }
                }
            }
        }

        val paginated = remember(state.recipe, state.galleryFormat, slot.font, state.dyslexiaBoost) {
            CardPaginator.paginate(
                recipe = state.recipe,
                format = state.galleryFormat,
                font = slot.font,
                dyslexiaBoost = state.dyslexiaBoost
            )
        }
        val previewPage = paginated.pages.first()

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            RecipeCardView(
                page = previewPage,
                format = state.galleryFormat,
                theme = slot.theme,
                font = slot.font,
                fontSizePt = paginated.fontSizePt,
                lineHeightMultiplier = paginated.lineHeightMultiplier,
                itemGapDp = paginated.itemGapDp,
                dyslexiaBoost = state.dyslexiaBoost
            )
        }
    }
}
