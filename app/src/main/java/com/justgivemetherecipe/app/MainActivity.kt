package com.justgivemetherecipe.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.justgivemetherecipe.app.data.RecipePreferencesRepository
import com.justgivemetherecipe.app.data.RecipePrinter
import com.justgivemetherecipe.app.data.RecipeWebFetcher
import com.justgivemetherecipe.app.ui.screens.StudioScreen
import com.justgivemetherecipe.app.ui.theme.JustGiveMeTheRecipeTheme
import com.justgivemetherecipe.app.ui.viewmodel.RecipeStudioViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: RecipeStudioViewModel by viewModels {
        RecipeStudioViewModel.Factory(
            preferencesRepository = RecipePreferencesRepository(applicationContext),
            webFetcher = RecipeWebFetcher(applicationContext),
            storageRepository = com.justgivemetherecipe.app.data.RecipeStorageRepository(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            JustGiveMeTheRecipeTheme {
                StudioScreen(
                    viewModel = viewModel,
                    onPrintRecipe = {
                        val state = viewModel.uiState.value
                        RecipePrinter.printRecipe(
                            context = this,
                            jobTitle = state.recipe.displayTitle,
                            format = state.format,
                            theme = state.theme,
                            font = state.font,
                            dyslexiaBoost = state.dyslexiaBoost,
                            paginated = state.paginated
                        )
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                viewModel.handleSharedText(sharedText)
            }
        }
    }
}
