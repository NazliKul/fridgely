package com.fridgely.app.feature.suggestions

import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.Category
import com.fridgely.app.domain.model.Compartment
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.FoodItem
import com.fridgely.app.domain.model.Freshness
import com.fridgely.app.domain.repository.FoodItemRepository
import com.fridgely.app.domain.repository.ItemInput
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeFoodItemRepository(
    today: LocalDate = LocalDate.now()
) : FoodItemRepository {

    private val mutex = Mutex()
    private val _items = MutableStateFlow(sampleItems(today))

    override fun observeItems(compartment: Compartment): Flow<List<FoodItem>> = flow {
        delay(SIMULATED_LOAD_DELAY_MS)
        emitAll(_items.map { list -> list.filter { it.compartment == compartment } })
    }

    override suspend fun add(input: ItemInput): AppResult<FoodItem> = mutex.withLock {
        val newItem = FoodItem(
            id = UUID.randomUUID().toString(),
            ownerId = SAMPLE_OWNER_ID,
            name = input.name.trim(),
            category = input.category,
            compartment = input.compartment,
            purchasedAt = input.purchasedAt,
            expiresAt = input.expiresAt,
            usedPercent = input.usedPercent,
            freshness = input.freshness
        )
        _items.value = _items.value + newItem
        AppResult.Success(newItem)
    }

    override suspend fun update(id: String, input: ItemInput): AppResult<FoodItem> = mutex.withLock {
        val currentList = _items.value
        val existing = currentList.find { it.id == id }
            ?: return@withLock AppResult.Failure(ErrorCode.NOT_FOUND)

        val updated = existing.copy(
            name = input.name.trim(),
            category = input.category,
            compartment = input.compartment,
            purchasedAt = input.purchasedAt,
            expiresAt = input.expiresAt,
            usedPercent = input.usedPercent,
            freshness = input.freshness
        )
        _items.value = currentList.map { if (it.id == id) updated else it }
        AppResult.Success(updated)
    }

    override suspend fun delete(id: String): AppResult<Unit> = mutex.withLock {
        val currentList = _items.value
        if (currentList.none { it.id == id }) {
            return@withLock AppResult.Failure(ErrorCode.NOT_FOUND)
        }
        _items.value = currentList.filterNot { it.id == id }
        AppResult.Success(Unit)
    }

    companion object {
        private const val SAMPLE_OWNER_ID = "sample-user"
        private const val SIMULATED_LOAD_DELAY_MS = 250L

        val instance: FoodItemRepository by lazy { FakeFoodItemRepository() }

        private fun sampleItems(today: LocalDate): List<FoodItem> = listOf(
            // Buzdolabı ürünleri — bazıları yakında bozulacak, bazıları tarihi geçmiş
            FoodItem(
                id = "f1",
                ownerId = SAMPLE_OWNER_ID,
                name = "Domates",
                category = Category.VEGETABLE,
                compartment = Compartment.FRIDGE,
                purchasedAt = today.minusDays(4),
                expiresAt = today.plusDays(1),
                usedPercent = 40,
                freshness = Freshness.WILTING
            ),
            FoodItem(
                id = "f2",
                ownerId = SAMPLE_OWNER_ID,
                name = "Yeşil Biber",
                category = Category.VEGETABLE,
                compartment = Compartment.FRIDGE,
                purchasedAt = today.minusDays(3),
                expiresAt = today.plusDays(2),
                usedPercent = 20,
                freshness = Freshness.GOOD
            ),
            FoodItem(
                id = "f3",
                ownerId = SAMPLE_OWNER_ID,
                name = "Maydanoz",
                category = Category.VEGETABLE,
                compartment = Compartment.FRIDGE,
                purchasedAt = today.minusDays(5),
                expiresAt = today.plusDays(1),
                usedPercent = 50,
                freshness = Freshness.WILTING
            ),
            FoodItem(
                id = "f4",
                ownerId = SAMPLE_OWNER_ID,
                name = "Yoğurt",
                category = Category.DAIRY,
                compartment = Compartment.FRIDGE,
                purchasedAt = today.minusDays(2),
                expiresAt = today.plusDays(6),
                usedPercent = 30,
                freshness = null
            ),
            FoodItem(
                id = "f5",
                ownerId = SAMPLE_OWNER_ID,
                name = "Yumurta",
                category = Category.DAIRY,
                compartment = Compartment.FRIDGE,
                purchasedAt = today.minusDays(3),
                expiresAt = today.plusDays(10),
                usedPercent = 25,
                freshness = null
            ),
            FoodItem(
                id = "f6",
                ownerId = SAMPLE_OWNER_ID,
                name = "Salatalık",
                category = Category.VEGETABLE,
                compartment = Compartment.FRIDGE,
                purchasedAt = today.minusDays(2),
                expiresAt = today.plusDays(4),
                usedPercent = 0,
                freshness = Freshness.FRESH
            ),
            FoodItem(
                id = "f7",
                ownerId = SAMPLE_OWNER_ID,
                name = "Soğan",
                category = Category.VEGETABLE,
                compartment = Compartment.FRIDGE,
                purchasedAt = today.minusDays(6),
                expiresAt = today.plusDays(20),
                usedPercent = 10,
                freshness = null
            ),
            // Tarihi geçmiş örnekler — önerilerde kullanılmamalı
            FoodItem(
                id = "f8",
                ownerId = SAMPLE_OWNER_ID,
                name = "Ispanak",
                category = Category.VEGETABLE,
                compartment = Compartment.FRIDGE,
                purchasedAt = today.minusDays(8),
                expiresAt = today.minusDays(2),
                usedPercent = 40,
                freshness = Freshness.WILTING
            ),
            FoodItem(
                id = "f9",
                ownerId = SAMPLE_OWNER_ID,
                name = "Kabak",
                category = Category.VEGETABLE,
                compartment = Compartment.FRIDGE,
                purchasedAt = today.minusDays(9),
                expiresAt = today.minusDays(1),
                usedPercent = 30,
                freshness = Freshness.WILTING
            ),
            // Buzluk ürünleri
            FoodItem(
                id = "z1",
                ownerId = SAMPLE_OWNER_ID,
                name = "Kıyma",
                category = Category.MEAT,
                compartment = Compartment.FREEZER,
                purchasedAt = today.minusDays(14),
                expiresAt = today.plusDays(45),
                usedPercent = 0,
                freshness = null
            ),
            FoodItem(
                id = "z2",
                ownerId = SAMPLE_OWNER_ID,
                name = "Tavuk Göğsü",
                category = Category.MEAT,
                compartment = Compartment.FREEZER,
                purchasedAt = today.minusDays(10),
                expiresAt = today.plusDays(30),
                usedPercent = 0,
                freshness = null
            ),
            FoodItem(
                id = "z3",
                ownerId = SAMPLE_OWNER_ID,
                name = "Patlıcan",
                category = Category.VEGETABLE,
                compartment = Compartment.FREEZER,
                purchasedAt = today.minusDays(18),
                expiresAt = today.plusDays(40),
                usedPercent = 0,
                freshness = null
            ),
            FoodItem(
                id = "z4",
                ownerId = SAMPLE_OWNER_ID,
                name = "Çilek",
                category = Category.FRUIT,
                compartment = Compartment.FREEZER,
                purchasedAt = today.minusDays(25),
                expiresAt = today.plusDays(60),
                usedPercent = 20,
                freshness = null
            ),
            FoodItem(
                id = "z5",
                ownerId = SAMPLE_OWNER_ID,
                name = "Pirinç",
                category = Category.GRAIN,
                compartment = Compartment.FREEZER,
                purchasedAt = today.minusDays(20),
                expiresAt = today.plusDays(180),
                usedPercent = 15,
                freshness = null
            )
        )
    }
}
