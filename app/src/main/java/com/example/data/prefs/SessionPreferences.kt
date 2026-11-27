package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bonfreeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bonfree_session_prefs"
)

class SessionPreferences(private val context: Context) {
    private val keyLoggedInUserId = longPreferencesKey("logged_in_user_id")

    val loggedInUserId: Flow<Long?> = context.bonfreeDataStore.data.map { prefs ->
        val raw = prefs[keyLoggedInUserId]
        if (raw == null || raw <= 0L) null else raw
    }

    suspend fun setLoggedInUserId(userId: Long?) {
        context.bonfreeDataStore.edit { prefs ->
            if (userId == null || userId <= 0L) {
                prefs.remove(keyLoggedInUserId)
            } else {
                prefs[keyLoggedInUserId] = userId
            }
        }
    }
}
