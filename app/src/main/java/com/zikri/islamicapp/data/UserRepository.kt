package com.zikri.islamicapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.zikriDataStore by preferencesDataStore(name = "zikri_store")

/** Local, private persistence of all user data (favorites, progress, stats, settings, community). */
class UserRepository(private val context: Context) {

    private val key = stringPreferencesKey("user_state_v1")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    val state: Flow<UserState> = context.zikriDataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            val raw = prefs[key]
            if (raw.isNullOrBlank()) UserState()
            else runCatching { json.decodeFromString<UserState>(raw) }.getOrElse { UserState() }
        }

    suspend fun save(state: UserState) {
        val raw = json.encodeToString(state)
        context.zikriDataStore.edit { it[key] = raw }
    }

    suspend fun clear() {
        context.zikriDataStore.edit { it.remove(key) }
    }
}
