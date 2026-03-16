# WeatherApp — Setup Guide

## ✅ Compatible with Android Studio Panda 2025.x

### Versions used
| Component | Version |
|---|---|
| Android Gradle Plugin | 8.7.3 |
| Gradle Wrapper | 8.11.1 |
| Kotlin | 2.0.21 |
| Compose Compiler Plugin | 2.0.21 (kotlin.plugin.compose) |
| KSP | 2.0.21-1.0.28 |
| compileSdk / targetSdk | 35 |
| minSdk | 26 |

---

## 🚀 3-Step Setup

### Step 1 — Open Project
`File → Open` → select the **WeatherApp** folder (the one containing `build.gradle`).

### Step 2 — Add your API Key
Open `local.properties` (in the root, same level as `build.gradle`).
Add this line:
```
OPENWEATHER_API_KEY=your_api_key_here
```
Get a **free** key at https://openweathermap.org/api
*(Takes up to 2 hours to activate after registration)*

### Step 3 — Sync & Run
- Click **"Sync Now"** in the yellow banner  
- Press **▶ Run** (Shift+F10)

---

## Why the old zip failed

The error `Starting in Kotlin 2.0, the Compose Compiler Gradle plugin is required` was because
the previous project used Kotlin 1.9 + `composeOptions { kotlinCompilerExtensionVersion }`.

**This zip fixes it** by using:
- `id 'org.jetbrains.kotlin.plugin.compose' version '2.0.21'` in root `build.gradle`
- The same plugin applied in `app/build.gradle`  
- **No** `composeOptions` block anywhere

---

## Features
- 9 animated weather backgrounds (sun, rain, snow, storm, fog, night…)
- 10 glassmorphism metric cards (wind compass, UV scale, AQI bar, sunrise arc…)
- 24-hour horizontal forecast + 7-day list with animated temperature chart
- Search with live geocoding, search history, favourites
- Pull-to-refresh (M3 `PullToRefreshBox`)
- 30-minute offline cache (Room)
- Shimmer skeleton on first load
- °C/°F toggle (persisted with DataStore)
- Dark/light theme (persisted with DataStore)
