package com.weather.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.weather.app.data.local.SearchHistoryEntity
import com.weather.app.data.model.FavoriteCity
import com.weather.app.data.model.GeocodingItem
import com.weather.app.data.model.SavedCityWeather
import com.weather.app.ui.theme.LocalWeatherTheme
import com.weather.app.ui.theme.WColors
import com.weather.app.ui.theme.gradientForWeather
import com.weather.app.viewmodel.displayTemp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CityManagementScreen(
    query: String,
    results: List<GeocodingItem>,
    savedCities: List<SavedCityWeather>,
    history: List<SearchHistoryEntity>,
    isSearching: Boolean,
    isCelsius: Boolean,
    themeId: Int,
    onQuery: (String) -> Unit,
    onSelect: (GeocodingItem) -> Unit,
    onFavSelect: (FavoriteCity) -> Unit,
    onHistorySelect: (String) -> Unit,
    onHistoryRemove: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    val kb = LocalSoftwareKeyboardController.current
    val theme = LocalWeatherTheme.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
            }
            Text(
                "Manage Cities",
                color = theme.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { /* More options */ }) {
                Icon(Icons.Default.MoreVert, contentDescription = "More", tint = theme.textPrimary)
            }
        }

        // Search Bar
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search city...", color = theme.textSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = theme.textSecondary) },
            trailingIcon = {
                if (isSearching) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = theme.primary)
                } else if (query.isNotEmpty()) {
                    IconButton(onClick = { onQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = null, tint = theme.textSecondary)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = theme.surface.copy(alpha = 0.5f),
                unfocusedContainerColor = theme.surface.copy(alpha = 0.3f),
                focusedBorderColor = theme.primary.copy(alpha = 0.5f),
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = theme.textPrimary,
                unfocusedTextColor = theme.textPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { kb?.hide() })
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Results
            if (results.isNotEmpty()) {
                item { SectionTitle("Search Results", theme.textSecondary) }
                items(results) { city ->
                    SearchResultItem(city, theme) { onSelect(city) }
                }
            }

            // Recent Searches
            if (history.isNotEmpty() && query.isEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionTitle("Recent Searches", theme.textSecondary)
                        TextButton(onClick = onClearHistory) {
                            Text("Clear All", color = theme.primary, fontSize = 12.sp)
                        }
                    }
                }
                item {
                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        history.forEach { item ->
                            HistoryChip(item.query, theme, onRemove = { onHistoryRemove(item.query) }) {
                                onHistorySelect(item.query)
                            }
                        }
                    }
                }
            }

            // Saved Cities
            if (savedCities.isNotEmpty() && query.isEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionTitle("Saved Cities", theme.textSecondary)
                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, tint = theme.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
                items(savedCities) { cityWeather ->
                    SavedCityCard(cityWeather, isCelsius, themeId, theme) { onFavSelect(cityWeather.city) }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String, color: Color) {
    Text(
        text = text.uppercase(),
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
fun SearchResultItem(city: GeocodingItem, theme: com.weather.app.ui.theme.WeatherThemeData, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(theme.surface.copy(alpha = 0.6f))
            .border(1.dp, theme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.LocationOn, contentDescription = null, tint = theme.primary)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(city.name, color = theme.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text("${city.state ?: ""}, ${city.country}", color = theme.textSecondary, fontSize = 13.sp)
        }
    }
}

@Composable
fun HistoryChip(text: String, theme: com.weather.app.ui.theme.WeatherThemeData, onRemove: () -> Unit, onClick: () -> Unit) {
    Surface(
        color = theme.surface.copy(alpha = 0.4f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .padding(vertical = 4.dp)
            .border(1.dp, theme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, color = theme.textPrimary, fontSize = 14.sp)
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Default.Close,
                contentDescription = null,
                tint = theme.textSecondary,
                modifier = Modifier.size(14.dp).clickable { onRemove() }
            )
        }
    }
}

@Composable
fun SavedCityCard(cityWeather: SavedCityWeather, isCelsius: Boolean, themeId: Int, theme: com.weather.app.ui.theme.WeatherThemeData, onClick: () -> Unit) {
    val weatherColors = gradientForWeather(cityWeather.weatherId, false, themeId)
    val glossyBrush = Brush.verticalGradient(
        colors = listOf(
            weatherColors.first().copy(alpha = 0.5f),
            weatherColors.last().copy(alpha = 0.2f)
        )
    )
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(glossyBrush)
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Text(cityWeather.city.country, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(cityWeather.city.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(cityWeather.condition, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
        }
        
        Row(modifier = Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = "https://openweathermap.org/img/wn/${cityWeather.icon}@2x.png",
                contentDescription = null,
                modifier = Modifier.size(50.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                displayTemp(cityWeather.temp, isCelsius),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Light
            )
        }
    }
}
