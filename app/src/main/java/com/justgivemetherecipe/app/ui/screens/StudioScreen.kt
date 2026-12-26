package com.justgivemetherecipe.app.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.data.CardPaginator
import com.justgivemetherecipe.app.data.RecipeParser
import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeTheme
import com.justgivemetherecipe.app.ui.components.RecipeCardView
import com.justgivemetherecipe.app.ui.components.SatinButton
import com.justgivemetherecipe.app.ui.components.StageBackground
import com.justgivemetherecipe.app.ui.components.WorkspaceSidebar
import com.justgivemetherecipe.app.ui.theme.JustGiveMeTheRecipeTheme
import com.justgivemetherecipe.app.ui.theme.LoraFontFamily
import com.justgivemetherecipe.app.ui.theme.NotebookColors
import com.justgivemetherecipe.app.ui.theme.PlusJakartaFontFamily
import com.justgivemetherecipe.app.ui.theme.SkinColors
import com.justgivemetherecipe.app.ui.theme.ThemeSkin
import com.justgivemetherecipe.app.ui.theme.toSkin
import com.justgivemetherecipe.app.ui.viewmodel.RecipeStudioViewModel
import com.justgivemetherecipe.app.ui.viewmodel.StudioUiState
import kotlinx.coroutines.launch

@Composable
fun StudioScreen(
    viewModel: RecipeStudioViewModel,
    onPrintRecipe: () -> Unit,
    onShareRecipe: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val savedRecipes by viewModel.savedRecipes.collectAsStateWithLifecycle()
    val isCurrentRecipeSaved by viewModel.isCurrentRecipeSaved.collectAsStateWithLifecycle()

    StudioWorkspaceContent(
        state = state,
        savedRecipes = savedRecipes,
        isCurrentRecipeSaved = isCurrentRecipeSaved,
        onCycleFormat = viewModel::cycleFormat,
        onSaveToRecipeBox = { viewModel.saveToRecipeBox(overwriteDuplicate = false) },
        onReplaceDuplicate = { viewModel.saveToRecipeBox(overwriteDuplicate = true) },
        onSaveDuplicateAsCopy = viewModel::saveAsCopy,
        onDismissDuplicatePrompt = viewModel::dismissDuplicateSavePrompt,
        onSelectSavedRecipe = viewModel::selectSavedRecipe,
        onRequestRenameSaved = viewModel::requestRenameSelected,
        onDismissRenameDialog = viewModel::dismissRenameDialog,
        onConfirmRenameSaved = viewModel::confirmRenameSelected,
        onRequestRemoveSaved = viewModel::requestRemoveSelected,
        onDismissRemoveDialog = viewModel::dismissRemoveDialog,
        onConfirmRemoveSaved = viewModel::confirmRemoveSelected,
        onSelectTheme = viewModel::selectTheme,
        onSelectFont = viewModel::selectFont,
        onSelectUnitMode = viewModel::selectUnitMode,
        onSelectDefaultUnitMode = viewModel::selectDefaultUnitMode,
        onSaveDefaults = viewModel::saveCurrentAsDefault,
        onPrint = onPrintRecipe,
        onShare = onShareRecipe,
        onUpdateUrlInput = viewModel::updateUrlInput,
        onExtractFromUrl = { viewModel.extractRecipeFromUrl() },
        onUpdateRawPaste = viewModel::updateRawPasteText,
        onAutoSplitRawPaste = viewModel::autoSplitPastedText,
        onLoadSample = viewModel::loadSampleTortilla,
        onClearRecipe = viewModel::clearRecipe,
        onUpdateTitle = viewModel::updateTitle,
        onUpdateTimes = viewModel::updateTimes,
        onUpdateYield = viewModel::updateYield,
        onUpdateIngredients = viewModel::updateIngredients,
        onUpdateSteps = viewModel::updateSteps,
        onUpdateNotes = viewModel::updateNotes,
        onUpdateSourceUrl = viewModel::updateSourceUrl,
        onRefit = viewModel::refitLayout,
        onClearSnackbar = viewModel::clearSnackbar
    )
}

