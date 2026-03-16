package com.weather.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weather.app.data.model.windDirection
import com.weather.app.data.model.beaufortLabel
import com.weather.app.data.model.aqiLabel
import com.weather.app.ui.theme.LocalWeatherTheme
import com.weather.app.ui.theme.WColors
import com.weather.app.ui.theme.WeatherThemeData
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

// ════════════════════════════════════════════════════════════
//  Shared themed glossy card container
// ════════════════════════════════════════════════════════════
@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val theme = LocalWeatherTheme.current
    
    // Glossy effect with layered gradients
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(theme.surface.copy(alpha = 0.4f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
    ) {
        // Top highlight for glossy look
        Box(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
        )
        
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
private fun CardLabel(icon: ImageVector, text: String, theme: WeatherThemeData) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = theme.textSecondary.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(text.uppercase(), color = theme.textSecondary.copy(alpha = 0.8f), fontSize = 10.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

// ════════════════════════════════════════════════════════════
//  1. Wind
// ════════════════════════════════════════════════════════════
@Composable
fun WindCard(speedMs: Double, deg: Int, gust: Double?, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    val compassAnim by animateFloatAsState(deg.toFloat(), tween(900, easing = FastOutSlowInEasing), label = "comp")
    GlassCard(modifier) {
        CardLabel(Icons.Default.Air, "Wind", theme)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("${(speedMs * 3.6).roundToInt()} km/h",
                    color = theme.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Light)
                Text("${windDirection(deg)}  ·  ${beaufortLabel(speedMs)}",
                    color = theme.textSecondary, fontSize = 12.sp)
                gust?.let {
                    Text("Gust ${(it * 3.6).roundToInt()} km/h",
                        color = theme.textMuted, fontSize = 12.sp)
                }
            }
            Box(Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(theme.onSurface.copy(alpha = 0.1f), style = Stroke(1.5f))
                    for (i in 0 until 8) {
                        val a = i * 45f * PI.toFloat() / 180f
                        val outer = size.minDimension / 2f
                        val inner = outer - if (i % 2 == 0) 8f else 4f
                        drawLine(theme.onSurface.copy(alpha = 0.2f), Offset(center.x + cos(a)*inner, center.y + sin(a)*inner),
                            Offset(center.x + cos(a)*outer, center.y + sin(a)*outer), 1.2f)
                    }
                }
                Icon(Icons.Default.Navigation, null, tint = theme.primary,
                    modifier = Modifier.size(26.dp).rotate(compassAnim))
            }
        }
    }
}

// ════════════════════════════════════════════════════════════
//  2. Precipitation
// ════════════════════════════════════════════════════════════
@Composable
fun PrecipCard(chance: Double, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    val prog by animateFloatAsState((chance / 100.0).toFloat().coerceIn(0f, 1f), tween(1100), label = "prec")
    GlassCard(modifier) {
        CardLabel(Icons.Default.Umbrella, "Precipitation", theme)
        Spacer(Modifier.height(10.dp))
        Text("${chance.roundToInt()}%", color = theme.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.Light)
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator({ prog },
            Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = theme.primary, trackColor = theme.onSurface.copy(alpha = 0.05f))
        Spacer(Modifier.height(6.dp))
        Text(when {
            chance < 20 -> "Unlikely to rain"
            chance < 50 -> "Possible showers"
            chance < 80 -> "Likely rain"
            else        -> "Heavy rain expected"
        }, color = theme.textSecondary, fontSize = 12.sp)
    }
}

// ════════════════════════════════════════════════════════════
//  3. Humidity
// ════════════════════════════════════════════════════════════
@Composable
fun HumidityCard(humidity: Int, dewPoint: Double, isCelsius: Boolean, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    val prog by animateFloatAsState(humidity / 100f, tween(1000), label = "hum")
    val dp = if (isCelsius) "${dewPoint.roundToInt()}°C" else "${(dewPoint * 9/5 + 32).roundToInt()}°F"
    GlassCard(modifier) {
        CardLabel(Icons.Default.WaterDrop, "Humidity", theme)
        Spacer(Modifier.height(10.dp))
        Text("$humidity%", color = theme.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.Light)
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator({ prog },
            Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = theme.primary, trackColor = theme.onSurface.copy(alpha = 0.05f))
        Spacer(Modifier.height(6.dp))
        Text("Dew $dp  ·  ${when { humidity < 30 -> "Very Dry"; humidity < 45 -> "Dry"; humidity < 60 -> "Comfortable"; humidity < 75 -> "Humid"; else -> "Very Humid" }}",
            color = theme.textSecondary, fontSize = 12.sp)
    }
}

