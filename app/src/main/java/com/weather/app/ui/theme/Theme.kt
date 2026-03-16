package com.weather.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class WeatherThemeData(
    val id: Int,
    val name: String,
    val primary: Color,
    val background: Color,
    val surface: Color,
    val onSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val isDark: Boolean = true
)

object WColors {
    val Glass       = Color(0x1AFFFFFF)
    val GlassBorder = Color(0x33FFFFFF)
    val TextPri     = Color(0xFFFFFFFF)
    val TextSec     = Color(0xCCFFFFFF)
    val TextMut     = Color(0x88FFFFFF)

    val SunnyDay    = listOf(Color(0xFF1565C0), Color(0xFF1E88E5), Color(0xFF42A5F5))
    val PartlyCloudy= listOf(Color(0xFF1976D2), Color(0xFF546E7A))
    val CloudyDay   = listOf(Color(0xFF37474F), Color(0xFF607D8B), Color(0xFFB0BEC5))
    val RainyDay    = listOf(Color(0xFF0D2137), Color(0xFF1B3A5C))
    val HeavyRain   = listOf(Color(0xFF0A1929), Color(0xFF0D1E38))
    val SnowyDay    = listOf(Color(0xFF90CAF9), Color(0xFFBBDEFB), Color(0xFFE3F2FD))
    val StormDay    = listOf(Color(0xFF0A0E1A), Color(0xFF0F1520))
    val FoggyDay    = listOf(Color(0xFF546E7A), Color(0xFF78909C))
    val ClearNight  = listOf(Color(0xFF020B18), Color(0xFF071222))
    val CloudyNight = listOf(Color(0xFF0F1923), Color(0xFF1A2535))

    val Themes = listOf(
        WeatherThemeData(
            id = 0, name = "Deep Sea",
            primary = Color(0xFF4FC3F7), background = Color(0xFF0A1929),
            surface = Color(0xFF132337), onSurface = Color.White,
            textPrimary = Color.White, textSecondary = Color(0xCCFFFFFF), textMuted = Color(0x88FFFFFF)
        ),
        WeatherThemeData(
            id = 1, name = "Pure Black",
            primary = Color(0xFF4FC3F7), background = Color(0xFF000000),
            surface = Color(0xFF121212), onSurface = Color.White,
            textPrimary = Color.White, textSecondary = Color(0xCCFFFFFF), textMuted = Color(0x88FFFFFF)
        ),
        WeatherThemeData(
            id = 2, name = "Pure White",
            primary = Color(0xFF1565C0), background = Color(0xFFFFFFFF),
            surface = Color(0xFFF5F5F5), onSurface = Color.Black,
            textPrimary = Color.Black, textSecondary = Color(0xCC000000), textMuted = Color(0x88000000),
            isDark = false
        ),
        WeatherThemeData(
            id = 3, name = "Midnight",
            primary = Color(0xFFBB86FC), background = Color(0xFF121212),
            surface = Color(0xFF1E1E1E), onSurface = Color.White,
            textPrimary = Color.White, textSecondary = Color(0xCCFFFFFF), textMuted = Color(0x88FFFFFF)
        ),
        WeatherThemeData(
            id = 4, name = "Forest",
            primary = Color(0xFF81C784), background = Color(0xFF1B5E20),
            surface = Color(0xFF2E7D32), onSurface = Color.White,
            textPrimary = Color.White, textSecondary = Color(0xCCFFFFFF), textMuted = Color(0x88FFFFFF)
        ),
        WeatherThemeData(
            id = 5, name = "Sky Blue",
            primary = Color(0xFF0288D1), background = Color(0xFFE1F5FE),
            surface = Color(0xFFB3E5FC), onSurface = Color(0xFF01579B),
            textPrimary = Color(0xFF01579B), textSecondary = Color(0xCC01579B), textMuted = Color(0x8801579B),
            isDark = false
        ),
        WeatherThemeData(
            id = 6, name = "Sunset",
            primary = Color(0xFFFF7043), background = Color(0xFFFBE9E7),
            surface = Color(0xFFFFCCBC), onSurface = Color(0xFFBF360C),
            textPrimary = Color(0xFFBF360C), textSecondary = Color(0xCCBF360C), textMuted = Color(0x88BF360C),
            isDark = false
        ),
        WeatherThemeData(
            id = 7, name = "Lavender",
            primary = Color(0xFF9575CD), background = Color(0xFFF3E5F5),
            surface = Color(0xFFE1BEE7), onSurface = Color(0xFF4A148C),
            textPrimary = Color(0xFF4A148C), textSecondary = Color(0xCC4A148C), textMuted = Color(0x884A148C),
            isDark = false
        ),
        WeatherThemeData(
            id = 8, name = "Sage",
            primary = Color(0xFF81C784), background = Color(0xFFE8F5E9),
            surface = Color(0xFFC8E6C9), onSurface = Color(0xFF1B5E20),
            textPrimary = Color(0xFF1B5E20), textSecondary = Color(0xCC1B5E20), textMuted = Color(0x881B5E20),
            isDark = false
        ),
        WeatherThemeData(
            id = 9, name = "Nordic",
            primary = Color(0xFF88C0D0), background = Color(0xFF2E3440),
            surface = Color(0xFF3B4252), onSurface = Color(0xFFECEFF4),
            textPrimary = Color(0xFFECEFF4), textSecondary = Color(0xCCD8DEE9), textMuted = Color(0x88D8DEE9)
        )
    )

