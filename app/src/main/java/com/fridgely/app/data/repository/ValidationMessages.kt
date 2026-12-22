package com.fridgely.app.data.repository

import android.content.Context
import com.fridgely.app.R

class ValidationMessages(context: Context) {
    private val appContext = context.applicationContext

    fun fullName() = appContext.getString(R.string.validation_full_name)
    fun email() = appContext.getString(R.string.validation_email)
    fun password() = appContext.getString(R.string.validation_password)
    fun itemName() = appContext.getString(R.string.validation_item_name)
    fun usedPercent() = appContext.getString(R.string.validation_used_percent)
    fun expiryDate() = appContext.getString(R.string.validation_expiry_date)
    fun expiryWarningDays() = appContext.getString(R.string.validation_expiry_warning_days)
}