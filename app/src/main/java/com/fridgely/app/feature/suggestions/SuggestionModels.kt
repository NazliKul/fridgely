package com.fridgely.app.feature.suggestions

data class Recipe(
    val id: String,
    val title: String,
    val ingredients: List<String>
)

data class RecipeSuggestion(
    val recipeId: String,
    val title: String,
    val availableIngredients: List<String>,
    val missingIngredients: List<String>,
    val urgentItemNames: List<String>,
    val usesUrgentItems: Boolean
)
