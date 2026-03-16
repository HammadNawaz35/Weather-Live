package com.weather.app.ui.components

import android.annotation.SuppressLint
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlin.math.*
import kotlin.random.Random

@Composable
fun WeatherBackground(
    weatherId: Int, 
    isNight: Boolean, 
    modifier: Modifier = Modifier,
    scrollOffset: Int = 0 // Parallax support
) {
    val wallpaperUrl = remember(weatherId, isNight) {
        when {
            isNight -> "https://images.unsplash.com/photo-1534796636912-3b95b3ab5986?q=90&w=2560&auto=format&fit=crop"
            weatherId in 200..232 || weatherId in 300..531 -> "https://images.unsplash.com/photo-1428592953211-077101b2021b?q=90&w=2560&auto=format&fit=crop"
            weatherId in 600..622 -> "https://images.unsplash.com/photo-1483921020237-2ff51e8e4b22?q=90&w=2560&auto=format&fit=crop"
            weatherId in 700..781 -> "https://images.unsplash.com/photo-1485236715598-c8879a6b5a8a?q=90&w=2560&auto=format&fit=crop"
            else -> "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?q=90&w=2560&auto=format&fit=crop"
        }
    }

    // Parallax effect: background moves at 30% of scroll speed
    val parallaxOffset = (scrollOffset * 0.3f).toInt()

    Box(modifier = modifier) {
        Crossfade(targetState = wallpaperUrl, label = "wallpaper", animationSpec = tween(1500)) { url ->
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, -parallaxOffset) }
                    .scale(1.2f), // Scale up slightly to prevent white edges during parallax
                contentScale = ContentScale.Crop
            )
        }

        // Animations also get slightly shifted for depth
        Box(Modifier.offset { IntOffset(0, -(scrollOffset * 0.1f).toInt()) }) {
            WeatherAnimations(weatherId, isNight)
        }
    }
}

// Extension to scale modifier for parallax overflow safety
fun Modifier.scale(scale: Float) = graphicsLayer(scaleX = scale, scaleY = scale)

@Composable
fun WeatherAnimations(weatherId: Int, isNight: Boolean, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        when {
            weatherId in 200..232        -> ThunderstormAnim()
            weatherId in 300..321        -> RainAnim(heavy = false)
            weatherId in 500..501        -> RainAnim(heavy = false)
            weatherId in 502..531        -> RainAnim(heavy = true)
            weatherId in 600..622        -> SnowAnim()
            weatherId in 700..781        -> FogAnim()
            weatherId == 800 && !isNight -> SunnyAnim()
            weatherId == 800 && isNight  -> NightAnim()
            weatherId == 801             -> PartlyCloudyAnim(isNight)
            weatherId in 802..804        -> CloudyAnim(isNight)
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun MovingCloud(startXPercent: Float, top: Int, scale: Float, alpha: Float, duration: Int) {
    val inf = rememberInfiniteTransition(label = "CloudTransition")
    val progress by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = LinearEasing)
        ),
        label = "CloudProgress"
    )
    
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthVal = maxWidth.value
        val startXVal = widthVal * startXPercent
        val xOffsetVal = ((startXVal + progress * widthVal * 1.5f) % (widthVal * 1.8f)) - (widthVal * 0.4f)
        
        AsyncImage(
            model = "https://openweathermap.org/img/wn/04d@4x.png",
            contentDescription = null,
            modifier = Modifier
                .size((68 * scale).dp)
                .offset(x = xOffsetVal.dp, y = (top - 50).dp)
                .alpha(alpha),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(Color.White, BlendMode.SrcAtop)
        )
    }
}

private class RainDrop(val xFrac: Float, val yOffset: Float, val speed: Float, val len: Float, val alpha: Float)

@Composable
private fun RainAnim(heavy: Boolean) {
    val drops = remember(heavy) {
        List(if (heavy) 180 else 100) {
            RainDrop(
                xFrac = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speed = Random.nextFloat() * 0.7f + 0.5f,
                len = Random.nextFloat() * 35f + 15f,
                alpha = Random.nextFloat() * 0.45f + 0.3f
            )
        }
    }
    val inf = rememberInfiniteTransition(label = "rain")
    val progress by inf.animateFloat(
        0f, 1f, 
        infiniteRepeatable(tween(1600, easing = LinearEasing)), 
        label = "rp"
    )
    
    Canvas(Modifier.fillMaxSize()) {
        drops.forEach { d ->
            val yFrac = (d.yOffset + progress * d.speed) % 1f
            val sx = d.xFrac * size.width + yFrac * 40f
            val sy = yFrac * size.height
            drawLine(
                color = Color(0xFFA0C4FF), 
                start = Offset(sx, sy), 
                end = Offset(sx - 7f, sy + d.len),
                strokeWidth = if (heavy) 2.2f else 1.6f, 
                alpha = d.alpha
            )
        }
    }
}

