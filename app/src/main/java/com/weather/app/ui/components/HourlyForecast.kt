package com.weather.app.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.weather.app.data.model.DailyForecast
import com.weather.app.data.model.ForecastItem
import com.weather.app.ui.theme.LocalWeatherTheme
import com.weather.app.ui.theme.WeatherThemeData
import com.weather.app.viewmodel.displayTemp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HourlyForecastSection(
    hourlyItems: List<ForecastItem>,
    dailyItems: List<DailyForecast>,
    isCelsius: Boolean,
    modifier: Modifier = Modifier
) {
    val theme = LocalWeatherTheme.current
    
    // Top Big Card: Using theme surface color with transparency
    val mainGradient = Brush.verticalGradient(
        colors = listOf(
            theme.surface.copy(alpha = 0.9f),
            theme.surface.copy(alpha = 0.7f)
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(mainGradient)
            .border(1.dp, theme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(30.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = theme.textSecondary.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Next 5 days",
                color = theme.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            itemsIndexed(dailyItems.take(5)) { index, day ->
                DaySummaryCard(day, isCelsius, theme, index == 0)
            }
        }

        TemperatureGraphSection(hourlyItems.take(24), isCelsius, theme)
    }
}

@Composable
private fun DaySummaryCard(day: DailyForecast, isCelsius: Boolean, theme: WeatherThemeData, isHighlighted: Boolean) {
    val cardBrush = Brush.verticalGradient(
        colors = if (isHighlighted) {
            listOf(theme.primary.copy(alpha = 0.8f), theme.primary.copy(alpha = 0.6f))
        } else {
            listOf(theme.onSurface.copy(alpha = 0.05f), theme.onSurface.copy(alpha = 0.02f))
        }
    )

    Column(
        modifier = Modifier
            .width(150.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(cardBrush)
            .border(
                width = if (isHighlighted) 2.dp else 1.dp,
                color = if (isHighlighted) theme.primary else theme.onSurface.copy(alpha = 0.1f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (isHighlighted) "Today" else day.dayShort,
                    color = if (isHighlighted) Color.White else theme.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = if (isHighlighted) FontWeight.ExtraBold else FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${displayTemp(day.tempMin, isCelsius)}/${displayTemp(day.tempMax, isCelsius)}",
                    color = if (isHighlighted) Color.White else theme.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            AsyncImage(
                model = "https://openweathermap.org/img/wn/${day.weatherIcon}.png",
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                contentScale = ContentScale.Fit,
                colorFilter = if (isHighlighted) ColorFilter.tint(Color.White, BlendMode.SrcAtop) else (if (theme.isDark) null else ColorFilter.tint(theme.textPrimary, BlendMode.SrcAtop))
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = day.weatherMain,
            color = if (isHighlighted) Color.White.copy(alpha = 0.9f) else theme.textSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
private fun TemperatureGraphSection(items: List<ForecastItem>, isCelsius: Boolean, theme: WeatherThemeData) {
    val scrollState = rememberScrollState()
    val itemWidth = 80.dp
    val textMeasurer = rememberTextMeasurer()
    
    val temps = items.map { it.main.temp }
    val minTemp = temps.minOrNull() ?: 0.0
    val maxTemp = temps.maxOrNull() ?: 1.0
    val range = (maxTemp - minTemp).coerceAtLeast(2.0)
    
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val nowSec = System.currentTimeMillis() / 1000

    Column(modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState)) {
        Box(
            modifier = Modifier
                .width(itemWidth * items.size)
                .height(115.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val itemWidthPx = itemWidth.toPx()
                val topPaddingPx = 30.dp.toPx()
                val graphHeightPx = size.height - 15.dp.toPx()
                val baselineY = size.height - 2.dp.toPx()
                
                // Baseline
                drawLine(
                    color = theme.textPrimary.copy(alpha = 0.1f),
                    start = Offset(0f, baselineY),
                    end = Offset(size.width, baselineY),
                    strokeWidth = 1.dp.toPx()
                )

                val points = items.mapIndexed { index, item ->
                    val x = index * itemWidthPx + itemWidthPx / 2
                    val y = graphHeightPx - ((item.main.temp - minTemp) / range * (graphHeightPx - topPaddingPx)).toFloat()
                    Offset(x, y)
                }

                // Vertical lines
                points.forEach { point ->
                    drawLine(
                        color = theme.textPrimary.copy(alpha = 0.05f),
                        start = point,
                        end = Offset(point.x, baselineY),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (points.size > 1) {
                    val path = Path()
                    path.moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.size - 1) {
                        val p1 = points[i]
                        val p2 = points[i+1]
                        val cpX = (p1.x + p2.x) / 2
                        path.cubicTo(cpX, p1.y, cpX, p2.y, p2.x, p2.y)
                    }

                    // Fill
                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(points.last().x, baselineY)
                        lineTo(points.first().x, baselineY)
                        close()
                    }
                    drawPath(
                        fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(theme.primary.copy(0.15f), Color.Transparent),
                            startY = points.minOf { it.y },
                            endY = baselineY
                        )
                    )

                    // Curve
                    drawPath(
                        path,
                        color = theme.primary.copy(alpha = 0.8f),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                points.forEachIndexed { index, point ->
                    val item = items[index]
                    val isNow = item.dt in (nowSec - 5400)..(nowSec + 5400)
                    
                    drawCircle(
                        color = if (isNow) theme.primary else theme.textSecondary.copy(alpha = 0.5f),
                        radius = (if (isNow) 5.dp else 3.dp).toPx(),
                        center = point
                    )

                    val tempText = displayTemp(item.main.temp, isCelsius)
                    val textResult = textMeasurer.measure(
                        text = AnnotatedString(tempText),
                        style = TextStyle(
                            color = if (isNow) theme.primary else theme.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (isNow) FontWeight.ExtraBold else FontWeight.Bold
                        )
                    )
                    drawText(
                        textLayoutResult = textResult,
                        topLeft = Offset(point.x - textResult.size.width / 2, point.y - textResult.size.height - 10.dp.toPx())
                    )
                }
            }
        }

        Row(modifier = Modifier.width(itemWidth * items.size)) {
            items.forEach { item ->
                val isNow = item.dt in (nowSec - 5400)..(nowSec + 5400)
                Column(
                    modifier = Modifier.width(itemWidth),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = "https://openweathermap.org/img/wn/${item.weather.first().icon}.png",
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        contentScale = ContentScale.Fit,
                        colorFilter = if (theme.isDark) null else ColorFilter.tint(theme.textPrimary, BlendMode.SrcAtop)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.weather.first().main,
                        color = if (isNow) theme.primary else theme.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isNow) "Now" else timeFmt.format(Date(item.dt * 1000)),
                        color = if (isNow) theme.textPrimary else theme.textSecondary.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        fontWeight = if (isNow) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(24.dp))
}
