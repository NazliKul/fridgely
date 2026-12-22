package com.fridgely.app.feature.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import com.fridgely.app.FridgelyApplication
import com.fridgely.app.R
import com.fridgely.app.core.theme.FridgelyTheme
import com.fridgely.app.domain.model.AppSettings
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.model.User
import com.fridgely.app.feature.auth.errorMessageFor
import com.fridgely.app.navigation.Routes

@Composable
fun AdminRoute(nav: NavHostController) {
    val context = LocalContext.current
    val container = (context.applicationContext as FridgelyApplication).appContainer
    val viewModel = remember(nav, container) {
        val factory = AdminViewModel.Factory(
            adminRepository = container.adminRepository,
            authRepository = container.authRepository
        )
        val entry = runCatching { nav.getBackStackEntry(Routes.ADMIN) }.getOrNull()
        if (entry != null) {
            ViewModelProvider(entry, factory)[AdminViewModel::class.java]
        } else {
            AdminViewModel(
                adminRepository = container.adminRepository,
                authRepository = container.authRepository
            )
        }
    }
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.accessDenied) {
        if (!state.accessDenied) return@LaunchedEffect
        nav.navigate(Routes.HOME) {
            popUpTo(Routes.ADMIN) { inclusive = true }
            launchSingleTop = true
        }
        viewModel.onNavigationHandled()
    }

    LaunchedEffect(state.loggedOut, state.unauthorized) {
        if (!state.loggedOut && !state.unauthorized) return@LaunchedEffect
        nav.navigate(Routes.LOGIN) {
            popUpTo(nav.graph.id) { inclusive = true }
            launchSingleTop = true
        }
        viewModel.onNavigationHandled()
    }

    AdminScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    state: AdminUiState,
    onAction: (AdminAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarText = when {
        state.snackbarMessage == AdminMessage.SETTINGS_SAVED ->
            stringResource(R.string.admin_settings_saved)

        state.snackbarMessage == AdminMessage.UNAUTHORIZED ->
            stringResource(R.string.error_unauthorized)

        state.snackbarMessage == AdminMessage.FORBIDDEN ->
            stringResource(R.string.error_forbidden)

        state.snackbarErrorCode != null ->
            errorMessageFor(state.snackbarErrorCode)

        else -> null
    }

    LaunchedEffect(snackbarText) {
        if (snackbarText != null) {
            snackbarHostState.showSnackbar(snackbarText)
            onAction(AdminAction.SnackbarShown)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.admin_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    TextButton(
                        onClick = { onAction(AdminAction.LogoutClicked) },
                        enabled = !state.isLoggingOut
                    ) {
                        Text(
                            text = stringResource(R.string.admin_logout),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "settings_section") {
                AdminSettingsCard(
                    state = state,
                    onAction = onAction
                )
            }

            item(key = "users_section") {
                AdminUsersCard(
                    usersState = state.usersState,
                    onRetry = { onAction(AdminAction.RetryUsers) }
                )
            }
        }
    }
}

@Composable
private fun AdminSettingsCard(
    state: AdminUiState,
    onAction: (AdminAction) -> Unit
) {
    val parsedDays = state.expiryWarningDaysInput.toIntOrNull()
    val effectiveError = if (state.expiryWarningInvalidFormat) {
        stringResource(R.string.admin_expiry_warning_invalid)
    } else {
        state.expiryWarningError
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(R.string.admin_settings_section_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.admin_expiry_warning_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onAction(AdminAction.DecreaseExpiryWarningDays) },
                    enabled = !state.isSavingSettings &&
                        (parsedDays == null || parsedDays > 0),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(stringResource(R.string.admin_expiry_warning_decrease))
                }

                OutlinedTextField(
                    value = state.expiryWarningDaysInput,
                    onValueChange = { onAction(AdminAction.ExpiryWarningDaysChanged(it)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !state.isSavingSettings,
                    isError = effectiveError != null,
                    supportingText = {
                        Text(
                            text = effectiveError
                                ?: stringResource(R.string.admin_expiry_warning_hint)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedButton(
                    onClick = { onAction(AdminAction.IncreaseExpiryWarningDays) },
                    enabled = !state.isSavingSettings &&
                        (parsedDays == null || parsedDays < 14),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(stringResource(R.string.admin_expiry_warning_increase))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.admin_registration_open_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            if (state.registrationOpenDraft) {
                                R.string.admin_registration_open_on_desc
                            } else {
                                R.string.admin_registration_open_off_desc
                            }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Switch(
                    checked = state.registrationOpenDraft,
                    onCheckedChange = { onAction(AdminAction.RegistrationOpenChanged(it)) },
                    enabled = !state.isSavingSettings
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { onAction(AdminAction.SaveSettings) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !state.isSavingSettings && state.hasUnsavedChanges,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.isSavingSettings) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.admin_save_settings))
                }
            }
        }
    }
}

@Composable
private fun AdminUsersCard(
    usersState: AdminUsersState,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.admin_users_section_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (usersState is AdminUsersState.Content) {
                    Text(
                        text = stringResource(R.string.admin_users_count, usersState.users.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (usersState) {
                AdminUsersState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.admin_users_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                AdminUsersState.Empty -> {
                    Text(
                        text = stringResource(R.string.admin_users_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }

                is AdminUsersState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessageFor(usersState.errorCode),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onRetry,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(stringResource(R.string.admin_retry))
                        }
                    }
                }

                is AdminUsersState.Content -> {
                    usersState.users.forEachIndexed { index, user ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        AdminUserRow(user = user)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUserRow(user: User) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.fullName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = user.email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        val isAdmin = user.role == Role.ADMIN
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isAdmin) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.background
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (isAdmin) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                }
            )
        ) {
            Text(
                text = stringResource(
                    if (isAdmin) R.string.admin_role_admin else R.string.admin_role_user
                ),
                style = MaterialTheme.typography.labelMedium,
                color = if (isAdmin) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminScreenContentPreview() {
    FridgelyTheme {
        AdminScreen(
            state = AdminUiState(
                usersState = AdminUsersState.Content(
                    listOf(
                        User("u1", "Yönetici", "admin@fridgely.app", Role.ADMIN),
                        User("u2", "Ahmet Yılmaz", "ahmet@ornek.com", Role.USER),
                        User("u3", "Ayşe Demir", "ayse@ornek.com", Role.USER)
                    )
                ),
                savedSettings = AppSettings(expiryWarningDays = 2, registrationOpen = true),
                expiryWarningDaysInput = "3",
                registrationOpenDraft = true
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminScreenLoadingPreview() {
    FridgelyTheme {
        AdminScreen(
            state = AdminUiState(usersState = AdminUsersState.Loading),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminScreenEmptyPreview() {
    FridgelyTheme {
        AdminScreen(
            state = AdminUiState(usersState = AdminUsersState.Empty),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminScreenErrorPreview() {
    FridgelyTheme {
        AdminScreen(
            state = AdminUiState(
                usersState = AdminUsersState.Error(ErrorCode.NETWORK),
                expiryWarningDaysInput = "20",
                expiryWarningInvalidFormat = true
            ),
            onAction = {}
        )
    }
}
