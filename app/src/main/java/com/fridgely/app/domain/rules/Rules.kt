package com.fridgely.app.domain.rules

import com.fridgely.app.domain.model.FoodItem
import com.fridgely.app.domain.model.Freshness
import java.time.LocalDate
import java.util.Locale

fun FoodItem.needsAttention(today: LocalDate, warningDays: Int): Boolean =
    freshness == Freshness.WILTING ||
        (expiresAt != null && !expiresAt.isAfter(today.plusDays(warningDays.toLong())))

/** "Ahmet" -> "Ahmet'in", "Ayşe" -> "Ayşe'nin", "Umut" -> "Umut'un" */
fun genitive(name: String): String {
    val lower = name.lowercase(Locale("tr", "TR"))
    val suffix = when (lower.lastOrNull { it in "aeıioöuü" }) {
        'a', 'ı' -> "ın"
        'o', 'u' -> "un"
        'ö', 'ü' -> "ün"
        else -> "in"
    }
    val buffer = if (lower.lastOrNull()?.let { it in "aeıioöuü" } == true) "n" else ""
    return "$name'$buffer$suffix"
}
