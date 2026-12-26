package com.justgivemetherecipe.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justgivemetherecipe.app.R
import com.justgivemetherecipe.app.data.UnitConverter
import com.justgivemetherecipe.app.model.CardHeaderDecoration
import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeTheme
import com.justgivemetherecipe.app.model.UnitMode
import com.justgivemetherecipe.app.model.UrlImportState
import com.justgivemetherecipe.app.ui.theme.NotebookColors
import com.justgivemetherecipe.app.ui.theme.PlusJakartaFontFamily
import com.justgivemetherecipe.app.ui.theme.SatinStyle
import com.justgivemetherecipe.app.ui.theme.SkinColors
import com.justgivemetherecipe.app.ui.theme.toComposeFontFamily
import com.justgivemetherecipe.app.ui.theme.toSkin
import com.justgivemetherecipe.app.ui.viewmodel.StudioUiState

@Composable
fun WorkspaceSidebar(
    state: StudioUiState,
    savedRecipes: List<RecipeData>,
    isCurrentRecipeSaved: Boolean,
    onCycleFormat: (Int) -> Unit,
    onSaveToRecipeBox: () -> Unit,
    onSelectSavedRecipe: (String) -> Unit,
    onRequestRenameSaved: () -> Unit,
    onRequestRemoveSaved: () -> Unit,
    onSelectTheme: (RecipeTheme) -> Unit,
    onSelectFont: (RecipeFont) -> Unit,
    onSelectUnitMode: (UnitMode) -> Unit,
    onSelectDefaultUnitMode: (UnitMode) -> Unit,
    onSaveDefaults: () -> Unit,
    onPrint: () -> Unit,
    onShare: () -> Unit,
    onUpdateUrlInput: (String) -> Unit,
    onExtractFromUrl: () -> Unit,
    onUpdateRawPaste: (String) -> Unit,
    onAutoSplitRawPaste: () -> Unit,
    onLoadSample: () -> Unit,
    onClearRecipe: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onUpdateTimes: (String) -> Unit,
    onUpdateYield: (String) -> Unit,
    onUpdateIngredients: (String) -> Unit,
    onUpdateSteps: (String) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onUpdateSourceUrl: (String) -> Unit,
    onRefit: () -> Unit,
    modifier: Modifier = Modifier,
    onCloseDrawer: (() -> Unit)? = null,
    initialSettingsExpanded: Boolean = false,
    initialConverterExpanded: Boolean = false,
    initialEditExpanded: Boolean = false
) {
    val skin = state.theme.toSkin()
    var settingsExpanded by rememberSaveable { mutableStateOf(initialSettingsExpanded) }
    var converterExpanded by rememberSaveable { mutableStateOf(initialConverterExpanded) }
    var editExpanded by rememberSaveable { mutableStateOf(initialEditExpanded) }

    LaunchedEffect(state.urlImportState) {
        if (state.urlImportState is UrlImportState.FallbackToRaw) {
            editExpanded = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Brand Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_horizontal_navy),
                contentDescription = "Just Give Me the Recipe!",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(56.dp)
                    .widthIn(max = 220.dp)
                    .clip(RoundedCornerShape(9.dp))
            )
            if (onCloseDrawer != null) {
                IconButton(onClick = onCloseDrawer, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close sidebar",
                        tint = SkinColors.SidebarText
                    )
                }
            }
        }

        // FORMAT cycler
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionMicroLabel("FORMAT", SkinColors.SidebarLabel)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SquareIconButton(
                    icon = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous format",
                    onClick = { onCycleFormat(-1) }
                )
                // Recessed, not satin: this is a readout, the arrows are the buttons
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    color = SkinColors.TrackFill
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.format.shortLabel,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = state.format.positionLabel,
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 11.sp,
                            color = SkinColors.TrackText
                        )
                    }
                }
                SquareIconButton(
                    icon = Icons.Rounded.ChevronRight,
                    contentDescription = "Next format",
                    onClick = { onCycleFormat(1) }
                )
            }
            Text(
                text = state.paginated.readoutText,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 11.sp,
                color = SkinColors.SidebarLabel
            )
        }

        // RECIPE BOX section
        RecipeBoxSection(
            savedRecipes = savedRecipes,
            selectedSavedRecipeId = state.selectedSavedRecipeId,
            isCurrentRecipeSaved = isCurrentRecipeSaved,
            statusMessage = state.recipeBoxStatus?.message,
            statusIsError = state.recipeBoxStatus?.isError == true,
            saveStyle = skin.saveButton,
            onSave = onSaveToRecipeBox,
            onSelectSaved = onSelectSavedRecipe,
            onRename = onRequestRenameSaved,
            onRemove = onRequestRemoveSaved
        )

        // Expandable Settings card
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DisclosureButton(
                label = "Settings",
                expanded = settingsExpanded,
                style = SatinStyle.GOLD,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                onClick = { settingsExpanded = !settingsExpanded }
            )
            AnimatedVisibility(visible = settingsExpanded) {
                SettingsPanelContent(
                    selectedTheme = state.theme,
                    selectedFont = state.font,
                    defaultUnitMode = state.defaultUnitMode,
                    defaultSavedFeedback = state.defaultSavedFeedback,
                    onSelectTheme = onSelectTheme,
                    onSelectFont = onSelectFont,
                    onSelectDefaultUnitMode = onSelectDefaultUnitMode,
                    onSaveDefaults = onSaveDefaults
                )
            }
        }

        // MEASURES 3-way segmented control
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionMicroLabel("MEASURES", SkinColors.SidebarLabel)
            UnitModeSegmentedControl(
                selectedMode = state.unitMode,
                onSelectMode = onSelectUnitMode
            )
            Text(
                text = when (state.unitMode) {
                    UnitMode.ORIGINAL -> "Showing measurements as written."
                    UnitMode.METRIC -> "Weights & volumes converted to metric (grams/ml)."
                    UnitMode.US -> "Metric weights & volumes converted to US cups/spoons."
                },
                fontFamily = PlusJakartaFontFamily,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = SkinColors.SidebarLabel
            )
        }

        // Primary Actions: Print & Share
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SatinButton(
                onClick = onPrint,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Print,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Print",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            SatinButton(
                onClick = onShare,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Share",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = SkinColors.SidebarDivider)

        // Collapsible Cooking Unit Converter
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DisclosureButton(
                label = "Cooking unit converter",
                expanded = converterExpanded,
                onClick = { converterExpanded = !converterExpanded }
            )
            AnimatedVisibility(visible = converterExpanded) {
                CookingUnitConverterCard()
            }
        }

        // Collapsible Edit Recipe
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DisclosureButton(
                label = "Edit recipe",
                expanded = editExpanded,
                onClick = { editExpanded = !editExpanded }
            )
            AnimatedVisibility(visible = editExpanded) {
                EditRecipePanel(
                    state = state,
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
                    onRefit = onRefit
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionMicroLabel(text: String, color: Color = NotebookColors.MutedText) {
    Text(
        text = text.uppercase(),
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.66.sp,
        color = color
    )
}

@Composable
private fun SquareIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    SatinButton(
        onClick = onClick,
        modifier = Modifier.size(40.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun DisclosureButton(
    label: String,
    expanded: Boolean,
    onClick: () -> Unit,
    style: SatinStyle = SatinStyle.CREAM,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    SatinButton(
        onClick = onClick,
        style = style,
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            leadingIcon?.invoke()
            Text(
                text = label,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = if (expanded) "Collapse $label" else "Expand $label",
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun RecipeBoxSection(
    savedRecipes: List<RecipeData>,
    selectedSavedRecipeId: String?,
    isCurrentRecipeSaved: Boolean,
    statusMessage: String?,
    statusIsError: Boolean,
    saveStyle: SatinStyle,
    onSave: () -> Unit,
    onSelectSaved: (String) -> Unit,
    onRename: () -> Unit,
    onRemove: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val selectedRecipe = savedRecipes.firstOrNull { it.id == selectedSavedRecipeId }
    val hasSelection = selectedRecipe != null

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionMicroLabel("RECIPE BOX", SkinColors.SidebarLabel)

        SatinButton(
            onClick = onSave,
            style = saveStyle,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Icon(
                imageVector = if (isCurrentRecipeSaved) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isCurrentRecipeSaved) "Update in Recipe Box" else "Save to Recipe Box",
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            SatinButton(
                onClick = { menuExpanded = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedRecipe?.displayTitle
                        ?: if (savedRecipes.isEmpty()) "No saved recipes yet"
                        else "Saved recipes (${savedRecipes.size})",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = "Open saved recipes",
                    modifier = Modifier.size(18.dp)
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = NotebookColors.ControlSurface
            ) {
                if (savedRecipes.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                "No saved recipes yet",
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 13.sp,
                                color = NotebookColors.MutedText
                            )
                        },
                        onClick = { menuExpanded = false },
                        enabled = false
                    )
                } else {
                    savedRecipes.forEach { saved ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = saved.displayTitle,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = if (saved.id == selectedSavedRecipeId) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = NotebookColors.MainInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onSelectSaved(saved.id)
                            }
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RecipeBoxSecondaryButton(
                label = "Rename",
                enabled = hasSelection,
                onClick = onRename,
                modifier = Modifier.weight(1f)
            )
            RecipeBoxSecondaryButton(
                label = "Remove",
                enabled = hasSelection,
                onClick = onRemove,
                modifier = Modifier.weight(1f)
            )
        }

        if (!statusMessage.isNullOrBlank()) {
            Text(
                text = statusMessage,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = if (statusIsError) SkinColors.SidebarError else SkinColors.SidebarLabel
            )
        }
    }
}

@Composable
private fun RecipeBoxSecondaryButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SatinButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(38.dp)
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SettingsPanelContent(
    selectedTheme: RecipeTheme,
    selectedFont: RecipeFont,
    defaultUnitMode: UnitMode,
    defaultSavedFeedback: Boolean,
    onSelectTheme: (RecipeTheme) -> Unit,
    onSelectFont: (RecipeFont) -> Unit,
    onSelectDefaultUnitMode: (UnitMode) -> Unit,
    onSaveDefaults: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp)
            .padding(top = 2.dp, bottom = 6.dp)
            .satin(SatinStyle.CREAM)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Self-colored 11 Theme picker
            SectionMicroLabel("THEME")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                RecipeTheme.entries.forEach { theme ->
                    ThemePickerRow(
                        theme = theme,
                        selected = theme == selectedTheme,
                        onClick = { onSelectTheme(theme) }
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = NotebookColors.SidebarBorder)

            // Self-styled 7 Font picker in 2 groups
            SectionMicroLabel("FONT")
            val standardFonts = RecipeFont.entries.filter { !it.isDyslexiaFriendly }
            val dyslexiaFonts = RecipeFont.entries.filter { it.isDyslexiaFriendly }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "Standard",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = NotebookColors.MutedText
                )
                standardFonts.forEach { font ->
                    FontPickerRow(
                        font = font,
                        selected = font == selectedFont,
                        onClick = { onSelectFont(font) }
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Dyslexia-Friendly",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = NotebookColors.MutedText
                )
                dyslexiaFonts.forEach { font ->
                    FontPickerRow(
                        font = font,
                        selected = font == selectedFont,
                        onClick = { onSelectFont(font) }
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = NotebookColors.SidebarBorder)

            SectionMicroLabel("DEFAULT MEASURES")
            UnitModeSegmentedControl(
                selectedMode = defaultUnitMode,
                onSelectMode = onSelectDefaultUnitMode
            )

            SatinButton(
                onClick = onSaveDefaults,
                style = if (defaultSavedFeedback) SatinStyle.CONFIRM else SatinStyle.CREAM,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Text(
                    text = if (defaultSavedFeedback) "✓ Saved as defaults" else "Make these my defaults",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }

            // Installed version, read from the package so it always matches versionName
            val context = androidx.compose.ui.platform.LocalContext.current
            val versionName = androidx.compose.runtime.remember {
                runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
            }
            if (versionName != null) {
                Text(
                    text = "Version $versionName",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 11.sp,
                    color = NotebookColors.MutedText
                )
            }
        }
    }
}

@Composable
private fun ThemePickerRow(
    theme: RecipeTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val isBlueEnamel = theme.headerDecoration == CardHeaderDecoration.FULL_BLEED_HEADER_BAND
    val isRedGingham = theme.headerDecoration == CardHeaderDecoration.TOP_GINGHAM_STRIP
    val rowBg = if (isBlueEnamel) NotebookColors.BlueEnamelHeaderBg else Color(theme.cardBgHex)
    val accentColor = Color(theme.accentHex)
    val textColor = if (isBlueEnamel) Color.White else accentColor
    val borderColor = if (selected) textColor else Color(theme.borderHex)
    val shape = RoundedCornerShape(6.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(shape)
            .background(rowBg)
            .border(if (selected) 1.5.dp else 1.dp, borderColor, shape)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isBlueEnamel) {
            if (isRedGingham) {
                // Mini checkered gingham left bar
                Canvas(
                    modifier = Modifier
                        .width(8.dp)
                        .fillMaxHeight()
                ) {
                    drawRect(color = Color.White, size = size)
                    val cell = 4.dp.toPx()
                    val half = cell / 2f
                    val stripe = NotebookColors.RedGinghamRed.copy(alpha = 0.60f)
                    var x = 0f
                    while (x < size.width) {
                        drawRect(stripe, Offset(x, 0f), Size(minOf(half, size.width - x), size.height))
                        x += cell
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawRect(stripe, Offset(0f, y), Size(size.width, minOf(half, size.height - y)))
                        y += cell
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(accentColor)
                )
            }
        }
        Spacer(modifier = Modifier.width(if (isBlueEnamel) 12.dp else 10.dp))
        Text(
            text = theme.displayName,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected theme",
                tint = textColor,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(16.dp)
            )
        }
    }
}

@Composable
private fun FontPickerRow(
    font: RecipeFont,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    val bg = if (selected) NotebookColors.ControlHover else NotebookColors.ControlSurface
    val borderColor = if (selected) NotebookColors.ActivePillBg else NotebookColors.ButtonBorder

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = font.displayName,
            fontFamily = font.toComposeFontFamily(),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp,
            color = NotebookColors.MainInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected font",
                tint = NotebookColors.ActivePillBg,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun UnitModeSegmentedControl(
    selectedMode: UnitMode,
    onSelectMode: (UnitMode) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SkinColors.TrackFill
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            UnitMode.entries.forEach { mode ->
                val active = mode == selectedMode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (active) {
                                Modifier.background(Brush.verticalGradient(listOf(Color(0xFFFFFEFB), Color(0xFFE6DFCF))))
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelectMode(mode) }
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = if (active) SatinStyle.CREAM.content else SkinColors.TrackText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CookingUnitConverterCard() {
    var amountText by rememberSaveable { mutableStateOf("1") }
    var fromUnitKey by rememberSaveable { mutableStateOf("cup") }
    var toUnitKey by rememberSaveable { mutableStateOf("g") }
    var ingredientKey by rememberSaveable { mutableStateOf("all-purpose-flour") }

    val fromMeta = UnitConverter.CONVERTER_UNITS.first { it.key == fromUnitKey }
    val toMeta = UnitConverter.CONVERTER_UNITS.first { it.key == toUnitKey }
    val needsIngredient = fromMeta.isVolume != toMeta.isVolume

    val result = remember(amountText, fromUnitKey, toUnitKey, ingredientKey) {
        UnitConverter.convertAmount(
            amountStr = amountText,
            fromUnit = fromUnitKey,
            toUnit = toUnitKey,
            ingredientKey = ingredientKey
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp)
            .padding(top = 2.dp, bottom = 6.dp)
            .satin(SatinStyle.CREAM)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount (e.g. 1 1/2, 2/3)", fontSize = 11.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CompactDropdown(
                    label = "From",
                    selectedLabel = fromMeta.label,
                    options = UnitConverter.CONVERTER_UNITS.map { it.key to it.displayLabel },
                    onSelect = { fromUnitKey = it },
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        val tmp = fromUnitKey
                        fromUnitKey = toUnitKey
                        toUnitKey = tmp
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Swap units",
                        tint = NotebookColors.MainInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
                CompactDropdown(
                    label = "To",
                    selectedLabel = toMeta.label,
                    options = UnitConverter.CONVERTER_UNITS.map { it.key to it.displayLabel },
                    onSelect = { toUnitKey = it },
                    modifier = Modifier.weight(1f)
                )
            }

            if (needsIngredient) {
                val sortedDensities = remember { UnitConverter.densities.sortedBy { it.label } }
                val selectedIng = sortedDensities.firstOrNull { it.key == ingredientKey }
                    ?: sortedDensities.first()
                CompactDropdown(
                    label = "Ingredient (for weight ↔ volume)",
                    selectedLabel = selectedIng.label,
                    options = sortedDensities.map {
                        it.key to "${it.label} (${String.format(java.util.Locale.US, "%.1f", it.gPerCup)} g/cup)"
                    },
                    onSelect = { ingredientKey = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(6.dp),
                color = NotebookColors.SidebarSurface,
                border = BorderStroke(1.dp, NotebookColors.SidebarBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    if (result.ok && result.text != null) {
                        Text(
                            text = "${amountText.trim()} ${fromMeta.label} = ${result.text}",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = NotebookColors.MainInk
                        )
                        if (result.approximate && result.ingredient != null) {
                            Text(
                                text = "Estimate based on ${result.ingredient} density.",
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 11.sp,
                                color = NotebookColors.MutedText
                            )
                        }
                    } else {
                        Text(
                            text = result.error ?: "Enter an amount to convert.",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 12.sp,
                            color = NotebookColors.PrimaryTerracotta
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactDropdown(
    label: String,
    selectedLabel: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            color = NotebookColors.MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { expanded = true },
                shape = RoundedCornerShape(6.dp),
                color = NotebookColors.ControlSurface,
                border = BorderStroke(1.dp, NotebookColors.InputBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedLabel,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 12.sp,
                        color = NotebookColors.MainInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = NotebookColors.MutedText,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = NotebookColors.ControlSurface,
                modifier = Modifier.heightIn(max = 320.dp)
            ) {
                options.forEach { (key, display) ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = display,
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 12.sp,
                                color = NotebookColors.MainInk
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(key)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditRecipePanel(
    state: StudioUiState,
    onUpdateUrlInput: (String) -> Unit,
    onExtractFromUrl: () -> Unit,
    onUpdateRawPaste: (String) -> Unit,
    onAutoSplitRawPaste: () -> Unit,
    onLoadSample: () -> Unit,
    onClearRecipe: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onUpdateTimes: (String) -> Unit,
    onUpdateYield: (String) -> Unit,
    onUpdateIngredients: (String) -> Unit,
    onUpdateSteps: (String) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onUpdateSourceUrl: (String) -> Unit,
    onRefit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp)
            .padding(top = 2.dp, bottom = 6.dp)
            .satin(SatinStyle.CREAM)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Android-specific URL extraction
            SectionMicroLabel("EXTRACT FROM RECIPE URL")
            OutlinedTextField(
                value = state.urlInput,
                onValueChange = onUpdateUrlInput,
                placeholder = { Text("https://example.com/recipe…", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )
            SatinButton(
                onClick = onExtractFromUrl,
                enabled = state.urlImportState !is UrlImportState.Loading,
                // The disabled look is made for the dark sidebar and would vanish on this cream panel
                flatWhenDisabled = false,
                style = SatinStyle.NAVY,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                if (state.urlImportState is UrlImportState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Extracting…", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                } else {
                    Text("Extract", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            when (val importState = state.urlImportState) {
                is UrlImportState.Success -> ImportStatusBanner(importState.message, Color(0xFFEBF5EF), Color(0xFF2D6A4F))
                is UrlImportState.FallbackToRaw -> ImportStatusBanner(importState.message, Color(0xFFFDF3E1), Color(0xFF7A4F0B))
                is UrlImportState.Error -> ImportStatusBanner(importState.message, Color(0xFFFBE7E1), NotebookColors.PrimaryTerracotta)
                else -> Unit
            }

            HorizontalDivider(thickness = 1.dp, color = NotebookColors.SidebarBorder)

            // Paste & Auto-Split
            SectionMicroLabel("PASTE & AUTO-SPLIT")
            OutlinedTextField(
                value = state.rawPasteText,
                onValueChange = onUpdateRawPaste,
                placeholder = { Text("Paste recipe text, then auto-split…", fontSize = 12.sp) },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SmallSidebarActionButton("Auto-Split", onAutoSplitRawPaste, Modifier.weight(1f))
                SmallSidebarActionButton("Load Sample", onLoadSample, Modifier.weight(1f))
            }
            SmallSidebarActionButton("Clear", onClearRecipe, Modifier.fillMaxWidth())

            HorizontalDivider(thickness = 1.dp, color = NotebookColors.SidebarBorder)

            // Structured fields
            OutlinedTextField(
                value = state.recipe.title,
                onValueChange = onUpdateTitle,
                label = { Text("Title", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )
            OutlinedTextField(
                value = state.recipe.times,
                onValueChange = onUpdateTimes,
                label = { Text("Times", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )
            OutlinedTextField(
                value = state.recipe.yieldText,
                onValueChange = onUpdateYield,
                label = { Text("Yield", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )
            OutlinedTextField(
                value = state.recipe.ingredientsText,
                onValueChange = onUpdateIngredients,
                label = { Text("Ingredients (one per line)", fontSize = 11.sp) },
                minLines = 4,
                maxLines = 10,
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )
            OutlinedTextField(
                value = state.recipe.stepsText,
                onValueChange = onUpdateSteps,
                label = { Text("Steps (use **Heading** for subheads)", fontSize = 11.sp) },
                minLines = 5,
                maxLines = 12,
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )
            OutlinedTextField(
                value = state.recipe.notes,
                onValueChange = onUpdateNotes,
                label = { Text("Notes", fontSize = 11.sp) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )
            OutlinedTextField(
                value = state.recipe.sourceUrl,
                onValueChange = onUpdateSourceUrl,
                label = { Text("Source URL", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = notebookTextFieldColors()
            )

            SmallSidebarActionButton("Refit Card", onRefit, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ImportStatusBanner(
    message: String,
    bgColor: Color,
    fgColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Text(
            text = message,
            fontFamily = PlusJakartaFontFamily,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = fgColor,
            modifier = Modifier.padding(8.dp)
        )
    }
}

@Composable
private fun SmallSidebarActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SatinButton(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun notebookTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NotebookColors.ActivePillBg,
    unfocusedBorderColor = NotebookColors.InputBorder,
    focusedLabelColor = NotebookColors.MainInk,
    unfocusedLabelColor = NotebookColors.MutedText,
    focusedContainerColor = NotebookColors.ControlSurface,
    unfocusedContainerColor = NotebookColors.ControlSurface,
    focusedTextColor = NotebookColors.MainInk,
    unfocusedTextColor = NotebookColors.MainInk,
    cursorColor = NotebookColors.PrimaryTerracotta
)
