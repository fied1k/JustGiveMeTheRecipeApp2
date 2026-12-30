package com.justgivemetherecipe.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.justgivemetherecipe.app.data.CardPaginator
import com.justgivemetherecipe.app.data.CardTextMeasurer
import com.justgivemetherecipe.app.data.RecipeParser
import com.justgivemetherecipe.app.data.RecipePreferencesRepository
import com.justgivemetherecipe.app.data.RecipeShareFormatter
import com.justgivemetherecipe.app.data.RecipeStorageRepository
import com.justgivemetherecipe.app.data.RecipeWebFetcher
import com.justgivemetherecipe.app.data.RenameRecipeResult
import com.justgivemetherecipe.app.data.SaveRecipeResult
import com.justgivemetherecipe.app.data.UnitConverter
import com.justgivemetherecipe.app.data.WebFetchResult
import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.PaginatedCardResult
import com.justgivemetherecipe.app.model.RecipeBoxStatus
import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeTheme
import com.justgivemetherecipe.app.model.UnitMode
import com.justgivemetherecipe.app.model.UrlImportState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class StudioUiState(
    val recipe: RecipeData = RecipeParser.sampleTortillaRecipe(),
    val rawPasteText: String = "",
    val urlInput: String = "",
    val format: CardFormat = CardFormat.PHONE_COOK,
    val theme: RecipeTheme = RecipeTheme.SOFT_OAT,
    val font: RecipeFont = RecipeFont.SERIF,
    val unitMode: UnitMode = UnitMode.ORIGINAL,
    val defaultUnitMode: UnitMode = UnitMode.ORIGINAL,
    val selectedSavedRecipeId: String? = null,
    val recipeBoxStatus: RecipeBoxStatus? = null,
    val urlImportState: UrlImportState = UrlImportState.Idle,
    val defaultSavedFeedback: Boolean = false,
    val duplicateSavePromptTitle: String? = null,
    val showRenameDialog: Boolean = false,
    val showRemoveConfirmDialog: Boolean = false,
    val snackbarMessage: String? = null,
    val paginated: PaginatedCardResult = CardPaginator.paginate(
        recipe = RecipeParser.sampleTortillaRecipe(),
        format = CardFormat.PHONE_COOK,
        font = RecipeFont.SERIF,
        theme = RecipeTheme.SOFT_OAT
    )
)

