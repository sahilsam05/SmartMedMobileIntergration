package com.example.smartmedmobileapplication.data

import android.content.Context
import android.util.Log
import com.example.smartmedmobileapplication.data.local.SmartMedDatabase
import com.example.smartmedmobileapplication.network.SmartMedApiService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Address of the SmartMed FastAPI server.
 * - 10.0.2.2 is how the Android emulator reaches "localhost" on your computer.
 * - On a real phone, use your computer's / Raspberry Pi's IP address instead,
 *   e.g. "http://192.168.1.50:8000/" (phone and server must be on the same Wi-Fi).
 * Start the server with:  uv run uvicorn main:app --host 0.0.0.0 --port 8000
 */
const val BASE_URL = "http://10.0.2.2:8000/"

/**
 * Dependency injection container at the application level.
 */
interface AppContainer {
    val smartMedRepository: SmartMedRepository
    val demoRepository: SmartMedRepository
    val userPreferencesRepository: UserPreferencesRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    private val json = Json { ignoreUnknownKeys = true }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }

    private val database: SmartMedDatabase? by lazy {
        try {
            SmartMedDatabase.getDatabase(context)
        } catch (e: Exception) {
            Log.e("DefaultAppContainer", "Room database initialization failed", e)
            null
        }
    }

    // Logs every HTTP request/response to Logcat under the tag "SmartMedHttp".
    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("SmartMedHttp", message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val retrofitService: SmartMedApiService by lazy {
        retrofit.create(SmartMedApiService::class.java)
    }

    override val smartMedRepository: SmartMedRepository by lazy {
        OfflineFirstSmartMedRepository(
            networkRepository = NetworkSmartMedRepository(retrofitService),
            readingDao = try { database?.readingDao() } catch (e: Exception) { null }
        )
    }

    override val demoRepository: SmartMedRepository by lazy {
        FakeSmartMedRepository()
    }
}
