package com.fridgely.app.domain.repository

import com.fridgely.app.domain.model.*
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

data class RegisterRequest(val fullName: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)

data class ItemInput(
    val name: String,
    val category: Category,
    val compartment: Compartment,
    val purchasedAt: LocalDate,
    val expiresAt: LocalDate?,
    val usedPercent: Int,
    val freshness: Freshness?
)

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun register(request: RegisterRequest): AppResult<User>
    suspend fun login(request: LoginRequest): AppResult<User>
    suspend fun logout()
}

interface FoodItemRepository {
    fun observeItems(compartment: Compartment): Flow<List<FoodItem>>
    suspend fun add(input: ItemInput): AppResult<FoodItem>
    suspend fun update(id: String, input: ItemInput): AppResult<FoodItem>
    suspend fun delete(id: String): AppResult<Unit>
}

interface AdminRepository {
    fun observeUsers(): Flow<List<User>>
    fun observeSettings(): Flow<AppSettings>
    suspend fun updateSettings(settings: AppSettings): AppResult<Unit>
}

interface AppSettingsRepository {
    fun observeSettings(): Flow<AppSettings>
}
