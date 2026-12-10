package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.TravelMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "masar_preferences")

data class UserPreferences(
    val language: AppLanguage = AppLanguage.AR,
    val offlineModeEnabled: Boolean = false,
    val mountainAlertsEnabled: Boolean = true,
    val defaultTravelMode: TravelMode = TravelMode.DRIVING,
    val guelmaOfflineTilesCount: Int = 0
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val MOUNTAIN_ALERTS = booleanPreferencesKey("mountain_alerts")
        val TRAVEL_MODE = stringPreferencesKey("travel_mode")
        val OFFLINE_TILES_COUNT = intPreferencesKey("offline_tiles_count")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.AR.code
        val language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.AR
        val travelModeName = prefs[Keys.TRAVEL_MODE] ?: TravelMode.DRIVING.name
        val travelMode = TravelMode.entries.firstOrNull { it.name == travelModeName } ?: TravelMode.DRIVING
        UserPreferences(
            language = language,
            offlineModeEnabled = prefs[Keys.OFFLINE_MODE] ?: false,
            mountainAlertsEnabled = prefs[Keys.MOUNTAIN_ALERTS] ?: true,
            defaultTravelMode = travelMode,
            guelmaOfflineTilesCount = prefs[Keys.OFFLINE_TILES_COUNT] ?: 0
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OFFLINE_MODE] = enabled }
    }

    suspend fun setMountainAlerts(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MOUNTAIN_ALERTS] = enabled }
    }

    suspend fun setDefaultTravelMode(mode: TravelMode) {
        context.dataStore.edit { it[Keys.TRAVEL_MODE] = mode.name }
    }

    suspend fun setOfflineTilesCount(count: Int) {
        context.dataStore.edit { it[Keys.OFFLINE_TILES_COUNT] = count }
    }
}
