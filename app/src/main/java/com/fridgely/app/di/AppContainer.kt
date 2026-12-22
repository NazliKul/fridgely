package com.fridgely.app.di

import android.content.Context
import androidx.room.Room
import com.fridgely.app.data.local.FridgelyDatabase
import com.fridgely.app.data.local.SessionStore
import com.fridgely.app.data.local.fridgelySessionDataStore
import com.fridgely.app.data.repository.AdminRepositoryImpl
import com.fridgely.app.data.repository.AppSettingsRepositoryImpl
import com.fridgely.app.data.repository.AuthRepositoryImpl
import com.fridgely.app.data.repository.FoodItemRepositoryImpl
import com.fridgely.app.data.repository.ValidationMessages
import com.fridgely.app.domain.repository.AdminRepository
import com.fridgely.app.domain.repository.AppSettingsRepository
import com.fridgely.app.domain.repository.AuthRepository
import com.fridgely.app.domain.repository.FoodItemRepository
import kotlinx.coroutines.CompletableDeferred

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = Room.databaseBuilder(
        appContext,
        FridgelyDatabase::class.java,
        "fridgely.db"
    ).build()
    private val adminBootstrapComplete = CompletableDeferred<Unit>()
    private val sessionStore = SessionStore(appContext.fridgelySessionDataStore)
    private val validationMessages = ValidationMessages(appContext)
    private val authRepositoryImpl = AuthRepositoryImpl(
        userDao = database.userDao(),
        settingsDao = database.appSettingsDao(),
        sessionStore = sessionStore,
        validationMessages = validationMessages,
        adminBootstrapComplete = adminBootstrapComplete
    )

    val authRepository: AuthRepository = authRepositoryImpl
    val foodItemRepository: FoodItemRepository = FoodItemRepositoryImpl(
        foodItemDao = database.foodItemDao(),
        authRepository = authRepository,
        validationMessages = validationMessages
    )
    val adminRepository: AdminRepository = AdminRepositoryImpl(
        userDao = database.userDao(),
        settingsDao = database.appSettingsDao(),
        authRepository = authRepository,
        validationMessages = validationMessages
    )
    val appSettingsRepository: AppSettingsRepository =
        AppSettingsRepositoryImpl(database.appSettingsDao())

    suspend fun initializeAdmin(fullName: String, email: String, password: String) {
        try {
            if (fullName.isNotBlank() && email.isNotBlank() && password.isNotBlank()) {
                authRepositoryImpl.createInitialAdmin(fullName, email, password)
            }
        } finally {
            adminBootstrapComplete.complete(Unit)
        }
    }
}