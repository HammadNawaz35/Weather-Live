package com.weather.app.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.weather.app.data.model.WeatherUiState
import com.weather.app.ui.components.*
import com.weather.app.ui.theme.LocalWeatherTheme
import com.weather.app.viewmodel.displayTemp
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: WeatherUiState,
    isFavorite: Boolean,
    onRefresh: () -> Unit,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onLocation: () -> Unit,
    onFavToggle: () -> Unit,
    onTempToggle: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    
    val isScrolled by remember { derivedStateOf { scrollState.value > 20 } }

    // TTS Initialization
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        val ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Initialized
            }
        }
        tts = ttsInstance
        onDispose {
            ttsInstance.stop()
            ttsInstance.shutdown()
        }
    }

    val isNight = remember(uiState.weatherIcon) {
        uiState.weatherIcon.endsWith("n")
    }

    val localTime = remember(uiState.dt, uiState.timezone) {
        if (uiState.dt == 0L) "" else {
            val sdf = SimpleDateFormat("EEEE, MMM d • hh:mm a", Locale.getDefault())
            val offsetSeconds = uiState.timezone
            val offsetHours = offsetSeconds / 3600
            val offsetMinutes = (Math.abs(offsetSeconds) % 3600) / 60
            val sign = if (offsetSeconds >= 0) "+" else "-"
            val tzId = String.format("GMT%s%02d%02d", sign, Math.abs(offsetHours), offsetMinutes)
            sdf.timeZone = TimeZone.getTimeZone(tzId)
            sdf.format(Date(uiState.dt * 1000))
        }
    }

    PullToRefreshBox(
        isRefreshing = uiState.isLoading && uiState.cityName.isNotEmpty(),
        onRefresh    = onRefresh,
        modifier     = Modifier.fillMaxSize()
    ) {
        Box(Modifier.fillMaxSize()) {
            
            // Fixed Background
            WeatherBackground(
                weatherId = uiState.weatherId,
                isNight = isNight,
                scrollOffset = 0,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .navigationBarsPadding()
            ) {
                // Spacer for sticky TopBar
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars).height(64.dp))

                AnimatedVisibility(uiState.error != null,
                    enter = slideInVertically() + fadeIn(),
                    exit  = slideOutVertically() + fadeOut()) {
                    uiState.error?.let { ErrorBanner(it, onRefresh) }
                }

                // Wrap content in graphicsLayer for snapshotting
                Box(Modifier.drawWithContent {
                    graphicsLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(graphicsLayer)
                }) {
                    Column {
                        MainTemp(uiState, localTime, onTempToggle)
                        
                        Spacer(Modifier.height(30.dp))

                        if (uiState.hourlyForecast.isNotEmpty()) {
                            HourlyForecastSection(
                                hourlyItems = uiState.hourlyForecast,
                                dailyItems = uiState.dailyForecast,
                                isCelsius = uiState.isCelsius
                            )
                        }
                        
                        Spacer(Modifier.height(20.dp))

                        MetricGrid(uiState)
                    }
                }
                
                Spacer(Modifier.height(16.dp))

                if (uiState.dailyForecast.isNotEmpty())
                    DailySection(uiState.dailyForecast, uiState.isCelsius,
                        Modifier.padding(horizontal = 16.dp))

                Spacer(Modifier.height(12.dp))
                if (uiState.dt > 0)
                    Text(
                        "Updated ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(uiState.dt * 1000))}" +
                                if (uiState.isFromCache) " · Cached" else "",
                        color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                Spacer(Modifier.height(10.dp))
            }

            // Sticky TopBar
            TopBar(
                uiState = uiState, 
                isFav = isFavorite, 
                showTemp = isScrolled,
                onSearch = onSearch, 
                onSettings = onSettings, 
                onLocation = onLocation, 
                onFav = onFavToggle,
                onSpeak = {
                    val report = "The weather in ${uiState.cityName} is currently ${uiState.weatherDescription}. " +
                            "The temperature is ${displayTemp(uiState.currentTemp, uiState.isCelsius)}. " +
                            "High of ${displayTemp(uiState.tempMax, uiState.isCelsius)} and low of ${displayTemp(uiState.tempMin, uiState.isCelsius)}."
                    tts?.speak(report, TextToSpeech.QUEUE_FLUSH, null, null)
                },
                onShare = {
                    scope.launch {
                        val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                        shareBitmap(context, bitmap)
                    }
                },
                modifier = Modifier
                    .background(if (isScrolled) Color.Black.copy(alpha = 0.45f) else Color.Transparent)
                    .statusBarsPadding()
            )
        }
    }
}

