package com.weather.app.viewmodel

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.weather.app.data.local.SearchHistoryEntity
import com.weather.app.data.model.*
import com.weather.app.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import kotlin.math.*

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repo: WeatherRepository,
    private val prefs: PreferencesRepository,
    private val locationClient: FusedLocationProviderClient
) : ViewModel() {

    private val _ui = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _ui.asStateFlow()

    private val _query   = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _query.asStateFlow()

    private val _results = MutableStateFlow<List<GeocodingItem>>(emptyList())
    val searchResults: StateFlow<List<GeocodingItem>> = _results.asStateFlow()

    private val _searching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _searching.asStateFlow()

    private val _isFav = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFav.asStateFlow()

    val favorites: StateFlow<List<FavoriteCity>> = repo.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val history: StateFlow<List<SearchHistoryEntity>> = repo.getHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val isFirstTime: Flow<Boolean> = prefs.isFirstTime

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            combine(prefs.isCelsius, prefs.themeId) { c, t -> c to t }
                .collectLatest { (c, t) ->
                    _ui.update { it.copy(isCelsius = c, themeId = t) }
                }
        }
        viewModelScope.launch {
            prefs.lastCity.first().let { fetchByCity(it) }
        }
        viewModelScope.launch {
            favorites.collectLatest { favs ->
                val cityWeathers = favs.map { city ->
                    async {
                        when (val r = repo.getWeatherByCity(city.name)) {
                            is WeatherResult.Success -> {
                                val cur = r.data.current
                                SavedCityWeather(
                                    city = city,
                                    temp = cur.main.temp,
                                    condition = cur.weather.firstOrNull()?.main ?: "Clear",
                                    icon = cur.weather.firstOrNull()?.icon ?: "01d",
                                    weatherId = cur.weather.firstOrNull()?.id ?: 800
                                )
                            }
                            is WeatherResult.Error -> {
                                r.cached?.let {
                                    SavedCityWeather(
                                        city = city,
                                        temp = it.current.main.temp,
                                        condition = it.current.weather.firstOrNull()?.main ?: "Clear",
                                        icon = it.current.weather.firstOrNull()?.icon ?: "01d",
                                        weatherId = it.current.weather.firstOrNull()?.id ?: 800
                                    )
                                } ?: SavedCityWeather(city)
                            }
                        }
                    }
                }.awaitAll()
                _ui.update { it.copy(savedCities = cityWeathers) }
            }
        }
    }

    fun fetchByCity(city: String) {
        if (city.isBlank()) return
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, error = null) }
            when (val r = repo.getWeatherByCity(city)) {
                is WeatherResult.Success -> {
                    applyData(r.data, fromCache = r.fromCache)
                    checkFav(r.data.current.name, r.data.current.sys.country)
                    prefs.setLastCity(city)
                    repo.addHistory(r.data.current.name, r.data.current.sys.country)
                }
                is WeatherResult.Error -> {
                    r.cached?.let { applyData(it, fromCache = true) }
                    _ui.update { it.copy(isLoading = false, error = r.message) }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchByLocation() {
        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, error = null) }
            locationClient.lastLocation
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModelScope.launch {
                            when (val r = repo.getWeatherByCoords(loc.latitude, loc.longitude)) {
                                is WeatherResult.Success -> {
                                    applyData(r.data)
                                    checkFav(r.data.current.name, r.data.current.sys.country)
                                    prefs.setLastCity(r.data.current.name)
                                }
                                is WeatherResult.Error -> {
                                    r.cached?.let { applyData(it, fromCache = true) }
                                    _ui.update { it.copy(isLoading = false, error = r.message) }
                                }
                            }
                        }
                    } else {
                        _ui.update { it.copy(isLoading = false, error = "GPS unavailable. Enable location.") }
                    }
                }
                .addOnFailureListener { e ->
                    _ui.update { it.copy(isLoading = false, error = "Location error: ${e.localizedMessage}") }
                }
        }
    }

    fun refresh() { fetchByCity(_ui.value.cityName) }

    fun onSearchQuery(q: String) {
        _query.value = q
        searchJob?.cancel()
        if (q.length < 2) { _results.value = emptyList(); return }
        searchJob = viewModelScope.launch {
            _searching.value = true
            delay(400)
            _results.value = repo.searchCities(q)
            _searching.value = false
        }
    }

    fun selectCity(geo: GeocodingItem) {
        _query.value = ""; _results.value = emptyList()
        fetchByCity(geo.name)
    }

    fun selectHistory(name: String) { _query.value = ""; fetchByCity(name) }
    fun removeHistory(q: String)    { viewModelScope.launch { repo.removeHistory(q) } }
    fun clearHistory()              { viewModelScope.launch { repo.clearHistory() } }

    fun toggleUnit() {
        viewModelScope.launch {
            val v = !_ui.value.isCelsius
            _ui.update { it.copy(isCelsius = v) }
            prefs.setIsCelsius(v)
        }
    }

    fun setTheme(id: Int) {
        viewModelScope.launch {
            _ui.update { it.copy(themeId = id) }
            prefs.setThemeId(id)
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val s = _ui.value
            val c = FavoriteCity(s.cityName, s.countryCode, 0.0, 0.0)
            if (_isFav.value) { repo.removeFavorite(c); _isFav.value = false }
            else              { repo.addFavorite(c); _isFav.value = true  }
        }
    }

    fun removeFavorite(c: FavoriteCity) {
        viewModelScope.launch {
            repo.removeFavorite(c)
            if (c.name == _ui.value.cityName) _isFav.value = false
        }
    }

    fun setFirstTime(v: Boolean) {
        viewModelScope.launch {
            prefs.setFirstTime(v)
        }
    }

    fun clearError() { _ui.update { it.copy(error = null) } }

    private suspend fun checkFav(name: String, country: String) {
        _isFav.value = repo.isFavorite(name, country)
    }

    private fun applyData(d: AllWeatherData, fromCache: Boolean = false) {
        val cur = d.current; val fc = d.forecast; val aq = d.airQuality
        _ui.update { prev ->
            prev.copy(
                isLoading           = false,
                error               = null,
                isFromCache         = fromCache,
                cityName            = cur.name,
                countryCode         = cur.sys.country,
                currentTemp         = cur.main.temp,
                feelsLike           = cur.main.feelsLike,
                tempMin             = cur.main.tempMin,
                tempMax             = cur.main.tempMax,
                humidity            = cur.main.humidity,
                pressure            = cur.main.pressure,
                windSpeed           = cur.wind.speed,
                windDeg             = cur.wind.deg,
                windGust            = cur.wind.gust,
                visibility          = cur.visibility,
                cloudiness          = cur.clouds.all,
                weatherDescription  = cur.weather.firstOrNull()?.description
                    ?.replaceFirstChar { it.uppercaseChar() } ?: "",
                weatherMain         = cur.weather.firstOrNull()?.main ?: "Clear",
                weatherIcon         = cur.weather.firstOrNull()?.icon ?: "01d",
                weatherId           = cur.weather.firstOrNull()?.id ?: 800,
                sunrise             = cur.sys.sunrise,
                sunset              = cur.sys.sunset,
                uvIndex             = estimateUv(cur.weather.firstOrNull()?.id ?: 800, cur.clouds.all),
                aqi                 = aq?.list?.firstOrNull()?.main?.aqi ?: 0,
                aqiDescription      = aqiLabel(aq?.list?.firstOrNull()?.main?.aqi ?: 0),
                pm25                = aq?.list?.firstOrNull()?.components?.pm2_5 ?: 0.0,
                precipitationChance = (fc.list.firstOrNull()?.pop ?: 0.0) * 100.0,
                dewPoint            = dewPoint(cur.main.temp, cur.main.humidity),
                heatIndex           = heatIndex(cur.main.temp, cur.main.humidity),
                hourlyForecast      = fc.list.take(40),
                dailyForecast       = buildDaily(fc.list),
                timezone            = cur.timezone,
                dt                  = cur.dt
            )
        }
    }

    private fun buildDaily(items: List<ForecastItem>): List<DailyForecast> {
        val keyFmt   = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val shortFmt = SimpleDateFormat("EEE",       Locale.getDefault())
        val todayStr = keyFmt.format(Date())

        return items.groupBy { keyFmt.format(Date(it.dt * 1000)) }
            .entries.take(7)
            .map { (key, dayItems) ->
                val date = Date(dayItems.first().dt * 1000)
                val dom  = dayItems.groupBy { it.weather.first().main }
                    .maxByOrNull { it.value.size }!!.value.first()
                DailyForecast(
                    date               = SimpleDateFormat("MMM d", Locale.getDefault()).format(date),
                    dayShort           = if (key == todayStr) "Today" else shortFmt.format(date),
                    tempMin            = dayItems.minOf { it.main.tempMin },
                    tempMax            = dayItems.maxOf { it.main.tempMax },
                    weatherMain        = dom.weather.first().main,
                    weatherDescription = dom.weather.first().description.replaceFirstChar { it.uppercaseChar() },
                    weatherIcon        = dom.weather.first().icon,
                    weatherId          = dom.weather.first().id,
                    pop                = dayItems.maxOf { it.pop } * 100.0,
                    humidity           = dayItems.map { it.main.humidity }.average().roundToInt(),
                    windSpeed          = dayItems.maxOf { it.wind.speed }
                )
            }
    }

    private fun estimateUv(id: Int, clouds: Int): Double {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (h !in 6..19) return 0.0
        val peak = when (h) { in 10..15 -> 1.0; in 8..9, in 16..17 -> 0.7; else -> 0.4 }
        val base = when {
            id in 200..232 -> 1.0; id in 300..531 -> 2.0; id in 600..622 -> 1.0
            id in 700..781 -> 2.0; id == 800 -> 10.0; id == 801 -> 7.0
            id == 802 -> 5.5; id in 803..804 -> 3.5; else -> 4.0
        }
        return (base * peak * (1.0 - clouds / 200.0)).coerceIn(0.0, 11.0)
    }
}

fun displayTemp(celsius: Double, isCelsius: Boolean): String =
    if (isCelsius) "${celsius.roundToInt()}°"
    else "${(celsius * 9.0 / 5.0 + 32.0).roundToInt()}°"
