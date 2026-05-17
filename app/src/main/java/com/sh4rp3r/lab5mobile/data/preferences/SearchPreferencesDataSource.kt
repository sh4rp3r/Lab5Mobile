package com.sh4rp3r.lab5mobile.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.searchDataStore: DataStore<Preferences> by preferencesDataStore(name = "search_preferences")

class SearchPreferencesDataSource(context: Context) {
    private val dataStore = context.searchDataStore
    private val savedAirportCodeKey = stringPreferencesKey("saved_airport_code")

    val savedAirportCode: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences -> preferences[savedAirportCodeKey].orEmpty() }

    suspend fun saveAirportCode(airportCode: String) {
        dataStore.edit { preferences ->
            preferences[savedAirportCodeKey] = airportCode
        }
    }
}
