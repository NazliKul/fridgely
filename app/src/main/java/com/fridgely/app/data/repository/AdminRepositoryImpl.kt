package com.fridgely.app.data.repository

import com.fridgely.app.data.local.AppSettingsDao
import com.fridgely.app.data.local.AppSettingsEntity
import com.fridgely.app.data.local.UserDao
import com.fridgely.app.data.local.toDomain
import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.AppSettings
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.model.User
import com.fridgely.app.domain.repository.AdminRepository
import com.fridgely.app.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class AdminRepositoryImpl(
    private val userDao: UserDao,
    private val settingsDao: AppSettingsDao,
    private val authRepository: AuthRepository,
    private val validationMessages: ValidationMessages
) : AdminRepository {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeUsers(): Flow<List<User>> = authRepository.currentUser.flatMapLatest { user ->
        if (user?.role != Role.ADMIN) {
            flowOf(emptyList())
        } else {
            userDao.observeAll().map { users -> users.map { it.toDomain() } }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeSettings(): Flow<AppSettings> =
        authRepository.currentUser.flatMapLatest { user ->
            if (user?.role != Role.ADMIN) {
                flowOf(AppSettings())
            } else {
                settingsDao.observe().map { it?.toDomain() ?: AppSettings() }
            }
        }

    override suspend fun updateSettings(settings: AppSettings): AppResult<Unit> {
        return try {
            if (authRepository.currentUser.first()?.role != Role.ADMIN) {
                return AppResult.Failure(ErrorCode.FORBIDDEN)
            }
            if (settings.expiryWarningDays !in 0..14) {
                return AppResult.Failure(
                    ErrorCode.VALIDATION,
                    mapOf("expiryWarningDays" to validationMessages.expiryWarningDays())
                )
            }
            settingsDao.save(
                AppSettingsEntity(
                    expiryWarningDays = settings.expiryWarningDays,
                    registrationOpen = settings.registrationOpen
                )
            )
            AppResult.Success(Unit)
        } catch (exception: Exception) {
            if (exception is CancellationException) throw exception
            AppResult.Failure(ErrorCode.UNKNOWN)
        }
    }
}