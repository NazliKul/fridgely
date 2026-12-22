package com.fridgely.app.feature.splash

import com.fridgely.app.BuildConfig
import com.fridgely.app.di.AppContainer
import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.Category
import com.fridgely.app.domain.model.Compartment
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.Freshness
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.model.User
import com.fridgely.app.domain.repository.ItemInput
import com.fridgely.app.domain.repository.LoginRequest
import com.fridgely.app.domain.repository.RegisterRequest
import java.time.LocalDate
import kotlinx.coroutines.flow.first

internal object DebugDemoData {
    private const val EMAIL = "ahmet@fridgely.example"
    private const val PASSWORD = "Fridgely2026"
    private const val FULL_NAME = "Ahmet Yılmaz"

    suspend fun signInOrCreate(container: AppContainer): User? {
        if (!BuildConfig.DEBUG) return container.authRepository.currentUser.first()
        container.authRepository.currentUser.first()?.let { return it }

        val user = when (val login = container.authRepository.login(LoginRequest(EMAIL, PASSWORD))) {
            is AppResult.Success -> login.data
            is AppResult.Failure -> {
                when (val registration = container.authRepository.register(
                    RegisterRequest(FULL_NAME, EMAIL, PASSWORD)
                )) {
                    is AppResult.Success -> registration.data
                    is AppResult.Failure -> {
                        if (registration.code != ErrorCode.EMAIL_TAKEN) return null
                        when (val retry = container.authRepository.login(LoginRequest(EMAIL, PASSWORD))) {
                            is AppResult.Success -> retry.data
                            is AppResult.Failure -> return null
                        }
                    }
                }
            }
        }

        if (user.role == Role.USER) seedItems(container)
        return user
    }

    private suspend fun seedItems(container: AppContainer) {
        val today = LocalDate.now()
        if (container.foodItemRepository.observeItems(Compartment.FRIDGE).first().isEmpty()) {
            container.foodItemRepository.add(
                ItemInput(
                    name = "Maydanoz",
                    category = Category.VEGETABLE,
                    compartment = Compartment.FRIDGE,
                    purchasedAt = today.minusDays(2),
                    expiresAt = today.plusDays(3),
                    usedPercent = 25,
                    freshness = Freshness.FRESH
                )
            )
            container.foodItemRepository.add(
                ItemInput(
                    name = "Yoğurt",
                    category = Category.DAIRY,
                    compartment = Compartment.FRIDGE,
                    purchasedAt = today.minusDays(1),
                    expiresAt = today.plusDays(8),
                    usedPercent = 40,
                    freshness = null
                )
            )
        }

        if (container.foodItemRepository.observeItems(Compartment.FREEZER).first().isEmpty()) {
            container.foodItemRepository.add(
                ItemInput(
                    name = "Bezelye",
                    category = Category.VEGETABLE,
                    compartment = Compartment.FREEZER,
                    purchasedAt = today.minusDays(12),
                    expiresAt = today.plusDays(90),
                    usedPercent = 10,
                    freshness = null
                )
            )
        }
    }
}