class RecipeStudioViewModel(
    private val preferencesRepository: RecipePreferencesRepository,
    private val webFetcher: RecipeWebFetcher,
    private val storageRepository: RecipeStorageRepository,
    private val textMeasurer: CardTextMeasurer
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()
    val savedRecipes: StateFlow<List<RecipeData>> = storageRepository.savedRecipes

    val isCurrentRecipeSaved: StateFlow<Boolean> = combine(_uiState, savedRecipes) { state, saved ->
        saved.any { it.id == state.recipe.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private var persistJob: Job? = null

    init {
        viewModelScope.launch {
            val savedPrefs = preferencesRepository.preferencesFlow.first()
            val lastRecipe = storageRepository.loadLastRecipe()
            val matchingSavedId = lastRecipe?.let { last ->
                savedRecipes.value.firstOrNull { it.id == last.id }?.id
            }
            _uiState.update { current ->
                current.copy(
                    recipe = lastRecipe ?: current.recipe,
                    selectedSavedRecipeId = matchingSavedId ?: current.selectedSavedRecipeId,
                    theme = savedPrefs.theme,
                    font = savedPrefs.font,
                    format = savedPrefs.format,
                    unitMode = savedPrefs.unitMode,
                    defaultUnitMode = savedPrefs.unitMode
                ).recalculatePagination()
            }
        }
    }

    fun cycleFormat(delta: Int) {
        val current = _uiState.value.format
        val next = if (delta >= 0) current.next() else current.previous()
        selectFormat(next)
    }

    fun selectFormat(format: CardFormat) {
        _uiState.update { it.copy(format = format).recalculatePagination() }
    }

    fun selectTheme(theme: RecipeTheme) {
        // Red Gingham changes usable card height because of its top checkered ribbon.
        _uiState.update { it.copy(theme = theme).recalculatePagination() }
    }

    fun selectFont(font: RecipeFont) {
        _uiState.update { it.copy(font = font).recalculatePagination() }
    }

    fun selectUnitMode(mode: UnitMode) {
        _uiState.update { it.copy(unitMode = mode).recalculatePagination() }
    }

    fun selectDefaultUnitMode(mode: UnitMode) {
        _uiState.update {
            it.copy(
                defaultUnitMode = mode,
                unitMode = mode
            ).recalculatePagination()
        }
    }

    fun saveCurrentAsDefault() {
        val state = _uiState.value
        viewModelScope.launch {
            preferencesRepository.saveDefaults(
                theme = state.theme,
                font = state.font,
                format = state.format,
                unitMode = state.defaultUnitMode
            )
            _uiState.update {
                it.copy(
                    defaultSavedFeedback = true,
                    recipeBoxStatus = RecipeBoxStatus("Default display settings saved.")
                )
            }
            delay(2000)
            _uiState.update { it.copy(defaultSavedFeedback = false) }
        }
    }

    fun updateUrlInput(value: String) {
        _uiState.update {
            it.copy(
                urlInput = value,
                urlImportState = if (it.urlImportState is UrlImportState.Error) UrlImportState.Idle else it.urlImportState
            )
        }
    }

    fun updateRawPasteText(value: String) {
        _uiState.update { it.copy(rawPasteText = value) }
    }

    fun updateTitle(value: String) {
        updateActiveRecipe { it.copy(title = value) }
    }

    fun updateTimes(value: String) {
        updateActiveRecipe { it.copy(times = value) }
    }

    fun updateYield(value: String) {
        updateActiveRecipe { it.copy(yieldText = value) }
    }

    fun updateIngredients(value: String) {
        updateActiveRecipe { it.copy(ingredientsText = value) }
    }

    fun updateSteps(value: String) {
        updateActiveRecipe { it.copy(stepsText = value) }
    }

    fun updateNotes(value: String) {
        updateActiveRecipe { it.copy(notes = value) }
    }

    fun updateSourceUrl(value: String) {
        updateActiveRecipe { it.copy(sourceUrl = value) }
    }

    private fun updateActiveRecipe(transform: (RecipeData) -> RecipeData) {
        _uiState.update { current ->
            val updated = transform(current.recipe)
            schedulePersistLastRecipe(updated)
            current.copy(recipe = updated).recalculatePagination()
        }
    }

    fun autoSplitPastedText() {
        val raw = _uiState.value.rawPasteText
        if (raw.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "Paste recipe text first to auto-split.") }
            return
        }
        val split = RecipeParser.autoSplitRawText(
            raw,
            RecipeData(id = UUID.randomUUID().toString())
        )
        schedulePersistLastRecipe(split)
        _uiState.update { current ->
            current.copy(
                recipe = split,
                selectedSavedRecipeId = null,
                snackbarMessage = "Split pasted text into ingredients and steps."
            ).recalculatePagination()
        }
    }

    fun loadSampleTortilla() {
        val sample = RecipeParser.sampleTortillaRecipe().copy(id = UUID.randomUUID().toString())
        schedulePersistLastRecipe(sample)
        _uiState.update { current ->
            current.copy(
                recipe = sample,
                rawPasteText = "",
                selectedSavedRecipeId = null,
                urlImportState = UrlImportState.Idle,
                snackbarMessage = "Loaded sample Flour Tortillas recipe."
            ).recalculatePagination()
        }
    }

    fun clearRecipe() {
        val blank = RecipeData(id = UUID.randomUUID().toString())
        schedulePersistLastRecipe(blank)
        _uiState.update { current ->
            current.copy(
                recipe = blank,
                rawPasteText = "",
                urlInput = "",
                selectedSavedRecipeId = null,
                urlImportState = UrlImportState.Idle,
                snackbarMessage = "Cleared recipe editor."
            ).recalculatePagination()
        }
    }

    fun refitLayout() {
        _uiState.update { current ->
            val refreshed = current.recalculatePagination()
            refreshed.copy(
                snackbarMessage = "Refit complete: ${refreshed.paginated.readoutText}"
            )
        }
    }

    fun extractRecipeFromUrl(urlOverride: String? = null) {
        val targetUrl = (urlOverride ?: _uiState.value.urlInput).trim()
        if (targetUrl.isEmpty()) {
            _uiState.update {
                it.copy(urlImportState = UrlImportState.Error("Enter or paste a recipe URL first."))
            }
            return
        }

        _uiState.update {
            it.copy(
                urlInput = targetUrl,
                urlImportState = UrlImportState.Loading
            )
        }

        viewModelScope.launch {
            when (val result = webFetcher.fetchFromUrl(targetUrl)) {
                is WebFetchResult.ParsedRecipe -> {
                    val fresh = result.recipe.copy(id = UUID.randomUUID().toString())
                    schedulePersistLastRecipe(fresh)
                    _uiState.update { current ->
                        current.copy(
                            recipe = fresh,
                            rawPasteText = "",
                            selectedSavedRecipeId = null,
                            urlImportState = UrlImportState.Success("Extracted \"${fresh.displayTitle}\""),
                            snackbarMessage = "Extracted recipe: ${fresh.displayTitle}"
                        ).recalculatePagination()
                    }
                }
                is WebFetchResult.RawTextFallback -> {
                    val autoParsed = RecipeParser.autoSplitRawText(
                        result.rawText,
                        RecipeData(
                            id = UUID.randomUUID().toString(),
                            title = result.title,
                            sourceUrl = result.sourceUrl
                        )
                    )
                    schedulePersistLastRecipe(autoParsed)
                    _uiState.update { current ->
                        current.copy(
                            recipe = autoParsed,
                            rawPasteText = result.rawText,
                            selectedSavedRecipeId = null,
                            urlImportState = UrlImportState.FallbackToRaw(
                                "No structured recipe schema found on page — loaded text into Edit recipe."
                            ),
                            snackbarMessage = "Page text loaded into Edit recipe for manual cleanup."
                        ).recalculatePagination()
                    }
                }
                is WebFetchResult.Failure -> {
                    _uiState.update { current ->
                        current.copy(
                            urlImportState = UrlImportState.Error(result.reason),
                            snackbarMessage = result.reason
                        )
                    }
                }
            }
        }
    }

    /**
     * Handles incoming Android Share Sheet text/URL from Chrome or other apps.
     */
    fun handleSharedText(sharedText: String) {
        val trimmed = sharedText.trim()
        if (trimmed.isEmpty()) return
        val extractedUrl = RecipeParser.extractFirstUrl(trimmed)
        if (extractedUrl != null) {
            extractRecipeFromUrl(extractedUrl)
        } else {
            val split = RecipeParser.autoSplitRawText(
                trimmed,
                RecipeData(id = UUID.randomUUID().toString())
            )
            schedulePersistLastRecipe(split)
            _uiState.update { current ->
                current.copy(
                    rawPasteText = trimmed,
                    recipe = split,
                    selectedSavedRecipeId = null,
                    snackbarMessage = "Imported shared recipe text."
                ).recalculatePagination()
            }
        }
    }

    // Virtual Recipe Box actions
    fun saveToRecipeBox(overwriteDuplicate: Boolean = false) {
        val current = _uiState.value.recipe
        if (current.title.isBlank()) {
            _uiState.update {
                it.copy(
                    recipeBoxStatus = RecipeBoxStatus("Give your recipe a title first.", isError = true),
                    snackbarMessage = "Give your recipe a title first."
                )
            }
            return
        }
        viewModelScope.launch {
            when (val result = storageRepository.saveRecipe(current, overwriteExistingByTitle = overwriteDuplicate)) {
                is SaveRecipeResult.SavedNew -> {
                    schedulePersistLastRecipe(result.recipe)
                    _uiState.update {
                        it.copy(
                            recipe = result.recipe,
                            selectedSavedRecipeId = result.recipe.id,
                            duplicateSavePromptTitle = null,
                            recipeBoxStatus = RecipeBoxStatus("Saved \"${result.recipe.displayTitle}\""),
                            snackbarMessage = "Saved to Recipe Box."
                        )
                    }
                }
                is SaveRecipeResult.UpdatedExisting -> {
                    schedulePersistLastRecipe(result.recipe)
                    _uiState.update {
                        it.copy(
                            recipe = result.recipe,
                            selectedSavedRecipeId = result.recipe.id,
                            duplicateSavePromptTitle = null,
                            recipeBoxStatus = RecipeBoxStatus("Updated \"${result.recipe.displayTitle}\""),
                            snackbarMessage = "Updated in Recipe Box."
                        )
                    }
                }
                is SaveRecipeResult.DuplicateTitle -> {
                    _uiState.update { it.copy(duplicateSavePromptTitle = result.existingTitle) }
                }
            }
        }
    }

    fun saveAsCopy() {
        val current = _uiState.value.recipe
        viewModelScope.launch {
            val copy = storageRepository.saveCopy(current)
            schedulePersistLastRecipe(copy)
            _uiState.update {
                it.copy(
                    recipe = copy,
                    selectedSavedRecipeId = copy.id,
                    duplicateSavePromptTitle = null,
                    recipeBoxStatus = RecipeBoxStatus("Saved \"${copy.displayTitle}\""),
                    snackbarMessage = "Saved copy to Recipe Box."
                )
            }
        }
    }

    fun dismissDuplicateSavePrompt() {
        _uiState.update { it.copy(duplicateSavePromptTitle = null) }
    }

    fun selectSavedRecipe(id: String) {
        val found = savedRecipes.value.firstOrNull { it.id == id } ?: return
        schedulePersistLastRecipe(found)
        _uiState.update {
            it.copy(
                recipe = found,
                selectedSavedRecipeId = found.id,
                recipeBoxStatus = RecipeBoxStatus("Opened \"${found.displayTitle}\"")
            ).recalculatePagination()
        }
    }

    fun requestRenameSelected() {
        val id = _uiState.value.selectedSavedRecipeId ?: return
        if (savedRecipes.value.none { it.id == id }) return
        _uiState.update { it.copy(showRenameDialog = true) }
    }

    fun dismissRenameDialog() {
        _uiState.update { it.copy(showRenameDialog = false) }
    }

    fun confirmRenameSelected(newTitle: String) {
        val id = _uiState.value.selectedSavedRecipeId ?: return
        viewModelScope.launch {
            when (val result = storageRepository.renameRecipe(id, newTitle)) {
                is RenameRecipeResult.Renamed -> {
                    val renamed = result.recipe
                    _uiState.update { current ->
                        val updatedActive = if (current.recipe.id == renamed.id) {
                            current.recipe.copy(title = renamed.title).also(::schedulePersistLastRecipe)
                        } else {
                            current.recipe
                        }
                        current.copy(
                            recipe = updatedActive,
                            showRenameDialog = false,
                            recipeBoxStatus = RecipeBoxStatus("Renamed to \"${renamed.displayTitle}\"")
                        ).recalculatePagination()
                    }
                }
                is RenameRecipeResult.Error -> {
                    _uiState.update {
                        it.copy(
                            showRenameDialog = false,
                            recipeBoxStatus = RecipeBoxStatus(result.message, isError = true)
                        )
                    }
                }
            }
        }
    }

    fun requestRemoveSelected() {
        val id = _uiState.value.selectedSavedRecipeId ?: return
        if (savedRecipes.value.none { it.id == id }) return
        _uiState.update { it.copy(showRemoveConfirmDialog = true) }
    }

    fun dismissRemoveDialog() {
        _uiState.update { it.copy(showRemoveConfirmDialog = false) }
    }

    fun confirmRemoveSelected() {
        val id = _uiState.value.selectedSavedRecipeId ?: return
        viewModelScope.launch {
            val removed = storageRepository.deleteRecipeById(id)
            _uiState.update {
                it.copy(
                    showRemoveConfirmDialog = false,
                    selectedSavedRecipeId = null,
                    recipeBoxStatus = removed?.let { r ->
                        RecipeBoxStatus("Removed \"${r.displayTitle}\"")
                    }
                )
            }
        }
    }

    /** Phone view is one endless page, so it prints on letter pages instead of running off the first one. */
    fun buildPrintState(): StudioUiState {
        val state = _uiState.value
        return if (state.format == CardFormat.PHONE_COOK) {
            state.copy(format = CardFormat.US_LETTER).recalculatePagination()
        } else {
            state
        }
    }

    fun buildShareText(): String {
        val state = _uiState.value
        val converted = UnitConverter.applyUnitMode(state.recipe, state.unitMode)
        return RecipeShareFormatter.format(converted)
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun schedulePersistLastRecipe(recipe: RecipeData) {
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            delay(300)
            storageRepository.saveLastRecipe(recipe)
        }
    }

    private fun StudioUiState.recalculatePagination(): StudioUiState {
        val converted = UnitConverter.applyUnitMode(recipe, unitMode)
        return copy(
            paginated = CardPaginator.paginate(
                recipe = converted,
                format = format,
                font = font,
                theme = theme,
                measurer = textMeasurer
            )
        )
    }

    class Factory(
        private val preferencesRepository: RecipePreferencesRepository,
        private val webFetcher: RecipeWebFetcher,
        private val storageRepository: RecipeStorageRepository,
        private val textMeasurer: CardTextMeasurer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RecipeStudioViewModel(preferencesRepository, webFetcher, storageRepository, textMeasurer) as T
        }
    }
}
