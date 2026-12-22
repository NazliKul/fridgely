package com.fridgely.app.feature.auth

import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.User

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val emailTaken: Boolean = false,
    val passwordError: String? = null,
    val formErrorCode: ErrorCode? = null,
    val snackbarErrorCode: ErrorCode? = null,
    val registrationOpen: Boolean = true,
    val isLoading: Boolean = false,
    val authenticatedUser: User? = null
)

sealed interface RegisterAction {
    data class FullNameChanged(val value: String) : RegisterAction
    data class EmailChanged(val value: String) : RegisterAction
    data class PasswordChanged(val value: String) : RegisterAction
    data object TogglePasswordVisibility : RegisterAction
    data object Submit : RegisterAction
    data object Retry : RegisterAction
    data object LoginClicked : RegisterAction
    data object SnackbarShown : RegisterAction
}
