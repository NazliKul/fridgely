package com.fridgely.app.feature.account

import com.fridgely.app.domain.model.User

data class AccountUiState(
    val user: User? = null,
    val isLoading: Boolean = true,
    val isLoggingOut: Boolean = false,
    val navigateToLogin: Boolean = false
)

sealed interface AccountAction {
    data object BackClicked : AccountAction
    data object LogoutClicked : AccountAction
}
