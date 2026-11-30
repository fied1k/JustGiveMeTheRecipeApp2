package com.justgivemetherecipe.app.data

import com.justgivemetherecipe.app.model.RecipeData
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import org.jsoup.Jsoup

object RecipeParser {

    fun sampleTortillaRecipe(): RecipeData = RecipeData(
        title = "Best Ever Homemade Flour Tortillas",
        times = "Prep: 25 mins | Rest: 15 mins | Cook: 25 mins",
        yieldText = "16 tortillas",
        ingredientsText = listOf(
            "3 cups all-purpose flour",
            "1 tsp kosher salt (Morton's)",
            "1 tsp baking powder",
            "1/3 cup olive or vegetable oil",
            "1 cup warm water"
        ).joinToString("\n"),
        stepsText = listOf(
            "**By Hand:**",
            "Combine flour, salt, and baking powder in a medium bowl.",
            "Make a well, add oil and warm water, and stir from the bottom up into a shaggy ball.",
            "Knead on a lightly floured surface 1-2 mins until smooth and no longer sticky.",
            "**Shaping & Cooking:**",
            "Divide into 16 equal portions, form smooth balls, flatten gently, cover, and rest 15+ mins.",
            "Roll each ball into a 6-7 inch circle on a lightly floured surface. Separate with parchment.",
            "Cook in a dry pan over medium heat 45-60 seconds until bubbles and golden spots form; flip 15-20 seconds.",
            "Stack cooked tortillas in a covered container or damp towel to stay soft."
        ).joinToString("\n"),
        notes = "125 kcal | Store airtight 24 hrs at room temp, 1 wk refrigerated, or freeze separated with parchment."
    )

    /**
     * Port of workspace.js Auto-Split Pasted Text heuristic.
     */
    fun autoSplitRawText(rawText: String, existing: RecipeData = RecipeData()): RecipeData {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return existing

        val title = lines.first()
        val ingredients = mutableListOf<String>()
        val steps = mutableListOf<String>()
        var mode = "ing"

        val stepsHeaderRegex = Regex("^(instructions|directions|method|preparation)", RegexOption.IGNORE_CASE)
        val ingredientsHeaderRegex = Regex("^(ingredients)", RegexOption.IGNORE_CASE)

        for (i in 1 until lines.size) {
            val line = lines[i]
            if (stepsHeaderRegex.containsMatchIn(line)) {
                mode = "steps"
                continue
            }
            if (ingredientsHeaderRegex.containsMatchIn(line)) {
                mode = "ing"
                continue
            }
            if (mode == "ing" && line.length < 95) {
                ingredients.add(line)
            } else {
                mode = "steps"
                steps.add(line)
            }
        }

        return existing.copy(
            title = title,
            ingredientsText = ingredients.joinToString("\n"),
            stepsText = steps.joinToString("\n")
        )
    }

    /**
     * Port of background.js JSON-LD Recipe walker with ISO-8601 duration formatting.
     */
    fun extractFromJsonLdBlocks(
        jsonBlocks: List<String>,
        fallbackTitle: String,
        sourceUrl: String
    ): RecipeData? {
        var found: JSONObject? = null
        for (block in jsonBlocks) {
            val trimmed = block.trim()
            if (trimmed.isEmpty()) continue
            try {
                val parsed = JSONTokener(trimmed).nextValue()
                found = walkForRecipe(parsed)
                if (found != null) break
            } catch (_: Exception) {
                // Ignore malformed JSON-LD script blocks
            }
        }

        val recipeNode = found ?: return null

        val title = cleanHtmlText(recipeNode.optString("name", ""))
            .ifEmpty { fallbackTitle.ifBlank { "Untitled Recipe" } }

        val prep = formatDuration(recipeNode.optString("prepTime", ""))
        val cook = formatDuration(recipeNode.optString("cookTime", ""))
        val total = formatDuration(recipeNode.optString("totalTime", ""))
        val timesStr = listOfNotNull(
            prep.takeIf { it.isNotEmpty() }?.let { "Prep: $it" },
            cook.takeIf { it.isNotEmpty() }?.let { "Cook: $it" },
            total.takeIf { it.isNotEmpty() }?.let { "Total: $it" }
        ).joinToString(" | ")

        val yieldVal = extractYield(recipeNode.opt("recipeYield"))
        val ingredients = extractIngredients(recipeNode.opt("recipeIngredient"))
        val steps = mutableListOf<String>()
        extractSteps(recipeNode.opt("recipeInstructions"), steps)

        val nutrition = extractNutrition(recipeNode.opt("nutrition"))

        return RecipeData(
            title = title,
            times = timesStr,
            yieldText = yieldVal,
            ingredientsText = ingredients.joinToString("\n"),
            stepsText = steps.joinToString("\n"),
            notes = nutrition,
            sourceUrl = sourceUrl
        )
    }

