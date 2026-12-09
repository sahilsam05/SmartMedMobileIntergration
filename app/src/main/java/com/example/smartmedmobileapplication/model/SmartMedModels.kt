package com.example.smartmedmobileapplication.model

import androidx.annotation.StringRes
import com.example.smartmedmobileapplication.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * These classes match the JSON returned by the SmartMed FastAPI server (schemas.py).
 * @SerialName maps the Python snake_case names to Kotlin camelCase.
 */

@Serializable
data class Reading(
    val id: Int,
    @SerialName("sensor_id") val sensorId: Int,
    val temperature: Double,
    val timestamp: String
)

@Serializable
data class HighTemperatureAlert(
    val id: Int,
    @SerialName("reading_id") val readingId: Int,
    @SerialName("sensor_id") val sensorId: Int,
    val temperature: Double,
    @SerialName("temperature_limit") val temperatureLimit: Double,
    @SerialName("amount_over") val amountOver: Double,
    val timestamp: String
)

@Serializable
data class LowTemperatureAlert(
    val id: Int,
    @SerialName("reading_id") val readingId: Int,
    @SerialName("sensor_id") val sensorId: Int,
    val temperature: Double,
    @SerialName("temperature_limit") val temperatureLimit: Double,
    @SerialName("amount_under") val amountUnder: Double,
    val timestamp: String
)

@Serializable
data class TokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String
)

/**
 * One alert type for the UI, so high and low alerts can share a single list.
 */
enum class AlertType { HIGH, LOW }

data class Alert(
    val id: Int,
    val type: AlertType,
    val readingId: Int,
    val sensorId: Int,
    val temperature: Double,
    val limit: Double,
    val amount: Double,
    val timestamp: String
) {
    /** Unique key for LazyColumn (high and low alerts can have the same id). */
    val key: String get() = "${type.name}-$id"
}

fun HighTemperatureAlert.toAlert() = Alert(
    id = id, type = AlertType.HIGH, readingId = readingId, sensorId = sensorId,
    temperature = temperature, limit = temperatureLimit, amount = amountOver, timestamp = timestamp
)

fun LowTemperatureAlert.toAlert() = Alert(
    id = id, type = AlertType.LOW, readingId = readingId, sensorId = sensorId,
    temperature = temperature, limit = temperatureLimit, amount = amountUnder, timestamp = timestamp
)

/** Same safe range in the SmartMed UDP project. */
object TemperatureLimits {
    const val MIN_TEMPERATURE = 15.0
    const val MAX_TEMPERATURE = 30.0
}

enum class TemperatureStatus(@StringRes val labelRes: Int) {
    SAFE(R.string.status_safe),
    TOO_LOW(R.string.status_too_low),
    TOO_HIGH(R.string.status_too_high)
}

fun temperatureStatus(temperature: Double): TemperatureStatus = when {
    temperature < TemperatureLimits.MIN_TEMPERATURE -> TemperatureStatus.TOO_LOW
    temperature > TemperatureLimits.MAX_TEMPERATURE -> TemperatureStatus.TOO_HIGH
    else -> TemperatureStatus.SAFE
}

fun formatTime(timestamp: String): String = timestamp.substringAfter('T').take(8)

fun formatDateTime(timestamp: String): String = timestamp.replace('T', ' ').take(19)

/** Sensor in the SmartMed database. Used by the mock Readings screens. */
data class Sensor(
    val id: Int,
    val name: String,
    val location: String
)

fun Reading.status(): TemperatureStatus = temperatureStatus(temperature)

fun Reading.formattedTime(): String = timestamp.substringAfter('T').take(5)

fun Reading.formattedDateTime(): String = formatDateTime(timestamp)
