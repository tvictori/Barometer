package com.titovictoriano.barometer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pressure_readings")
data class PressureReading(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hPa: Float,
    val timestamp: Long = System.currentTimeMillis()
)
