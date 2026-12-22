package com.fridgely.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fridgely.app.feature.splash.SplashRoute
import com.fridgely.app.feature.home.HomeRoute
import com.fridgely.app.feature.fridge.FridgeRoute
import com.fridgely.app.feature.freezer.FreezerRoute
import com.fridgely.app.feature.auth.LoginRoute
import com.fridgely.app.feature.auth.RegisterRoute
import com.fridgely.app.feature.account.AccountRoute
import com.fridgely.app.feature.suggestions.SuggestionsRoute
import com.fridgely.app.feature.admin.AdminRoute

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) { SplashRoute(nav) }
        composable(Routes.HOME) { HomeRoute(nav) }
        composable(Routes.FRIDGE) { FridgeRoute(nav) }
        composable(Routes.FREEZER) { FreezerRoute(nav) }
        composable(Routes.LOGIN) { LoginRoute(nav) }
        composable(Routes.REGISTER) { RegisterRoute(nav) }
        composable(Routes.ACCOUNT) { AccountRoute(nav) }
        composable(Routes.SUGGESTIONS) { SuggestionsRoute(nav) }
        composable(Routes.ADMIN) { AdminRoute(nav) }
    }
}
