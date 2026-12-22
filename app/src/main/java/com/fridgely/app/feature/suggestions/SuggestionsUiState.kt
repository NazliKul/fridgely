package com.fridgely.app.feature.suggestions

import com.fridgely.app.domain.model.ErrorCode

sealed interface SuggestionsListState {
    data object Loading : SuggestionsListState
    data object Empty : SuggestionsListState
    data class Content(val suggestions: List<RecipeSuggestion>) : SuggestionsListState
    data class Error(val errorCode: ErrorCode) : SuggestionsListState
}

data class SuggestionsUiState(
    val listState: SuggestionsListState = SuggestionsListState.Loading,
    val expiredExcludedCount: Int = 0
)

sealed interface SuggestionsAction {
    data object BackClicked : SuggestionsAction
    data object Retry : SuggestionsAction
}
