package com.justgivemetherecipe.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Print
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.model.StudioTab
import com.justgivemetherecipe.app.ui.components.StyleControlsSheet
import com.justgivemetherecipe.app.ui.viewmodel.RecipeStudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    viewModel: RecipeStudioViewModel,
    onPrintRecipe: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showStyleSheet by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }

    // Return to Recipe Card from secondary tabs on back press
    BackHandler(enabled = state.activeTab != StudioTab.CARD) {
        viewModel.selectTab(StudioTab.CARD)
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompact = maxWidth < 600.dp
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "${stringResource(R.string.app_name)} v$versionName",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        TextButton(
                            onClick = { viewModel.cycleFormat() },
                            modifier = Modifier.testTag("topbar_format_button")
                        ) {
                            Text(
                                text = state.format.shortLabel,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        val isSaved by viewModel.isCurrentRecipeSaved.collectAsState()
                        IconButton(
                            onClick = { viewModel.saveCurrentRecipe() },
                            modifier = Modifier.testTag("topbar_save_button")
                        ) {
                            Icon(
                                imageVector = SixPointedStar,
                                contentDescription = "Save Recipe",
                                tint = if (isSaved) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = onPrintRecipe,
                            modifier = Modifier.testTag("topbar_print_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Print,
                                contentDescription = stringResource(R.string.cd_print_pdf),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                if (isCompact) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = state.activeTab == StudioTab.CARD,
                            onClick = { viewModel.selectTab(StudioTab.CARD) },
                            icon = {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null)
                            },
                            label = { Text(stringResource(R.string.nav_card)) },
                            modifier = Modifier.testTag("nav_tab_card")
                        )
                        NavigationBarItem(
                            selected = state.activeTab == StudioTab.EDIT,
                            onClick = { viewModel.selectTab(StudioTab.EDIT) },
                            icon = {
                                Icon(Icons.Rounded.EditNote, contentDescription = null)
                            },
                            label = { Text(stringResource(R.string.nav_edit)) },
                            modifier = Modifier.testTag("nav_tab_edit")
                        )
                        NavigationBarItem(
                            selected = state.activeTab == StudioTab.GALLERY,
                            onClick = { viewModel.selectTab(StudioTab.GALLERY) },
                            icon = {
                                Icon(Icons.Rounded.AutoAwesomeMosaic, contentDescription = null)
                            },
                            label = { Text(stringResource(R.string.nav_gallery)) },
                            modifier = Modifier.testTag("nav_tab_gallery")
                        )
                        NavigationBarItem(
                            selected = state.activeTab == StudioTab.SAVED,
                            onClick = { viewModel.selectTab(StudioTab.SAVED) },
                            icon = {
                                Icon(
                                    imageVector = SixPointedStar,
                                    contentDescription = null,
                                    tint = if (state.activeTab == StudioTab.SAVED) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            label = { Text("Saved") },
                            modifier = Modifier.testTag("nav_tab_saved")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!isCompact) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationRailItem(
                            selected = state.activeTab == StudioTab.CARD,
                            onClick = { viewModel.selectTab(StudioTab.CARD) },
                            icon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_card)) },
                            modifier = Modifier.testTag("rail_tab_card")
                        )
                        NavigationRailItem(
                            selected = state.activeTab == StudioTab.EDIT,
                            onClick = { viewModel.selectTab(StudioTab.EDIT) },
                            icon = { Icon(Icons.Rounded.EditNote, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_edit)) },
                            modifier = Modifier.testTag("rail_tab_edit")
                        )
                        NavigationRailItem(
                            selected = state.activeTab == StudioTab.GALLERY,
                            onClick = { viewModel.selectTab(StudioTab.GALLERY) },
                            icon = { Icon(Icons.Rounded.AutoAwesomeMosaic, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_gallery)) },
                            modifier = Modifier.testTag("rail_tab_gallery")
                        )
                        NavigationRailItem(
                            selected = state.activeTab == StudioTab.SAVED,
                            onClick = { viewModel.selectTab(StudioTab.SAVED) },
                            icon = { 
                                Icon(
                                    imageVector = SixPointedStar,
                                    contentDescription = null,
                                    tint = if (state.activeTab == StudioTab.SAVED) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurfaceVariant
                                ) 
                            },
                            label = { Text("Saved") },
                            modifier = Modifier.testTag("rail_tab_saved")
                        )
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (isExpanded && state.activeTab != StudioTab.GALLERY) {
                        // Canonical split studio layout on tablets/ChromeOS (matches desktop workspace.html)
                        Row(modifier = Modifier.fillMaxSize()) {
                            EditorTab(
                                state = state,
                                onUrlChange = viewModel::updateUrlInput,
                                onExtractUrl = { viewModel.extractRecipeFromUrl() },
                                onRawPasteChange = viewModel::updateRawPasteText,
                                onAutoSplit = viewModel::autoSplitPastedText,
                                onLoadSample = viewModel::loadSampleTortilla,
                                onTitleChange = viewModel::updateTitle,
                                onTimesChange = viewModel::updateTimes,
                                onYieldChange = viewModel::updateYield,
                                onIngredientsChange = viewModel::updateIngredients,
                                onStepsChange = viewModel::updateSteps,
                                onNotesChange = viewModel::updateNotes,
                                onPrint = onPrintRecipe,
                                onRefit = viewModel::refitLayout,
                                modifier = Modifier.width(400.dp)
                            )
                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            PreviewTab(
                                state = state,
                                onRefit = viewModel::refitLayout,
                                onPrint = onPrintRecipe,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        when (state.activeTab) {
                            StudioTab.CARD -> PreviewTab(
                                state = state,
                                onRefit = viewModel::refitLayout,
                                onPrint = onPrintRecipe
                            )
                            StudioTab.EDIT -> EditorTab(
                                state = state,
                                onUrlChange = viewModel::updateUrlInput,
                                onExtractUrl = { viewModel.extractRecipeFromUrl() },
                                onRawPasteChange = viewModel::updateRawPasteText,
                                onAutoSplit = viewModel::autoSplitPastedText,
                                onLoadSample = viewModel::loadSampleTortilla,
                                onTitleChange = viewModel::updateTitle,
                                onTimesChange = viewModel::updateTimes,
                                onYieldChange = viewModel::updateYield,
                                onIngredientsChange = viewModel::updateIngredients,
                                onStepsChange = viewModel::updateSteps,
                                onNotesChange = viewModel::updateNotes,
                                onPrint = onPrintRecipe,
                                onRefit = viewModel::refitLayout
                            )
                            StudioTab.GALLERY -> GalleryTab(
                                state = state,
                                onSelectGalleryFormat = viewModel::selectGalleryFormat,
                                onApplyStyle = viewModel::applyStyleFromGallery
                            )
                            StudioTab.SAVED -> SavedTab(
                                savedRecipes = viewModel.savedRecipes,
                                onLoadRecipe = viewModel::loadSavedRecipe,
                                onDeleteRecipe = viewModel::deleteSavedRecipe,
                                onRenameRecipe = viewModel::renameSavedRecipe,
                                onMoveRecipe = viewModel::moveSavedRecipe
                            )
                        }
                    }
                }
            }
        }

        if (showStyleSheet) {
            StyleControlsSheet(
                selectedFormat = state.format,
                selectedTheme = state.theme,
                selectedFont = state.font,
                dyslexiaBoost = state.dyslexiaBoost,
                defaultSavedFeedback = state.defaultSavedFeedback,
                onSelectFormat = viewModel::selectFormat,
                onSelectTheme = viewModel::selectTheme,
                onSelectFont = viewModel::selectFont,
                onToggleDyslexiaBoost = viewModel::setDyslexiaBoost,
                onSaveDefault = viewModel::saveCurrentAsDefault,
                onDismiss = { showStyleSheet = false }
            )
        }

        if (state.showDuplicateWarning) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissDuplicateWarning() },
                title = { Text("Duplicate Recipe") },
                text = { Text("A recipe with the title \"${state.recipe.title}\" already exists. Do you want to overwrite it or save as a duplicate?") },
                confirmButton = {
                    TextButton(onClick = { viewModel.saveCurrentRecipe(overwriteDuplicate = true) }) {
                        Text("Overwrite")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissDuplicateWarning() }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

val SixPointedStar: ImageVector
    get() = ImageVector.Builder(
        name = "SixPointedStar",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 2f)
        lineTo(14.89f, 7f)
        lineTo(20.66f, 7f)
        lineTo(17.77f, 12f)
        lineTo(20.66f, 17f)
        lineTo(14.89f, 17f)
        lineTo(12f, 22f)
        lineTo(9.11f, 17f)
        lineTo(3.34f, 17f)
        lineTo(6.23f, 12f)
        lineTo(3.34f, 7f)
        lineTo(9.11f, 7f)
        close()
    }.build()
