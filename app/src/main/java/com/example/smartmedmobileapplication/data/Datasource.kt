package com.example.smartmedmobileapplication.data

import com.example.smartmedmobileapplication.model.Reading
import com.example.smartmedmobileapplication.model.Sensor

/**
 * Mock data representing what the SmartMed system would generate.
 * The story: an insulin travel case on a day trip that gets left in a warm car
 * at lunchtime, then cools down too much outside in the evening.
 */
class Datasource {

    fun loadSensors(): List<Sensor> = listOf(
        Sensor(id = 1, name = "Travel Case Sensor", location = "Insulin travel case"),
        Sensor(id = 2, name = "Backup Sensor", location = "Spare pen pouch")
    )

    fun loadReadings(): List<Reading> {
        val temperatures = listOf(
            21.4, 21.8, 22.1, 22.6, 23.0, 23.4, 24.1, 25.3,
            26.8, 28.4, 29.6, 30.9, 32.2, 31.4, 29.8, 27.5,
            25.9, 24.2, 22.8, 20.6, 18.3, 16.1, 14.7, 13.9,
            15.2, 17.4, 19.8, 21.0
        )
        return temperatures.mapIndexed { index, temp ->
            val totalMinutes = 8 * 60 + index * 20 // first reading at 08:00, then every 20 minutes
            val hour = (totalMinutes / 60).toString().padStart(2, '0')
            val minute = (totalMinutes % 60).toString().padStart(2, '0')
            Reading(
                id = index + 1,
                sensorId = if (index % 7 == 6) 2 else 1,
                temperature = temp,
                timestamp = "2026-12-05T$hour:$minute:00"
            )
        }.reversed() // newest first, like the SmartMed /readings page
    }

    fun getReading(id: Int): Reading? = loadReadings().find { it.id == id }

    fun getSensor(id: Int): Sensor? = loadSensors().find { it.id == id }
}
