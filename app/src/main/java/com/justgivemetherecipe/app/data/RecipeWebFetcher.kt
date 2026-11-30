package com.justgivemetherecipe.app.data

import com.justgivemetherecipe.app.model.RecipeData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup

sealed interface WebFetchResult {
    data class ParsedRecipe(val recipe: RecipeData) : WebFetchResult
    data class RawTextFallback(
        val title: String,
        val sourceUrl: String,
        val rawText: String
    ) : WebFetchResult

    data class Failure(val reason: String) : WebFetchResult
}

class RecipeWebFetcher {

    suspend fun fetchFromUrl(rawUrl: String): WebFetchResult = withContext(Dispatchers.IO) {
        val normalizedUrl = normalizeUrl(rawUrl)
            ?: return@withContext WebFetchResult.Failure("Please enter a valid http(s) recipe URL.")

        try {
            val doc = Jsoup.connect(normalizedUrl)
                .userAgent(
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 " +
                        "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                )
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "en-US,en;q=0.9")
                .timeout(12_000)
                .followRedirects(true)
                .maxBodySize(3 * 1024 * 1024)
                .get()

            val pageTitle = doc.title().trim().ifEmpty { "Untitled Recipe" }
            val jsonLdBlocks = doc
                .select("script[type=\"application/ld+json\"]")
                .map { it.data().ifBlank { it.html() } }

            val extracted = RecipeParser.extractFromJsonLdBlocks(
                jsonBlocks = jsonLdBlocks,
                fallbackTitle = pageTitle,
                sourceUrl = normalizedUrl
            )

            if (extracted != null && (extracted.ingredientList.isNotEmpty() || extracted.parsedSteps.isNotEmpty())) {
                WebFetchResult.ParsedRecipe(extracted)
            } else {
                // Remove script/style/nav clutter before capturing raw fallback text
                doc.select("script, style, noscript, nav, footer, header, aside").remove()
                val rawBody = doc.body()?.wholeText()
                    ?.lines()
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
                    ?.joinToString("\n")
                    ?.take(12_000)
                    .orEmpty()

                WebFetchResult.RawTextFallback(
                    title = pageTitle,
                    sourceUrl = normalizedUrl,
                    rawText = rawBody
                )
            }
        } catch (e: Exception) {
            val detail = e.localizedMessage?.take(120) ?: "Unable to reach recipe page."
            WebFetchResult.Failure("Could not load recipe page: $detail")
        }
    }

    private fun normalizeUrl(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val candidate = when {
            trimmed.startsWith("http://", ignoreCase = true) -> trimmed
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> return null
        }
        return candidate
    }
}
