package com.example.smartmedmobileapplication.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

private const val TAG = "UserPreferencesRepo"
private const val PREFERENCE_NAME = "user_preferences"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = PREFERENCE_NAME)

/**
 * Manages app settings saved locally using Jetpack DataStore Preferences
 * (Fulfills the Independent Learning requirement in the Project Brief).
 */
class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit") // "C" or "F"
        val AUTO_REFRESH = booleanPreferencesKey("auto_refresh")
    }

    val isFahrenheit: Flow<Boolean> = context.dataStore.data.map { preferences ->
        val unit = preferences[PreferencesKeys.TEMPERATURE_UNIT] ?: "C"
        unit == "F"
    }

    val isAutoRefreshEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.AUTO_REFRESH] ?: true
    }

    suspend fun setTemperatureUnit(useFahrenheit: Boolean) {
        val unit = if (useFahrenheit) "F" else "C"
        Log.d(TAG, "Saving temperature unit preference: $unit")
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEMPERATURE_UNIT] = unit
        }
    }

    suspend fun setAutoRefresh(enabled: Boolean) {
        Log.d(TAG, "Saving auto refresh preference: $enabled")
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_REFRESH] = enabled
        }
    }

    companion object {
        /**
         * Helper function to format temperatures in Celsius or Fahrenheit
         */
        fun formatTemperature(celsius: Double, isFahrenheit: Boolean): String {
            return if (isFahrenheit) {
                val fahrenheit = celsius * 9.0 / 5.0 + 32.0
                val rounded = (fahrenheit * 10).roundToInt() / 10.0
                "$rounded°F"
            } else {
                val rounded = (celsius * 10).roundToInt() / 10.0
                "$rounded°C"
            }
        }
    }
}
