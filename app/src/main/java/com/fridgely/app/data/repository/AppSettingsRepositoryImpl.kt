package com.fridgely.app.data.repository

import com.fridgely.app.data.local.AppSettingsDao
import com.fridgely.app.data.local.toDomain
import com.fridgely.app.domain.model.AppSettings
import com.fridgely.app.domain.repository.AppSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppSettingsRepositoryImpl(
    private val settingsDao: AppSettingsDao
) : AppSettingsRepository {
    private val defaults = AppSettings()

    override fun observeSettings(): Flow<AppSettings> =
        settingsDao.observe().map { entity ->
            AppSettings(expiryWarningDays = entity?.expiryWarningDays ?: defaults.expiryWarningDays)
        }
}