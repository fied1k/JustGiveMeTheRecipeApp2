package com.justgivemetherecipe.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.justgivemetherecipe.app.data.CardPaginator
import com.justgivemetherecipe.app.data.RecipeParser
import com.justgivemetherecipe.app.data.RecipePreferencesRepository
import com.justgivemetherecipe.app.data.RecipeStorageRepository
import com.justgivemetherecipe.app.data.RecipeWebFetcher
import com.justgivemetherecipe.app.data.WebFetchResult
import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.GalleryViewMode
import com.justgivemetherecipe.app.model.PaginatedCardResult
import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeTheme
import com.justgivemetherecipe.app.model.StudioTab
import com.justgivemetherecipe.app.model.UrlImportState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class StudioUiState(
    val recipe: RecipeData = RecipeParser.sampleTortillaRecipe(),
    val rawPasteText: String = "",
    val urlInput: String = "",
    val format: CardFormat = CardFormat.PHONE_COOK,
    val theme: RecipeTheme = RecipeTheme.CLASSIC_CREAM,
    val font: RecipeFont = RecipeFont.SERIF,
    val dyslexiaBoost: Boolean = false,
    val activeTab: StudioTab = StudioTab.CARD,
    val galleryViewMode: GalleryViewMode = GalleryViewMode.ALL_FONTS,
    val galleryFormat: CardFormat = CardFormat.INDEX_4X6,
    val urlImportState: UrlImportState = UrlImportState.Idle,
    val defaultSavedFeedback: Boolean = false,
    val showDuplicateWarning: Boolean = false,
    val snackbarMessage: String? = null,
    val paginated: PaginatedCardResult = CardPaginator.paginate(
        recipe = RecipeParser.sampleTortillaRecipe(),
        format = CardFormat.PHONE_COOK,
        font = RecipeFont.SERIF,
        dyslexiaBoost = false
    )
)

