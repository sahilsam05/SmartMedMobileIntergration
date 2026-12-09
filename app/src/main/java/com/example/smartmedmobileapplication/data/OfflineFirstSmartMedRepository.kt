package com.example.smartmedmobileapplication.data

import android.util.Log
import com.example.smartmedmobileapplication.data.local.ReadingDao
import com.example.smartmedmobileapplication.data.local.toEntity
import com.example.smartmedmobileapplication.data.local.toReading
import com.example.smartmedmobileapplication.model.Alert
import com.example.smartmedmobileapplication.model.Reading

private const val TAG = "OfflineFirstRepo"

/**
 * Repository that tries network first, caches in Room Database,
 * and falls back to Room database if offline or network error occurs.
 */
class OfflineFirstSmartMedRepository(
    private val networkRepository: SmartMedRepository,
    private val readingDao: ReadingDao? = null
) : SmartMedRepository {

    override suspend fun login(username: String, password: String) {
        networkRepository.login(username, password)
    }

    override fun logout() {
        networkRepository.logout()
    }

    override suspend fun getReadings(): List<Reading> {
        return try {
            val networkReadings = networkRepository.getReadings()
            if (networkReadings.isNotEmpty() && readingDao != null) {
                try {
                    Log.d(TAG, "Caching ${networkReadings.size} readings into Room database")
                    readingDao.insertAll(networkReadings.map { it.toEntity() })
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to cache readings into Room", e)
                }
            }
            networkReadings
        } catch (e: Exception) {
            Log.w(TAG, "Network request failed. Fetching cached readings from Room database", e)
            val cachedEntities = try { readingDao?.getReadingsList() } catch (ex: Exception) { null }
            if (!cachedEntities.isNullOrEmpty()) {
                Log.d(TAG, "Loaded ${cachedEntities.size} cached readings from Room database")
                cachedEntities.map { it.toReading() }
            } else {
                throw e
            }
        }
    }

    override suspend fun getAlerts(): List<Alert> {
        return try {
            networkRepository.getAlerts()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch alerts from network", e)
            emptyList()
        }
    }
}
