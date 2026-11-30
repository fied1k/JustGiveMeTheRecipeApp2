package com.justgivemetherecipe.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.justgivemetherecipe.app.model.CardFormat
import com.justgivemetherecipe.app.model.RecipeFont
import com.justgivemetherecipe.app.model.RecipeTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.recipePrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "jgmtr_preferences"
)

data class SavedStudioPreferences(
    val theme: RecipeTheme = RecipeTheme.CLASSIC_CREAM,
    val font: RecipeFont = RecipeFont.SERIF,
    val format: CardFormat = CardFormat.PHONE_COOK,
    val dyslexiaBoost: Boolean = false
)

class RecipePreferencesRepository(private val context: Context) {

    private object Keys {
        val DEFAULT_THEME = stringPreferencesKey("jgmtr_defaultTheme")
        val DEFAULT_FONT = stringPreferencesKey("jgmtr_defaultFont")
        val DEFAULT_FORMAT = stringPreferencesKey("jgmtr_defaultFormat")
        val DYSLEXIA_BOOST = booleanPreferencesKey("jgmtr_dyslexiaBoost")
    }

    val preferencesFlow: Flow<SavedStudioPreferences> =
        context.recipePrefsDataStore.data.map { prefs ->
            SavedStudioPreferences(
                theme = RecipeTheme.fromId(prefs[Keys.DEFAULT_THEME]),
                font = RecipeFont.fromId(prefs[Keys.DEFAULT_FONT]),
                format = CardFormat.fromId(prefs[Keys.DEFAULT_FORMAT]),
                dyslexiaBoost = prefs[Keys.DYSLEXIA_BOOST] ?: false
            )
        }

    suspend fun saveDefaults(
        theme: RecipeTheme,
        font: RecipeFont,
        format: CardFormat,
        dyslexiaBoost: Boolean
    ) {
        context.recipePrefsDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_THEME] = theme.id
            prefs[Keys.DEFAULT_FONT] = font.id
            prefs[Keys.DEFAULT_FORMAT] = format.id
            prefs[Keys.DYSLEXIA_BOOST] = dyslexiaBoost
        }
    }
}
