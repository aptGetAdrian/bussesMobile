# BusiMobile

![Android](https://img.shields.io/badge/Android-7.0%2B-green?logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple?logo=kotlin)
![API](https://img.shields.io/badge/API-24%2B-brightgreen)
![License](https://img.shields.io/badge/License-MIT-blue)

A native Android application for real-time public bus tracking in Maribor, Slovenia. Browse bus stops, view live departure times, explore routes on an interactive map, report delays, and get notified about disruptions -- all from your phone.

## Features

- **Interactive map** -- View all bus stations on a Mapbox-powered map with route polylines and real-time location tracking
- **Stop browser** -- Search and browse all bus stops with live departure boards
- **Favorites** -- Save frequently used stops for quick access
- **Delay reporting** -- Report and view delays at any station; see network-wide average delay
- **Push notifications** -- Opt in to periodic background checks for new delays via WorkManager
- **User accounts** -- Register and log in to associate delay reports with your profile
- **Bilingual UI** -- Slovenian and English with dynamic language switching
- **Dark mode** -- Full Material3 light/dark/system theme support

## Screenshots


| Home | Map | Stop Detail | Settings |
|------|-----|-------------|----------|
| ![Home](screenshots/home.png) | ![Map](screenshots/map.png) | ![Detail](screenshots/detail.png) | ![Settings](screenshots/settings.png) |

*Screenshots coming soon.*

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin 2.0.21, Java 11 |
| UI | Material Design 3, View Binding, Jetpack Navigation |
| Architecture | MVVM, Repository pattern, Kotlin Coroutines + Flow |
| Networking | Retrofit 2.11 + OkHttp 4.12 + Moshi 1.15 (KSP codegen) |
| Maps | Mapbox Maps SDK 11.8 |
| Build system | Gradle 8.13 with Kotlin DSL, version catalog |

## Backend

This app requires a companion backend API to function. The backend serves station data, routes, departure times, delay reports, and handles user authentication. Without it, the app will build and run but won't be able to load any data.

By default the app points to `http://10.0.2.2:8080/v1/` which is the Android emulator's alias for `localhost:8080` on your host machine. If you're running on a physical device, update `API_BASE_URL` in `app/build.gradle.kts` to your machine's local IP address.

## Getting Started

### Prerequisites

- Android Studio (Ladybug or newer recommended)
- Android SDK with API level 36
- A [Mapbox](https://www.mapbox.com/) account and access token
- The backend API running on your machine

### Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/BusiMobile.git
   cd BusiMobile
   ```

2. Create or edit `local.properties` in the project root:
   ```properties
   sdk.dir=/path/to/your/Android/Sdk
   MAPBOX_ACCESS_TOKEN=your_mapbox_token_here
   ```

3. Mapbox also requires a download token for Gradle to pull the SDK. Add this to your global `~/.gradle/gradle.properties`:
   ```properties
   MAPBOX_DOWNLOADS_TOKEN=your_mapbox_secret_token
   ```

4. Make sure the backend is running on port 8080 (or adjust `API_BASE_URL` in `app/build.gradle.kts`).

5. Build and run:
   ```bash
   ./gradlew installDebug
   ```
   Or open the project in Android Studio and hit Run.

### Physical Device

If testing on a physical device instead of the emulator, change the `API_BASE_URL` in `app/build.gradle.kts` from `10.0.2.2` to your computer's local network IP (e.g. `192.168.1.x`). Both devices must be on the same network.

## Project Structure

```
app/src/main/java/com/example/busimobile/
├── ui/
│   ├── fragments/       # Screen fragments (Home, Map, Stops, Favorites, Settings, ...)
│   ├── viewmodel/       # ViewModels for each screen
│   └── adapter/         # RecyclerView adapters
├── data/
│   ├── api/             # Retrofit API interface and client
│   ├── model/           # Data classes (Moshi-annotated)
│   └── repository/      # Data access layer
├── worker/              # Background notification workers
└── util/                # Preferences, locale helper, constants
```

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
