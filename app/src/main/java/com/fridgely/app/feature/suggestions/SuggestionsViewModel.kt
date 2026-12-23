package com.fridgely.app.feature.suggestions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fridgely.app.domain.model.AppSettings
import com.fridgely.app.domain.model.Compartment
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.repository.FoodItemRepository
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SuggestionsViewModel(
    private val foodItemRepository: FoodItemRepository,
    private val settingsFlow: Flow<AppSettings> = flowOf(AppSettings()),
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val _uiState = MutableStateFlow(SuggestionsUiState())
    val uiState: StateFlow<SuggestionsUiState> = _uiState.asStateFlow()

    private var allSuggestions: List<RecipeSuggestion> = emptyList()
    private var loadJob: Job? = null

    init {
        loadSuggestions()
    }

    fun onAction(action: SuggestionsAction) {
        when (action) {
            SuggestionsAction.Retry -> loadSuggestions()
            SuggestionsAction.BackClicked -> Unit

            is SuggestionsAction.CategorySelected -> {
                _uiState.update { state ->
                    state.copy(
                        selectedCategory = action.category,
                        listState = if (state.listState is SuggestionsListState.Loading ||
                            state.listState is SuggestionsListState.Error
                        ) {
                            state.listState
                        } else {
                            buildListState(allSuggestions, action.category)
                        }
                    )
                }
            }

            is SuggestionsAction.RecipeClicked -> {
                val recipe = allSuggestions.find { it.recipeId == action.recipeId }
                _uiState.update { it.copy(selectedRecipe = recipe) }
            }

            SuggestionsAction.DismissRecipeDetail -> {
                _uiState.update { it.copy(selectedRecipe = null) }
            }
        }
    }

    private fun loadSuggestions() {
        loadJob?.cancel()
        _uiState.update { it.copy(listState = SuggestionsListState.Loading) }

        loadJob = viewModelScope.launch {
            combine(
                foodItemRepository.observeItems(Compartment.FRIDGE),
                foodItemRepository.observeItems(Compartment.FREEZER),
                settingsFlow
            ) { fridgeItems, freezerItems, settings ->
                SuggestionMatcher.buildSuggestions(
                    items = fridgeItems + freezerItems,
                    recipes = TurkishRecipes.all,
                    today = todayProvider(),
                    warningDays = settings.expiryWarningDays
                )
            }
                .catch {
                    _uiState.update {
                        it.copy(listState = SuggestionsListState.Error(ErrorCode.UNKNOWN))
                    }
                }
                .collect { result ->
                    allSuggestions = result.suggestions
                    _uiState.update { state ->
                        val updatedSelectedRecipe = state.selectedRecipe?.let { current ->
                            result.suggestions.find { it.recipeId == current.recipeId }
                        }
                        state.copy(
                            listState = buildListState(result.suggestions, state.selectedCategory),
                            selectedRecipe = updatedSelectedRecipe,
                            expiredExcludedCount = result.expiredExcludedCount
                        )
                    }
                }
        }
    }

    private fun buildListState(
        suggestions: List<RecipeSuggestion>,
        selectedCategory: RecipeCategory?
    ): SuggestionsListState {
        if (suggestions.isEmpty()) return SuggestionsListState.Empty
        val filtered = if (selectedCategory == null) {
            suggestions
        } else {
            suggestions.filter { it.category == selectedCategory }
        }
        return if (filtered.isEmpty()) {
            SuggestionsListState.FilteredEmpty
        } else {
            SuggestionsListState.Content(filtered)
        }
    }

    class Factory(
        private val foodItemRepository: FoodItemRepository,
        private val settingsFlow: Flow<AppSettings> = flowOf(AppSettings()),
        private val todayProvider: () -> LocalDate = { LocalDate.now() }
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SuggestionsViewModel(foodItemRepository, settingsFlow, todayProvider) as T
        }
    }
}
