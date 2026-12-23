package com.fridgely.app.feature.suggestions

import com.fridgely.app.domain.model.ErrorCode

sealed interface SuggestionsListState {
    data object Loading : SuggestionsListState
    data object Empty : SuggestionsListState
    data object FilteredEmpty : SuggestionsListState
    data class Content(val suggestions: List<RecipeSuggestion>) : SuggestionsListState
    data class Error(val errorCode: ErrorCode) : SuggestionsListState
}

data class SuggestionsUiState(
    val listState: SuggestionsListState = SuggestionsListState.Loading,
    val selectedCategory: RecipeCategory? = null,
    val selectedRecipe: RecipeSuggestion? = null,
    val expiredExcludedCount: Int = 0
)

sealed interface SuggestionsAction {
    data object BackClicked : SuggestionsAction
    data object Retry : SuggestionsAction
    data class CategorySelected(val category: RecipeCategory?) : SuggestionsAction
    data class RecipeClicked(val recipeId: String) : SuggestionsAction
    data object DismissRecipeDetail : SuggestionsAction
}
