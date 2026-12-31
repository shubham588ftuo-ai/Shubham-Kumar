package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dream_world_session"
)

class SessionPreferences(private val context: Context) {
    private val keyUserId = longPreferencesKey("active_user_id")

    val activeUserId: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
        prefs[keyUserId]?.takeIf { it > 0L }
    }

    suspend fun setActiveUserId(userId: Long?) {
        context.sessionDataStore.edit { prefs ->
            if (userId == null || userId <= 0L) {
                prefs.remove(keyUserId)
            } else {
                prefs[keyUserId] = userId
            }
        }
    }
}
