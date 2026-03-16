# 🌤️ Weather Live

A real-time Android weather application built with Java/Kotlin that provides live weather updates, forecasts, and conditions for any location.

---

## 📱 Screenshots

> _Add your app screenshots here_

---

## ✨ Features

- 🌡️ Real-time temperature & weather conditions
- 📍 Current location weather detection
- 🔍 Search weather by city name
- 📅 Daily & hourly forecast
- 💧 Humidity, wind speed & pressure details
- 🌙 Dynamic UI based on day/night conditions
- 🌐 Powered by live weather API

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java / Kotlin |
| Platform | Android |
| IDE | Android Studio |
| Build System | Gradle |
| Networking | Retrofit / Volley |
| Weather API | OpenWeatherMap API |
| UI Components | Material Design |

---

## 🚀 Getting Started

### Prerequisites

- Android Studio installed
- Android SDK (API level 21+)
- OpenWeatherMap API Key (free at [openweathermap.org](https://openweathermap.org/api))

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/HammadNawaz35/Weather-Live.git
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Click **File → Open**
   - Select the cloned project folder

3. **Add your API Key**
   - Get a free API key from [OpenWeatherMap](https://openweathermap.org/api)
   - Open `app/src/main/res/values/strings.xml` (or `Constants.java`)
   - Replace `YOUR_API_KEY` with your actual key:
   ```xml
   <string name="api_key">YOUR_API_KEY</string>
   ```

4. **Run the app**
   - Connect your Android device or start an emulator
   - Click **Run ▶️** in Android Studio

---

## 📂 Project Structure

```
WeatherLive/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/          # Java/Kotlin source files
│   │   │   ├── res/           # Layouts, drawables, strings
│   │   │   └── AndroidManifest.xml
│   └── build.gradle
├── .gitignore
├── build.gradle
├── settings.gradle
└── README.md
```

---

## 🔐 Permissions

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

---

## 👨‍💻 Developer

**Hammad Nawaz**

- 🐙 GitHub: [@HammadNawaz35](https://github.com/HammadNawaz35)
- 📧 Email: hammadnawaz35@gmail.com

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

⭐ If you found this project useful, please consider giving it a **star**!
