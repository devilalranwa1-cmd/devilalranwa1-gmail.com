package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sathiDataStore: DataStore<Preferences> by preferencesDataStore(name = "sathi_prefs")

class SessionDataStore(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val CALL_ALERTS = booleanPreferencesKey("call_alerts")
    }

    val activeUserIdFlow: Flow<String?> = context.sathiDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_USER_ID]
    }

    val darkThemeFlow: Flow<Boolean> = context.sathiDataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME] ?: true
    }

    val callAlertsFlow: Flow<Boolean> = context.sathiDataStore.data.map { prefs ->
        prefs[Keys.CALL_ALERTS] ?: true
    }

    suspend fun setActiveUserId(userId: String?) {
        context.sathiDataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.ACTIVE_USER_ID)
            } else {
                prefs[Keys.ACTIVE_USER_ID] = userId
            }
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.sathiDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
        }
    }

    suspend fun setCallAlerts(enabled: Boolean) {
        context.sathiDataStore.edit { prefs ->
            prefs[Keys.CALL_ALERTS] = enabled
        }
    }
}
