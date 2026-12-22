package com.fridgely.app.data.repository

import com.fridgely.app.data.local.FoodItemDao
import com.fridgely.app.data.local.FoodItemEntity
import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.Compartment
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.FoodItem
import com.fridgely.app.domain.model.Freshness
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.repository.AuthRepository
import com.fridgely.app.domain.repository.FoodItemRepository
import com.fridgely.app.domain.repository.ItemInput
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class FoodItemRepositoryImpl(
    private val foodItemDao: FoodItemDao,
    private val authRepository: AuthRepository,
    private val validationMessages: ValidationMessages
) : FoodItemRepository {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeItems(compartment: Compartment): Flow<List<FoodItem>> =
        authRepository.currentUser.flatMapLatest { user ->
            if (user?.role != Role.USER) {
                flowOf(emptyList())
            } else {
                foodItemDao.observeByOwnerAndCompartment(user.id, compartment.name)
                    .map { items -> items.map(FoodItemEntity::toDomain) }
            }
        }

    override suspend fun add(input: ItemInput): AppResult<FoodItem> {
        return try {
            val user = authenticatedUser() ?: return AppResult.Failure(ErrorCode.UNAUTHORIZED)
            validate(input)?.let { return it }
            val entity = input.toEntity(UUID.randomUUID().toString(), user.id)
            foodItemDao.insert(entity)
            AppResult.Success(entity.toDomain())
        } catch (exception: Exception) {
            if (exception is CancellationException) throw exception
            AppResult.Failure(ErrorCode.UNKNOWN)
        }
    }

    override suspend fun update(id: String, input: ItemInput): AppResult<FoodItem> {
        return try {
            val user = authenticatedUser() ?: return AppResult.Failure(ErrorCode.UNAUTHORIZED)
            validate(input)?.let { return it }
            val existing = foodItemDao.findOwnedItem(id, user.id)
                ?: return AppResult.Failure(ErrorCode.NOT_FOUND)
            val updated = input.toEntity(id, user.id)
            if (foodItemDao.update(updated) == 0) return AppResult.Failure(ErrorCode.NOT_FOUND)
            AppResult.Success(updated.toDomain())
        } catch (exception: Exception) {
            if (exception is CancellationException) throw exception
            AppResult.Failure(ErrorCode.UNKNOWN)
        }
    }

    override suspend fun delete(id: String): AppResult<Unit> {
        return try {
            val user = authenticatedUser() ?: return AppResult.Failure(ErrorCode.UNAUTHORIZED)
            val deleted = foodItemDao.deleteOwnedItem(id, user.id)
            if (deleted == 0) AppResult.Failure(ErrorCode.NOT_FOUND) else AppResult.Success(Unit)
        } catch (exception: Exception) {
            if (exception is CancellationException) throw exception
            AppResult.Failure(ErrorCode.UNKNOWN)
        }
    }

    private suspend fun authenticatedUser() = authRepository.currentUser.first()
        ?.takeIf { it.role == Role.USER }

    private fun validate(input: ItemInput): AppResult.Failure? {
        val fields = buildMap {
            if (input.name.isBlank()) put("name", validationMessages.itemName())
            if (input.usedPercent !in 0..100) put("usedPercent", validationMessages.usedPercent())
            if (input.expiresAt != null && input.expiresAt.isBefore(input.purchasedAt)) {
                put("expiresAt", validationMessages.expiryDate())
            }
        }
        return if (fields.isEmpty()) null else AppResult.Failure(ErrorCode.VALIDATION, fields)
    }

    private fun ItemInput.toEntity(id: String, ownerId: String) = FoodItemEntity(
        id = id,
        ownerId = ownerId,
        name = name.trim(),
        category = category.name,
        compartment = compartment.name,
        purchasedAtEpochDay = purchasedAt.toEpochDay(),
        expiresAtEpochDay = expiresAt?.toEpochDay(),
        usedPercent = usedPercent,
        freshness = freshness?.name
    )
}