package com.fridgely.app.domain.rules

import com.fridgely.app.domain.model.Category
import com.fridgely.app.domain.model.Compartment
import com.fridgely.app.domain.model.FoodItem
import com.fridgely.app.domain.model.Freshness
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesTest {
    private val today = LocalDate.of(2026, 12, 23)

    @Test
    fun needsAttentionIncludesExpiredAndWarningWindowBoundary() {
        assertTrue(item(expiresAt = today.minusDays(1)).needsAttention(today, 2))
        assertTrue(item(expiresAt = today.plusDays(2)).needsAttention(today, 2))
        assertFalse(item(expiresAt = today.plusDays(3)).needsAttention(today, 2))
    }

    @Test
    fun needsAttentionFlagsWiltingItemsWithoutExpiryDate() {
        assertTrue(item(expiresAt = null, freshness = Freshness.WILTING).needsAttention(today, 2))
        assertFalse(item(expiresAt = null, freshness = Freshness.GOOD).needsAttention(today, 2))
    }

    @Test
    fun genitiveUsesTurkishVowelHarmonyAndBufferConsonant() {
        assertEquals("Ahmet'in", genitive("Ahmet"))
        assertEquals("Ayşe'nin", genitive("Ayşe"))
        assertEquals("Umut'un", genitive("Umut"))
        assertEquals("Buse'nin", genitive("Buse"))
    }

    private fun item(
        expiresAt: LocalDate?,
        freshness: Freshness? = Freshness.GOOD
    ) = FoodItem(
        id = "item",
        ownerId = "user",
        name = "Maydanoz",
        category = Category.VEGETABLE,
        compartment = Compartment.FRIDGE,
        purchasedAt = today.minusDays(1),
        expiresAt = expiresAt,
        freshness = freshness
    )
}