package com.nutrisnap.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "nutri_snap")

class TokenStore(private val appContext: Context) {
    private val key = stringPreferencesKey("access_token")

    val token: Flow<String?> = appContext.dataStore.data.map { it[key] }

    suspend fun save(token: String) {
        appContext.dataStore.edit { it[key] = token }
    }

    suspend fun clear() {
        appContext.dataStore.edit { it.remove(key) }
    }
}
