package com.fridgely.app.feature.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.AppSettings
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.repository.AdminRepository
import com.fridgely.app.domain.repository.AuthRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepository: AdminRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private var usersJob: Job? = null
    private var settingsJob: Job? = null
    private var isAdminVerified = false
    private var isExplicitLogout = false

    init {
        observeCurrentUser()
    }

    private fun observeCurrentUser() {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                when {
                    user == null -> {
                        stopDataStreams()
                        isAdminVerified = false
                        if (!isExplicitLogout) {
                            _uiState.update { it.copy(unauthorized = true) }
                        }
                    }

                    user.role != Role.ADMIN -> {
                        stopDataStreams()
                        isAdminVerified = false
                        _uiState.update { it.copy(accessDenied = true) }
                    }

                    !isAdminVerified -> {
                        isAdminVerified = true
                        observeUsers()
                        observeSettings()
                    }
                }
            }
        }
    }

    private fun stopDataStreams() {
        usersJob?.cancel()
        usersJob = null
        settingsJob?.cancel()
        settingsJob = null
    }

    private fun observeUsers() {
        usersJob?.cancel()
        _uiState.update { it.copy(usersState = AdminUsersState.Loading) }
        usersJob = viewModelScope.launch {
            adminRepository.observeUsers()
                .catch {
                    _uiState.update { state ->
                        state.copy(usersState = AdminUsersState.Error(ErrorCode.UNKNOWN))
                    }
                }
                .collect { users ->
                    _uiState.update { state ->
                        state.copy(
                            usersState = if (users.isEmpty()) {
                                AdminUsersState.Empty
                            } else {
                                AdminUsersState.Content(users)
                            }
                        )
                    }
                }
        }
    }

    private fun observeSettings() {
        settingsJob?.cancel()
        settingsJob = viewModelScope.launch {
            adminRepository.observeSettings()
                .catch {
                    _uiState.update { it.copy(snackbarErrorCode = ErrorCode.UNKNOWN) }
                }
                .collect { settings ->
                    _uiState.update { state ->
                        state.copy(
                            savedSettings = settings,
                            expiryWarningDaysInput = settings.expiryWarningDays.toString(),
                            registrationOpenDraft = settings.registrationOpen,
                            expiryWarningError = null,
                            expiryWarningInvalidFormat = false
                        )
                    }
                }
        }
    }

    fun onAction(action: AdminAction) {
        when (action) {
            AdminAction.RetryUsers -> if (isAdminVerified) observeUsers()

            is AdminAction.ExpiryWarningDaysChanged -> {
                val filtered = action.value.filter { it.isDigit() || it == '-' }.take(3)
                _uiState.update {
                    it.copy(
                        expiryWarningDaysInput = filtered,
                        expiryWarningError = null,
                        expiryWarningInvalidFormat = false
                    )
                }
            }

            AdminAction.DecreaseExpiryWarningDays -> adjustExpiryWarningDays(delta = -1)
            AdminAction.IncreaseExpiryWarningDays -> adjustExpiryWarningDays(delta = 1)

            is AdminAction.RegistrationOpenChanged -> _uiState.update {
                it.copy(registrationOpenDraft = action.value)
            }

            AdminAction.SaveSettings -> saveSettings()
            AdminAction.LogoutClicked -> logout()

            AdminAction.SnackbarShown -> _uiState.update {
                it.copy(snackbarMessage = null, snackbarErrorCode = null)
            }
        }
    }

    fun onNavigationHandled() {
        _uiState.update {
            it.copy(
                accessDenied = false,
                unauthorized = false,
                loggedOut = false
            )
        }
    }

    private fun adjustExpiryWarningDays(delta: Int) {
        val currentDays = _uiState.value.expiryWarningDaysInput.toIntOrNull()
            ?: _uiState.value.savedSettings.expiryWarningDays
        val updated = (currentDays + delta).coerceIn(
            FakeAdminRepository.MIN_EXPIRY_WARNING_DAYS,
            FakeAdminRepository.MAX_EXPIRY_WARNING_DAYS
        )
        _uiState.update {
            it.copy(
                expiryWarningDaysInput = updated.toString(),
                expiryWarningError = null,
                expiryWarningInvalidFormat = false
            )
        }
    }

    private fun saveSettings() {
        val current = _uiState.value
        if (current.isSavingSettings) return

        val parsedDays = current.expiryWarningDaysInput.toIntOrNull()
        if (parsedDays == null ||
            parsedDays !in FakeAdminRepository.MIN_EXPIRY_WARNING_DAYS..FakeAdminRepository.MAX_EXPIRY_WARNING_DAYS
        ) {
            _uiState.update {
                it.copy(
                    expiryWarningError = null,
                    expiryWarningInvalidFormat = true
                )
            }
            return
        }

        val newSettings = AppSettings(
            expiryWarningDays = parsedDays,
            registrationOpen = current.registrationOpenDraft
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSavingSettings = true,
                    expiryWarningError = null,
                    expiryWarningInvalidFormat = false,
                    snackbarMessage = null,
                    snackbarErrorCode = null
                )
            }

            when (val result = adminRepository.updateSettings(newSettings)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isSavingSettings = false,
                        savedSettings = newSettings,
                        expiryWarningDaysInput = newSettings.expiryWarningDays.toString(),
                        registrationOpenDraft = newSettings.registrationOpen,
                        snackbarMessage = AdminMessage.SETTINGS_SAVED
                    )
                }

                is AppResult.Failure -> when (result.code) {
                    ErrorCode.VALIDATION -> _uiState.update {
                        it.copy(
                            isSavingSettings = false,
                            expiryWarningError = result.fields[FakeAdminRepository.FIELD_EXPIRY_WARNING_DAYS],
                            expiryWarningInvalidFormat =
                                result.fields[FakeAdminRepository.FIELD_EXPIRY_WARNING_DAYS] == null
                        )
                    }

                    ErrorCode.FORBIDDEN -> _uiState.update {
                        it.copy(isSavingSettings = false, accessDenied = true)
                    }

                    ErrorCode.UNAUTHORIZED -> _uiState.update {
                        it.copy(isSavingSettings = false, unauthorized = true)
                    }

                    else -> _uiState.update {
                        it.copy(
                            isSavingSettings = false,
                            snackbarErrorCode = result.code
                        )
                    }
                }
            }
        }
    }

    private fun logout() {
        if (_uiState.value.isLoggingOut) return
        isExplicitLogout = true
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            stopDataStreams()
            authRepository.logout()
            _uiState.update {
                it.copy(
                    isLoggingOut = false,
                    loggedOut = true
                )
            }
        }
    }

    class Factory(
        private val adminRepository: AdminRepository,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdminViewModel(adminRepository, authRepository) as T
        }
    }
}
