package com.example.smartmedmobileapplication.network

import com.example.smartmedmobileapplication.model.HighTemperatureAlert
import com.example.smartmedmobileapplication.model.LowTemperatureAlert
import com.example.smartmedmobileapplication.model.Reading
import com.example.smartmedmobileapplication.model.TokenResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit interface for the SmartMed FastAPI server.
 * Every route except login needs "Authorization: Bearer <token>".
 */
interface SmartMedApiService {

    /** OAuth2 password flow: FastAPI expects form fields, not JSON. */
    @FormUrlEncoded
    @POST("api/user/token")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): TokenResponse

    /** The 100 most recent readings. */
    @GET("api/readings")
    suspend fun getReadings(@Header("Authorization") authorization: String): List<Reading>

    @GET("api/alerts/high")
    suspend fun getHighAlerts(@Header("Authorization") authorization: String): List<HighTemperatureAlert>

    @GET("api/alerts/low")
    suspend fun getLowAlerts(@Header("Authorization") authorization: String): List<LowTemperatureAlert>
}
