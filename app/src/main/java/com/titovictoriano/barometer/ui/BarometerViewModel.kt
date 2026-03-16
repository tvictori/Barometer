package com.titovictoriano.barometer.ui

import android.app.Application
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.titovictoriano.barometer.data.ForecastResult
import com.titovictoriano.barometer.data.PressureDatabase
import com.titovictoriano.barometer.data.PressureReading
import com.titovictoriano.barometer.data.WeatherForecaster
import com.titovictoriano.barometer.service.BarometerService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class BarometerUiState(
    val currentHPa: Float? = null,
    val pressureCategory: String = "",
    val forecast: ForecastResult? = null,
    val history: List<PressureReading> = emptyList(),
    val sensorAvailable: Boolean = true
)

class BarometerViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PressureDatabase.getInstance(application)
    private val dao = db.pressureDao()

    private val since = System.currentTimeMillis() - 24 * 60 * 60 * 1000L

    val uiState: StateFlow<BarometerUiState> = dao
        .getReadingsSince(since)
        .map { readings ->
            val latest = readings.firstOrNull()
            BarometerUiState(
                currentHPa        = latest?.hPa,
                pressureCategory  = latest?.let { WeatherForecaster.pressureCategory(it.hPa) } ?: "",
                forecast          = WeatherForecaster.forecast(readings),
                history           = readings,
                sensorAvailable   = hasPressureSensor()
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BarometerUiState(sensorAvailable = hasPressureSensor())
        )

    init {
        startService()
    }

    private fun startService() {
        val intent = Intent(getApplication(), BarometerService::class.java)
        getApplication<Application>().startForegroundService(intent)
    }

    private fun hasPressureSensor(): Boolean {
        val sm = getApplication<Application>()
            .getSystemService(android.content.Context.SENSOR_SERVICE) as SensorManager
        return sm.getDefaultSensor(Sensor.TYPE_PRESSURE) != null
    }

    /** Force-insert the current live reading (for testing / manual refresh) */
    fun refreshNow(hPa: Float) {
        viewModelScope.launch {
            dao.insert(PressureReading(hPa = hPa))
        }
    }
}
