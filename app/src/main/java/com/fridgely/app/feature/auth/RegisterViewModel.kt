package com.fridgely.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.repository.AuthRepository
import com.fridgely.app.domain.repository.RegisterRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authRepository: AuthRepository,
    registrationOpenFlow: Flow<Boolean> = emptyFlow()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            registrationOpenFlow.collect { open ->
                _uiState.update { it.copy(registrationOpen = open) }
            }
        }
    }

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.FullNameChanged -> _uiState.update {
                it.copy(
                    fullName = action.value,
                    fullNameError = null,
                    formErrorCode = null
                )
            }

            is RegisterAction.EmailChanged -> _uiState.update {
                it.copy(
                    email = action.value,
                    emailError = null,
                    emailTaken = false,
                    formErrorCode = null
                )
            }

            is RegisterAction.PasswordChanged -> _uiState.update {
                it.copy(
                    password = action.value,
                    passwordError = null,
                    formErrorCode = null
                )
            }

            RegisterAction.TogglePasswordVisibility -> _uiState.update {
                it.copy(passwordVisible = !it.passwordVisible)
            }

            RegisterAction.Submit,
            RegisterAction.Retry -> submit()

            RegisterAction.SnackbarShown -> _uiState.update {
                it.copy(snackbarErrorCode = null)
            }

            RegisterAction.LoginClicked -> Unit
        }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(authenticatedUser = null) }
    }

    private fun submit() {
        val current = _uiState.value
        if (current.isLoading || !current.registrationOpen) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    fullNameError = null,
                    emailError = null,
                    emailTaken = false,
                    passwordError = null,
                    formErrorCode = null,
                    snackbarErrorCode = null
                )
            }

            val request = RegisterRequest(
                fullName = current.fullName,
                email = current.email,
                password = current.password
            )
            when (val result = authRepository.register(request)) {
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
                            fullNameError = result.fields[FakeAuthRepository.FIELD_FULL_NAME],
                            emailError = result.fields[FakeAuthRepository.FIELD_EMAIL],
                            passwordError = result.fields[FakeAuthRepository.FIELD_PASSWORD]
                        )
                    }

                    ErrorCode.EMAIL_TAKEN -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailTaken = true
                        )
                    }

                    ErrorCode.FORBIDDEN -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            registrationOpen = false
                        )
                    }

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
        private val authRepository: AuthRepository,
        private val registrationOpenFlow: Flow<Boolean> = emptyFlow()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RegisterViewModel(authRepository, registrationOpenFlow) as T
        }
    }
}
