package com.weather.app.ui.navigation

import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.weather.app.ui.screens.*
import com.weather.app.ui.theme.WeatherTheme
import com.weather.app.viewmodel.WeatherViewModel
import kotlinx.coroutines.launch

private object R {
    const val SPLASH     = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME       = "home"
    const val CITIES     = "cities"
    const val SETTINGS   = "settings"
}

@Composable
fun WeatherNavGraph(onRequestLocation: () -> Unit) {
    val nav = rememberNavController()
    val vm: WeatherViewModel = hiltViewModel()
    val scope = rememberCoroutineScope()

    val ui          by vm.uiState.collectAsStateWithLifecycle()
    val isFav       by vm.isFavorite.collectAsStateWithLifecycle()
    val query       by vm.searchQuery.collectAsStateWithLifecycle()
    val results     by vm.searchResults.collectAsStateWithLifecycle()
    val loading     by vm.isSearching.collectAsStateWithLifecycle()
    val favs        by vm.favorites.collectAsStateWithLifecycle()
    val hist        by vm.history.collectAsStateWithLifecycle()
    val isFirstTime by vm.isFirstTime.collectAsStateWithLifecycle(initialValue = null)

    WeatherTheme(themeId = ui.themeId) {
        NavHost(nav, startDestination = R.SPLASH) {

            composable(R.SPLASH) {
                SplashScreen {
                    if (isFirstTime == true) {
                        nav.navigate(R.ONBOARDING) { popUpTo(R.SPLASH) { inclusive = true } }
                    } else {
                        nav.navigate(R.HOME) { popUpTo(R.SPLASH) { inclusive = true } }
                    }
                }
            }

            composable(R.ONBOARDING) {
                OnboardingScreen {
                    scope.launch {
                        vm.setFirstTime(false)
                        nav.navigate(R.HOME) { popUpTo(R.ONBOARDING) { inclusive = true } }
                    }
                }
            }

            composable(R.HOME) {
                HomeScreen(
                    uiState     = ui,
                    isFavorite  = isFav,
                    onRefresh   = { vm.refresh() },
                    onSearch    = { nav.navigate(R.CITIES) },
                    onSettings  = { nav.navigate(R.SETTINGS) },
                    onLocation  = { onRequestLocation(); vm.fetchByLocation() },
                    onFavToggle = { vm.toggleFavorite() },
                    onTempToggle= { vm.toggleUnit() }
                )
            }

            composable(R.CITIES) {
                CityManagementScreen(
                    query          = query,
                    results        = results,
                    savedCities    = ui.savedCities,
                    history        = hist,
                    isSearching    = loading,
                    isCelsius      = ui.isCelsius,
                    themeId        = ui.themeId,
                    onQuery        = { vm.onSearchQuery(it) },
                    onSelect       = { vm.selectCity(it); nav.popBackStack() },
                    onFavSelect    = { vm.fetchByCity(it.name); nav.popBackStack() },
                    onHistorySelect= { vm.selectHistory(it); nav.popBackStack() },
                    onHistoryRemove= { vm.removeHistory(it) },
                    onClearHistory = { vm.clearHistory() },
                    onBack         = { nav.popBackStack() }
                )
            }

            composable(R.SETTINGS) {
                SettingsScreen(
                    isCelsius    = ui.isCelsius,
                    isDark       = ui.isDarkTheme,
                    themeId      = ui.themeId,
                    favorites    = favs,
                    onTempToggle = { vm.toggleUnit() },
                    onThemeSelect= { vm.setTheme(it) },
                    onRemoveFav  = { vm.removeFavorite(it) },
                    onBack       = { nav.popBackStack() }
                )
            }
        }
    }
}
