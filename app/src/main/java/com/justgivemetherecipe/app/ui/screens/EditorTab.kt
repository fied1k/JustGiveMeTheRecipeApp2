package com.justgivemetherecipe.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentPasteGo
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.model.UrlImportState
import com.justgivemetherecipe.app.ui.viewmodel.StudioUiState

@Composable
fun EditorTab(
    state: StudioUiState,
    onUrlChange: (String) -> Unit,
    onExtractUrl: () -> Unit,
    onRawPasteChange: (String) -> Unit,
    onAutoSplit: () -> Unit,
    onLoadSample: () -> Unit,
    onTitleChange: (String) -> Unit,
    onTimesChange: (String) -> Unit,
    onYieldChange: (String) -> Unit,
    onIngredientsChange: (String) -> Unit,
    onStepsChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onPrint: () -> Unit,
    onRefit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Extract from Recipe URL (Android counterpart to Chrome extension click)
            EditorSectionCard(title = stringResource(R.string.label_import_url)) {
                OutlinedTextField(
                    value = state.urlInput,
                    onValueChange = onUrlChange,
                    placeholder = { Text(stringResource(R.string.hint_recipe_url)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(onGo = { onExtractUrl() }),
                    trailingIcon = {
                        if (state.urlInput.isNotEmpty()) {
                            IconButton(
                                onClick = { onUrlChange("") },
                                modifier = Modifier.testTag("clear_url_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = stringResource(R.string.cd_clear_url)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recipe_url_input")
                )

                val isLoading = state.urlImportState is UrlImportState.Loading
                Button(
                    onClick = onExtractUrl,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("extract_url_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_extracting))
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_extract_url))
                    }
                }

                // Import status message
                when (val status = state.urlImportState) {
                    is UrlImportState.Success -> StatusBanner(
                        text = status.message,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    is UrlImportState.FallbackToRaw -> StatusBanner(
                        text = status.message,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    is UrlImportState.Error -> StatusBanner(
                        text = status.message,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                    else -> Unit
                }

                // Android Share Sheet tip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = stringResource(R.string.cd_share_tip),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Tip: In Chrome on Android, tap Share → JustGiveMeTheRecipe to card any recipe page directly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. Paste Raw / PDF Text + Auto-Split + Sample Tortilla
            EditorSectionCard(title = stringResource(R.string.label_raw_paste)) {
                OutlinedTextField(
                    value = state.rawPasteText,
                    onValueChange = onRawPasteChange,
                    placeholder = { Text(stringResource(R.string.hint_raw_paste)) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("raw_paste_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onAutoSplit,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auto_split_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPasteGo,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_auto_split),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onLoadSample,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("load_sample_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestaurantMenu,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_load_sample),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // 3. Direct Recipe Fields Editor
            EditorSectionCard(title = "Recipe Details") {
                OutlinedTextField(
                    value = state.recipe.title,
                    onValueChange = onTitleChange,
                    label = { Text(stringResource(R.string.label_recipe_title)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recipe_title_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.recipe.times,
                        onValueChange = onTimesChange,
                        label = { Text(stringResource(R.string.label_times)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("recipe_times_input")
                    )
                    OutlinedTextField(
                        value = state.recipe.yieldText,
                        onValueChange = onYieldChange,
                        label = { Text(stringResource(R.string.label_yield)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("recipe_yield_input")
                    )
                }

                OutlinedTextField(
                    value = state.recipe.ingredientsText,
                    onValueChange = onIngredientsChange,
                    label = { Text(stringResource(R.string.label_ingredients)) },
                    minLines = 5,
                    maxLines = 12,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recipe_ingredients_input")
                )

                OutlinedTextField(
                    value = state.recipe.stepsText,
                    onValueChange = onStepsChange,
                    label = { Text(stringResource(R.string.label_instructions)) },
                    minLines = 6,
                    maxLines = 16,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recipe_steps_input")
                )

                OutlinedTextField(
                    value = state.recipe.notes,
                    onValueChange = onNotesChange,
                    label = { Text(stringResource(R.string.label_notes)) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recipe_notes_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPrint,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_print_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_print_pdf))
                    }
                    OutlinedButton(
                        onClick = onRefit,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_refit_button")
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

@Composable
private fun EditorSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun StatusBanner(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = contentColor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
