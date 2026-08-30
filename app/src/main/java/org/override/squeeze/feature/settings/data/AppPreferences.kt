package org.override.squeeze.feature.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.override.squeeze.feature.settings.domain.model.AppSettings

class AppPreferences(
    private val dataStore: DataStore<Preferences>,
) {
    private val autoOptimizeKey = booleanPreferencesKey("auto_optimize")
    private val includeDownloadsKey = booleanPreferencesKey("include_downloads")

    val settings: Flow<AppSettings> = dataStore.data.map { preferences ->
        AppSettings(
            autoOptimize = preferences[autoOptimizeKey] ?: true,
            includeDownloads = preferences[includeDownloadsKey] ?: false,
        )
    }

    suspend fun setAutoOptimize(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[autoOptimizeKey] = enabled
        }
    }

    suspend fun setIncludeDownloads(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[includeDownloadsKey] = enabled
        }
    }
}
