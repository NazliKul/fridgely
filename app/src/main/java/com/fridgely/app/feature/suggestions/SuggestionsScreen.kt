package com.fridgely.app.feature.suggestions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import com.fridgely.app.FridgelyApplication
import com.fridgely.app.R
import com.fridgely.app.core.theme.FridgelyTheme
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.feature.auth.errorMessageFor
import com.fridgely.app.navigation.Routes

@Composable
fun SuggestionsRoute(nav: NavHostController) {
    val context = LocalContext.current
    val container = (context.applicationContext as FridgelyApplication).appContainer
    val viewModel = remember(nav, container) {
        val factory = SuggestionsViewModel.Factory(
            foodItemRepository = container.foodItemRepository,
            settingsFlow = container.appSettingsRepository.observeSettings()
        )
        val entry = runCatching { nav.getBackStackEntry(Routes.SUGGESTIONS) }.getOrNull()
        if (entry != null) {
            ViewModelProvider(entry, factory)[SuggestionsViewModel::class.java]
        } else {
            SuggestionsViewModel(
                foodItemRepository = container.foodItemRepository,
                settingsFlow = container.appSettingsRepository.observeSettings()
            )
        }
    }
    val state by viewModel.uiState.collectAsState()

    SuggestionsScreen(
        state = state,
        onAction = { action ->
            if (action is SuggestionsAction.BackClicked) {
                nav.popBackStack()
            } else {
                viewModel.onAction(action)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuggestionsScreen(
    state: SuggestionsUiState,
    onAction: (SuggestionsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.suggestions_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    TextButton(onClick = { onAction(SuggestionsAction.BackClicked) }) {
                        Text(
                            text = stringResource(R.string.suggestions_back),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        when (val listState = state.listState) {
            SuggestionsListState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.suggestions_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            SuggestionsListState.Empty -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.suggestions_empty_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.suggestions_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (state.expiredExcludedCount > 0) {
                        Spacer(modifier = Modifier.height(16.dp))
                        ExpiredExcludedBanner(count = state.expiredExcludedCount)
                    }
                }
            }

            is SuggestionsListState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessageFor(listState.errorCode),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { onAction(SuggestionsAction.Retry) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.suggestions_retry))
                    }
                }
            }

            is SuggestionsListState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (state.expiredExcludedCount > 0) {
                        item(key = "expired_info") {
                            ExpiredExcludedBanner(count = state.expiredExcludedCount)
                        }
                    }

                    items(
                        items = listState.suggestions,
                        key = { it.recipeId }
                    ) { suggestion ->
                        RecipeSuggestionCard(suggestion = suggestion)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpiredExcludedBanner(count: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            text = stringResource(R.string.suggestions_expired_excluded, count),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeSuggestionCard(suggestion: RecipeSuggestion) {
    val totalCount = suggestion.availableIngredients.size + suggestion.missingIngredients.size

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (suggestion.usesUrgentItems) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            if (suggestion.usesUrgentItems) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.error
                    ) {
                        Text(
                            text = stringResource(R.string.suggestions_consume_first),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.suggestions_urgent_items,
                        suggestion.urgentItemNames.joinToString(", ")
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = suggestion.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        R.string.suggestions_ingredients_count,
                        suggestion.availableIngredients.size,
                        totalCount
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.suggestions_available_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestion.availableIngredients.forEach { ingredient ->
                    IngredientChip(
                        label = ingredient,
                        isAvailable = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.suggestions_missing_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (suggestion.missingIngredients.isEmpty()) {
                Text(
                    text = stringResource(R.string.suggestions_no_missing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestion.missingIngredients.forEach { ingredient ->
                        IngredientChip(
                            label = ingredient,
                            isAvailable = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IngredientChip(
    label: String,
    isAvailable: Boolean
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isAvailable) {
            MaterialTheme.colorScheme.background
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isAvailable) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (isAvailable) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SuggestionsScreenContentPreview() {
    FridgelyTheme {
        SuggestionsScreen(
            state = SuggestionsUiState(
                expiredExcludedCount = 2,
                listState = SuggestionsListState.Content(
                    listOf(
                        RecipeSuggestion(
                            recipeId = "karniyarik",
                            title = "Karnıyarık",
                            availableIngredients = listOf("Patlıcan", "Kıyma", "Domates", "Biber", "Soğan", "Maydanoz"),
                            missingIngredients = listOf("Sarımsak"),
                            urgentItemNames = listOf("Domates", "Yeşil Biber", "Maydanoz"),
                            usesUrgentItems = true
                        ),
                        RecipeSuggestion(
                            recipeId = "cacik",
                            title = "Cacık",
                            availableIngredients = listOf("Yoğurt", "Salatalık"),
                            missingIngredients = listOf("Sarımsak", "Nane", "Zeytinyağı"),
                            urgentItemNames = emptyList(),
                            usesUrgentItems = false
                        ),
                        RecipeSuggestion(
                            recipeId = "menemen_tam",
                            title = "Menemen",
                            availableIngredients = listOf("Domates", "Biber", "Yumurta", "Soğan", "Zeytinyağı"),
                            missingIngredients = emptyList(),
                            urgentItemNames = emptyList(),
                            usesUrgentItems = false
                        )
                    )
                )
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SuggestionsScreenLoadingPreview() {
    FridgelyTheme {
        SuggestionsScreen(
            state = SuggestionsUiState(listState = SuggestionsListState.Loading),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SuggestionsScreenEmptyPreview() {
    FridgelyTheme {
        SuggestionsScreen(
            state = SuggestionsUiState(
                listState = SuggestionsListState.Empty,
                expiredExcludedCount = 1
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SuggestionsScreenErrorPreview() {
    FridgelyTheme {
        SuggestionsScreen(
            state = SuggestionsUiState(
                listState = SuggestionsListState.Error(ErrorCode.UNKNOWN)
            ),
            onAction = {}
        )
    }
}
