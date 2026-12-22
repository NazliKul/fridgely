package com.fridgely.app

import android.app.Application
import com.fridgely.app.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FridgelyApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
        applicationScope.launch {
            appContainer.initializeAdmin(
                fullName = BuildConfig.ADMIN_FULL_NAME,
                email = BuildConfig.ADMIN_EMAIL,
                password = BuildConfig.ADMIN_PASSWORD
            )
        }
    }
}