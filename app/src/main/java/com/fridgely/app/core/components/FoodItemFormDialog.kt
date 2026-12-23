package com.fridgely.app.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fridgely.app.R
import com.fridgely.app.core.theme.FridgelyTheme
import com.fridgely.app.core.theme.ProductFormSurface
import com.fridgely.app.domain.model.Category
import com.fridgely.app.domain.model.Compartment
import com.fridgely.app.domain.model.FoodItem
import com.fridgely.app.domain.model.Freshness
import com.fridgely.app.domain.repository.ItemInput
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FoodItemFormDialog(
    compartment: Compartment,
    item: FoodItem?,
    onDismissRequest: () -> Unit,
    onSubmit: (ItemInput) -> Unit,
    isSaving: Boolean = false,
    serverError: String? = null
) {
    var name by remember(item?.id) { mutableStateOf(item?.name.orEmpty()) }
    var category by remember(item?.id) { mutableStateOf(item?.category ?: Category.VEGETABLE) }
    var purchasedAt by remember(item?.id) {
        mutableStateOf(item?.purchasedAt?.format(DATE_FORMAT) ?: LocalDate.now().format(DATE_FORMAT))
    }
    var expiresAt by remember(item?.id) {
        mutableStateOf(item?.expiresAt?.format(DATE_FORMAT).orEmpty())
    }
    var usedPercent by remember(item?.id) { mutableStateOf(item?.usedPercent?.toString() ?: "0") }
    var isFresh by remember(item?.id) {
        mutableStateOf(item?.freshness != null || (item == null && category.isFreshCategory()))
    }
    var freshness by remember(item?.id) { mutableStateOf(item?.freshness ?: Freshness.FRESH) }
    var validationError by remember(item?.id) { mutableStateOf<String?>(null) }
    val itemNameError = stringResource(R.string.validation_item_name)
    val dateInvalidError = stringResource(R.string.food_date_invalid)
    val expiryDateError = stringResource(R.string.validation_expiry_date)
    val usedPercentError = stringResource(R.string.validation_used_percent)

    AlertDialog(
        containerColor = ProductFormSurface,
        onDismissRequest = { if (!isSaving) onDismissRequest() },
        title = {
            Text(
                stringResource(
                    if (item == null) R.string.food_form_add_title else R.string.food_form_edit_title
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; validationError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.food_name)) },
                    singleLine = true
                )
                CategorySelector(category = category) { selected ->
                    category = selected
                    isFresh = selected.isFreshCategory()
                }
                OutlinedTextField(
                    value = purchasedAt,
                    onValueChange = { purchasedAt = it; validationError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.food_purchased_at)) },
                    placeholder = { Text(stringResource(R.string.food_date_hint)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = expiresAt,
                    onValueChange = { expiresAt = it; validationError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.food_expires_at)) },
                    placeholder = { Text(stringResource(R.string.food_date_hint)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = usedPercent,
                    onValueChange = { usedPercent = it.filter(Char::isDigit).take(3); validationError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.food_used_percent)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.food_fresh_toggle))
                    Switch(checked = isFresh, onCheckedChange = { isFresh = it })
                }
                if (isFresh) {
                    FreshnessSelector(freshness = freshness) { freshness = it }
                }
                validationError?.let { ErrorMessage(it) }
                serverError?.let { ErrorMessage(it) }
                Text(
                    text = stringResource(R.string.food_form_compartment, compartment.labelResource()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = {
                    val purchasedDate = parseDate(purchasedAt)
                    val expiryDate = if (expiresAt.isBlank()) null else parseDate(expiresAt)
                    val percent = usedPercent.toIntOrNull()
                    val error = when {
                        name.isBlank() -> itemNameError
                        purchasedDate == null || (expiresAt.isNotBlank() && expiryDate == null) ->
                            dateInvalidError
                        expiryDate != null && expiryDate.isBefore(purchasedDate) ->
                            expiryDateError
                        percent == null || percent !in 0..100 ->
                            usedPercentError
                        else -> null
                    }
                    if (error != null) {
                        validationError = error
                    } else {
                        validationError = null
                        onSubmit(
                            ItemInput(
                                name = name.trim(),
                                category = category,
                                compartment = compartment,
                                purchasedAt = purchasedDate!!,
                                expiresAt = expiryDate,
                                usedPercent = percent!!,
                                freshness = if (isFresh) freshness else null
                            )
                        )
                    }
                }
            ) {
                Text(stringResource(if (isSaving) R.string.food_saving else R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismissRequest) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun CategorySelector(category: Category, onSelect: (Category) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    SelectorMenu(
        label = stringResource(R.string.food_category),
        selectedLabel = stringResource(category.labelResource()),
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        Category.entries.forEach { option ->
            DropdownMenuItem(
                text = { Text(stringResource(option.labelResource())) },
                onClick = { onSelect(option); expanded = false }
            )
        }
    }
}

@Composable
private fun FreshnessSelector(freshness: Freshness, onSelect: (Freshness) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    SelectorMenu(
        label = stringResource(R.string.food_freshness),
        selectedLabel = stringResource(freshness.labelResource()),
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        Freshness.entries.forEach { option ->
            DropdownMenuItem(
                text = { Text(stringResource(option.labelResource())) },
                onClick = { onSelect(option); expanded = false }
            )
        }
    }
}

@Composable
private fun SelectorMenu(
    label: String,
    selectedLabel: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    options: @Composable () -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(4.dp))
        androidx.compose.foundation.layout.Box {
            OutlinedButton(onClick = { onExpandedChange(true) }) {
                Text(selectedLabel)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { onExpandedChange(false) }) {
                options()
            }
        }
    }
}

@Composable
private fun ErrorMessage(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun Category.labelResource(): Int = when (this) {
    Category.VEGETABLE -> R.string.category_vegetable
    Category.FRUIT -> R.string.category_fruit
    Category.DAIRY -> R.string.category_dairy
    Category.MEAT -> R.string.category_meat
    Category.GRAIN -> R.string.category_grain
    Category.OTHER -> R.string.category_other
}

@Composable
private fun Freshness.labelResource(): Int = when (this) {
    Freshness.FRESH -> R.string.freshness_fresh
    Freshness.GOOD -> R.string.freshness_good
    Freshness.WILTING -> R.string.freshness_wilting
}

@Composable
private fun Compartment.labelResource(): Int = when (this) {
    Compartment.FRIDGE -> R.string.home_fridge
    Compartment.FREEZER -> R.string.home_freezer
}

private fun Category.isFreshCategory() = this == Category.VEGETABLE || this == Category.FRUIT

private fun parseDate(value: String): LocalDate? = try {
    LocalDate.parse(value.trim(), DATE_FORMAT)
} catch (_: Exception) {
    null
}

private val DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.forLanguageTag("tr-TR"))

@Preview(showBackground = true)
@Composable
private fun FoodItemFormDialogPreview() {
    FridgelyTheme {
        FoodItemFormDialog(
            compartment = Compartment.FRIDGE,
            item = null,
            onDismissRequest = {},
            onSubmit = {}
        )
    }
}