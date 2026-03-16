package com.weather.app.data.model

import com.google.gson.annotations.SerializedName
import kotlin.math.ln

// ════════════════════════════════════════════════════════════
//  OpenWeather API response models
// ════════════════════════════════════════════════════════════

data class WeatherResponse(
    @SerializedName("coord")      val coord: Coord,
    @SerializedName("weather")    val weather: List<WeatherCondition>,
    @SerializedName("main")       val main: MainWeather,
    @SerializedName("wind")       val wind: Wind,
    @SerializedName("clouds")     val clouds: Clouds,
    @SerializedName("rain")       val rain: Rain?,
    @SerializedName("snow")       val snow: Snow?,
    @SerializedName("sys")        val sys: Sys,
    @SerializedName("timezone")   val timezone: Int,
    @SerializedName("name")       val name: String,
    @SerializedName("visibility") val visibility: Int,
    @SerializedName("dt")         val dt: Long
)

data class Coord(
    @SerializedName("lat") val lat: Double,
    @SerializedName("lon") val lon: Double
)

data class WeatherCondition(
    @SerializedName("id")          val id: Int,
    @SerializedName("main")        val main: String,
    @SerializedName("description") val description: String,
    @SerializedName("icon")        val icon: String
)

data class MainWeather(
    @SerializedName("temp")       val temp: Double,
    @SerializedName("feels_like") val feelsLike: Double,
    @SerializedName("temp_min")   val tempMin: Double,
    @SerializedName("temp_max")   val tempMax: Double,
    @SerializedName("pressure")   val pressure: Int,
    @SerializedName("humidity")   val humidity: Int
)

data class Wind(
    @SerializedName("speed") val speed: Double,
    @SerializedName("deg")   val deg: Int,
    @SerializedName("gust")  val gust: Double?
)

data class Clouds(@SerializedName("all") val all: Int)

data class Rain(
    @SerializedName("1h") val oneHour: Double?,
    @SerializedName("3h") val threeHour: Double?
)

data class Snow(
    @SerializedName("1h") val oneHour: Double?,
    @SerializedName("3h") val threeHour: Double?
)

data class Sys(
    @SerializedName("sunrise") val sunrise: Long,
    @SerializedName("sunset")  val sunset: Long,
    @SerializedName("country") val country: String
)

// ── Forecast ──────────────────────────────────────────────────────────────────
data class ForecastResponse(
    @SerializedName("list") val list: List<ForecastItem>,
    @SerializedName("city") val city: ForecastCity
)

data class ForecastItem(
    @SerializedName("dt")         val dt: Long,
    @SerializedName("main")       val main: MainWeather,
    @SerializedName("weather")    val weather: List<WeatherCondition>,
    @SerializedName("clouds")     val clouds: Clouds,
    @SerializedName("wind")       val wind: Wind,
    @SerializedName("visibility") val visibility: Int,
    @SerializedName("pop")        val pop: Double,
    @SerializedName("rain")       val rain: Rain?,
    @SerializedName("snow")       val snow: Snow?,
    @SerializedName("dt_txt")     val dtTxt: String
)

data class ForecastCity(
    @SerializedName("name")     val name: String,
    @SerializedName("coord")    val coord: Coord,
    @SerializedName("country")  val country: String,
    @SerializedName("sunrise")  val sunrise: Long,
    @SerializedName("sunset")   val sunset: Long,
    @SerializedName("timezone") val timezone: Int
)

// ── Air Quality ───────────────────────────────────────────────────────────────
data class AirQualityResponse(
    @SerializedName("list") val list: List<AirQualityItem>
)

data class AirQualityItem(
    @SerializedName("main")       val main: AqiMain,
    @SerializedName("components") val components: AqiComponents,
    @SerializedName("dt")         val dt: Long
)

data class AqiMain(@SerializedName("aqi") val aqi: Int)

data class AqiComponents(
    @SerializedName("co")    val co: Double,
    @SerializedName("no2")   val no2: Double,
    @SerializedName("o3")    val o3: Double,
    @SerializedName("pm2_5") val pm2_5: Double,
    @SerializedName("pm10")  val pm10: Double
)

// ── Geocoding ─────────────────────────────────────────────────────────────────
data class GeocodingItem(
    @SerializedName("name")    val name: String,
    @SerializedName("lat")     val lat: Double,
    @SerializedName("lon")     val lon: Double,
    @SerializedName("country") val country: String,
    @SerializedName("state")   val state: String?
) {
    val displayName: String get() = buildString {
        append(name)
        state?.let { append(", $it") }
        append(", $country")
    }
}

