package com.justgivemetherecipe.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.justgivemetherecipe.app.data.AndroidCardTextMeasurer
import com.justgivemetherecipe.app.data.RecipePreferencesRepository
import com.justgivemetherecipe.app.data.RecipePrinter
import com.justgivemetherecipe.app.data.RecipeStorageRepository
import com.justgivemetherecipe.app.data.RecipeWebFetcher
import com.justgivemetherecipe.app.ui.screens.StudioScreen
import com.justgivemetherecipe.app.ui.theme.JustGiveMeTheRecipeTheme
import com.justgivemetherecipe.app.ui.components.UpdatePrompt
import com.justgivemetherecipe.app.ui.viewmodel.RecipeStudioViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: RecipeStudioViewModel by viewModels {
        RecipeStudioViewModel.Factory(
            preferencesRepository = RecipePreferencesRepository(applicationContext),
            webFetcher = RecipeWebFetcher(applicationContext),
            storageRepository = RecipeStorageRepository(applicationContext),
            textMeasurer = AndroidCardTextMeasurer(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            JustGiveMeTheRecipeTheme {
                UpdatePrompt()
                StudioScreen(
                    viewModel = viewModel,
                    onPrintRecipe = {
                        val state = viewModel.buildPrintState()
                        RecipePrinter.printRecipe(
                            context = this,
                            jobTitle = state.recipe.displayTitle,
                            format = state.format,
                            theme = state.theme,
                            font = state.font,
                            paginated = state.paginated
                        )
                    },
                    onShareRecipe = {
                        val title = viewModel.uiState.value.recipe.displayTitle
                        val shareText = viewModel.buildShareText()
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, title)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        startActivity(Intent.createChooser(sendIntent, "Share recipe"))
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
