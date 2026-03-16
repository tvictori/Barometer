package com.titovictoriano.barometer.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PressureReading::class], version = 1, exportSchema = false)
abstract class PressureDatabase : RoomDatabase() {

    abstract fun pressureDao(): PressureDao

    companion object {
        @Volatile private var INSTANCE: PressureDatabase? = null

        fun getInstance(context: Context): PressureDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PressureDatabase::class.java,
                    "pressure_db"
                ).build().also { INSTANCE = it }
            }
    }
}
