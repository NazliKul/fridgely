package com.fridgely.app.feature.freezer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.fridgely.app.FridgelyApplication
import com.fridgely.app.R
import com.fridgely.app.core.components.FoodCategoryHeader
import com.fridgely.app.core.components.FoodItemFormDialog
import com.fridgely.app.core.components.InventoryItemRow
import com.fridgely.app.core.theme.Cream
import com.fridgely.app.core.theme.FridgelyTheme
import com.fridgely.app.core.theme.Frost
import com.fridgely.app.core.theme.Olive
import com.fridgely.app.core.theme.Tomato
import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.AppSettings
import com.fridgely.app.domain.model.Category
import com.fridgely.app.domain.model.Compartment
import com.fridgely.app.domain.model.FoodItem
import com.fridgely.app.domain.repository.ItemInput
import com.fridgely.app.navigation.Routes
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

@Composable
fun FreezerRoute(nav: NavHostController) {
    val context = LocalContext.current
    val container = (context.applicationContext as FridgelyApplication).appContainer
    var refreshKey by remember { mutableIntStateOf(0) }
    val screenStateFlow = remember(container, refreshKey) {
        combine(
            container.foodItemRepository.observeItems(Compartment.FREEZER),
            container.appSettingsRepository.observeSettings()
        ) { items, settings ->
            if (items.isEmpty()) FreezerUiState.Empty(settings)
            else FreezerUiState.Content(items, settings)
        }
            .onStart { emit(FreezerUiState.Loading) }
            .catch { emit(FreezerUiState.Error) }
    }
    val screenState by screenStateFlow.collectAsState(initial = FreezerUiState.Loading)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var formVisible by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<FoodItem?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<FoodItem?>(null) }

    val genericError = stringResource(R.string.food_operation_error)
    val notFoundError = stringResource(R.string.food_item_not_found)
    val deleteTitle = stringResource(R.string.food_delete_title)
    val deleteMessage = stringResource(R.string.food_delete_message)
    val cancelLabel = stringResource(R.string.action_cancel)
    val deleteLabel = stringResource(R.string.action_delete)

    Scaffold(
        containerColor = Frost,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    formError = null
                    formVisible = true
                },
                containerColor = Olive,
                contentColor = Cream,
                modifier = Modifier.semantics {
                    contentDescription = context.getString(R.string.fridge_add_item)
                }
            ) {
                Text("+", style = MaterialTheme.typography.headlineSmall)
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            FreezerHeader(onBack = {
                if (!nav.popBackStack()) nav.navigate(Routes.HOME) { launchSingleTop = true }
            })
            when (val state = screenState) {
                FreezerUiState.Loading -> LoadingState()
                FreezerUiState.Error -> ErrorState(onRetry = { refreshKey++ })
                is FreezerUiState.Empty -> EmptyState()
                is FreezerUiState.Content -> FreezerContent(
                    items = state.items,
                    settings = state.settings,
                    onEdit = { item ->
                        editingItem = item
                        formError = null
                        formVisible = true
                    },
                    onDelete = { pendingDelete = it }
                )
            }
        }
    }

    if (formVisible) {
        FoodItemFormDialog(
            compartment = Compartment.FREEZER,
            item = editingItem,
            onDismissRequest = { formVisible = false },
            onSubmit = { input: ItemInput ->
                scope.launch {
                    isSaving = true
                    val result = editingItem?.let { container.foodItemRepository.update(it.id, input) }
                        ?: container.foodItemRepository.add(input)
                    isSaving = false
                    when (result) {
                        is AppResult.Success -> formVisible = false
                        is AppResult.Failure -> {
                            formError = result.fields.values.joinToString("\n").ifBlank {
                                if (result.code == com.fridgely.app.domain.model.ErrorCode.NOT_FOUND) {
                                    notFoundError
                                } else genericError
                            }
                        }
                    }
                }
            },
            isSaving = isSaving,
            serverError = formError
        )
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(deleteTitle) },
            text = { Text(deleteMessage) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        when (val result = container.foodItemRepository.delete(item.id)) {
                            is AppResult.Success -> pendingDelete = null
                            is AppResult.Failure -> snackbarHostState.showSnackbar(
                                if (result.code == com.fridgely.app.domain.model.ErrorCode.NOT_FOUND) {
                                    notFoundError
                                } else genericError
                            )
                        }
                    }
                }) {
                    Text(deleteLabel, color = Tomato)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text(cancelLabel) }
            }
        )
    }
}

private sealed interface FreezerUiState {
    data object Loading : FreezerUiState
    data object Error : FreezerUiState
    data class Empty(val settings: AppSettings) : FreezerUiState
    data class Content(val items: List<FoodItem>, val settings: AppSettings) : FreezerUiState
}

@Composable
private fun FreezerHeader(onBack: () -> Unit) {
    val backDescription = stringResource(R.string.fridge_back)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(44.dp)
                .semantics { contentDescription = backDescription }
        ) {
            Canvas(Modifier.size(22.dp)) {
                val path = Path().apply {
                    moveTo(size.width * 0.82f, size.height * 0.5f)
                    lineTo(size.width * 0.2f, size.height * 0.5f)
                    moveTo(size.width * 0.2f, size.height * 0.5f)
                    lineTo(size.width * 0.47f, size.height * 0.22f)
                    moveTo(size.width * 0.2f, size.height * 0.5f)
                    lineTo(size.width * 0.47f, size.height * 0.78f)
                }
                drawPath(path, Olive, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        Text(
            text = stringResource(R.string.freezer_title),
            style = MaterialTheme.typography.titleLarge,
            color = Olive,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
private fun LoadingState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Olive, strokeWidth = 2.dp)
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.fridge_empty_title),
            style = MaterialTheme.typography.titleLarge,
            color = Olive
        )
        Text(
            text = stringResource(R.string.fridge_empty_body),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun ErrorState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.fridge_load_error),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error
        )
        TextButton(onClick = onRetry, modifier = Modifier.padding(top = 8.dp)) {
            Text(stringResource(R.string.fridge_retry))
        }
    }
}

@Composable
private fun FreezerContent(
    items: List<FoodItem>,
    settings: AppSettings,
    onEdit: (FoodItem) -> Unit,
    onDelete: (FoodItem) -> Unit
) {
    val categoryOrder = listOf(
        Category.VEGETABLE,
        Category.FRUIT,
        Category.DAIRY,
        Category.MEAT,
        Category.GRAIN,
        Category.OTHER
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            top = 8.dp,
            end = 20.dp,
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categoryOrder.forEach { category ->
            val categoryItems = items.filter { it.category == category }
            if (categoryItems.isNotEmpty()) {
                item(key = "header-${category.name}") { FoodCategoryHeader(category) }
                items(categoryItems, key = { it.id }) { item ->
                    InventoryItemRow(
                        item = item,
                        compartment = Compartment.FREEZER,
                        today = java.time.LocalDate.now(),
                        warningDays = settings.expiryWarningDays,
                        onClick = { onEdit(item) },
                        onDelete = { onDelete(item) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FreezerEmptyPreview() {
    FridgelyTheme { Surface(color = Frost) { EmptyState() } }
}