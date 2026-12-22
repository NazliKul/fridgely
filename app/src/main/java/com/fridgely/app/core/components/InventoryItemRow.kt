package com.fridgely.app.core.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fridgely.app.R
import com.fridgely.app.core.theme.Cream
import com.fridgely.app.core.theme.Ink
import com.fridgely.app.core.theme.Olive
import com.fridgely.app.core.theme.Tomato
import com.fridgely.app.domain.model.Category
import com.fridgely.app.domain.model.Compartment
import com.fridgely.app.domain.model.FoodItem
import com.fridgely.app.domain.model.Freshness
import com.fridgely.app.domain.rules.needsAttention
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FoodCategoryHeader(category: Category) {
    Text(
        text = stringResource(category.labelResource()),
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        style = MaterialTheme.typography.titleMedium,
        color = Olive
    )
}

@Composable
fun InventoryItemRow(
    item: FoodItem,
    compartment: Compartment,
    today: LocalDate,
    warningDays: Int,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val evaluatedItem = if (compartment == Compartment.FREEZER) item.copy(freshness = null) else item
    val needsAttention = evaluatedItem.needsAttention(today, warningDays)
    val deleteDescription = "${stringResource(R.string.food_delete)}: ${item.name}"
    val attentionText = when {
        compartment == Compartment.FRIDGE && item.freshness == Freshness.WILTING ->
            stringResource(R.string.food_attention_today)
        item.expiresAt?.isBefore(today) == true -> stringResource(R.string.food_attention_expired)
        item.expiresAt == today -> stringResource(R.string.food_attention_today)
        else -> stringResource(R.string.food_attention_soon)
    }
    val daysSincePurchase = ChronoUnit.DAYS.between(item.purchasedAt, today).coerceAtLeast(0)
    val purchaseDescription = if (compartment == Compartment.FREEZER) {
        stringResource(R.string.food_frozen_date, item.purchasedAt.format(DATE_FORMAT))
    } else if (daysSincePurchase == 0L) {
        stringResource(R.string.food_purchased_today)
    } else {
        stringResource(R.string.food_purchased_days_ago, daysSincePurchase)
    }
    val background = if (needsAttention) Tomato.copy(alpha = 0.07f) else Cream

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .border(1.dp, Olive.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(start = 14.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(
                purchaseDescription,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = Ink.copy(alpha = 0.72f)
            )
            if (compartment == Compartment.FREEZER) {
                Text(
                    text = if (daysSincePurchase == 0L) {
                        stringResource(R.string.food_freezer_today)
                    } else {
                        stringResource(R.string.food_freezer_duration, daysSincePurchase)
                    },
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink.copy(alpha = 0.72f)
                )
            }
            val expiryLabel = item.expiresAt?.let { date ->
                stringResource(R.string.food_expiry_date, date.format(DATE_FORMAT))
            } ?: stringResource(R.string.food_no_expiry)
            Text(
                expiryLabel,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = Ink.copy(alpha = 0.82f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(Modifier.weight(1f).height(5.dp)) {
                    drawRoundRect(
                        color = Olive.copy(alpha = 0.14f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2)
                    )
                    drawRoundRect(
                        color = if (needsAttention) Tomato else Olive,
                        size = size.copy(width = size.width * item.usedPercent / 100f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2)
                    )
                }
                Text(
                    text = stringResource(R.string.food_used_summary, item.usedPercent),
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink
                )
            }
            if (compartment == Compartment.FRIDGE && item.freshness != null) {
                Text(
                    text = stringResource(
                        R.string.food_freshness_summary,
                        stringResource(item.freshness.labelResource())
                    ),
                    modifier = Modifier.padding(top = 5.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (item.freshness == Freshness.WILTING) Tomato else Ink
                )
            }
            if (needsAttention) {
                Text(
                    text = attentionText,
                    modifier = Modifier.padding(top = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = Tomato
                )
            }
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .size(44.dp)
                .semantics { contentDescription = deleteDescription }
        ) {
            Canvas(Modifier.size(19.dp)) {
                val path = Path().apply {
                    moveTo(size.width * 0.27f, size.height * 0.29f)
                    lineTo(size.width * 0.73f, size.height * 0.29f)
                    moveTo(size.width * 0.35f, size.height * 0.29f)
                    lineTo(size.width * 0.39f, size.height * 0.86f)
                    lineTo(size.width * 0.61f, size.height * 0.86f)
                    lineTo(size.width * 0.65f, size.height * 0.29f)
                    moveTo(size.width * 0.22f, size.height * 0.2f)
                    lineTo(size.width * 0.78f, size.height * 0.2f)
                    moveTo(size.width * 0.42f, size.height * 0.2f)
                    lineTo(size.width * 0.45f, size.height * 0.12f)
                    lineTo(size.width * 0.55f, size.height * 0.12f)
                    lineTo(size.width * 0.58f, size.height * 0.2f)
                }
                drawPath(path, Olive.copy(alpha = 0.8f), style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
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

private val DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.forLanguageTag("tr-TR"))