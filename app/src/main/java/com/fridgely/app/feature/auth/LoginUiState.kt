package com.fridgely.app.feature.auth

import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.User

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val formErrorCode: ErrorCode? = null,
    val snackbarErrorCode: ErrorCode? = null,
    val isLoading: Boolean = false,
    val authenticatedUser: User? = null
)

sealed interface LoginAction {
    data class EmailChanged(val value: String) : LoginAction
    data class PasswordChanged(val value: String) : LoginAction
    data object TogglePasswordVisibility : LoginAction
    data object Submit : LoginAction
    data object Retry : LoginAction
    data object RegisterClicked : LoginAction
    data object SnackbarShown : LoginAction
}
