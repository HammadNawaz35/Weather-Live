package com.weather.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.weather.app.data.model.DailyForecast
import com.weather.app.ui.theme.LocalWeatherTheme
import com.weather.app.ui.theme.WColors
import com.weather.app.ui.theme.WeatherThemeData
import com.weather.app.viewmodel.displayTemp
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

private val todayShort: String by lazy { SimpleDateFormat("EEE", Locale.getDefault()).format(Date()) }

@Composable
fun DailySection(items: List<DailyForecast>, isCelsius: Boolean, modifier: Modifier = Modifier) {
    val theme = LocalWeatherTheme.current
    
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(theme.surface.copy(alpha = 0.8f))
            .border(0.8.dp, theme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text("7-Day Forecast", color = theme.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        items.forEachIndexed { idx, item ->
            val isToday = idx == 0 || item.dayShort == todayShort || item.dayShort.equals("Today", ignoreCase = true)
            
            Box(
                modifier = if (isToday) {
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.primary.copy(alpha = 0.15f))
                        .border(1.dp, theme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                } else {
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                }
            ) {
                DailyRow(item, isCelsius, theme, isToday)
            }

            if (idx < items.lastIndex && !isToday && idx != 0)
                HorizontalDivider(Modifier.padding(vertical = 8.dp), 0.5.dp, theme.onSurface.copy(alpha = 0.1f))
            else if (isToday)
                Spacer(Modifier.height(8.dp))
        }
        if (items.size >= 3) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("Temp trend", color = theme.textSecondary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LegendDot(Color(0xFFFFB300), "High", theme)
                    LegendDot(Color(0xFF81D4FA), "Low", theme)
                }
            }
            Spacer(Modifier.height(6.dp))
            TempChart(items, isCelsius, theme, Modifier.fillMaxWidth().height(88.dp))
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String, theme: WeatherThemeData) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, color = theme.textMuted, fontSize = 11.sp)
    }
}

@Composable
private fun DailyRow(item: DailyForecast, isCelsius: Boolean, theme: WeatherThemeData, isToday: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (item.dayShort == todayShort || item.dayShort.equals("Today", ignoreCase = true)) "Today" else item.dayShort,
            color = if (isToday) theme.primary else theme.textPrimary, 
            fontSize = 15.sp, 
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.width(60.dp)
        )
        AsyncImage(
            "https://openweathermap.org/img/wn/${item.weatherIcon}.png",
            item.weatherDescription, Modifier.size(34.dp), contentScale = ContentScale.Fit,
            colorFilter = if (isToday) ColorFilter.tint(theme.primary, BlendMode.SrcAtop) else (if (theme.isDark) null else ColorFilter.tint(theme.textPrimary, BlendMode.SrcAtop))
        )
        Text(item.weatherDescription, 
            color = if (isToday) theme.textPrimary else theme.textSecondary, 
            fontSize = 12.sp,
            maxLines = 1, modifier = Modifier.weight(1f).padding(horizontal = 6.dp))
        if (item.pop > 5)
            Text("${item.pop.roundToInt()}%", color = Color(0xFF81D4FA), fontSize = 12.sp,
                modifier = Modifier.width(36.dp))
        else Spacer(Modifier.width(36.dp))
        Row(Modifier.width(90.dp), horizontalArrangement = Arrangement.End) {
            Text(displayTemp(item.tempMin, isCelsius), color = if (isToday) theme.textPrimary.copy(alpha = 0.8f) else theme.textSecondary, fontSize = 13.sp)
            Text("  ", color = Color.Transparent)
            Text(displayTemp(item.tempMax, isCelsius), color = if (isToday) theme.primary else theme.textPrimary,
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TempChart(items: List<DailyForecast>, isCelsius: Boolean, theme: WeatherThemeData, modifier: Modifier) {
    val anim by animateFloatAsState(1f, tween(1400, easing = FastOutSlowInEasing), label = "chart")
    Canvas(modifier) {
        val w = size.width; val h = size.height; val n = items.size
        if (n < 2) return@Canvas
        val maxT = items.map { if (isCelsius) it.tempMax else it.tempMax * 9/5 + 32 }
        val minT = items.map { if (isCelsius) it.tempMin else it.tempMin * 9/5 + 32 }
        val lo = (minT + maxT).minOrNull()!! - 1.0
        val hi = (minT + maxT).maxOrNull()!! + 1.0
        val range = (hi - lo).coerceAtLeast(1.0)
        val step = w / (n - 1).toFloat()
        fun yf(t: Double) = (h * (1.0 - (t - lo) / range)).toFloat()

        fun smooth(temps: List<Double>, count: Int): Path {
            val path = Path()
            temps.take(count).forEachIndexed { i, t ->
                val x = i * step; val y = yf(t)
                if (i == 0) path.moveTo(x, y)
                else {
                    val px = (i-1)*step; val py = yf(temps[i-1])
                    path.cubicTo(px + step/2, py, x - step/2, y, x, y)
                }
            }
            return path
        }

        val drawn = (n * anim).toInt().coerceIn(2, n)
        drawPath(smooth(maxT, drawn), Color(0xFFFFB300), style = Stroke(2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(smooth(minT, drawn), Color(0xFF81D4FA), style = Stroke(2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        items.take(drawn).forEachIndexed { i, item ->
            val x = i * step
            drawCircle(Color(0xFFFFB300), 4.5f, Offset(x, yf(if (isCelsius) item.tempMax else item.tempMax*9/5+32)))
            drawCircle(Color(0xFF81D4FA), 4.5f, Offset(x, yf(if (isCelsius) item.tempMin else item.tempMin*9/5+32)))
        }
    }
}