@Composable
fun StudioWorkspaceContent(
    state: StudioUiState,
    savedRecipes: List<RecipeData>,
    isCurrentRecipeSaved: Boolean,
    onCycleFormat: (Int) -> Unit = {},
    onSaveToRecipeBox: () -> Unit = {},
    onReplaceDuplicate: () -> Unit = {},
    onSaveDuplicateAsCopy: () -> Unit = {},
    onDismissDuplicatePrompt: () -> Unit = {},
    onSelectSavedRecipe: (String) -> Unit = {},
    onRequestRenameSaved: () -> Unit = {},
    onDismissRenameDialog: () -> Unit = {},
    onConfirmRenameSaved: (String) -> Unit = {},
    onRequestRemoveSaved: () -> Unit = {},
    onDismissRemoveDialog: () -> Unit = {},
    onConfirmRemoveSaved: () -> Unit = {},
    onSelectTheme: (RecipeTheme) -> Unit = {},
    onSelectFont: (RecipeFont) -> Unit = {},
    onSelectUnitMode: (com.justgivemetherecipe.app.model.UnitMode) -> Unit = {},
    onSelectDefaultUnitMode: (com.justgivemetherecipe.app.model.UnitMode) -> Unit = {},
    onSaveDefaults: () -> Unit = {},
    onPrint: () -> Unit = {},
    onShare: () -> Unit = {},
    onUpdateUrlInput: (String) -> Unit = {},
    onExtractFromUrl: () -> Unit = {},
    onUpdateRawPaste: (String) -> Unit = {},
    onAutoSplitRawPaste: () -> Unit = {},
    onLoadSample: () -> Unit = {},
    onClearRecipe: () -> Unit = {},
    onUpdateTitle: (String) -> Unit = {},
    onUpdateTimes: (String) -> Unit = {},
    onUpdateYield: (String) -> Unit = {},
    onUpdateIngredients: (String) -> Unit = {},
    onUpdateSteps: (String) -> Unit = {},
    onUpdateNotes: (String) -> Unit = {},
    onUpdateSourceUrl: (String) -> Unit = {},
    onRefit: () -> Unit = {},
    onClearSnackbar: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearSnackbar()
        }
    }

    val skin = state.theme.toSkin()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(skin.sidebarBrush)
    ) {
        val isExpanded = maxWidth >= 840.dp

        // The status bar always sits on the dark sidebar colour. The navigation bar sits on the
        // sidebar on wide screens and on the counter on phones.
        val view = LocalView.current
        val lightNavigationIcons = isExpanded || skin.stageIsDark
        SideEffect {
            (view.context as? Activity)?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = !lightNavigationIcons
                }
            }
        }

        if (isExpanded) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    WorkspaceSidebar(
                        state = state,
                        savedRecipes = savedRecipes,
                        isCurrentRecipeSaved = isCurrentRecipeSaved,
                        onCycleFormat = onCycleFormat,
                        onSaveToRecipeBox = onSaveToRecipeBox,
                        onSelectSavedRecipe = onSelectSavedRecipe,
                        onRequestRenameSaved = onRequestRenameSaved,
                        onRequestRemoveSaved = onRequestRemoveSaved,
                        onSelectTheme = onSelectTheme,
                        onSelectFont = onSelectFont,
                        onSelectUnitMode = onSelectUnitMode,
                        onSelectDefaultUnitMode = onSelectDefaultUnitMode,
                        onSaveDefaults = onSaveDefaults,
                        onPrint = onPrint,
                        onShare = onShare,
                        onUpdateUrlInput = onUpdateUrlInput,
                        onExtractFromUrl = onExtractFromUrl,
                        onUpdateRawPaste = onUpdateRawPaste,
                        onAutoSplitRawPaste = onAutoSplitRawPaste,
                        onLoadSample = onLoadSample,
                        onClearRecipe = onClearRecipe,
                        onUpdateTitle = onUpdateTitle,
                        onUpdateTimes = onUpdateTimes,
                        onUpdateYield = onUpdateYield,
                        onUpdateIngredients = onUpdateIngredients,
                        onUpdateSteps = onUpdateSteps,
                        onUpdateNotes = onUpdateNotes,
                        onUpdateSourceUrl = onUpdateSourceUrl,
                        onRefit = onRefit,
                        modifier = Modifier.width(300.dp)
                    )
                    VerticalDivider(thickness = 1.dp, color = SkinColors.SidebarDivider)
                    StageBackground(
                        skin = skin,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        RecipeStage(
                            state = state,
                            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 56.dp, bottom = 20.dp),
                            modifier = Modifier.fillMaxSize()
                        )
                        // Floating top-right quick-save star matching desktop workspace.html
                        SatinButton(
                            onClick = onSaveToRecipeBox,
                            corner = 22.dp,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (isCurrentRecipeSaved) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Save to Recipe Box",
                                tint = if (isCurrentRecipeSaved) {
                                    NotebookColors.PrimaryTerracotta
                                } else {
                                    NotebookColors.BrandTitle
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        } else {
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            BackHandler(enabled = drawerState.isOpen) {
                scope.launch { drawerState.close() }
            }

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = Color.Transparent,
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .background(skin.sidebarBrush, DrawerDefaults.shape)
                    ) {
                        WorkspaceSidebar(
                            state = state,
                            savedRecipes = savedRecipes,
                            isCurrentRecipeSaved = isCurrentRecipeSaved,
                            onCycleFormat = onCycleFormat,
                            onSaveToRecipeBox = onSaveToRecipeBox,
                            onSelectSavedRecipe = { id ->
                                onSelectSavedRecipe(id)
                                scope.launch { drawerState.close() }
                            },
                            onRequestRenameSaved = onRequestRenameSaved,
                            onRequestRemoveSaved = onRequestRemoveSaved,
                            onSelectTheme = onSelectTheme,
                            onSelectFont = onSelectFont,
                            onSelectUnitMode = onSelectUnitMode,
                            onSelectDefaultUnitMode = onSelectDefaultUnitMode,
                            onSaveDefaults = onSaveDefaults,
                            onPrint = {
                                scope.launch { drawerState.close() }
                                onPrint()
                            },
                            onShare = {
                                scope.launch { drawerState.close() }
                                onShare()
                            },
                            onUpdateUrlInput = onUpdateUrlInput,
                            onExtractFromUrl = onExtractFromUrl,
                            onUpdateRawPaste = onUpdateRawPaste,
                            onAutoSplitRawPaste = onAutoSplitRawPaste,
                            onLoadSample = onLoadSample,
                            onClearRecipe = onClearRecipe,
                            onUpdateTitle = onUpdateTitle,
                            onUpdateTimes = onUpdateTimes,
                            onUpdateYield = onUpdateYield,
                            onUpdateIngredients = onUpdateIngredients,
                            onUpdateSteps = onUpdateSteps,
                            onUpdateNotes = onUpdateNotes,
                            onUpdateSourceUrl = onUpdateSourceUrl,
                            onRefit = onRefit,
                            onCloseDrawer = { scope.launch { drawerState.close() } }
                        )
                    }
                }
            ) {
                StageBackground(skin = skin, modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            CompactTopBar(
                                skin = skin,
                                formatLabel = state.format.shortLabel,
                                isSaved = isCurrentRecipeSaved,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onCycleFormat = { onCycleFormat(1) },
                                onSave = onSaveToRecipeBox,
                                onPrint = onPrint
                            )
                        }
                    ) { innerPadding ->
                        RecipeStage(
                            state = state,
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 14.dp,
                                bottom = innerPadding.calculateBottomPadding() + 14.dp
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = innerPadding.calculateTopPadding())
                        )
                    }
                }
            }
        }
    }

    // Shared Virtual Recipe Box Dialogs
    val duplicateTitle = state.duplicateSavePromptTitle
    if (duplicateTitle != null) {
        AlertDialog(
            onDismissRequest = onDismissDuplicatePrompt,
            containerColor = NotebookColors.SidebarSurface,
            title = {
                Text(
                    text = "Duplicate recipe title",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = NotebookColors.BrandTitle
                )
            },
            text = {
                Text(
                    text = "A recipe named \"$duplicateTitle\" is already in your Recipe Box. Replace it or save as a copy?",
                    fontFamily = PlusJakartaFontFamily,
                    color = NotebookColors.MainInk
                )
            },
            confirmButton = {
                TextButton(onClick = onReplaceDuplicate) {
                    Text("Replace existing", color = NotebookColors.PrimaryTerracotta, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = onSaveDuplicateAsCopy) {
                        Text("Save as copy", color = NotebookColors.MainInk)
                    }
                    TextButton(onClick = onDismissDuplicatePrompt) {
                        Text("Cancel", color = NotebookColors.MutedText)
                    }
                }
            }
        )
    }

    if (state.showRenameDialog) {
        val currentTitle = savedRecipes
            .firstOrNull { it.id == state.selectedSavedRecipeId }
            ?.title
            ?: ""
        var draftTitle by remember(currentTitle) { mutableStateOf(currentTitle) }
        AlertDialog(
            onDismissRequest = onDismissRenameDialog,
            containerColor = NotebookColors.SidebarSurface,
            title = {
                Text(
                    text = "Rename recipe",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = NotebookColors.BrandTitle
                )
            },
            text = {
                OutlinedTextField(
                    value = draftTitle,
                    onValueChange = { draftTitle = it },
                    label = { Text("Recipe title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = { onConfirmRenameSaved(draftTitle) }) {
                    Text("Rename", color = NotebookColors.PrimaryTerracotta, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRenameDialog) {
                    Text("Cancel", color = NotebookColors.MutedText)
                }
            }
        )
    }

    if (state.showRemoveConfirmDialog) {
        val selectedTitle = savedRecipes
            .firstOrNull { it.id == state.selectedSavedRecipeId }
            ?.displayTitle
            ?: "this recipe"
        AlertDialog(
            onDismissRequest = onDismissRemoveDialog,
            containerColor = NotebookColors.SidebarSurface,
            title = {
                Text(
                    text = "Remove recipe?",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = NotebookColors.BrandTitle
                )
            },
            text = {
                Text(
                    text = "Remove \"$selectedTitle\" from your Virtual Recipe Box?",
                    fontFamily = PlusJakartaFontFamily,
                    color = NotebookColors.MainInk
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmRemoveSaved) {
                    Text("Remove", color = NotebookColors.PrimaryTerracotta, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRemoveDialog) {
                    Text("Cancel", color = NotebookColors.MutedText)
                }
            }
        )
    }
}

@Composable
private fun CompactTopBar(
    skin: ThemeSkin,
    formatLabel: String,
    isSaved: Boolean,
    onOpenMenu: () -> Unit,
    onCycleFormat: () -> Unit,
    onSave: () -> Unit,
    onPrint: () -> Unit
) {
    Box(modifier = Modifier.background(skin.sidebarBrush)) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenMenu) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Open menu",
                        tint = SkinColors.SidebarText
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.logo_horizontal_navy),
                    contentDescription = "Just Give Me the Recipe!",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(37.dp)
                        .widthIn(max = 112.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.width(6.dp))
                SatinButton(
                    onClick = onCycleFormat,
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text(
                        text = formatLabel,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onSave, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Save to Recipe Box",
                        tint = if (isSaved) SkinColors.FocusRing else SkinColors.SidebarText
                    )
                }
                IconButton(onClick = onPrint, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = "Print recipe",
                        tint = SkinColors.SidebarText
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = SkinColors.SidebarDivider)
        }
    }
}

