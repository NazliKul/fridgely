package com.fridgely.app.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import com.fridgely.app.FridgelyApplication
import com.fridgely.app.R
import com.fridgely.app.core.theme.FridgelyTheme
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.Role
import com.fridgely.app.navigation.Routes

@Composable
fun LoginRoute(nav: NavHostController) {
    val context = LocalContext.current
    val authRepository = (context.applicationContext as FridgelyApplication)
        .appContainer.authRepository
    val viewModel = remember(nav, authRepository) {
        val factory = LoginViewModel.Factory(authRepository)
        val entry = runCatching { nav.getBackStackEntry(Routes.LOGIN) }.getOrNull()
        if (entry != null) {
            ViewModelProvider(entry, factory)[LoginViewModel::class.java]
        } else {
            LoginViewModel(authRepository)
        }
    }
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.authenticatedUser) {
        val user = state.authenticatedUser ?: return@LaunchedEffect
        val destination = if (user.role == Role.ADMIN) Routes.ADMIN else Routes.HOME
        nav.navigate(destination) {
            popUpTo(nav.graph.id) { inclusive = true }
            launchSingleTop = true
        }
        viewModel.onNavigationHandled()
    }

    LoginScreen(
        state = state,
        onAction = { action ->
            if (action is LoginAction.RegisterClicked) {
                nav.navigate(Routes.REGISTER) {
                    launchSingleTop = true
                }
            } else {
                viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    onAction: (LoginAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val snackbarMessage = state.snackbarErrorCode?.let { errorMessageFor(it) }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            onAction(LoginAction.SnackbarShown)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.auth_brand_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.login_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val formError = state.formErrorCode
                    if (formError != null) {
                        AuthErrorBanner(
                            message = errorMessageFor(formError),
                            showRetry = formError == ErrorCode.NETWORK,
                            enabled = !state.isLoading,
                            onRetry = { onAction(LoginAction.Retry) }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    OutlinedTextField(
                        value = state.email,
                        onValueChange = { onAction(LoginAction.EmailChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.auth_email_label)) },
                        singleLine = true,
                        enabled = !state.isLoading,
                        isError = state.emailError != null,
                        supportingText = state.emailError?.let { err -> { Text(err) } },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = state.password,
                        onValueChange = { onAction(LoginAction.PasswordChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.auth_password_label)) },
                        singleLine = true,
                        enabled = !state.isLoading,
                        isError = state.passwordError != null,
                        supportingText = state.passwordError?.let { err -> { Text(err) } },
                        visualTransformation = if (state.passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = { onAction(LoginAction.TogglePasswordVisibility) },
                                enabled = !state.isLoading
                            ) {
                                Text(
                                    text = stringResource(
                                        if (state.passwordVisible) {
                                            R.string.auth_hide_password
                                        } else {
                                            R.string.auth_show_password
                                        }
                                    ),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onAction(LoginAction.Submit)
                            }
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            onAction(LoginAction.Submit)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(stringResource(R.string.login_submit))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.login_no_account_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = { onAction(LoginAction.RegisterClicked) },
                    enabled = !state.isLoading
                ) {
                    Text(stringResource(R.string.login_go_to_register))
                }
            }
        }
    }
}

@Composable
internal fun AuthErrorBanner(
    message: String,
    showRetry: Boolean,
    enabled: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            if (showRetry) {
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = onRetry,
                    enabled = enabled
                ) {
                    Text(
                        text = stringResource(R.string.auth_retry),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
internal fun errorMessageFor(code: ErrorCode): String = when (code) {
    ErrorCode.EMAIL_TAKEN -> stringResource(R.string.error_email_taken)
    ErrorCode.INVALID_CREDENTIALS -> stringResource(R.string.error_invalid_credentials)
    ErrorCode.UNAUTHORIZED -> stringResource(R.string.error_unauthorized)
    ErrorCode.FORBIDDEN -> stringResource(R.string.error_forbidden)
    ErrorCode.NOT_FOUND -> stringResource(R.string.error_not_found)
    ErrorCode.NETWORK -> stringResource(R.string.error_network)
    ErrorCode.VALIDATION,
    ErrorCode.UNKNOWN -> stringResource(R.string.error_unknown)
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    FridgelyTheme {
        LoginScreen(
            state = LoginUiState(email = "ahmet@ornek.com"),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenErrorPreview() {
    FridgelyTheme {
        LoginScreen(
            state = LoginUiState(
                email = "hatali",
                emailError = "Geçerli bir e-posta yaz",
                formErrorCode = ErrorCode.INVALID_CREDENTIALS
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenLoadingPreview() {
    FridgelyTheme {
        LoginScreen(
            state = LoginUiState(
                email = "ahmet@ornek.com",
                password = "Password1",
                isLoading = true
            ),
            onAction = {}
        )
    }
}