    fun aqi(aqi: Int): Color = when (aqi) {
        1 -> Color(0xFF4CAF50); 2 -> Color(0xFFFFEB3B)
        3 -> Color(0xFFFF9800); 4 -> Color(0xFFF44336)
        5 -> Color(0xFFAB47BC); else -> Color(0xFF9E9E9E)
    }
    fun uv(uv: Double): Color = when {
        uv < 3 -> Color(0xFF66BB6A); uv < 6 -> Color(0xFFFFEE58)
        uv < 8 -> Color(0xFFFF9800); uv < 11 -> Color(0xFFEF5350)
        else -> Color(0xFFAB47BC)
    }
}

val LocalWeatherTheme = staticCompositionLocalOf { WColors.Themes[0] }

@Composable
fun WeatherTheme(themeId: Int = 0, content: @Composable () -> Unit) {
    val theme = WColors.Themes.find { it.id == themeId } ?: WColors.Themes[0]
    val colorScheme = if (theme.isDark) {
        darkColorScheme(
            primary = theme.primary,
            background = theme.background,
            surface = theme.surface,
            onSurface = theme.onSurface,
            onBackground = theme.textPrimary
        )
    } else {
        lightColorScheme(
            primary = theme.primary,
            background = theme.background,
            surface = theme.surface,
            onSurface = theme.onSurface,
            onBackground = theme.textPrimary
        )
    }

    CompositionLocalProvider(LocalWeatherTheme provides theme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppType,
            content = content
        )
    }
}

fun gradientForWeather(id: Int, isNight: Boolean, themeId: Int = -1): List<Color> {
    if (isNight) return when {
        id == 800 -> WColors.ClearNight
        id in 200..232 -> WColors.StormDay
        id in 500..531 -> WColors.RainyDay
        else -> WColors.CloudyNight
    }
    return when {
        id in 200..232 -> WColors.StormDay
        id in 300..321 -> WColors.RainyDay
        id in 500..501 -> WColors.RainyDay
        id in 502..531 -> WColors.HeavyRain
        id in 600..622 -> WColors.SnowyDay
        id in 700..781 -> WColors.FoggyDay
        id == 800      -> WColors.SunnyDay
        id == 801      -> WColors.PartlyCloudy
        id in 802..804 -> WColors.CloudyDay
        else           -> WColors.SunnyDay
    }
}

val AppType = Typography(
    displayLarge  = TextStyle(fontWeight = FontWeight.Thin,     fontSize = 96.sp, letterSpacing = (-1.5).sp),
    displayMedium = TextStyle(fontWeight = FontWeight.Thin,     fontSize = 60.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 32.sp),
    titleLarge    = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleMedium   = TextStyle(fontWeight = FontWeight.Medium,   fontSize = 16.sp),
    bodyLarge     = TextStyle(fontWeight = FontWeight.Normal,   fontSize = 16.sp),
    bodyMedium    = TextStyle(fontWeight = FontWeight.Normal,   fontSize = 14.sp),
    labelSmall    = TextStyle(fontWeight = FontWeight.Medium,   fontSize = 11.sp, letterSpacing = 0.8.sp)
)
