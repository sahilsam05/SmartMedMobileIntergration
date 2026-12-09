# SmartMed Mobile Application

Android app (Jetpack Compose) for the SmartMed insulin travel-case monitor. Mobile Integration CA3.

The app has four tabs in a bottom navigation bar:

| Tab | What it shows | Code |
|---|---|---|
| Dashboard | System status and environmental overview | `DashboardScreen.kt` |
| Monitoring | Temperature and humidity cards | `MonitoringScreen.kt` |
| Readings | A list of temperature readings (mock data). Tap one to see its details | `readings/` |
| Live | Signs in to the SmartMed server and shows live temperature, a chart and alerts, refreshing every 5 s. **Demo mode** uses mock data | `live/`, `data/`, `network/` |

## Project structure

```
com.example.smartmedmobileapplication
├── MainActivity.kt          lifecycle logging, sets the theme
├── SmartMedApp.kt           NavHost + bottom NavigationBar
├── SmartMedApplication.kt   creates the AppContainer
├── DashboardScreen.kt
├── MonitoringScreen.kt
├── model/                   data classes matching the SmartMed API (schemas.py)
├── network/                 Retrofit API interface
├── data/                    AppContainer, repositories (real + fake), mock Datasource
├── readings/                readings list + detail screens
├── live/                    ViewModel, login screen, live monitor screen
└── ui/theme/                SmartMed Navy / Teal Material theme
```

## Core topics

| Topic | Where |
|---|---|
| Composable functions | Every screen; `@Preview` functions at the bottom of each file |
| Logging | `MainActivity` (lifecycle), `SmartMedApp` (navigation), `LiveMonitorViewModel`, `SmartMedRepository`, HTTP logging (Logcat tag `SmartMedHttp`) |
| Scrollable list with Cards, LazyColumn | `readings/ReadingsListScreen.kt`, alerts list in `live/MonitorScreen.kt` |
| Material Design | `ui/theme/`, top app bars, cards, navigation bar |
| Animation | `live/MonitorScreen.kt` (colour fade, number animation, pulse when out of range, expanding alert cards), `Crossfade` / `AnimatedVisibility` in `live/` |
| Architecture components | `live/LiveMonitorViewModel.kt` (ViewModel + UI state), `data/SmartMedRepository.kt` (repository), `data/AppContainer.kt` (dependency injection) |
| Navigation between screens | `SmartMedApp.kt`: bottom navigation, plus readings list → detail with an `Int` argument |
| Getting data from the internet with Retrofit | `network/SmartMedApiService.kt`, `data/AppContainer.kt` |

## Running the Live tab against the real server

1. In the SmartMed (UDP) project, run `uv run uvicorn main:app --host 0.0.0.0 --port 8000`.
2. Create an account on the SmartMed website.
3. **Emulator:** nothing to change (`BASE_URL` is `http://10.0.2.2:8000/`).
   **Real phone:** change `BASE_URL` in `data/AppContainer.kt` to your computer's or Pi's IP address. The phone must be on the same Wi-Fi.
4. Open the Live tab and sign in with your username or email.

If the server isn't available, press **Try demo mode**.
