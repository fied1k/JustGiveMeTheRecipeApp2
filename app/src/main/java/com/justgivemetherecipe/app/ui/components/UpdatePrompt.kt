package com.justgivemetherecipe.app.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val REPO = "fied1k/JustGiveMeTheRecipeApp2"
private const val PREFS = "update_check"
private const val SKIPPED = "skipped_version"
private val PLAIN_VERSION = Regex("""^v?(\d+(?:\.\d+)*)$""")

private data class Release(val version: String, val url: String)

/** Offers a newer GitHub release. Play Store installs update themselves, so they are skipped. */
@Composable
fun UpdatePrompt() {
    val context = LocalContext.current
    var release by remember { mutableStateOf<Release?>(null) }

    LaunchedEffect(Unit) {
        release = withContext(Dispatchers.IO) {
            runCatching { findUpdate(context) }.getOrNull()
        }
    }

    val update = release ?: return
    AlertDialog(
        onDismissRequest = { release = null },
        title = { Text("Update available") },
        text = { Text("Version ${update.version} is available.") },
        confirmButton = {
            TextButton(onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.url))) }
                release = null
            }) { Text("Get update") }
        },
        dismissButton = {
            TextButton(onClick = {
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putString(SKIPPED, update.version).apply()
                release = null
            }) { Text("Not now") }
        }
    )
}

private fun findUpdate(context: Context): Release? {
    if (installedFromPlayStore(context)) return null
    val current = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: return null
    val latest = findLatestRelease() ?: return null
    val skipped = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(SKIPPED, null)
    return latest.takeIf { isNewerVersion(it.version, current) && it.version != skipped }
}

@Suppress("DEPRECATION")
private fun installedFromPlayStore(context: Context): Boolean {
    val installer = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            context.packageManager.getInstallerPackageName(context.packageName)
        }
    }.getOrNull()
    return installer == "com.android.vending"
}

private fun findLatestRelease(): Release? {
    val api = "https://api.github.com/repos/$REPO"
    val tags = getText("$api/releases/latest")
        ?.let { listOf(JSONObject(it).getString("tag_name")) }
        // No published release yet, so fall back to version tags
        ?: getText("$api/tags?per_page=100")?.let { body ->
            val array = JSONArray(body)
            List(array.length()) { array.getJSONObject(it).getString("name") }
        }
        ?: return null

    var best: Release? = null
    for (tag in tags) {
        val version = PLAIN_VERSION.find(tag)?.groupValues?.get(1) ?: continue
        if (best == null || isNewerVersion(version, best.version)) {
            best = Release(version, "https://github.com/$REPO/releases/tag/$tag")
        }
    }
    return best
}

private fun getText(address: String): String? {
    val connection = URL(address).openConnection() as HttpURLConnection
    return try {
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        connection.setRequestProperty("User-Agent", "JustGiveMeTheRecipe")
        if (connection.responseCode == HttpURLConnection.HTTP_OK) {
            connection.inputStream.bufferedReader().use { it.readText() }
        } else {
            null
        }
    } finally {
        connection.disconnect()
    }
}

private fun isNewerVersion(latest: String, current: String): Boolean {
    val a = latest.split(".").map { it.toIntOrNull() ?: 0 }
    val b = current.substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
    for (i in 0 until maxOf(a.size, b.size)) {
        val diff = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
        if (diff != 0) return diff > 0
    }
    return false
}
