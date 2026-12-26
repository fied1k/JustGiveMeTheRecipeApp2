package com.justgivemetherecipe.app.data

import com.justgivemetherecipe.app.model.RecipeData
import com.justgivemetherecipe.app.model.RecipeStepItem

/**
 * Formats a (unit-converted) recipe into clean plain text matching workspace.js share behavior.
 */
object RecipeShareFormatter {

    fun format(recipe: RecipeData): String {
        val sections = mutableListOf<String>()

        val headerLines = buildList {
            add(recipe.displayTitle)
            if (recipe.metaLine.isNotBlank()) add(recipe.metaLine)
        }
        sections.add(headerLines.joinToString("\n"))

        val ingredients = recipe.ingredientList
        if (ingredients.isNotEmpty()) {
            val block = buildString {
                append("Ingredients:\n")
                append(ingredients.joinToString("\n") { "• $it" })
            }
            sections.add(block)
        }

        val steps = recipe.parsedSteps
        if (steps.isNotEmpty()) {
            val stepLines = steps.map { item ->
                when (item) {
                    is RecipeStepItem.Subhead -> {
                        val label = if (item.title.endsWith(":")) item.title else "${item.title}:"
                        "\n$label"
                    }
                    is RecipeStepItem.NumberedStep -> "${item.number}. ${item.text}"
                }
            }
            val block = "Instructions:\n" + stepLines.joinToString("\n").trimStart('\n')
            sections.add(block)
        }

        val notes = recipe.notes.trim()
        if (notes.isNotEmpty()) {
            sections.add("Notes: $notes")
        }

        val sourceUrl = recipe.sourceUrl.trim()
        if (sourceUrl.isNotEmpty()) {
            sections.add("Source: $sourceUrl")
        }

        return sections.joinToString("\n\n")
    }
}
