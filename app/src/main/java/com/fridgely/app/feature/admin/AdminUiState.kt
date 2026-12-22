package com.fridgely.app.feature.admin

import com.fridgely.app.domain.model.AppSettings
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.User

sealed interface AdminUsersState {
    data object Loading : AdminUsersState
    data object Empty : AdminUsersState
    data class Content(val users: List<User>) : AdminUsersState
    data class Error(val errorCode: ErrorCode) : AdminUsersState
}

enum class AdminMessage {
    SETTINGS_SAVED,
    UNAUTHORIZED,
    FORBIDDEN
}

data class AdminUiState(
    val usersState: AdminUsersState = AdminUsersState.Loading,
    val savedSettings: AppSettings = AppSettings(),
    val expiryWarningDaysInput: String = AppSettings().expiryWarningDays.toString(),
    val expiryWarningError: String? = null,
    val expiryWarningInvalidFormat: Boolean = false,
    val registrationOpenDraft: Boolean = AppSettings().registrationOpen,
    val isSavingSettings: Boolean = false,
    val isLoggingOut: Boolean = false,
    val snackbarMessage: AdminMessage? = null,
    val snackbarErrorCode: ErrorCode? = null,
    val accessDenied: Boolean = false,
    val unauthorized: Boolean = false,
    val loggedOut: Boolean = false
) {
    val hasUnsavedChanges: Boolean
        get() = expiryWarningDaysInput != savedSettings.expiryWarningDays.toString() ||
            registrationOpenDraft != savedSettings.registrationOpen
}

sealed interface AdminAction {
    data object RetryUsers : AdminAction
    data class ExpiryWarningDaysChanged(val value: String) : AdminAction
    data object DecreaseExpiryWarningDays : AdminAction
    data object IncreaseExpiryWarningDays : AdminAction
    data class RegistrationOpenChanged(val value: Boolean) : AdminAction
    data object SaveSettings : AdminAction
    data object LogoutClicked : AdminAction
    data object SnackbarShown : AdminAction
}
