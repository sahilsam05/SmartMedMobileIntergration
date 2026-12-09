# CA3 Feature Summary & CodeTopics List

**Project:** SmartMed Mobile Application  
**Module:** Mobile Integration (CA3 - 25%)  

---

## Project Overview

Our mobile app is designed to work alongside our SmartMed insulin travel case monitoring system. It allows users to track temperature and humidity conditions in real time, view historical reading logs, receive alerts when temperature goes out of the safe range (15°C - 30°C), and switch temperature units between Celsius and Fahrenheit.

The app connects to our FastAPI backend using Retrofit, stores user preferences with DataStore, caches data offline with Room DB, and adapts its layout automatically when viewed in landscape mode or on larger screens.

---

## Implementation of CA3 Topics

### 1. Composable Functions
We built the app's UI using Jetpack Compose functions across all screens. Each screen includes `@Preview` blocks so we can inspect and test the UI directly in Android Studio across light mode, dark mode, portrait, and landscape views.

### 2. Logging
We added `Log.d` and `Log.e` logging across the app:
- `MainActivity`: Logs activity lifecycle callbacks (`onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onDestroy`).
- `SmartMedApp`: Logs bottom navigation tab clicks and screen transitions.
- `LiveMonitorViewModel` & Repositories: Logs login attempts, network polling updates, and preference changes.
- HTTP Logging: Uses OkHttp `HttpLoggingInterceptor` under the tag `SmartMedHttp` to view API requests/responses in Logcat.

### 3. Scrollable List with Cards (`LazyColumn`)
In `ReadingsListScreen`, we used a `LazyColumn` containing custom `Card` composables to display scrollable reading history. In `MonitorScreen`, we used `LazyColumn` items to render a list of expandable alert cards.

### 4. Material Design
Applied Material 3 styling with a custom Navy (`#142B4A`) and Teal (`#16A6A1`) color palette in `ui/theme/`. Used Material 3 cards, badges, switches, top app bars, and bottom navigation bar.

### 5. Animation
Integrated Compose animations to make the UI feel smooth:
- `Crossfade` to switch between login and monitor screens.
- `AnimatedVisibility` for error message banners.
- `AnimatedContent` for status label changes.
- `animateColorAsState` for smooth background color changes when status updates.
- `animateFloatAsState` for number counting animations.
- `animateContentSize` for expanding alert cards.
- Infinite pulsing animation for out-of-range temperature warning icons.

### 6. Architecture Components
Followed modern Android architecture:
- Created `LiveMonitorViewModel` with a custom `ViewModelProvider.Factory`.
- Managed UI state using Compose `State` and `StateFlow`.
- Used the Repository pattern (`SmartMedRepository`, `OfflineFirstSmartMedRepository`, `FakeSmartMedRepository`).
- Used application-level Dependency Injection through `AppContainer`.

### 7. Navigation between Screens
Configured Jetpack Navigation Compose (`NavHost` and `NavController`) in `SmartMedApp.kt` to manage bottom tab switching. Implemented parameterized navigation for viewing details (`reading_detail/{readingId}`) with back button support.

### 8. Retrofit Internet Integration
Used Retrofit 2 with `kotlinx.serialization` in `SmartMedApiService` to authenticate with our FastAPI backend (`api/user/token`) and fetch live readings (`api/readings`) and high/low alerts (`api/alerts/high`, `api/alerts/low`).

### 9. Adapting for Screen Sizes
Used `LocalConfiguration` to detect screen width and orientation. Screens automatically rearrange into side-by-side grids on wide screens or landscape mode and single columns on portrait phones.

### 10. Load and Display Images using Coil
Used Coil's `AsyncImage` in `DashboardScreen`, `MonitoringScreen`, and `ReadingDetailScreen` to display device hardware illustrations and sensor location images with placeholder and fallback resources.

### 11. DataStore Preferences (Independent Learning)
Implemented `UserPreferencesRepository` using Jetpack DataStore Preferences to save user settings. The app remembers whether the user selected Celsius (°C) or Fahrenheit (°F) and persists it across app launches.

### 12. Room DB Caching (Independent Learning)
Built an offline-first repository using Room Database (`SmartMedDatabase`, `ReadingEntity`, `ReadingDao`, `OfflineFirstSmartMedRepository`). When connected to the server, readings are saved to Room DB so users can still view temperature data even if offline.