@Composable
private fun RecipeStage(
    state: StudioUiState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    // Padding goes inside the scroll so cards and their shadows run off the screen edge, not a cut line.
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        state.paginated.pages.forEach { page ->
            RecipeCardView(
                page = page,
                format = state.format,
                theme = state.theme,
                font = state.font,
                fontSizePt = state.paginated.fontSizePt,
                lineHeightMultiplier = state.paginated.lineHeightMultiplier,
                itemGapDp = state.paginated.itemGapDp
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ---------- Compose Previews ----------

private fun previewState(
    theme: RecipeTheme,
    format: CardFormat,
    font: RecipeFont = RecipeFont.SERIF,
    recipe: RecipeData = RecipeParser.sampleTortillaRecipe()
): StudioUiState = StudioUiState(
    recipe = recipe,
    format = format,
    theme = theme,
    font = font,
    paginated = CardPaginator.paginate(recipe, format, font, theme)
)

@Preview(name = "Phone Soft Oat", device = Devices.PHONE, showSystemUi = true)
@Composable
fun PhoneSoftOatPreview() {
    JustGiveMeTheRecipeTheme {
        StudioWorkspaceContent(
            state = previewState(RecipeTheme.SOFT_OAT, CardFormat.PHONE_COOK),
            savedRecipes = listOf(RecipeParser.sampleTortillaRecipe()),
            isCurrentRecipeSaved = false
        )
    }
}

@Preview(
    name = "Tablet Blue Enamel 4x6",
    device = "spec:width=1280dp,height=800dp,dpi=240",
    showSystemUi = true
)
@Composable
fun TabletBlueEnamelPreview() {
    JustGiveMeTheRecipeTheme {
        StudioWorkspaceContent(
            state = previewState(RecipeTheme.BLUE_ENAMEL, CardFormat.INDEX_4X6),
            savedRecipes = listOf(RecipeParser.sampleTortillaRecipe()),
            isCurrentRecipeSaved = true
        )
    }
}

@Preview(name = "Phone Red Gingham", device = Devices.PHONE, showSystemUi = true)
@Composable
fun PhoneRedGinghamPreview() {
    JustGiveMeTheRecipeTheme {
        StudioWorkspaceContent(
            state = previewState(RecipeTheme.RED_GINGHAM, CardFormat.PHONE_COOK),
            savedRecipes = emptyList(),
            isCurrentRecipeSaved = false
        )
    }
}

@Preview(name = "Phone Chalkboard 3x5 Multi-Card", device = Devices.PHONE, showSystemUi = true)
@Composable
fun PhoneChalkboardMultiCardPreview() {
    JustGiveMeTheRecipeTheme {
        StudioWorkspaceContent(
            state = previewState(RecipeTheme.CHALKBOARD, CardFormat.INDEX_3X5),
            savedRecipes = emptyList(),
            isCurrentRecipeSaved = false
        )
    }
}

@Preview(name = "Sidebar Theme Picker", widthDp = 320, heightDp = 1050)
@Composable
fun SidebarThemePickerPreview() {
    JustGiveMeTheRecipeTheme {
        WorkspaceSidebar(
            state = previewState(RecipeTheme.LEMON_BUTTER, CardFormat.INDEX_4X6),
            savedRecipes = listOf(RecipeParser.sampleTortillaRecipe()),
            isCurrentRecipeSaved = false,
            onCycleFormat = {},
            onSaveToRecipeBox = {},
            onSelectSavedRecipe = {},
            onRequestRenameSaved = {},
            onRequestRemoveSaved = {},
            onSelectTheme = {},
            onSelectFont = {},
            onSelectUnitMode = {},
            onSelectDefaultUnitMode = {},
            onSaveDefaults = {},
            onPrint = {},
            onShare = {},
            onUpdateUrlInput = {},
            onExtractFromUrl = {},
            onUpdateRawPaste = {},
            onAutoSplitRawPaste = {},
            onLoadSample = {},
            onClearRecipe = {},
            onUpdateTitle = {},
            onUpdateTimes = {},
            onUpdateYield = {},
            onUpdateIngredients = {},
            onUpdateSteps = {},
            onUpdateNotes = {},
            onUpdateSourceUrl = {},
            onRefit = {},
            modifier = Modifier.background(RecipeTheme.LEMON_BUTTER.toSkin().sidebarBrush),
            initialSettingsExpanded = true
        )
    }
}
