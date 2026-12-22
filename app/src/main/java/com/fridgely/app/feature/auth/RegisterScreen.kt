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
import androidx.compose.ui.text.input.KeyboardCapitalization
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
fun RegisterRoute(nav: NavHostController) {
    val context = LocalContext.current
    val authRepository = (context.applicationContext as FridgelyApplication)
        .appContainer.authRepository
    val viewModel = remember(nav, authRepository) {
        val factory = RegisterViewModel.Factory(authRepository)
        val entry = runCatching { nav.getBackStackEntry(Routes.REGISTER) }.getOrNull()
        if (entry != null) {
            ViewModelProvider(entry, factory)[RegisterViewModel::class.java]
        } else {
            RegisterViewModel(authRepository)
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

    RegisterScreen(
        state = state,
        onAction = { action ->
            if (action is RegisterAction.LoginClicked) {
                val popped = nav.popBackStack(Routes.LOGIN, inclusive = false)
                if (!popped) {
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            } else {
                viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onAction: (RegisterAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val snackbarMessage = state.snackbarErrorCode?.let { errorMessageFor(it) }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            onAction(RegisterAction.SnackbarShown)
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
                        text = stringResource(R.string.register_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val inputsEnabled = !state.isLoading && state.registrationOpen

                    if (!state.registrationOpen) {
                        AuthErrorBanner(
                            message = stringResource(R.string.error_registration_closed),
                            showRetry = false,
                            enabled = false,
                            onRetry = {}
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    } else {
                        val formError = state.formErrorCode
                        if (formError != null) {
                            AuthErrorBanner(
                                message = errorMessageFor(formError),
                                showRetry = formError == ErrorCode.NETWORK,
                                enabled = !state.isLoading,
                                onRetry = { onAction(RegisterAction.Retry) }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    OutlinedTextField(
                        value = state.fullName,
                        onValueChange = { onAction(RegisterAction.FullNameChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.auth_full_name_label)) },
                        singleLine = true,
                        enabled = inputsEnabled,
                        isError = state.fullNameError != null,
                        supportingText = state.fullNameError?.let { err -> { Text(err) } },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val effectiveEmailError = if (state.emailTaken) {
                        stringResource(R.string.error_email_taken)
                    } else {
                        state.emailError
                    }

                    OutlinedTextField(
                        value = state.email,
                        onValueChange = { onAction(RegisterAction.EmailChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.auth_email_label)) },
                        singleLine = true,
                        enabled = inputsEnabled,
                        isError = effectiveEmailError != null,
                        supportingText = effectiveEmailError?.let { err -> { Text(err) } },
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
                        onValueChange = { onAction(RegisterAction.PasswordChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.auth_password_label)) },
                        singleLine = true,
                        enabled = inputsEnabled,
                        isError = state.passwordError != null,
                        supportingText = {
                            Text(
                                text = state.passwordError
                                    ?: stringResource(R.string.auth_password_hint)
                            )
                        },
                        visualTransformation = if (state.passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = { onAction(RegisterAction.TogglePasswordVisibility) },
                                enabled = inputsEnabled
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
                                onAction(RegisterAction.Submit)
                            }
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            onAction(RegisterAction.Submit)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = inputsEnabled,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(stringResource(R.string.register_submit))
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
                    text = stringResource(R.string.register_has_account_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = { onAction(RegisterAction.LoginClicked) },
                    enabled = !state.isLoading
                ) {
                    Text(stringResource(R.string.register_go_to_login))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    FridgelyTheme {
        RegisterScreen(
            state = RegisterUiState(
                fullName = "Ahmet Yılmaz",
                email = "ahmet@ornek.com"
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenErrorPreview() {
    FridgelyTheme {
        RegisterScreen(
            state = RegisterUiState(
                fullName = "A",
                email = "ahmet@ornek.com",
                password = "abc",
                fullNameError = "Ad soyad en az 2 karakter olmalı.",
                emailTaken = true,
                passwordError = "Parola en az 8 karakter olmalı, harf ve rakam içermeli."
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenLoadingPreview() {
    FridgelyTheme {
        RegisterScreen(
            state = RegisterUiState(
                fullName = "Ahmet Yılmaz",
                email = "ahmet@ornek.com",
                password = "Password1",
                isLoading = true
            ),
            onAction = {}
        )
    }
}
