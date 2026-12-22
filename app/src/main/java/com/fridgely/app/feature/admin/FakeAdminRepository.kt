package com.fridgely.app.feature.admin

import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.AppSettings
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.model.User
import com.fridgely.app.domain.repository.AdminRepository
import com.fridgely.app.feature.auth.FakeAuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll

class FakeAdminRepository(
    private val authRepository: FakeAuthRepository = FakeAuthRepository.sharedInstance
) : AdminRepository {

    private val _settings = MutableStateFlow(AppSettings())

    init {
        authRepository.setRegistrationOpen(_settings.value.registrationOpen)
    }

    override fun observeUsers(): Flow<List<User>> = flow {
        delay(SIMULATED_LOAD_DELAY_MS)
        // Yalnızca User modeli yayınlanır; parola, tuz veya hash asla aktarılmaz.
        emitAll(authRepository.users)
    }

    override fun observeSettings(): Flow<AppSettings> = _settings.asStateFlow()

    override suspend fun updateSettings(settings: AppSettings): AppResult<Unit> {
        val currentUser = authRepository.currentUser.firstOrNull()
            ?: return AppResult.Failure(ErrorCode.UNAUTHORIZED)

        if (currentUser.role != Role.ADMIN) {
            return AppResult.Failure(ErrorCode.FORBIDDEN)
        }

        if (settings.expiryWarningDays !in MIN_EXPIRY_WARNING_DAYS..MAX_EXPIRY_WARNING_DAYS) {
            return AppResult.Failure(
                ErrorCode.VALIDATION,
                mapOf(FIELD_EXPIRY_WARNING_DAYS to MSG_INVALID_EXPIRY_WARNING_DAYS)
            )
        }

        delay(SIMULATED_SAVE_DELAY_MS)
        _settings.value = settings
        authRepository.setRegistrationOpen(settings.registrationOpen)
        return AppResult.Success(Unit)
    }

    companion object {
        const val MIN_EXPIRY_WARNING_DAYS = 0
        const val MAX_EXPIRY_WARNING_DAYS = 14
        const val FIELD_EXPIRY_WARNING_DAYS = "expiryWarningDays"
        private const val MSG_INVALID_EXPIRY_WARNING_DAYS =
            "Son tüketim uyarı günü 0 ile 14 arasında olmalı."

        private const val SIMULATED_LOAD_DELAY_MS = 250L
        private const val SIMULATED_SAVE_DELAY_MS = 350L

        val instance: AdminRepository by lazy { FakeAdminRepository() }
    }
}