private class Flake(val xFrac: Float, val yOffset: Float, val speed: Float, val r: Float, val alpha: Float, val phaseOffset: Float)

@Composable
private fun SnowAnim() {
    val flakes = remember {
        List(140) { 
            Flake(
                xFrac = Random.nextFloat(), 
                yOffset = Random.nextFloat(), 
                speed = Random.nextFloat() * 0.2f + 0.1f, 
                r = Random.nextFloat() * 8f + 4f, 
                alpha = Random.nextFloat() * 0.6f + 0.4f,
                phaseOffset = Random.nextFloat() * 2 * PI.toFloat()
            ) 
        }
    }
    val inf = rememberInfiniteTransition(label = "snow")
    val progress by inf.animateFloat(
        0f, 1f, 
        infiniteRepeatable(tween(10000, easing = LinearEasing)), 
        label = "sp"
    )
    
    Canvas(Modifier.fillMaxSize()) {
        flakes.forEach { f ->
            val yFrac = (f.yOffset + progress * f.speed) % 1f
            val phase = f.phaseOffset + progress * 15f
            val x = (f.xFrac * size.width + sin(phase) * 25f).coerceIn(0f, size.width)
            val y = yFrac * size.height
            drawCircle(Color(0x25FFFFFF), f.r * 2.8f, Offset(x, y), alpha = f.alpha * 0.2f)
            drawCircle(Color.White, f.r, Offset(x, y), alpha = f.alpha)
        }
    }
}

@Composable
private fun ThunderstormAnim() {
    RainAnim(heavy = true)
    var boltAlpha by remember { mutableFloatStateOf(0f) }
    var boltX     by remember { mutableFloatStateOf(0.5f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2500, 7000))
            boltX = Random.nextFloat() * 0.8f + 0.1f
            boltAlpha = 0.95f; delay(50); boltAlpha = 0f; delay(100)
            boltAlpha = 0.7f; delay(40); boltAlpha = 0f
        }
    }
    val a by animateFloatAsState(boltAlpha, tween(40), label = "bolt")
    if (a > 0f) Canvas(Modifier.fillMaxSize()) {
        val cx = boltX * size.width; val cy = size.height * 0.1f
        drawCircle(Brush.radialGradient(listOf(Color(0x90FFFFCC), Color.Transparent), Offset(cx, cy), 450f), 450f, Offset(cx, cy), alpha = a)
        val bolt = Path().apply {
            moveTo(cx, cy); lineTo(cx - 25f, cy + size.height * 0.3f)
            lineTo(cx + 20f, cy + size.height * 0.35f); lineTo(cx - 40f, cy + size.height * 0.65f)
            lineTo(cx + 15f, cy + size.height * 0.66f); lineTo(cx - 20f, cy + size.height * 0.88f)
        }
        drawPath(bolt, Color(0xFFFFF9C4), alpha = a, style = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun SunnyAnim() {
    val inf = rememberInfiniteTransition(label = "sun")
    val glowScale by inf.animateFloat(1f, 1.35f, infiniteRepeatable(tween(4000), repeatMode = RepeatMode.Reverse), label = "gs")
    val rot by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(45000, easing = LinearEasing)), label = "sr")

    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            drawGlowingSun(size.width * 0.85f, size.height * 0.12f, 75f, glowScale, rot)
        }
        MovingCloud(0.1f, 120, 0.7f, 0.15f, 55000)
    }
}

@Composable
private fun NightAnim() {
    val stars = remember { 
        List(650) { 
            val type = if (Random.nextFloat() < 0.12f) 1 else 0 
            Quad(Random.nextFloat(), Random.nextFloat(), Random.nextFloat(), type) 
        } 
    }
    val inf = rememberInfiniteTransition(label = "stars")
    val progress by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(4500, easing = LinearEasing)), label = "tw")
    
    Canvas(Modifier.fillMaxSize()) {
        stars.forEachIndexed { i, (x, y, b, type) ->
            val phase = i * 0.3f + progress * 2 * PI.toFloat()
            val twinkleFactor = (sin(phase) + 1f) / 2f
            
            val centerX = x * size.width
            val centerY = y * size.height
            
            if (type == 1) {
                val radius = 4.5f + b * 3.5f
                val glowRadius = (radius * 3.5f * twinkleFactor).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(centerX, centerY),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(centerX, centerY)
                )
                drawCircle(
                    color = Color.White,
                    radius = radius,
                    center = Offset(centerX, centerY),
                    alpha = 0.75f + 0.25f * twinkleFactor
                )
            } else {
                val radius = 1.2f + b * 2.0f
                drawCircle(
                    color = Color.White,
                    radius = radius,
                    center = Offset(centerX, centerY),
                    alpha = (0.35f + 0.65f * twinkleFactor) * (0.4f + 0.6f * b)
                )
            }
        }
        drawRealisticMoon(size.width * 0.85f, size.height * 0.15f, 95f)
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun PartlyCloudyAnim(isNight: Boolean) {
    val inf = rememberInfiniteTransition(label = "pc")
    val glowScale by inf.animateFloat(1f, 1.25f, infiniteRepeatable(tween(4000), repeatMode = RepeatMode.Reverse), label = "gs")

    Box(Modifier.fillMaxSize()) {
        if (isNight) {
            NightAnim()
        } else {
            Canvas(Modifier.fillMaxSize()) {
                drawGlowingSun(size.width * 0.85f, size.height * 0.12f, 65f, glowScale, 0f)
            }
        }
        MovingCloud(-0.3f, 140, 0.85f, 0.55f, 48000)
        MovingCloud(0.4f, 200, 0.65f, 0.35f, 58000)
    }
}

