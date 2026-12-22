package com.fridgely.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.repository.AuthRepository
import com.fridgely.app.domain.repository.LoginRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.EmailChanged -> _uiState.update {
                it.copy(
                    email = action.value,
                    emailError = null,
                    formErrorCode = null
                )
            }

            is LoginAction.PasswordChanged -> _uiState.update {
                it.copy(
                    password = action.value,
                    passwordError = null,
                    formErrorCode = null
                )
            }

            LoginAction.TogglePasswordVisibility -> _uiState.update {
                it.copy(passwordVisible = !it.passwordVisible)
            }

            LoginAction.Submit,
            LoginAction.Retry -> submit()

            LoginAction.SnackbarShown -> _uiState.update {
                it.copy(snackbarErrorCode = null)
            }

            LoginAction.RegisterClicked -> Unit
        }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(authenticatedUser = null) }
    }

    private fun submit() {
        val current = _uiState.value
        if (current.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    emailError = null,
                    passwordError = null,
                    formErrorCode = null,
                    snackbarErrorCode = null
                )
            }

            when (val result = authRepository.login(LoginRequest(current.email, current.password))) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        authenticatedUser = result.data
                    )
                }

                is AppResult.Failure -> when (result.code) {
                    ErrorCode.VALIDATION -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = result.fields[FakeAuthRepository.FIELD_EMAIL],
                            passwordError = result.fields[FakeAuthRepository.FIELD_PASSWORD]
                        )
                    }

                    ErrorCode.INVALID_CREDENTIALS,
                    ErrorCode.NETWORK -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            formErrorCode = result.code
                        )
                    }

                    else -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            snackbarErrorCode = result.code
                        )
                    }
                }
            }
        }
    }

    class Factory(
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LoginViewModel(authRepository) as T
        }
    }
}
