package com.example.smartmedmobileapplication.live

import android.app.Application
import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.smartmedmobileapplication.R
import com.example.smartmedmobileapplication.SmartMedApplication
import com.example.smartmedmobileapplication.data.FakeSmartMedRepository
import com.example.smartmedmobileapplication.data.SmartMedRepository
import com.example.smartmedmobileapplication.data.UserPreferencesRepository
import com.example.smartmedmobileapplication.model.Alert
import com.example.smartmedmobileapplication.model.Reading
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "LiveMonitorViewModel"
private const val POLL_INTERVAL_MS = 5_000L // same as the sensor loop in main.py
private const val CHART_SIZE = 20

/** UI state for the login screen. */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoggingIn: Boolean = false,
    @StringRes val errorMessage: Int? = null,
    val isLoggedIn: Boolean = false,
    val isDemoMode: Boolean = false
)

/** UI state for the monitor screen */
sealed interface MonitorUiState {
    data object Loading : MonitorUiState
    data class Success(
        val latestReading: Reading?,
        val recentReadings: List<Reading>,
        val alerts: List<Alert>,
        val lastUpdated: String,
        val connectionProblem: Boolean = false
    ) : MonitorUiState
    data class Error(@StringRes val message: Int) : MonitorUiState
}

class LiveMonitorViewModel(
    private val networkRepository: SmartMedRepository,
    private val demoRepository: SmartMedRepository,
    val userPreferencesRepository: UserPreferencesRepository? = null
) : ViewModel() {

    var loginUiState by mutableStateOf(LoginUiState())
        private set

    var monitorUiState: MonitorUiState by mutableStateOf(MonitorUiState.Loading)
        private set

    val isFahrenheit: Flow<Boolean> =
        userPreferencesRepository?.isFahrenheit ?: flowOf(false)

    fun toggleTemperatureUnit(useFahrenheit: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository?.setTemperatureUnit(useFahrenheit)
        }
    }

    // Switches to demoRepository when the user picks demo mode
    private var repository: SmartMedRepository = networkRepository
    private var pollingJob: Job? = null

    fun onUsernameChange(username: String) {
        loginUiState = loginUiState.copy(username = username, errorMessage = null)
    }

    fun onPasswordChange(password: String) {
        loginUiState = loginUiState.copy(password = password, errorMessage = null)
    }

    fun login() {
        val username = loginUiState.username.trim()
        val password = loginUiState.password
        if (username.isBlank() || password.isBlank()) return

        loginUiState = loginUiState.copy(isLoggingIn = true, errorMessage = null)
        viewModelScope.launch {
            loginUiState = try {
                networkRepository.login(username, password)
                Log.d(TAG, "Logged in as $username")
                repository = networkRepository
                startMonitoring()
                loginUiState.copy(isLoggingIn = false, isLoggedIn = true, isDemoMode = false, password = "")
            } catch (e: HttpException) {
                Log.e(TAG, "Login failed: HTTP ${e.code()}")
                loginUiState.copy(
                    isLoggingIn = false,
                    errorMessage = if (e.code() == 401) R.string.error_wrong_login else R.string.error_unknown
                )
            } catch (e: IOException) {
                Log.e(TAG, "Login failed: can't reach server", e)
                loginUiState.copy(isLoggingIn = false, errorMessage = R.string.error_no_server)
            } catch (e: SerializationException) {
                Log.e(TAG, "Login failed: unexpected response", e)
                loginUiState.copy(isLoggingIn = false, errorMessage = R.string.error_unknown)
            }
        }
    }

    fun startDemoMode() {
        Log.d(TAG, "Starting demo mode with mock data")
        repository = demoRepository
        loginUiState = loginUiState.copy(isLoggedIn = true, isDemoMode = true, errorMessage = null)
        startMonitoring()
    }

    fun logout() {
        Log.d(TAG, "Logging out")
        pollingJob?.cancel()
        networkRepository.logout()
        loginUiState = LoginUiState()
        monitorUiState = MonitorUiState.Loading
    }

    fun retry() {
        Log.d(TAG, "Retry pressed")
        startMonitoring()
    }

    /** Fetches new data every 5 seconds until the user logs out. */
    private fun startMonitoring() {
        pollingJob?.cancel()
        monitorUiState = MonitorUiState.Loading
        pollingJob = viewModelScope.launch {
            while (isActive) {
                refresh()
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    private suspend fun refresh() {
        try {
            val readings = repository.getReadings().sortedBy { it.timestamp }
            val alerts = repository.getAlerts().sortedByDescending { it.timestamp }
            monitorUiState = MonitorUiState.Success(
                latestReading = readings.lastOrNull(),
                recentReadings = readings.takeLast(CHART_SIZE),
                alerts = alerts,
                lastUpdated = SimpleDateFormat("HH:mm:ss", Locale.UK).format(Date())
            )
        } catch (e: HttpException) {
            Log.e(TAG, "Refresh failed: HTTP ${e.code()}")
            if (e.code() == 401) {
                // Token expired: go back to the login screen
                pollingJob?.cancel()
                networkRepository.logout()
                loginUiState = LoginUiState(errorMessage = R.string.error_session_expired)
                monitorUiState = MonitorUiState.Loading
            } else {
                showConnectionProblem(R.string.error_unknown)
            }
        } catch (e: IOException) {
            Log.e(TAG, "Refresh failed: network error", e)
            showConnectionProblem(R.string.error_no_server)
        } catch (e: SerializationException) {
            Log.e(TAG, "Refresh failed: unexpected JSON", e)
            showConnectionProblem(R.string.error_unknown)
        }
    }

    /** Keep showing old data if we already have some, otherwise show the error screen. */
    private fun showConnectionProblem(@StringRes message: Int) {
        val current = monitorUiState
        monitorUiState = if (current is MonitorUiState.Success) {
            current.copy(connectionProblem = true)
        } else {
            MonitorUiState.Error(message)
        }
    }

    /** Factory so the ViewModel can get the repositories from the AppContainer. */
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]
                if (app is SmartMedApplication) {
                    LiveMonitorViewModel(
                        networkRepository = app.container.smartMedRepository,
                        demoRepository = app.container.demoRepository,
                        userPreferencesRepository = app.container.userPreferencesRepository
                    )
                } else {
                    // Safe fallback for Compose Previews and test environments
                    val fakeRepo = FakeSmartMedRepository()
                    val userPrefs = try {
                        val ctx = app?.applicationContext
                        if (ctx != null) UserPreferencesRepository(ctx) else null
                    } catch (e: Exception) {
                        null
                    }
                    LiveMonitorViewModel(
                        networkRepository = fakeRepo,
                        demoRepository = fakeRepo,
                        userPreferencesRepository = userPrefs
                    )
                }
            }
        }
    }
}
