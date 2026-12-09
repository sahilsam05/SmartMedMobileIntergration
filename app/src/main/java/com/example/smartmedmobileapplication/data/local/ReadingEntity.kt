package com.example.smartmedmobileapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.smartmedmobileapplication.model.Reading

/**
 * Room Database Entity for local persistent storage of readings
 * (Fulfills Room DB Independent Learning requirement in Project Brief).
 */
@Entity(tableName = "readings")
data class ReadingEntity(
    @PrimaryKey val id: Int,
    val sensorId: Int,
    val temperature: Double,
    val timestamp: String
)

fun ReadingEntity.toReading(): Reading {
    return Reading(
        id = id,
        sensorId = sensorId,
        temperature = temperature,
        timestamp = timestamp
    )
}

fun Reading.toEntity(): ReadingEntity {
    return ReadingEntity(
        id = id,
        sensorId = sensorId,
        temperature = temperature,
        timestamp = timestamp
    )
}
