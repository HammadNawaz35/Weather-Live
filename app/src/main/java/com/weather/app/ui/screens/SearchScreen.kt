package com.weather.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weather.app.data.local.SearchHistoryEntity
import com.weather.app.data.model.FavoriteCity
import com.weather.app.data.model.GeocodingItem
import com.weather.app.ui.theme.WColors

@Composable
fun SearchScreen(
    query: String,
    results: List<GeocodingItem>,
    favorites: List<FavoriteCity>,
    history: List<SearchHistoryEntity>,
    isSearching: Boolean,
    onQuery: (String) -> Unit,
    onSelect: (GeocodingItem) -> Unit,
    onFavSelect: (FavoriteCity) -> Unit,
    onHistorySelect: (String) -> Unit,
    onHistoryRemove: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    val focus = remember { FocusRequester() }
    val kb    = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { focus.requestFocus() }

    Column(Modifier.fillMaxSize().background(Color(0xFF0A1929)).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
            OutlinedTextField(
                value = query, onValueChange = onQuery,
                modifier = Modifier.weight(1f).focusRequester(focus),
                placeholder = { Text("Search city…", color = WColors.TextMut) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = WColors.TextMut) },
                trailingIcon = {
                    when {
                        isSearching -> CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        query.isNotBlank() -> IconButton({ onQuery("") }) { Icon(Icons.Default.Clear, null, tint = WColors.TextMut) }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor   = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF4FC3F7), unfocusedBorderColor = Color(0x40FFFFFF),
                    cursorColor = Color(0xFF4FC3F7)
                ),
                shape = RoundedCornerShape(14.dp), singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    kb?.hide(); results.firstOrNull()?.let { onSelect(it) }
                })
            )
        }

        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Search results
            if (results.isNotEmpty()) {
                item { SectionLabel("Results") }
                items(results) { city ->
                    RowItem(Icons.Default.Place, Color(0xFF4FC3F7), city.name,
                        buildString { city.state?.let { append("$it, ") }; append(city.country) }) {
                        onSelect(city)
                    }
                }
            }
            // Favorites
            if (favorites.isNotEmpty() && query.isBlank()) {
                item { Spacer(Modifier.height(4.dp)); SectionLabel("Favourites") }
                items(favorites, key = { "${it.name},${it.country}" }) { fav ->
                    RowItem(Icons.Default.Favorite, Color(0xFFEF5350), fav.name, fav.country) {
                        onFavSelect(fav); onBack()
                    }
                }
            }
            // History
            if (history.isNotEmpty() && query.isBlank()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        SectionLabel("Recent")
                        TextButton(onClearHistory) { Text("Clear all", color = Color(0x80FFFFFF), fontSize = 12.sp) }
                    }
                }
                items(history, key = { it.query }) { h ->
                    RowItem(Icons.Default.History, Color(0xAACCCCCC), h.query, h.country,
                        trailing = Icons.Default.Close, onTrailing = { onHistoryRemove(h.query) }) {
                        onHistorySelect(h.query); onBack()
                    }
                }
            }
            // No results
            if (query.length >= 2 && results.isEmpty() && !isSearching) {
                item {
                    Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = Color(0x60FFFFFF), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("No results for \"$query\"", color = Color(0x80FFFFFF), fontSize = 14.sp)
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SectionLabel(text: String) =
    Text(text.uppercase(), color = WColors.TextMut, fontSize = 11.sp,
        fontWeight = FontWeight.Medium, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 4.dp))

@Composable
private fun RowItem(
    icon: ImageVector, iconTint: Color, title: String, subtitle: String,
    trailing: ImageVector? = null, onTrailing: (() -> Unit)? = null, onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(WColors.Glass)
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x20FFFFFF)),
            Alignment.Center) { Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            if (subtitle.isNotBlank()) Text(subtitle, color = WColors.TextSec, fontSize = 12.sp)
        }
        // ... inside RowItem ...
        if (trailing != null && onTrailing != null) {
            IconButton(onClick = onTrailing, modifier = Modifier.size(32.dp)) {
                // By checking 'trailing != null' above, trailing is smart-cast to non-null here
                Icon(
                    imageVector = trailing,
                    contentDescription = null,
                    tint = Color(0x60FFFFFF),
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0x60FFFFFF)
            )
        }
    }
}