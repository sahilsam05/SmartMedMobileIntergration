# SmartMed Mobile Application - CA3 Project

This is an Android app built using **Jetpack Compose** for our Mobile Integration CA3 project. It works alongside our SmartMed project (insulin travel case monitoring system) to monitor temperature and humidity levels in real time.

---

## App Features & Overview

The app is divided into 4 main screens using a bottom navigation bar:

1. **Dashboard (`DashboardScreen.kt`)**
   - Shows overall system status and quick overview cards for temperature and humidity.
   - Has a unit toggle switch to change between Celsius (°C) and Fahrenheit (°F).
   - Shows a connected device card with an image loaded using Coil.
   - Adjusts layout when turned in landscape or on larger screens.

2. **Monitoring (`MonitoringScreen.kt`)**
   - Displays real-time environmental values for temperature and humidity.
   - Includes sensor details and hardware info with Coil image loading.
   - Uses a side-by-side row in landscape mode and a column in portrait mode.

3. **Readings (`readings/ReadingsListScreen.kt` & `ReadingDetailScreen.kt`)**
   - Uses a `LazyColumn` to show a list of saved temperature readings.
   - Includes a summary card at the top with total readings, average temperature, and out-of-range count.
   - Tapping any reading navigates to a detail page with full details and temperature advice.

4. **Live Monitor (`live/LiveMonitorScreen.kt` & `MonitorScreen.kt`)**
   - Connects to our FastAPI backend using Retrofit to fetch live readings and alerts every 5 seconds.
   - Includes a custom Canvas line chart showing recent temperature trends with a green safe range band.
   - Expandable alert cards that show details when temperature goes too high or too low.
   - Has a **Demo Mode** button so you can test the app with simulated data even if the FastAPI backend server isn't running.

---

## CA3 Topics Addressed in Code

Here is how we implemented the topics listed in the CA3 project brief:

- **Composable Functions**: Built every screen using Jetpack Compose functions, with `@Preview` blocks for testing light mode, dark mode, and different screen orientations.
- **Logging**: Added `Log.d` and `Log.e` calls in `MainActivity` (activity lifecycle), `SmartMedApp` (navigation), `LiveMonitorViewModel`, repository classes, and OkHttp HTTP request logging (`SmartMedHttp`).
- **Scrollable Lists & Cards (`LazyColumn`)**: Used `LazyColumn` and `Card` components in the Readings tab and the Live alerts list.
- **Material Design**: Applied Material 3 with a Navy (`#142B4A`) and Teal (`#16A6A1`) color theme, custom badges, top app bars, and bottom navigation.
- **Animation**: Used `Crossfade` for screen transitions, `AnimatedVisibility` for error banners, `AnimatedContent` for status changes, `animateColorAsState` for card backgrounds, and a pulse animation for out-of-range warnings.
- **Architecture Components**: Created `LiveMonitorViewModel` to manage screen state, repository interfaces for data handling, and `AppContainer` for dependency injection.
- **Navigation**: Used `NavHost` and `NavController` with bottom bar navigation and parameterized routing (`reading_detail/{readingId}`) with back arrow support.
- **Retrofit Internet Data**: Used Retrofit 2 with `kotlinx.serialization` to log in (`api/user/token`) and fetch readings/alerts from our FastAPI server.
- **Adapting for Screen Sizes**: Used `LocalConfiguration` to detect screen width and orientation. Screens automatically render in side-by-side grids on wide screens or landscape mode and single columns on portrait phones.
- **Coil Image Loading**: Used Coil's `AsyncImage` in Dashboard, Monitoring, and Reading Details to load device and sensor images with placeholder and fallback drawables.
- **DataStore Preferences (Independent Learning)**: Used Jetpack DataStore (`UserPreferencesRepository`) to save the user's temperature unit choice (°C vs °F) so it stays saved when reopening the app.
- **Room DB Caching (Independent Learning)**: Built an offline-first repository using Room (`SmartMedDatabase`, `ReadingDao`, `ReadingEntity`). When connected, network readings are saved to local Room DB so they remain visible even if network connection drops.

---

## Project File Structure

```
com.example.smartmedmobileapplication
├── MainActivity.kt                  // Main activity with lifecycle logging
├── SmartMedApp.kt                   // NavHost and bottom bar navigation
├── SmartMedApplication.kt           // Application class holding AppContainer
├── DashboardScreen.kt               // Dashboard screen with unit toggle
├── MonitoringScreen.kt              // Environmental monitoring screen
├── data/
│   ├── AppContainer.kt              // Dependency injection container
│   ├── SmartMedRepository.kt        // Network repository using Retrofit
│   ├── FakeSmartMedRepository.kt    // Demo mode repository
│   ├── OfflineFirstSmartMedRepository.kt // Room DB + Network repository
│   ├── UserPreferencesRepository.kt // DataStore preferences repository
│   ├── Datasource.kt                // Mock readings datasource
│   └── local/
│       ├── ReadingEntity.kt         // Room entity
│       ├── ReadingDao.kt            // Room DAO
│       └── SmartMedDatabase.kt      // Room database
├── live/
│   ├── LiveMonitorScreen.kt         // Live tab screen container
│   ├── LiveMonitorViewModel.kt      // ViewModel handling polling & state
│   ├── LoginScreen.kt               // Login screen
│   └── MonitorScreen.kt             // Live screen with temperature chart & alerts
├── model/
│   └── SmartMedModels.kt            // Data models for backend response
├── network/
│   └── SmartMedApiService.kt        // Retrofit API endpoints
├── readings/
│   ├── ReadingsScaffold.kt          // TopAppBar scaffold with back button
│   ├── ReadingsListScreen.kt        // Readings list screen
│   └── ReadingDetailScreen.kt       // Reading detail screen
└── ui/theme/                        // Material 3 colors and theme
```

---

## How to Run the App

1. Open the project in Android Studio.
2. Select an emulator or connected device and press **Run**.
3. To test live data against the FastAPI server:
   - Run `uv run uvicorn main:app --host 0.0.0.0 --port 8000` in your backend server folder.
   - On emulator, the app uses `http://10.0.2.2:8000/`.
   - On a real phone, change `BASE_URL` in `data/AppContainer.kt` to your computer's IP address (phone and server on same Wi-Fi).
4. If you don't have the server running, tap **Try Demo Mode** on the Live tab to test the app with simulated readings and alerts.