// ════════════════════════════════════════════════════════════
//  UI state model
// ════════════════════════════════════════════════════════════

data class WeatherUiState(
    val isLoading: Boolean              = false,
    val error: String?                  = null,
    val isFromCache: Boolean            = false,
    val cityName: String                = "",
    val countryCode: String             = "",
    val currentTemp: Double             = 0.0,
    val feelsLike: Double               = 0.0,
    val tempMin: Double                 = 0.0,
    val tempMax: Double                 = 0.0,
    val humidity: Int                   = 0,
    val pressure: Int                   = 1013,
    val windSpeed: Double               = 0.0,
    val windDeg: Int                    = 0,
    val windGust: Double?               = null,
    val visibility: Int                 = 10000,
    val cloudiness: Int                 = 0,
    val weatherDescription: String      = "",
    val weatherMain: String             = "Clear",
    val weatherIcon: String             = "01d",
    val weatherId: Int                  = 800,
    val sunrise: Long                   = 0L,
    val sunset: Long                    = 0L,
    val uvIndex: Double                 = 0.0,
    val aqi: Int                        = 0,
    val aqiDescription: String          = "",
    val pm25: Double                    = 0.0,
    val precipitationChance: Double     = 0.0,
    val dewPoint: Double                = 0.0,
    val heatIndex: Double               = 0.0,
    val hourlyForecast: List<ForecastItem>  = emptyList(),
    val dailyForecast: List<DailyForecast>  = emptyList(),
    val savedCities: List<SavedCityWeather> = emptyList(),
    val isCelsius: Boolean              = true,
    val isDarkTheme: Boolean            = true,
    val themeId: Int                    = 0,
    val timezone: Int                   = 0,
    val dt: Long                        = 0L
)

data class DailyForecast(
    val date: String,
    val dayShort: String,
    val tempMin: Double,
    val tempMax: Double,
    val weatherMain: String,
    val weatherDescription: String,
    val weatherIcon: String,
    val weatherId: Int,
    val pop: Double,
    val humidity: Int,
    val windSpeed: Double
)

data class FavoriteCity(
    val name: String,
    val country: String,
    val lat: Double,
    val lon: Double
)

data class SavedCityWeather(
    val city: FavoriteCity,
    val temp: Double = 0.0,
    val condition: String = "",
    val icon: String = "01d",
    val weatherId: Int = 800,
    val localTime: String = ""
)

// ════════════════════════════════════════════════════════════
//  Pure helper functions (no extensions on primitives to avoid conflicts)
// ════════════════════════════════════════════════════════════

fun windDirection(deg: Int): String = when {
    deg <= 22 || deg > 337 -> "N"
    deg in 23..67           -> "NE"
    deg in 68..112          -> "E"
    deg in 113..157         -> "SE"
    deg in 158..202         -> "S"
    deg in 203..247         -> "SW"
    deg in 248..292         -> "W"
    else                    -> "NW"
}

fun beaufortLabel(speedMs: Double): String = when {
    speedMs < 0.5  -> "Calm"
    speedMs < 1.6  -> "Light Air"
    speedMs < 3.4  -> "Light Breeze"
    speedMs < 5.5  -> "Gentle Breeze"
    speedMs < 8.0  -> "Moderate"
    speedMs < 10.8 -> "Fresh Breeze"
    speedMs < 13.9 -> "Strong Breeze"
    speedMs < 17.2 -> "Near Gale"
    else           -> "Gale+"
}

fun aqiLabel(aqi: Int): String = when (aqi) {
    1 -> "Good"; 2 -> "Fair"; 3 -> "Moderate"; 4 -> "Poor"; 5 -> "Very Poor"
    else -> "—"
}

fun dewPoint(tempC: Double, humidity: Int): Double {
    val a = 17.27; val b = 237.7
    val gamma = a * tempC / (b + tempC) + ln(humidity / 100.0)
    return b * gamma / (a - gamma)
}

fun heatIndex(tempC: Double, humidity: Int): Double {
    if (tempC < 27 || humidity < 40) return tempC
    val t = tempC; val h = humidity.toDouble()
    return (-8.78469475556 + 1.61139411 * t + 2.33854883889 * h
            - 0.14611605 * t * h - 0.012308094 * t * t
            - 0.0164248277778 * h * h + 0.002211732 * t * t * h
            + 0.00072546 * t * h * h - 0.000003582 * t * t * h * h)
}
