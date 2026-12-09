package com.example.smartmedmobileapplication.data

import android.util.Log
import com.example.smartmedmobileapplication.model.Alert
import com.example.smartmedmobileapplication.model.AlertType
import com.example.smartmedmobileapplication.model.Reading
import com.example.smartmedmobileapplication.model.TemperatureLimits
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

private const val TAG = "FakeSmartMedRepository"
private const val HISTORY_SIZE = 20
private const val SECONDS_BETWEEN_READINGS = 5L
private const val READINGS_PER_PHASE = 12

/**
 * Mock data that behaves like the SmartMed system (like fake_sensor.py).
 * Used for "demo mode" so the app works without the server or the Raspberry Pi.
 *
 * The temperature cycles through: normal -> left in a hot car -> normal -> left out in the cold.
 */
class FakeSmartMedRepository : SmartMedRepository {

    private val readings = mutableListOf<Reading>()
    private var nextId = 1
    private var currentTemperature = 22.0
    private var tick = 0
    // SimpleDateFormat instead of java.time so it works on minSdk 24
    private val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.UK)

    init {
        val startMillis = System.currentTimeMillis() - SECONDS_BETWEEN_READINGS * HISTORY_SIZE * 1000
        repeat(HISTORY_SIZE) { i ->
            addReading(Date(startMillis + SECONDS_BETWEEN_READINGS * i * 1000))
        }
    }

    override suspend fun login(username: String, password: String) {
        delay(300) // pretend to talk to a server
    }

    override fun logout() {}

    override suspend fun getReadings(): List<Reading> {
        delay(300)
        addReading(Date())
        Log.d(TAG, "New fake reading: ${readings.last().temperature} °C")
        return readings.takeLast(100)
    }

    override suspend fun getAlerts(): List<Alert> = readings.mapNotNull { reading ->
        when {
            reading.temperature > TemperatureLimits.MAX_TEMPERATURE -> Alert(
                id = reading.id,
                type = AlertType.HIGH,
                readingId = reading.id,
                sensorId = reading.sensorId,
                temperature = reading.temperature,
                limit = TemperatureLimits.MAX_TEMPERATURE,
                amount = roundToOneDecimal(reading.temperature - TemperatureLimits.MAX_TEMPERATURE),
                timestamp = reading.timestamp
            )
            reading.temperature < TemperatureLimits.MIN_TEMPERATURE -> Alert(
                id = reading.id,
                type = AlertType.LOW,
                readingId = reading.id,
                sensorId = reading.sensorId,
                temperature = reading.temperature,
                limit = TemperatureLimits.MIN_TEMPERATURE,
                amount = roundToOneDecimal(TemperatureLimits.MIN_TEMPERATURE - reading.temperature),
                timestamp = reading.timestamp
            )
            else -> null
        }
    }

    private fun addReading(time: Date) {
        tick++
        val target = when ((tick / READINGS_PER_PHASE) % 4) {
            1 -> 33.0 // hot car
            3 -> 12.0 // cold evening outside
            else -> 22.0 // normal
        }
        currentTemperature += (target - currentTemperature) * 0.3 + Random.nextDouble(-0.5, 0.5)
        readings.add(
            Reading(
                id = nextId++,
                sensorId = 1,
                temperature = roundToOneDecimal(currentTemperature),
                timestamp = formatter.format(time)
            )
        )
    }

    private fun roundToOneDecimal(value: Double): Double = (value * 10).roundToInt() / 10.0
}
