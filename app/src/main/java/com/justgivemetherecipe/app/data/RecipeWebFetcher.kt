package com.justgivemetherecipe.app.data

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.justgivemetherecipe.app.model.RecipeData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONTokener
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

sealed interface WebFetchResult {
    data class ParsedRecipe(val recipe: RecipeData) : WebFetchResult
    data class RawTextFallback(
        val title: String,
        val sourceUrl: String,
        val rawText: String
    ) : WebFetchResult

    data class Failure(val reason: String) : WebFetchResult
}

class RecipeWebFetcher(
    private val context: Context? = null
) {

    suspend fun fetchFromUrl(rawUrl: String): WebFetchResult = withContext(Dispatchers.IO) {
        val normalizedUrl = normalizeUrl(rawUrl)
            ?: return@withContext WebFetchResult.Failure("Please enter a valid http(s) recipe URL.")

        try {
            // Attempt 1: Direct Jsoup HTTP Request (fast path)
            var result = executeJsoupFetch(normalizedUrl, isDesktop = true, ignoreHttpErrors = false)

            if (result == null) {
                result = executeJsoupFetch(normalizedUrl, isDesktop = true, ignoreHttpErrors = true)
            }

            if (result == null) {
                result = executeJsoupFetch(normalizedUrl, isDesktop = false, ignoreHttpErrors = true)
            }

            // Check if Jsoup returned valid parsed recipe data
            if (result != null) {
                val doc = result.first
                val statusCode = result.second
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
                    return@withContext WebFetchResult.ParsedRecipe(extracted)
                }

                // If statusCode is 200 (not blocked), attempt raw text fallback
                if (statusCode in 200..299) {
                    doc.select("script, style, noscript, nav, footer, header, aside").remove()
                    val rawBody = doc.body().wholeText()
                        .lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .joinToString("\n")
                        .take(12_000)

                    if (rawBody.isNotBlank()) {
                        return@withContext WebFetchResult.RawTextFallback(
                            title = pageTitle,
                            sourceUrl = normalizedUrl,
                            rawText = rawBody
                        )
                    }
                }
            }

            // Attempt 2: WebView Fallback (for Cloudflare 403 / WAF protected sites)
            if (context != null) {
                val webViewHtml = fetchWithWebView(context, normalizedUrl)
                if (!webViewHtml.isNullOrBlank()) {
                    val doc = Jsoup.parse(webViewHtml, normalizedUrl)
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
                        return@withContext WebFetchResult.ParsedRecipe(extracted)
                    }

                    // Raw text fallback from WebView HTML
                    doc.select("script, style, noscript, nav, footer, header, aside").remove()
                    val rawBody = doc.body().wholeText()
                        .lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .joinToString("\n")
                        .take(12_000)

                    if (rawBody.isNotBlank()) {
                        return@withContext WebFetchResult.RawTextFallback(
                            title = pageTitle,
                            sourceUrl = normalizedUrl,
                            rawText = rawBody
                        )
                    }
                }
            }

            WebFetchResult.Failure("Website blocked automated loading (403 Forbidden). Try copying the recipe text and pasting it into the Edit tab.")
        } catch (e: Exception) {
            val detail = e.localizedMessage?.take(120) ?: "Unable to reach recipe page."
            WebFetchResult.Failure("Could not load recipe page: $detail")
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun fetchWithWebView(context: Context, url: String): String? = withContext(Dispatchers.Main) {
        withTimeoutOrNull(18.seconds) {
            suspendCancellableCoroutine { continuation ->
                try {
                    val webView = WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 " +
                                "(KHTML, like Gecko) Chrome/133.0.0.0 Mobile Safari/537.36"

                        webViewClient = object : WebViewClient() {
                            private var isFinished = false

                            override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                                if (isFinished) return
                                isFinished = true
                                view?.evaluateJavascript("(function() { return document.documentElement.outerHTML; })();") { htmlJson ->
                                    val unescaped = unescapeJsonString(htmlJson)
                                    if (continuation.isActive) {
                                        continuation.resume(unescaped)
                                    }
                                }
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true && !isFinished) {
                                    isFinished = true
                                    if (continuation.isActive) {
                                        continuation.resume(null)
                                    }
                                }
                            }
                        }

                        loadUrl(url)
                    }

                    continuation.invokeOnCancellation {
                        try {
                            webView.stopLoading()
                            webView.destroy()
                        } catch (_: Exception) {}
                    }
                } catch (_: Exception) {
                    if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }
            }
        }
    }

    private fun executeJsoupFetch(
        url: String,
        isDesktop: Boolean,
        ignoreHttpErrors: Boolean
    ): Pair<Document, Int>? {
        return try {
            val userAgent = if (isDesktop) {
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Safari/537.36"
            } else {
                "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Mobile Safari/537.36"
            }

            val connection = Jsoup.connect(url)
                .userAgent(userAgent)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8")
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Cache-Control", "max-age=0")
                .header("Sec-Ch-Ua", "\"Not(A:Brand\";v=\"99\", \"Google Chrome\";v=\"133\", \"Chromium\";v=\"133\"")
                .header("Sec-Ch-Ua-Mobile", if (isDesktop) "?0" else "?1")
                .header("Sec-Ch-Ua-Platform", if (isDesktop) "\"Windows\"" else "\"Android\"")
                .header("Sec-Fetch-Dest", "document")
                .header("Sec-Fetch-Mode", "navigate")
                .header("Sec-Fetch-Site", "none")
                .header("Sec-Fetch-User", "?1")
                .header("Upgrade-Insecure-Requests", "1")
                .timeout(12_000)
                .followRedirects(true)
                .ignoreHttpErrors(ignoreHttpErrors)
                .maxBodySize(5 * 1024 * 1024)

            val response = connection.execute()
            Pair(response.parse(), response.statusCode())
        } catch (_: Exception) {
            null
        }
    }

    private fun unescapeJsonString(input: String?): String? {
        if (input.isNullOrBlank() || input == "null") return null
        return try {
            JSONTokener(input).nextValue() as? String ?: input
        } catch (_: Exception) {
            input.removeSurrounding("\"")
                .replace("\\\"", "\"")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\/", "/")
                .replace("\\\\", "\\")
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
