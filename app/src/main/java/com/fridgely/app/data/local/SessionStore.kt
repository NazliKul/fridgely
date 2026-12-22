package com.fridgely.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

val Context.fridgelySessionDataStore: DataStore<Preferences>
    get() = sessionDataStore

class SessionStore(private val dataStore: DataStore<Preferences>) {
    private val userIdKey = stringPreferencesKey("current_user_id")

    val currentUserId: Flow<String?> = dataStore.data
        .map { it[userIdKey] }
        .distinctUntilChanged()

    suspend fun setCurrentUserId(userId: String) {
        dataStore.edit { it[userIdKey] = userId }
    }

    suspend fun clear() {
        dataStore.edit { it.remove(userIdKey) }
    }
}