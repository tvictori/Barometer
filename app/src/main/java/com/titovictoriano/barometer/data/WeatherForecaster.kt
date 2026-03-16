package com.titovictoriano.barometer.data

data class ForecastResult(
    val label: String,
    val description: String,
    val trend: Trend
)

enum class Trend { RISING_FAST, RISING, STABLE, FALLING, FALLING_FAST }

object WeatherForecaster {

    // Standard meteorological thresholds (hPa over 3 hours)
    fun forecast(readings: List<PressureReading>): ForecastResult? {
        if (readings.size < 2) return null

        val now = System.currentTimeMillis()
        val threeHoursAgo = now - 3 * 60 * 60 * 1000L

        val recent = readings.firstOrNull() ?: return null
        val older = readings.lastOrNull { it.timestamp <= threeHoursAgo } ?: readings.last()

        val delta = recent.hPa - older.hPa

        return when {
            delta > 3.0f  -> ForecastResult("Clear & stable",   "Pressure rising sharply — fair weather ahead",  Trend.RISING_FAST)
            delta > 1.0f  -> ForecastResult("Improving",        "Pressure rising — conditions should improve",   Trend.RISING)
            delta < -3.0f -> ForecastResult("Storm likely",     "Pressure dropping sharply — expect rain/storms", Trend.FALLING_FAST)
            delta < -1.0f -> ForecastResult("Deteriorating",    "Pressure falling — weather may worsen",          Trend.FALLING)
            else          -> ForecastResult("Steady",           "Pressure stable — current conditions holding",   Trend.STABLE)
        }
    }

    // Sea-level pressure reference: 1013.25 hPa
    fun pressureCategory(hPa: Float): String = when {
        hPa > 1022f -> "High pressure"
        hPa < 1000f -> "Low pressure"
        else        -> "Normal pressure"
    }
}