@Composable
private fun CloudyAnim(isNight: Boolean) {
    Box(Modifier.fillMaxSize()) {
        if (isNight) {
            NightAnim()
        }
        MovingCloud(0.0f, 100, 1.0f, 0.8f, 58000)
        MovingCloud(0.5f, 160, 1.1f, 0.6f, 68000)
        MovingCloud(0.2f, 50,  0.8f, 0.5f, 62000)
        MovingCloud(0.7f, 230, 0.9f, 0.4f, 75000)
    }
}

@Composable
private fun FogAnim() {
    val inf = rememberInfiniteTransition(label = "fog")
    val off by inf.animateFloat(-180f, 180f, infiniteRepeatable(tween(15000), repeatMode = RepeatMode.Reverse), label = "fo")
    Canvas(Modifier.fillMaxSize()) {
        for (i in 0 until 8) {
            val y = size.height * (0.05f + i * 0.13f)
            val x = off * (if (i % 2 == 0) 1.2f else -1.0f)
            drawRect(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, Color(0x60FFFFFF), Color(0x30FFFFFF), Color.Transparent),
                    x, x + size.width * 1.5f
                ),
                Offset(x - size.width * 0.2f, y), Size(size.width * 1.6f, 75f)
            )
        }
    }
}

fun DrawScope.drawGlowingSun(cx: Float, cy: Float, radius: Float, glowScale: Float, rotation: Float) {
    val center = Offset(cx, cy)
    drawCircle(
        Brush.radialGradient(
            listOf(Color(0xFFFFEE58).copy(alpha = 0.55f), Color.Transparent),
            center = center,
            radius = (radius * 5.5f * glowScale).coerceAtLeast(1f)
        ),
        radius = (radius * 5.5f * glowScale).coerceAtLeast(1f),
        center = center
    )
    rotate(rotation, center) {
        for (i in 0 until 12) {
            val angle = i * 30f * PI.toFloat() / 180f
            drawLine(
                Color(0xFFFFD740).copy(alpha = 0.8f),
                Offset(cx + cos(angle) * (radius + 18f), cy + sin(angle) * (radius + 18f)),
                Offset(cx + cos(angle) * (radius + 50f), cy + sin(angle) * (radius + 50f)),
                strokeWidth = 7f,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(
        Brush.radialGradient(
            listOf(Color(0xFFFFFDE7), Color(0xFFFFD740), Color(0xFFFFAB00)),
            center = center,
            radius = radius.coerceAtLeast(1f)
        ),
        radius = radius,
        center = center
    )
}

fun DrawScope.drawRealisticMoon(cx: Float, cy: Float, radius: Float) {
    val center = Offset(cx, cy)
    val r = radius.coerceAtLeast(1f)
    
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFB3E5FC).copy(alpha = 0.45f), Color.Transparent),
            center = center,
            radius = r * 2.8f
        ),
        radius = r * 2.8f,
        center = center
    )

    drawCircle(
        brush = Brush.radialGradient(
            0.0f to Color(0xFFF8FAFC),
            0.4f to Color(0xFFE2E8F0),
            0.7f to Color(0xFFCBD5E1),
            1.0f to Color(0xFF94A3B8),
            center = Offset(cx - r * 0.25f, cy - r * 0.25f),
            radius = r * 1.6f
        ),
        radius = r,
        center = center
    )
    
    val random = Random(123)
    repeat(16) {
        val angle = random.nextFloat() * 2 * PI.toFloat()
        val dist = random.nextFloat() * r * 0.88f
        val crX = cx + cos(angle) * dist
        val crY = cy + sin(angle) * dist
        val crR = r * (0.06f + random.nextFloat() * 0.22f)
        
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF475569).copy(alpha = 0.3f), Color.Transparent),
                center = Offset(crX, crY),
                radius = crR.coerceAtLeast(1f)
            ),
            radius = crR,
            center = Offset(crX, crY)
        )
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.2f)),
            center = center,
            radius = r
        ),
        radius = r,
        center = center
    )

    drawCircle(
        color = Color.White.copy(alpha = 0.4f),
        radius = r,
        center = center,
        style = Stroke(width = 2.5f)
    )
}

val SineEaseInOut = Easing { fraction ->
    -(cos(PI.toFloat() * fraction) - 1f) / 2f
}
