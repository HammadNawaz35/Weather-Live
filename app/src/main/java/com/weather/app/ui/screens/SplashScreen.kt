package com.weather.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) { delay(1800); onDone() }

    val inf = rememberInfiniteTransition(label = "splash")
    val sunScale by inf.animateFloat(0.92f, 1.08f,
        infiniteRepeatable(tween(1100), repeatMode = RepeatMode.Reverse), label = "ss")
    val cloudX by inf.animateFloat(-8f, 8f,
        infiniteRepeatable(tween(1500), repeatMode = RepeatMode.Reverse), label = "sc")

    Box(Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(Color(0xFF0D1B2A), Color(0xFF1565C0), Color(0xFF42A5F5)))
    ), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(120.dp), Alignment.Center) {
                Icon(Icons.Default.WbSunny, null, tint = Color(0xFFFFD740),
                    modifier = Modifier.size(88.dp).scale(sunScale))
                Icon(Icons.Default.Cloud, null, tint = Color.White,
                    modifier = Modifier.size(58.dp).offset(x = cloudX.dp, y = 18.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("Weather", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Light, letterSpacing = 3.sp)
            Text("LIVE FORECAST", color = Color(0xCCFFFFFF), fontSize = 12.sp,
                fontWeight = FontWeight.Medium, letterSpacing = 4.sp)
        }
    }
}