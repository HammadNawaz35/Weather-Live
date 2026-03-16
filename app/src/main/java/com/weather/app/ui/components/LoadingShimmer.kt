package com.weather.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
private fun shimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    return Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.1f),
            Color.White.copy(alpha = 0.3f),
            Color.White.copy(alpha = 0.1f),
        ),
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )
}

@Composable
fun LoadingSkeleton() {
    val brush = shimmerBrush()
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .statusBarsPadding()
    ) {
        // TopBar Shim
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                ShimBox(brush, Modifier.size(140.dp, 28.dp))
                Spacer(Modifier.height(4.dp))
                ShimBox(brush, Modifier.size(60.dp, 16.dp))
            }
            repeat(4) {
                Spacer(Modifier.width(8.dp))
                ShimBox(brush, Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)))
            }
        }

        Spacer(Modifier.height(20.dp))

        // MainTemp Shim
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(40.dp))
            ShimBox(brush, Modifier.size(180.dp, 100.dp))
            Spacer(Modifier.height(12.dp))
            ShimBox(brush, Modifier.size(200.dp, 20.dp))
            Spacer(Modifier.height(8.dp))
            ShimBox(brush, Modifier.size(140.dp, 24.dp))
            Spacer(Modifier.height(8.dp))
            ShimBox(brush, Modifier.size(160.dp, 18.dp))
            Spacer(Modifier.height(4.dp))
            ShimBox(brush, Modifier.size(120.dp, 16.dp))
        }

        Spacer(Modifier.height(40.dp))

        // Hourly Forecast Shim
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(5) {
                ShimBox(brush, Modifier.size(70.dp, 120.dp))
            }
        }

        Spacer(Modifier.height(30.dp))

        // Metric Grid Shim (Partial)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ShimBox(brush, Modifier.weight(1f).height(120.dp))
            ShimBox(brush, Modifier.weight(1f).height(120.dp))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ShimBox(brush, Modifier.weight(1f).height(120.dp))
            ShimBox(brush, Modifier.weight(1f).height(120.dp))
        }
        
        Spacer(Modifier.height(16.dp))
        // Daily Forecast Shim
        repeat(3) {
            ShimBox(brush, Modifier.fillMaxWidth().height(50.dp))
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ShimBox(brush: Brush, modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(16.dp)).background(brush))
}
