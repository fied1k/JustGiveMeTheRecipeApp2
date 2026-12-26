package com.justgivemetherecipe.app.data

import android.content.Context
import com.justgivemetherecipe.app.model.RecipeData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID

sealed interface SaveRecipeResult {
    data class SavedNew(val recipe: RecipeData) : SaveRecipeResult
    data class UpdatedExisting(val recipe: RecipeData) : SaveRecipeResult
    data class DuplicateTitle(val existingId: String, val existingTitle: String) : SaveRecipeResult
}

sealed interface RenameRecipeResult {
    data class Renamed(val recipe: RecipeData) : RenameRecipeResult
    data class Error(val message: String) : RenameRecipeResult
}

class RecipeStorageRepository(context: Context) {
    private val file = File(context.filesDir, "saved_recipes.json")
    private val lastRecipeFile = File(context.filesDir, "last_recipe.json")
    private val _savedRecipes = MutableStateFlow<List<RecipeData>>(emptyList())
    val savedRecipes: StateFlow<List<RecipeData>> = _savedRecipes.asStateFlow()

    init {
        loadRecipes()
    }

    private fun normalizeTitle(title: String): String =
        title.trim().replace(Regex("""\s+"""), " ").lowercase(Locale.US)

    private fun loadRecipes() {
        if (!file.exists()) return
        try {
            val jsonArray = JSONArray(file.readText())
            val list = mutableListOf<RecipeData>()
            for (i in 0 until jsonArray.length()) {
                list.add(jsonArray.getJSONObject(i).toRecipeData())
            }
            _savedRecipes.value = list
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Saves or updates a recipe in the Virtual Recipe Box.
     * - Same ID updates in place.
     * - Matching normalized title returns DuplicateTitle unless overwriteExistingByTitle = true.
     * - New recipes are prepended so newest saves sit at the top of the dropdown.
     */
    suspend fun saveRecipe(
        recipe: RecipeData,
        overwriteExistingByTitle: Boolean = false
    ): SaveRecipeResult = withContext(Dispatchers.IO) {
        val currentList = _savedRecipes.value.toMutableList()
        val cleaned = recipe.copy(title = recipe.title.trim())

        val indexById = currentList.indexOfFirst { it.id == cleaned.id }
        if (indexById >= 0) {
            currentList[indexById] = cleaned
            persistList(currentList)
            _savedRecipes.value = currentList
            return@withContext SaveRecipeResult.UpdatedExisting(cleaned)
        }

        val normalized = normalizeTitle(cleaned.title)
        val indexByTitle = currentList.indexOfFirst { normalizeTitle(it.title) == normalized }
        if (indexByTitle >= 0) {
            val existing = currentList[indexByTitle]
            if (!overwriteExistingByTitle) {
                return@withContext SaveRecipeResult.DuplicateTitle(existing.id, existing.displayTitle)
            }
            val replaced = cleaned.copy(id = existing.id)
            currentList[indexByTitle] = replaced
            persistList(currentList)
            _savedRecipes.value = currentList
            return@withContext SaveRecipeResult.UpdatedExisting(replaced)
        }

        currentList.add(0, cleaned)
        persistList(currentList)
        _savedRecipes.value = currentList
        SaveRecipeResult.SavedNew(cleaned)
    }

    suspend fun saveCopy(recipe: RecipeData): RecipeData = withContext(Dispatchers.IO) {
        val copy = recipe.copy(id = UUID.randomUUID().toString(), title = recipe.title.trim())
        val currentList = _savedRecipes.value.toMutableList()
        currentList.add(0, copy)
        persistList(currentList)
        _savedRecipes.value = currentList
        copy
    }

    suspend fun renameRecipe(id: String, newTitle: String): RenameRecipeResult = withContext(Dispatchers.IO) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) {
            return@withContext RenameRecipeResult.Error("A saved recipe name cannot be empty.")
        }
        val currentList = _savedRecipes.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == id }
        if (index < 0) {
            return@withContext RenameRecipeResult.Error("Saved recipe not found.")
        }
        val normalized = normalizeTitle(trimmed)
        val duplicate = currentList.firstOrNull { it.id != id && normalizeTitle(it.title) == normalized }
        if (duplicate != null) {
            return@withContext RenameRecipeResult.Error(
                "Another saved recipe is already titled \"${duplicate.displayTitle}\"."
            )
        }
        val updated = currentList[index].copy(title = trimmed)
        currentList[index] = updated
        persistList(currentList)
        _savedRecipes.value = currentList
        RenameRecipeResult.Renamed(updated)
    }

    suspend fun deleteRecipeById(id: String): RecipeData? = withContext(Dispatchers.IO) {
        val currentList = _savedRecipes.value.toMutableList()
        val removed = currentList.firstOrNull { it.id == id } ?: return@withContext null
        currentList.removeAll { it.id == id }
        persistList(currentList)
        _savedRecipes.value = currentList
        removed
    }

    suspend fun saveLastRecipe(recipe: RecipeData) = withContext(Dispatchers.IO) {
        try {
            lastRecipeFile.writeText(recipe.toJsonObject().toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun loadLastRecipe(): RecipeData? = withContext(Dispatchers.IO) {
        if (!lastRecipeFile.exists()) return@withContext null
        try {
            JSONObject(lastRecipeFile.readText()).toRecipeData()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun persistList(list: List<RecipeData>) {
        try {
            val jsonArray = JSONArray()
            for (recipe in list) {
                jsonArray.put(recipe.toJsonObject())
            }
            file.writeText(jsonArray.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun RecipeData.toJsonObject(): JSONObject = JSONObject().apply {
        put("id", id)
        put("folder", folder)
        put("title", title)
        put("times", times)
        put("yieldText", yieldText)
        put("ingredientsText", ingredientsText)
        put("stepsText", stepsText)
        put("notes", notes)
        put("sourceUrl", sourceUrl)
    }

    private fun JSONObject.toRecipeData(): RecipeData = RecipeData(
        id = optString("id", UUID.randomUUID().toString()),
        folder = optString("folder", "All Recipes"),
        title = optString("title", ""),
        times = optString("times", ""),
        yieldText = optString("yieldText", ""),
        ingredientsText = optString("ingredientsText", ""),
        stepsText = optString("stepsText", ""),
        notes = optString("notes", ""),
        sourceUrl = optString("sourceUrl", "")
    )
}
