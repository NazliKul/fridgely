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

    private var loadJob: Job? = null

    init {
        loadSuggestions()
    }

    fun onAction(action: SuggestionsAction) {
        when (action) {
            SuggestionsAction.Retry -> loadSuggestions()
            SuggestionsAction.BackClicked -> Unit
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
                    _uiState.update {
                        it.copy(
                            listState = if (result.suggestions.isEmpty()) {
                                SuggestionsListState.Empty
                            } else {
                                SuggestionsListState.Content(result.suggestions)
                            },
                            expiredExcludedCount = result.expiredExcludedCount
                        )
                    }
                }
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
