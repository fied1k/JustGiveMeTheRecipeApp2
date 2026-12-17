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

class RecipeStorageRepository(private val context: Context) {
    private val file = File(context.filesDir, "saved_recipes.json")
    private val _savedRecipes = MutableStateFlow<List<RecipeData>>(emptyList())
    val savedRecipes: StateFlow<List<RecipeData>> = _savedRecipes.asStateFlow()

    init {
        loadRecipes()
    }

    private fun loadRecipes() {
        if (!file.exists()) return
        try {
            val jsonStr = file.readText()
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<RecipeData>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    RecipeData(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        folder = obj.optString("folder", "All Recipes"),
                        title = obj.optString("title", ""),
                        times = obj.optString("times", ""),
                        yieldText = obj.optString("yieldText", ""),
                        ingredientsText = obj.optString("ingredientsText", ""),
                        stepsText = obj.optString("stepsText", ""),
                        notes = obj.optString("notes", ""),
                        sourceUrl = obj.optString("sourceUrl", "")
                    )
                )
            }
            _savedRecipes.value = list
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Returns true if successfully saved, false if it's a duplicate and we shouldn't save.
    // If it's an update to an existing recipe (same ID), it always saves.
    suspend fun saveRecipe(recipe: RecipeData, overwriteDuplicate: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        val currentList = _savedRecipes.value.toMutableList()
        
        val indexById = currentList.indexOfFirst { it.id == recipe.id }
        if (indexById >= 0) {
            // Update existing recipe by ID
            currentList[indexById] = recipe
            persistList(currentList)
            _savedRecipes.value = currentList
            return@withContext true
        }

        // Check for duplicate title
        val indexByTitle = currentList.indexOfFirst { it.title.equals(recipe.title, ignoreCase = true) }
        if (indexByTitle >= 0 && !overwriteDuplicate) {
            return@withContext false // Warning: Duplicate found
        }

        currentList.add(recipe)
        persistList(currentList)
        _savedRecipes.value = currentList
        return@withContext true
    }

    suspend fun deleteRecipe(recipe: RecipeData) = withContext(Dispatchers.IO) {
        val currentList = _savedRecipes.value.toMutableList()
        currentList.removeAll { it.title == recipe.title }
        persistList(currentList)
        _savedRecipes.value = currentList
    }

    private fun persistList(list: List<RecipeData>) {
        try {
            val jsonArray = JSONArray()
            for (recipe in list) {
                val obj = JSONObject().apply {
                    put("id", recipe.id)
                    put("folder", recipe.folder)
                    put("title", recipe.title)
                    put("times", recipe.times)
                    put("yieldText", recipe.yieldText)
                    put("ingredientsText", recipe.ingredientsText)
                    put("stepsText", recipe.stepsText)
                    put("notes", recipe.notes)
                    put("sourceUrl", recipe.sourceUrl)
                }
                jsonArray.put(obj)
            }
            file.writeText(jsonArray.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
