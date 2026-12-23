package com.fridgely.app.feature.suggestions

enum class RecipeCategory {
    BREAKFAST,
    SOUP,
    MAIN,
    SALAD,
    DESSERT
}

data class Recipe(
    val id: String,
    val title: String,
    val category: RecipeCategory,
    val ingredients: List<String>,
    val steps: List<String>
)

data class RecipeSuggestion(
    val recipeId: String,
    val title: String,
    val category: RecipeCategory,
    val availableIngredients: List<String>,
    val missingIngredients: List<String>,
    val urgentItemNames: List<String>,
    val usesUrgentItems: Boolean,
    val steps: List<String>
)