// ════════════════════════════════════════════════════════════
//  4. Visibility
// ════════════════════════════════════════════════════════════
@Composable
fun VisibilityCard(visM: Int, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    val km = visM / 1000f
    GlassCard(modifier) {
        CardLabel(Icons.Default.Visibility, "Visibility", theme)
        Spacer(Modifier.height(10.dp))
        Text("${"%.1f".format(km)} km", color = theme.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Light)
        Spacer(Modifier.height(6.dp))
        Text(when { km >= 10 -> "Crystal clear"; km >= 5 -> "Good"; km >= 2 -> "Moderate haze"; else -> "Poor — foggy" },
            color = theme.textSecondary, fontSize = 13.sp)
    }
}

// ════════════════════════════════════════════════════════════
//  5. Air Quality
// ════════════════════════════════════════════════════════════
@Composable
fun AirQualityCard(aqi: Int, pm25: Double, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    val col  = WColors.aqi(aqi)
    val prog by animateFloatAsState(((aqi - 1) / 4f).coerceIn(0f, 1f), tween(1100), label = "aqip")
    GlassCard(modifier) {
        CardLabel(Icons.Default.Spa, "Air Quality", theme)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(aqiLabel(aqi), color = col, fontSize = 26.sp, fontWeight = FontWeight.Normal)
            Spacer(Modifier.width(8.dp))
            Text("AQI $aqi", color = theme.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(bottom = 3.dp))
        }
        if (pm25 > 0) Text("PM₂.₅ ${"%.1f".format(pm25)} µg/m³", color = theme.textMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(
            Brush.horizontalGradient(listOf(Color(0xFF4CAF50), Color(0xFFFFEB3B), Color(0xFFFF9800), Color(0xFFF44336), Color(0xFF9C27B0)))
        )) {
            Box(Modifier.fillMaxHeight().width(12.dp)
                .offset(x = (prog * 0.92f * 300f).dp.coerceAtLeast(0.dp))
                .clip(CircleShape).background(Color.White).border(1.dp, Color.Gray.copy(0.3f), CircleShape))
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            listOf("Good","Moderate","Very Poor").forEach { Text(it, color = theme.textMuted, fontSize = 10.sp) }
        }
    }
}

