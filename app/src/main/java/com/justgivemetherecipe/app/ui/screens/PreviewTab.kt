package com.justgivemetherecipe.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.ui.components.RecipeCardView
import com.justgivemetherecipe.app.ui.viewmodel.StudioUiState

@Composable
fun PreviewTab(
    state: StudioUiState,
    onSelectFormat: (CardFormat) -> Unit,
    onOpenStyleSheet: () -> Unit,
    onRefit: () -> Unit,
    onPrint: () -> Unit,
    onSaveDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sticky compact format & style bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Format quick chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CardFormat.entries.forEach { fmt ->
                        FilterChip(
                            selected = state.format == fmt,
                            onClick = { onSelectFormat(fmt) },
                            label = { Text(fmt.shortLabel) },
                            modifier = Modifier.testTag("format_chip_${fmt.id}")
                        )
                    }
                }

                // Theme/Font summary trigger + Set Default + Refit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onOpenStyleSheet,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_style_controls_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(state.theme.cardBgHex))
                                .border(1.dp, Color(state.theme.borderHex), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(state.theme.accentHex))
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${state.theme.displayName} · ${state.font.displayName.substringBefore(" (")}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = onSaveDefault,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("quick_save_default_button")
                    ) {
                        Icon(
                            imageVector = if (state.defaultSavedFeedback) {
                                Icons.Rounded.BookmarkAdded
                            } else {
                                Icons.Rounded.BookmarkBorder
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(
                                if (state.defaultSavedFeedback) R.string.action_saved_default
                                else R.string.action_set_default
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Scrollable card stage
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("card_stage_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Preview meta readout pill (faithful to workspace.html .preview-meta-bar)
            item(key = "meta_bar") {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = state.paginated.readoutText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("size_readout_pill")
                    )
                }
            }

            // Paginated recipe cards
            items(
                items = state.paginated.pages,
                key = { page -> "card_page_${page.pageIndex}_${state.format.id}" }
            ) { page ->
                RecipeCardView(
                    page = page,
                    format = state.format,
                    theme = state.theme,
                    font = state.font,
                    fontSizePt = state.paginated.fontSizePt,
                    lineHeightMultiplier = state.paginated.lineHeightMultiplier,
                    itemGapDp = state.paginated.itemGapDp,
                    dyslexiaBoost = state.dyslexiaBoost,
                    modifier = Modifier.testTag("recipe_card_page_${page.pageIndex}")
                )
            }

            // Action footer bar (Print / Save PDF + Refit Layout)
            item(key = "stage_actions") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    Button(
                        onClick = onPrint,
                        modifier = Modifier.testTag("stage_print_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_print_pdf))
                    }
                    OutlinedButton(
                        onClick = onRefit,
                        modifier = Modifier.testTag("stage_refit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_refit))
                    }
                }
            }
        }
    }
}