@Composable
private fun TopBar(
    uiState: WeatherUiState, isFav: Boolean,
    showTemp: Boolean,
    onSearch: () -> Unit, onSettings: () -> Unit,
    onLocation: () -> Unit, onFav: () -> Unit,
    onSpeak: () -> Unit, onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 0.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                val displayName = if (showTemp) {
                    "${uiState.cityName} ${displayTemp(uiState.currentTemp, uiState.isCelsius)}"
                } else {
                    uiState.cityName
                }
                Text(displayName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                
                if (uiState.isFromCache && !showTemp) {
                    Spacer(Modifier.width(8.dp))
                    Text("cached", color = Color(0xAAFFFFFF), fontSize = 11.sp,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp))
                            .background(Color(0x30FFFFFF)).padding(horizontal = 5.dp, vertical = 2.dp))
                }
            }
            
            Row {
                IconButton(onLocation, modifier = Modifier.size(40.dp))  { Icon(Icons.Default.MyLocation, "GPS", tint = Color.White, modifier = Modifier.size(22.dp)) }
                IconButton(onFav, modifier = Modifier.size(40.dp))       { Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Fav", tint = if (isFav) Color(0xFFEF5350) else Color.White, modifier = Modifier.size(22.dp)) }
                IconButton(onSearch, modifier = Modifier.size(40.dp))    { Icon(Icons.Default.Search, "Search", tint = Color.White, modifier = Modifier.size(22.dp)) }
                IconButton(onSettings, modifier = Modifier.size(40.dp))  { Icon(Icons.Default.Settings, "Settings", tint = Color.White, modifier = Modifier.size(22.dp)) }
            }
        }
        
        if (!showTemp) {
            if (uiState.countryCode.isNotBlank()) {
                Text(uiState.countryCode, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
            }
            
            Spacer(Modifier.height(4.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onSpeak, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.VolumeUp, "Speak", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(4.dp))
                IconButton(onShare, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Share, "Share", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun MainTemp(uiState: WeatherUiState, localTime: String, onToggle: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(40.dp))
        TextButton(onToggle, contentPadding = PaddingValues(0.dp)) {
            Text(displayTemp(uiState.currentTemp, uiState.isCelsius),
                color = Color.White, fontSize = 92.sp, fontWeight = FontWeight.ExtraLight, letterSpacing = (-4).sp)
        }
        
        if (localTime.isNotEmpty()) {
            Text(localTime, color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
        }

        Text(uiState.weatherDescription.replaceFirstChar { it.uppercase() }, color = Color(0xEEFFFFFF), fontSize = 22.sp)
        Spacer(Modifier.height(8.dp))
        Text("H: ${displayTemp(uiState.tempMax, uiState.isCelsius)}   L: ${displayTemp(uiState.tempMin, uiState.isCelsius)}",
            color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp)
        Text("Feels like ${displayTemp(uiState.feelsLike, uiState.isCelsius)}",
            color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
    }
}

private fun shareBitmap(context: Context, bitmap: Bitmap) {
    try {
        val cachePath = File(context.cacheDir, "images")
        cachePath.mkdirs()
        val stream = FileOutputStream("$cachePath/weather_snapshot.png")
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.close()

        val imagePath = File(context.cacheDir, "images")
        val newFile = File(imagePath, "weather_snapshot.png")
        val contentUri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", newFile)

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            setDataAndType(contentUri, context.contentResolver.getType(contentUri))
            putExtra(Intent.EXTRA_STREAM, contentUri)
            type = "image/png"
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Weather"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
private fun MetricGrid(s: WeatherUiState) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            WindCard(s.windSpeed, s.windDeg, s.windGust, Modifier.weight(1f))
            PrecipCard(s.precipitationChance, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HumidityCard(s.humidity, s.dewPoint, s.isCelsius, Modifier.weight(1f))
            VisibilityCard(s.visibility, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        AirQualityCard(s.aqi, s.pm25, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            UVCard(s.uvIndex, Modifier.weight(1f))
            SunriseSunsetCard(s.sunrise, s.sunset, s.dt, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeelsLikeCard(s.feelsLike, s.heatIndex, s.isCelsius, Modifier.weight(1f))
            CloudinessCard(s.cloudiness, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        PressureCard(s.pressure, Modifier.fillMaxWidth())
    }
}

@Composable
private fun ErrorBanner(msg: String, onRetry: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp)).background(Color(0xDD1A1A1A))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(msg, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
        TextButton(onRetry, contentPadding = PaddingValues(horizontal = 8.dp)) {
            Text("Retry", color = Color(0xFF4FC3F7), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
