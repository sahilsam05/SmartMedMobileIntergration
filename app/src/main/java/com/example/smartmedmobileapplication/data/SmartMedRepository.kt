package com.example.smartmedmobileapplication.data

import android.util.Log
import com.example.smartmedmobileapplication.model.Alert
import com.example.smartmedmobileapplication.model.Reading
import com.example.smartmedmobileapplication.model.toAlert
import com.example.smartmedmobileapplication.network.SmartMedApiService

private const val TAG = "SmartMedRepository"

/**
 * Repository interface: the ViewModel only talks to this, so it doesn't care
 * whether data comes from the real server or from mock data.
 */
interface SmartMedRepository {
    suspend fun login(username: String, password: String)
    fun logout()
    suspend fun getReadings(): List<Reading>
    suspend fun getAlerts(): List<Alert>
}

/**
 * Gets data from the SmartMed FastAPI server using Retrofit.
 */
class NetworkSmartMedRepository(
    private val apiService: SmartMedApiService
) : SmartMedRepository {

    private var accessToken: String? = null

    private val authHeader: String
        get() = "Bearer ${accessToken.orEmpty()}"

    override suspend fun login(username: String, password: String) {
        val token = apiService.login(username, password)
        accessToken = token.accessToken
        Log.d(TAG, "Login successful, token type: ${token.tokenType}")
    }

    override fun logout() {
        accessToken = null
        Log.d(TAG, "Logged out")
    }

    override suspend fun getReadings(): List<Reading> {
        val readings = apiService.getReadings(authHeader)
        Log.d(TAG, "Fetched ${readings.size} readings")
        return readings
    }

    override suspend fun getAlerts(): List<Alert> {
        val high = apiService.getHighAlerts(authHeader).map { it.toAlert() }
        val low = apiService.getLowAlerts(authHeader).map { it.toAlert() }
        Log.d(TAG, "Fetched ${high.size} high and ${low.size} low alerts")
        return high + low
    }
}