class RecipeStudioViewModel(
    private val preferencesRepository: RecipePreferencesRepository,
    private val webFetcher: RecipeWebFetcher,
    private val storageRepository: RecipeStorageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()
    val savedRecipes = storageRepository.savedRecipes

    val isCurrentRecipeSaved: StateFlow<Boolean> = combine(_uiState, savedRecipes) { state, saved ->
        saved.any { it.id == state.recipe.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), false)

    init {
        viewModelScope.launch {
            val saved = preferencesRepository.preferencesFlow.first()
            _uiState.update { current ->
                current.copy(
                    theme = saved.theme,
                    font = saved.font,
                    format = saved.format,
                    dyslexiaBoost = saved.dyslexiaBoost
                ).recalculatePagination()
            }
        }
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectFormat(format: CardFormat) {
        _uiState.update { it.copy(format = format).recalculatePagination() }
    }

    fun selectTheme(theme: RecipeTheme) {
        _uiState.update { it.copy(theme = theme) }
    }

    fun selectFont(font: RecipeFont) {
        _uiState.update { it.copy(font = font).recalculatePagination() }
    }

    fun setDyslexiaBoost(enabled: Boolean) {
        _uiState.update { it.copy(dyslexiaBoost = enabled).recalculatePagination() }
    }

    fun applyStyleFromGallery(theme: RecipeTheme, font: RecipeFont) {
        _uiState.update {
            it.copy(
                theme = theme,
                font = font,
                activeTab = StudioTab.CARD,
                snackbarMessage = "Applied ${theme.displayName} + ${font.displayName}"
            ).recalculatePagination()
        }
    }

    fun selectGalleryViewMode(mode: GalleryViewMode) {
        _uiState.update { it.copy(galleryViewMode = mode) }
    }

    fun selectGalleryFormat(format: CardFormat) {
        _uiState.update { it.copy(galleryFormat = format) }
    }

    fun saveCurrentAsDefault() {
        val state = _uiState.value
        viewModelScope.launch {
            preferencesRepository.saveDefaults(
                theme = state.theme,
                font = state.font,
                format = state.format,
                dyslexiaBoost = state.dyslexiaBoost
            )
            _uiState.update { it.copy(defaultSavedFeedback = true) }
            delay(1500)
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
        _uiState.update { it.copy(recipe = it.recipe.copy(title = value)).recalculatePagination() }
    }

    fun updateTimes(value: String) {
        _uiState.update { it.copy(recipe = it.recipe.copy(times = value)).recalculatePagination() }
    }

    fun updateYield(value: String) {
        _uiState.update { it.copy(recipe = it.recipe.copy(yieldText = value)).recalculatePagination() }
    }

    fun updateIngredients(value: String) {
        _uiState.update { it.copy(recipe = it.recipe.copy(ingredientsText = value)).recalculatePagination() }
    }

    fun updateSteps(value: String) {
        _uiState.update { it.copy(recipe = it.recipe.copy(stepsText = value)).recalculatePagination() }
    }

    fun updateNotes(value: String) {
        _uiState.update { it.copy(recipe = it.recipe.copy(notes = value)).recalculatePagination() }
    }

    fun autoSplitPastedText() {
        val raw = _uiState.value.rawPasteText
        if (raw.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "Paste recipe text first to auto-split.") }
            return
        }
        _uiState.update { current ->
            val split = RecipeParser.autoSplitRawText(raw, current.recipe)
            current.copy(
                recipe = split,
                snackbarMessage = "Split pasted text into ingredients and steps."
            ).recalculatePagination()
        }
    }

    fun loadSampleTortilla() {
        _uiState.update { current ->
            current.copy(
                recipe = RecipeParser.sampleTortillaRecipe(),
                urlImportState = UrlImportState.Idle,
                snackbarMessage = "Loaded sample Flour Tortillas recipe."
            ).recalculatePagination()
        }
    }

    fun cycleFormat() {
        val formats = CardFormat.entries
        val currentIdx = formats.indexOf(_uiState.value.format)
        val nextIdx = (currentIdx + 1) % formats.size
        selectFormat(formats[nextIdx])
    }

    fun refitLayout() {
        _uiState.update { current ->
            current.recalculatePagination().copy(
                snackbarMessage = "Refit complete: ${current.paginated.readoutText}"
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
                    _uiState.update { current ->
                        current.copy(
                            recipe = result.recipe,
                            rawPasteText = "",
                            urlImportState = UrlImportState.Success("Extracted \"${result.recipe.displayTitle}\""),
                            activeTab = StudioTab.CARD,
                            snackbarMessage = "Extracted recipe: ${result.recipe.displayTitle}"
                        ).recalculatePagination()
                    }
                }
                is WebFetchResult.RawTextFallback -> {
                    val autoParsed = RecipeParser.autoSplitRawText(
                        result.rawText,
                        RecipeData(title = result.title, sourceUrl = result.sourceUrl)
                    )
                    _uiState.update { current ->
                        current.copy(
                            recipe = autoParsed,
                            rawPasteText = result.rawText,
                            urlImportState = UrlImportState.FallbackToRaw(
                                "No structured recipe schema found on page — loaded page text into Raw Paste for editing."
                            ),
                            activeTab = StudioTab.EDIT,
                            snackbarMessage = "Page text loaded into Raw Paste for manual cleanup."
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
            _uiState.update { current ->
                val split = RecipeParser.autoSplitRawText(trimmed, RecipeData())
                current.copy(
                    rawPasteText = trimmed,
                    recipe = split,
                    activeTab = StudioTab.CARD,
                    snackbarMessage = "Imported shared recipe text."
                ).recalculatePagination()
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun StudioUiState.recalculatePagination(): StudioUiState {
        return copy(
            paginated = CardPaginator.paginate(
                recipe = recipe,
                format = format,
                font = font,
                dyslexiaBoost = dyslexiaBoost
            )
        )
    }

    fun saveCurrentRecipe(overwriteDuplicate: Boolean = false) {
        viewModelScope.launch {
            val success = storageRepository.saveRecipe(uiState.value.recipe, overwriteDuplicate)
            if (success) {
                _uiState.update { it.copy(snackbarMessage = "Recipe saved successfully.", showDuplicateWarning = false) }
            } else {
                _uiState.update { it.copy(showDuplicateWarning = true) }
            }
        }
    }

    fun dismissDuplicateWarning() {
        _uiState.update { it.copy(showDuplicateWarning = false) }
    }

    fun deleteSavedRecipe(recipe: RecipeData) {
        viewModelScope.launch {
            storageRepository.deleteRecipe(recipe)
            _uiState.update { it.copy(snackbarMessage = "Recipe deleted.") }
        }
    }

    fun renameSavedRecipe(recipe: RecipeData, newTitle: String) {
        viewModelScope.launch {
            val updated = recipe.copy(title = newTitle)
            storageRepository.saveRecipe(updated, overwriteDuplicate = true)
        }
    }

    fun moveSavedRecipe(recipe: RecipeData, newFolder: String) {
        viewModelScope.launch {
            val updated = recipe.copy(folder = newFolder)
            storageRepository.saveRecipe(updated, overwriteDuplicate = true)
        }
    }

    fun loadSavedRecipe(recipe: RecipeData) {
        _uiState.update {
            it.copy(
                recipe = recipe,
                activeTab = StudioTab.CARD
            ).recalculatePagination()
        }
    }

    class Factory(
        private val preferencesRepository: RecipePreferencesRepository,
        private val webFetcher: RecipeWebFetcher,
        private val storageRepository: RecipeStorageRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RecipeStudioViewModel(preferencesRepository, webFetcher, storageRepository) as T
        }
    }
}
