package com.weather.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("weather_prefs")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val ctx: Context
) {
    private val KEY_CELSIUS    = booleanPreferencesKey("is_celsius")
    private val KEY_DARK       = booleanPreferencesKey("is_dark")
    private val KEY_LAST_CITY  = stringPreferencesKey("last_city")
    private val KEY_FIRST_TIME = booleanPreferencesKey("is_first_time")
    private val KEY_THEME_ID   = intPreferencesKey("theme_id")

    val isCelsius: Flow<Boolean>  = ctx.dataStore.data.map { it[KEY_CELSIUS] ?: true }
    val isDark: Flow<Boolean>     = ctx.dataStore.data.map { it[KEY_DARK] ?: true }
    val lastCity: Flow<String>    = ctx.dataStore.data.map { it[KEY_LAST_CITY] ?: "London" }
    val isFirstTime: Flow<Boolean> = ctx.dataStore.data.map { it[KEY_FIRST_TIME] ?: true }
    val themeId: Flow<Int>         = ctx.dataStore.data.map { it[KEY_THEME_ID] ?: 0 }

    suspend fun setIsCelsius(v: Boolean)  { ctx.dataStore.edit { it[KEY_CELSIUS] = v } }
    suspend fun setIsDark(v: Boolean)     { ctx.dataStore.edit { it[KEY_DARK] = v } }
    suspend fun setLastCity(city: String) { ctx.dataStore.edit { it[KEY_LAST_CITY] = city } }
    suspend fun setFirstTime(v: Boolean)  { ctx.dataStore.edit { it[KEY_FIRST_TIME] = v } }
    suspend fun setThemeId(id: Int)       { ctx.dataStore.edit { it[KEY_THEME_ID] = id } }
}
