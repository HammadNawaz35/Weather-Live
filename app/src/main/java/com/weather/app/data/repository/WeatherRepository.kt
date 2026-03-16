package com.weather.app.data.repository

import android.util.Log
import com.google.gson.Gson
import com.weather.app.BuildConfig
import com.weather.app.data.api.WeatherApiService
import com.weather.app.data.local.*
import com.weather.app.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

sealed class WeatherResult<T> {
    data class Success<T>(val data: T, val fromCache: Boolean = false) : WeatherResult<T>()
    data class Error<T>(val message: String, val cached: T? = null)   : WeatherResult<T>()
}

data class AllWeatherData(
    val current: WeatherResponse,
    val forecast: ForecastResponse,
    val airQuality: AirQualityResponse?
)

@Singleton
class WeatherRepository @Inject constructor(
    private val api: WeatherApiService,
    private val dao: WeatherDao,
    private val gson: Gson
) {
    private val key = BuildConfig.OPENWEATHER_API_KEY
    private val cacheMaxMs = 30 * 60 * 1000L

    suspend fun getWeatherByCity(city: String): WeatherResult<AllWeatherData> {
        val cacheKey = "city_${city.lowercase().trim()}"
        return try {
            val r = api.getCurrentWeather(city, key)
            if (!r.isSuccessful) return WeatherResult.Error(httpError(r.code(), city), loadCache(cacheKey))
            val weather  = r.body()!!
            val forecast = api.getForecast(city, key).body()
                ?: return WeatherResult.Error("Forecast unavailable.", loadCache(cacheKey))
            val aq = runCatching { api.getAirQuality(weather.coord.lat, weather.coord.lon, key).body() }.getOrNull()
            AllWeatherData(weather, forecast, aq).also { saveCache(cacheKey, it) }.let { WeatherResult.Success(it) }
        } catch (e: Exception) {
            Log.e("Repo", "getWeatherByCity failed", e)
            val cached = loadCache(cacheKey)
            WeatherResult.Error(if (cached != null) "Offline — showing cached data." else "No internet: ${e.localizedMessage}", cached)
        }
    }

    suspend fun getWeatherByCoords(lat: Double, lon: Double): WeatherResult<AllWeatherData> {
        val cacheKey = "coords_${"%.2f".format(lat)}_${"%.2f".format(lon)}"
        return try {
            val r = api.getCurrentWeatherByCoords(lat, lon, key)
            if (!r.isSuccessful) return WeatherResult.Error(httpError(r.code()), loadCache(cacheKey))
            val weather  = r.body()!!
            val forecast = api.getForecastByCoords(lat, lon, key).body()
                ?: return WeatherResult.Error("Forecast unavailable.", loadCache(cacheKey))
            val aq = runCatching { api.getAirQuality(lat, lon, key).body() }.getOrNull()
            AllWeatherData(weather, forecast, aq).also { saveCache(cacheKey, it) }.let { WeatherResult.Success(it) }
        } catch (e: Exception) {
            Log.e("Repo", "getWeatherByCoords failed", e)
            val cached = loadCache(cacheKey)
            WeatherResult.Error(if (cached != null) "Offline — showing cached data." else "No internet: ${e.localizedMessage}", cached)
        }
    }

    suspend fun searchCities(query: String): List<GeocodingItem> =
        runCatching { api.searchCities(query, apiKey = key).body() ?: emptyList() }.getOrDefault(emptyList())

    // Favorites
    fun getFavorites(): Flow<List<FavoriteCity>> =
        dao.getFavorites().map { it.map { e -> FavoriteCity(e.name, e.country, e.lat, e.lon) } }

    suspend fun addFavorite(c: FavoriteCity) =
        dao.addFavorite(FavoriteCityEntity("${c.name},${c.country}", c.name, c.country, c.lat, c.lon))

    suspend fun removeFavorite(c: FavoriteCity) = dao.removeFavorite("${c.name},${c.country}")

    suspend fun isFavorite(name: String, country: String) = dao.isFavorite("$name,$country")

    // History
    fun getHistory(): Flow<List<SearchHistoryEntity>> = dao.getHistory()
    suspend fun addHistory(city: String, country: String) = dao.insertHistory(SearchHistoryEntity(city, country))
    suspend fun removeHistory(q: String) = dao.deleteHistoryItem(q)
    suspend fun clearHistory() = dao.clearHistory()

    // Cache
    private suspend fun saveCache(key: String, d: AllWeatherData) {
        dao.insertCache(CachedWeatherEntity(
            key, gson.toJson(d.current), gson.toJson(d.forecast),
            d.airQuality?.let { gson.toJson(it) } ?: ""
        ))
        dao.deleteOldCache(System.currentTimeMillis() - 3 * 60 * 60 * 1000L)
    }

    private suspend fun loadCache(key: String): AllWeatherData? {
        val e = dao.getCache(key) ?: return null
        if (System.currentTimeMillis() - e.timestamp > cacheMaxMs) return null
        return runCatching {
            AllWeatherData(
                gson.fromJson(e.weatherJson,  WeatherResponse::class.java),
                gson.fromJson(e.forecastJson, ForecastResponse::class.java),
                e.airQualityJson.takeIf { it.isNotBlank() }?.let { gson.fromJson(it, AirQualityResponse::class.java) }
            )
        }.getOrNull()
    }

    private fun httpError(code: Int, city: String = ""): String = when (code) {
        401  -> "Invalid API key. Check local.properties."
        404  -> if (city.isNotBlank()) "City \"$city\" not found." else "Location not found."
        429  -> "API limit reached. Wait a minute."
        else -> "Server error $code"
    }
}
