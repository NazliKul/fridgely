package com.fridgely.app.feature.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.navOptions
import com.fridgely.app.BuildConfig
import com.fridgely.app.FridgelyApplication
import com.fridgely.app.R
import com.fridgely.app.core.theme.FridgelyTheme
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.model.User
import com.fridgely.app.navigation.Routes
import kotlinx.coroutines.flow.first

@Composable
fun SplashRoute(nav: NavHostController) {
    val appContainer = (LocalContext.current.applicationContext as FridgelyApplication).appContainer

    LaunchedEffect(appContainer) {
        val user = if (BuildConfig.DEBUG) {
            DebugDemoData.signInOrCreate(appContainer)
        } else {
            appContainer.authRepository.currentUser.first()
        }
        nav.navigate(user.destination(), navOptions {
            popUpTo(Routes.SPLASH) { inclusive = true }
            launchSingleTop = true
        })
    }

    SplashScreen()
}

@Composable
private fun SplashScreen() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp, bottom = 28.dp)
            )
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

private fun User?.destination(): String = when (this?.role) {
    Role.USER -> Routes.HOME
    Role.ADMIN -> Routes.ADMIN
    null -> Routes.LOGIN
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    FridgelyTheme { SplashScreen() }
}
