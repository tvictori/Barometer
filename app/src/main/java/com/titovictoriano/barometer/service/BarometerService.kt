package com.titovictoriano.barometer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.titovictoriano.barometer.data.PressureDatabase
import com.titovictoriano.barometer.data.PressureReading
import kotlinx.coroutines.*

class BarometerService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var pressureSensor: Sensor? = null
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // Sample every 10 minutes; track last save time to avoid flooding DB
    private var lastSaveTime = 0L
    private val sampleIntervalMs = 10 * 60 * 1000L

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Monitoring pressure..."))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        pressureSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        // Prune old data once on start
        serviceScope.launch {
            val db = PressureDatabase.getInstance(applicationContext)
            val cutoff = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
            db.pressureDao().deleteOlderThan(cutoff)
        }
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_PRESSURE) return
        val hPa = event.values[0]
        val now = System.currentTimeMillis()

        // Only save a reading every sampleIntervalMs
        if (now - lastSaveTime < sampleIntervalMs) return
        lastSaveTime = now

        serviceScope.launch {
            val db = PressureDatabase.getInstance(applicationContext)
            db.pressureDao().insert(PressureReading(hPa = hPa, timestamp = now))
        }

        updateNotification("%.1f hPa".format(hPa))
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ── Notification helpers ──────────────────────────────────────────────────

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Barometer",
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Background pressure monitoring" }
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Barometer")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()

    private fun updateNotification(text: String) {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIFICATION_ID, buildNotification(text))
    }

    companion object {
        const val CHANNEL_ID      = "barometer_channel"
        const val NOTIFICATION_ID = 1
    }
}
