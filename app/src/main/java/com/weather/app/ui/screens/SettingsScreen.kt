package com.weather.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weather.app.R
import com.weather.app.data.model.FavoriteCity
import com.weather.app.ui.theme.LocalWeatherTheme
import com.weather.app.ui.theme.WColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    isCelsius: Boolean,
    isDark: Boolean,
    themeId: Int,
    favorites: List<FavoriteCity>,
    onTempToggle: () -> Unit,
    onThemeSelect: (Int) -> Unit,
    onRemoveFav: (FavoriteCity) -> Unit,
    onBack: () -> Unit
) {
    val theme = LocalWeatherTheme.current
    val context = LocalContext.current
    var isThemeExpanded by remember { mutableStateOf(false) }
    var showAppInfo by remember { mutableStateOf(false) }
    var showFeedbackForm by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = theme.textPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = theme.textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = theme.background
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SettingsSection("Units", theme.textPrimary) {
                SettingsRow(
                    icon = Icons.Default.Thermostat,
                    title = "Temperature Unit",
                    subtitle = if (isCelsius) "Celsius (°C)" else "Fahrenheit (°F)",
                    onClick = onTempToggle,
                    theme = theme
                )
            }

            Spacer(Modifier.height(24.dp))

            SettingsSection("Appearance", theme.textPrimary) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { isThemeExpanded = !isThemeExpanded }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Palette, null, tint = theme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Select Theme", color = theme.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(WColors.Themes.find { it.id == themeId }?.name ?: "Default", color = theme.textSecondary, fontSize = 13.sp)
                    }
                    Icon(
                        if (isThemeExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        null,
                        tint = theme.textSecondary
                    )
                }
                
                AnimatedVisibility(
                    visible = isThemeExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WColors.Themes.forEach { t ->
                            ThemeItem(
                                themeData = t,
                                isSelected = themeId == t.id,
                                onClick = { onThemeSelect(t.id) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            SettingsSection("Support & Feedback", theme.textPrimary) {
                SettingsRow(
                    icon = Icons.Default.Info,
                    title = "App Info",
                    subtitle = "",
                    onClick = { showAppInfo = true },
                    theme = theme
                )
                SettingsRow(
                    icon = Icons.Default.Email,
                    title = "Contact Us",
                    subtitle = "",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            val subject = Uri.encode("Weather App Contact")
                            data = Uri.parse("mailto:hammadnawaz35@gmail.com?subject=$subject")
                        }
                        context.startActivity(intent)
                    },
                    theme = theme
                )
                SettingsRow(
                    icon = Icons.Default.Feedback,
                    title = "Feedback & Bug Report",
                    subtitle = "",
                    onClick = { showFeedbackForm = true },
                    theme = theme
                )
            }

            if (favorites.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                SettingsSection("Manage Favorites", theme.textPrimary) {
                    favorites.forEach { city ->
                        FavoriteItem(city, theme) { onRemoveFav(city) }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "App Developed by Hammad Nawaz",
                    color = theme.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "-v1.0",
                    color = theme.textSecondary,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showAppInfo) {
        AlertDialog(
            onDismissRequest = { showAppInfo = false },
            confirmButton = { TextButton(onClick = { showAppInfo = false }) { Text("Close") } },
            containerColor = theme.surface,
            titleContentColor = theme.textPrimary,
            textContentColor = theme.textSecondary,
            text = {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_cloud_24),
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Weather Live", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = theme.textPrimary)
                    Text("Version 1.0", fontSize = 14.sp, color = theme.textSecondary)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Developed by Hammad Nawaz\nAndroid Developer",
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        color = theme.textPrimary
                    )
                }
            }
        )
    }

    if (showFeedbackForm) {
        var feedbackText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFeedbackForm = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val subject = Uri.encode("Weather App Feedback - v1.0")
                        val body = Uri.encode(feedbackText)
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:hammadnawaz35@gmail.com?subject=$subject&body=$body")
                        }
                        context.startActivity(intent)
                        showFeedbackForm = false
                    },
                    enabled = feedbackText.isNotBlank()
                ) { Text("Send") }
            },
            dismissButton = { TextButton(onClick = { showFeedbackForm = false }) { Text("Cancel") } },
            containerColor = theme.surface,
            title = { Text("Send Feedback", color = theme.textPrimary) },
            text = {
                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    placeholder = { Text("Describe your feedback or bug...") },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = theme.textPrimary,
                        unfocusedTextColor = theme.textPrimary,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
            }
        )
    }
}

@Composable
private fun SettingsSection(title: String, textColor: Color, content: @Composable () -> Unit) {
    Column {
        Text(title, color = textColor, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp))
        Spacer(Modifier.height(12.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Column(Modifier.padding(4.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit, theme: com.weather.app.ui.theme.WeatherThemeData) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(theme.primary.copy(alpha = 0.15f), CircleShape),
            Alignment.Center
        ) {
            Icon(icon, null, tint = theme.primary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = theme.textSecondary, fontSize = 12.sp)
            }
        }
        Icon(Icons.Default.ChevronRight, null, tint = theme.textSecondary.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ThemeItem(
    themeData: com.weather.app.ui.theme.WeatherThemeData,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(themeData.background)
                .border(2.dp, if (isSelected) themeData.primary else Color.White.copy(alpha = 0.1f), CircleShape),
            Alignment.Center
        ) {
            if (isSelected) Icon(Icons.Default.Check, null, tint = themeData.primary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(themeData.name, color = if (isSelected) themeData.primary else Color.Gray, fontSize = 10.sp)
    }
}

@Composable
private fun FavoriteItem(city: FavoriteCity, theme: com.weather.app.ui.theme.WeatherThemeData, onRemove: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.LocationOn, null, tint = theme.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text("${city.name}, ${city.country}", color = theme.textPrimary, modifier = Modifier.weight(1f), fontSize = 14.sp)
        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Delete, null, tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
        }
    }
}
