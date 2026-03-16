package com.titovictoriano.barometer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PressureDao {

    @Insert
    suspend fun insert(reading: PressureReading)

    // Last 24 hours of readings, newest first
    @Query("SELECT * FROM pressure_readings WHERE timestamp > :since ORDER BY timestamp DESC")
    fun getReadingsSince(since: Long): Flow<List<PressureReading>>

    // Most recent single reading
    @Query("SELECT * FROM pressure_readings ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): PressureReading?

    // Delete readings older than 24 hours to keep DB small
    @Query("DELETE FROM pressure_readings WHERE timestamp < :cutoff")
    suspend fun deleteOlderThan(cutoff: Long)
}