// ════════════════════════════════════════════════════════════
//  6. UV Index
// ════════════════════════════════════════════════════════════
@Composable
fun UVCard(uv: Double, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    val col   = WColors.uv(uv)
    val label = when { uv < 3 -> "Low"; uv < 6 -> "Moderate"; uv < 8 -> "High"; uv < 11 -> "Very High"; else -> "Extreme" }
    val prot  = when { uv < 3 -> "Safe"; uv < 6 -> "SPF 30+"; uv < 8 -> "Seek shade"; else -> "Stay inside" }
    val marker by animateFloatAsState((uv / 11.0).toFloat().coerceIn(0f, 1f), tween(900), label = "uvm")
    GlassCard(modifier) {
        CardLabel(Icons.Default.WbSunny, "UV Index", theme)
        Spacer(Modifier.height(10.dp))
        Text("${uv.roundToInt()} — $label", color = col, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(prot, color = theme.textSecondary, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(
            Brush.horizontalGradient(listOf(Color(0xFF66BB6A), Color(0xFFFFEE58), Color(0xFFFF9800), Color(0xFFEF5350), Color(0xFFAB47BC)))
        )) {
            Box(Modifier.fillMaxHeight().width(4.dp)
                .offset(x = (marker * 0.95f * 300f).dp.coerceAtLeast(0.dp))
                .clip(RoundedCornerShape(2.dp)).background(Color.White).border(0.5.dp, Color.Gray.copy(0.3f), RoundedCornerShape(2.dp)))
        }
    }
}

// ════════════════════════════════════════════════════════════
//  7. Sunrise / Sunset
// ════════════════════════════════════════════════════════════
@Composable
fun SunriseSunsetCard(sunrise: Long, sunset: Long, dt: Long, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    val fmt  = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val rise = fmt.format(Date(sunrise * 1000))
    val set  = fmt.format(Date(sunset  * 1000))
    
    // Safety check for division by zero (dt, sunrise, sunset are 0 on startup)
    val raw = remember(sunrise, sunset, dt) {
        if (sunset > sunrise) ((dt - sunrise).toFloat() / (sunset - sunrise)).coerceIn(0f, 1f)
        else 0f
    }
    val prog by animateFloatAsState(raw, tween(1200), label = "sun")

    GlassCard(modifier) {
        CardLabel(Icons.Default.WbTwilight, "Sun Cycle", theme)
        Spacer(Modifier.height(12.dp))
        Canvas(Modifier.fillMaxWidth().height(60.dp)) {
            val w = size.width; val h = size.height
            val arcPath = Path().apply { moveTo(0f, h); cubicTo(w*.2f,0f, w*.8f,0f, w,h) }
            drawPath(arcPath, theme.textPrimary.copy(alpha = 0.1f), style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
            drawLine(theme.textPrimary.copy(alpha = 0.05f), Offset(0f, h), Offset(w, h), 1.5f)
            val t = prog; val t1 = 1f - t
            val sx = t1*t1*t1*0f + 3*t1*t1*t*w*.2f + 3*t1*t*t*w*.8f + t*t*t*w
            val sy = t1*t1*t1*h  + 3*t1*t1*t*0f   + 3*t1*t*t*0f    + t*t*t*h
            drawCircle(theme.primary.copy(alpha = 0.4f), 16f, Offset(sx, sy))
            drawCircle(theme.primary, 7f,  Offset(sx, sy))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(rise, color = theme.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text("Sunrise", color = theme.textSecondary, fontSize = 11.sp)
            }
            val secs = (sunset - sunrise).absoluteValue; val hr = secs / 3600; val min = (secs % 3600) / 60
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${hr}h ${min}m", color = theme.textPrimary, fontSize = 12.sp)
                Text("Daylight", color = theme.textSecondary, fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(set, color = theme.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text("Sunset", color = theme.textSecondary, fontSize = 11.sp)
            }
        }
    }
}

// ════════════════════════════════════════════════════════════
//  8. Feels Like / Heat Index
// ════════════════════════════════════════════════════════════
@Composable
fun FeelsLikeCard(feelsLike: Double, heatIdx: Double, isCelsius: Boolean, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    val fl  = if (isCelsius) feelsLike else feelsLike * 9/5 + 32
    val hi  = if (isCelsius) heatIdx   else heatIdx   * 9/5 + 32
    val u   = if (isCelsius) "°C" else "°F"
    
    GlassCard(modifier) {
        CardLabel(Icons.Default.Thermostat, "Feels Like", theme)
        Spacer(Modifier.height(10.dp))
        Text("${fl.roundToInt()}$u", color = theme.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.Light)
        if (heatIdx > feelsLike + 1)
            Text("Heat index ${hi.roundToInt()}$u", color = theme.textSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Text(when {
            feelsLike < 0  -> "Freezing"
            feelsLike < 10 -> "Cold"
            feelsLike < 20 -> "Comfortable"
            feelsLike < 28 -> "Warm"
            feelsLike < 35 -> "Hot"
            else           -> "Extreme"
        }, color = theme.textSecondary, fontSize = 13.sp)
    }
}

// ════════════════════════════════════════════════════════════
//  9. Cloudiness
// ════════════════════════════════════════════════════════════
@Composable
fun CloudinessCard(clouds: Int, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    val prog by animateFloatAsState(clouds / 100f, tween(900), label = "cloud")
    GlassCard(modifier) {
        CardLabel(Icons.Default.Cloud, "Cloud Cover", theme)
        Spacer(Modifier.height(10.dp))
        Text("$clouds%", color = theme.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.Light)
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator({ prog },
            Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = theme.primary, trackColor = theme.onSurface.copy(alpha = 0.05f))
        Spacer(Modifier.height(6.dp))
        Text(when { clouds < 10 -> "Clear"; clouds < 30 -> "Mostly clear"; clouds < 60 -> "Partly cloudy"; clouds < 90 -> "Mostly cloudy"; else -> "Overcast" },
            color = theme.textSecondary, fontSize = 12.sp)
    }
}

// ════════════════════════════════════════════════════════════
//  10. Pressure
// ════════════════════════════════════════════════════════════
@Composable
fun PressureCard(pressure: Int, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    GlassCard(modifier) {
        CardLabel(Icons.Default.Speed, "Pressure", theme)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$pressure", color = theme.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.Light)
            Text(" hPa", color = theme.textSecondary, fontSize = 14.sp, modifier = Modifier.padding(bottom = 3.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(when {
            pressure > 1020 -> "High pressure"
            pressure < 1000 -> "Low pressure"
            else            -> "Normal"
        }, color = theme.textSecondary, fontSize = 12.sp)
    }
}
