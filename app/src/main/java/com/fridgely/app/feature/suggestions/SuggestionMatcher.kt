package com.fridgely.app.feature.suggestions

import com.fridgely.app.domain.model.FoodItem
import com.fridgely.app.domain.rules.needsAttention
import java.time.LocalDate
import java.util.Locale

data class SuggestionResult(
    val suggestions: List<RecipeSuggestion>,
    val expiredExcludedCount: Int
)

object SuggestionMatcher {
    private val trLocale = Locale.forLanguageTag("tr-TR")
    private val wordSplitRegex = Regex("[\\s,.;:/()-]+")

    fun buildSuggestions(
        items: List<FoodItem>,
        recipes: List<Recipe> = TurkishRecipes.all,
        today: LocalDate,
        warningDays: Int
    ): SuggestionResult {
        val expiredCount = items.count { it.isExpired(today) }
        val usableItems = items.filter { !it.isExpired(today) && it.usedPercent < 100 }
        if (usableItems.isEmpty()) {
            return SuggestionResult(suggestions = emptyList(), expiredExcludedCount = expiredCount)
        }

        val urgentItems = usableItems.filter { it.needsAttention(today, warningDays) }

        val suggestions = recipes.mapNotNull { recipe ->
            val available = mutableListOf<String>()
            val missing = mutableListOf<String>()
            val urgentNames = linkedSetOf<String>()

            for (ingredient in recipe.ingredients) {
                val matchingItems = usableItems.filter { matchesIngredient(it.name, ingredient) }
                if (matchingItems.isNotEmpty()) {
                    available += ingredient
                    matchingItems
                        .filter { candidate -> urgentItems.any { it.id == candidate.id } }
                        .forEach { urgentNames += it.name }
                } else {
                    missing += ingredient
                }
            }

            if (available.isEmpty()) {
                null
            } else {
                RecipeSuggestion(
                    recipeId = recipe.id,
                    title = recipe.title,
                    category = recipe.category,
                    availableIngredients = available,
                    missingIngredients = missing,
                    urgentItemNames = urgentNames.toList(),
                    usesUrgentItems = urgentNames.isNotEmpty(),
                    steps = recipe.steps
                )
            }
        }.sortedWith(
            // 1) Bozulmak üzere olan (needsAttention) ürünleri kullananlar en üstte
            compareByDescending<RecipeSuggestion> { it.usesUrgentItems }
                // 2) Eksik malzemesi en az olanlar
                .thenBy { it.missingIngredients.size }
                // Eşitlik durumunda daha fazla acil ürün kullanan, sonra Türkçe alfabetik
                .thenByDescending { it.urgentItemNames.size }
                .thenBy { it.title.lowercase(trLocale) }
        )

        return SuggestionResult(
            suggestions = suggestions,
            expiredExcludedCount = expiredCount
        )
    }

    private fun FoodItem.isExpired(today: LocalDate): Boolean =
        expiresAt != null && expiresAt.isBefore(today)

    private fun matchesIngredient(itemName: String, ingredient: String): Boolean {
        val normItem = itemName.normalizeTr()
        val normIng = ingredient.normalizeTr()
        if (normItem.isEmpty() || normIng.isEmpty()) return false
        if (normItem == normIng) return true

        val itemWords = normItem.split(wordSplitRegex).filter { it.isNotEmpty() }
        val ingWords = normIng.split(wordSplitRegex).filter { it.isNotEmpty() }
        if (ingWords.all { it in itemWords }) return true
        if (itemWords.size == 1 && itemWords[0].length >= 4 && itemWords[0] in ingWords) return true
        return false
    }

    private fun String.normalizeTr(): String = trim().lowercase(trLocale)
}