    private fun walkForRecipe(node: Any?): JSONObject? {
        when (node) {
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    val hit = walkForRecipe(node.opt(i))
                    if (hit != null) return hit
                }
                return null
            }
            is JSONObject -> {
                val typeVal = node.opt("@type")
                val isRecipe = when (typeVal) {
                    is String -> typeVal.equals("Recipe", ignoreCase = true)
                    is JSONArray -> (0 until typeVal.length()).any { idx ->
                        typeVal.optString(idx).equals("Recipe", ignoreCase = true)
                    }
                    else -> false
                }
                if (isRecipe) return node
                if (node.has("@graph")) {
                    return walkForRecipe(node.opt("@graph"))
                }
                return null
            }
            else -> return null
        }
    }

    private fun extractYield(raw: Any?): String = when (raw) {
        is JSONArray -> if (raw.length() > 0) cleanHtmlText(raw.optString(0, "")) else ""
        is String -> cleanHtmlText(raw)
        is Number -> raw.toString()
        else -> ""
    }

    private fun extractIngredients(raw: Any?): List<String> {
        val result = mutableListOf<String>()
        when (raw) {
            is JSONArray -> {
                for (i in 0 until raw.length()) {
                    val cleaned = cleanHtmlText(raw.optString(i, ""))
                    if (cleaned.isNotEmpty()) result.add(cleaned)
                }
            }
            is String -> {
                raw.lines().map { cleanHtmlText(it) }.filter { it.isNotEmpty() }.let(result::addAll)
            }
        }
        return result
    }

    private fun extractSteps(raw: Any?, out: MutableList<String>) {
        when (raw) {
            is String -> {
                val cleaned = cleanHtmlText(raw)
                if (cleaned.isNotEmpty()) out.add(cleaned)
            }
            is JSONArray -> {
                for (i in 0 until raw.length()) {
                    extractSteps(raw.opt(i), out)
                }
            }
            is JSONObject -> {
                val name = cleanHtmlText(raw.optString("name", ""))
                val items = raw.opt("itemListElement")
                if (name.isNotEmpty() && items != null) {
                    out.add("**$name**")
                    extractSteps(items, out)
                } else {
                    val text = cleanHtmlText(raw.optString("text", ""))
                    if (text.isNotEmpty()) {
                        out.add(text)
                    } else if (items != null) {
                        extractSteps(items, out)
                    }
                }
            }
        }
    }

    private fun extractNutrition(raw: Any?): String {
        if (raw !is JSONObject) return ""
        val parts = mutableListOf<String>()
        val calories = cleanHtmlText(raw.optString("calories", ""))
        if (calories.isNotEmpty()) parts.add(calories)
        val protein = cleanHtmlText(raw.optString("proteinContent", ""))
        if (protein.isNotEmpty()) parts.add("Protein: $protein")
        val carbs = cleanHtmlText(raw.optString("carbohydrateContent", ""))
        if (carbs.isNotEmpty()) parts.add("Carbs: $carbs")
        val fat = cleanHtmlText(raw.optString("fatContent", ""))
        if (fat.isNotEmpty()) parts.add("Fat: $fat")
        return parts.joinToString(" | ")
    }

    fun cleanHtmlText(raw: String): String {
        if (raw.isBlank()) return ""
        return Jsoup.parse(raw).text().replace(Regex("\\s+"), " ").trim()
    }

    /**
     * Converts ISO-8601 recipe durations like "PT25M" or "PT1H15M" into friendly text.
     */
    fun formatDuration(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val match = Regex(
            "^P(?:(\\d+)D)?(?:T(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?)?$",
            RegexOption.IGNORE_CASE
        ).matchEntire(trimmed) ?: return trimmed

        val days = match.groupValues[1].toIntOrNull() ?: 0
        val hours = match.groupValues[2].toIntOrNull() ?: 0
        val mins = match.groupValues[3].toIntOrNull() ?: 0
        val secs = match.groupValues[4].toIntOrNull() ?: 0

        val parts = mutableListOf<String>()
        if (days > 0) parts.add("$days ${if (days == 1) "day" else "days"}")
        if (hours > 0) parts.add("$hours ${if (hours == 1) "hr" else "hrs"}")
        if (mins > 0) parts.add("$mins ${if (mins == 1) "min" else "mins"}")
        if (secs > 0 && hours == 0 && days == 0) parts.add("$secs sec")
        return parts.joinToString(" ").ifEmpty { trimmed }
    }

    fun extractFirstUrl(text: String): String? {
        val regex = Regex("https?://[^\\s<>\"'\\)]+", RegexOption.IGNORE_CASE)
        return regex.find(text)?.value?.trimEnd('.', ',', ';', '!', '?')
    }
}
