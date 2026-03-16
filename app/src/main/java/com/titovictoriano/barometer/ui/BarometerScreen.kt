package com.titovictoriano.barometer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titovictoriano.barometer.data.PressureReading
import com.titovictoriano.barometer.data.Trend
import com.titovictoriano.barometer.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BarometerScreen(viewModel: BarometerViewModel) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "BAROMETER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 6.sp,
            color = TextSecondary,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(4.dp))

        if (!state.sensorAvailable) {
            NoSensorCard()
            return@Column
        }

        PressureDisplay(hPa = state.currentHPa, category = state.pressureCategory)

        Spacer(modifier = Modifier.height(4.dp))

        state.forecast?.let { ForecastCard(it) } ?: NeedMoreDataCard()

        if (state.history.size >= 2) {
            PressureChart(readings = state.history.reversed())
        }
    }
}

@Composable
private fun PressureDisplay(hPa: Float?, category: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderColor, RoundedCornerShape(4.dp))
            .padding(vertical = 32.dp, horizontal = 24.dp)
    ) {
        Text(
            text = if (hPa != null) "%.1f".format(hPa) else "––––",
            fontSize = 80.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.Default,
            color = GreenPhosphor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "hPa",
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 4.sp,
            color = TextSecondary
        )
        if (category.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = category.uppercase(),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 3.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ForecastCard(forecast: com.titovictoriano.barometer.data.ForecastResult) {
    val (accentColor, bgColor) = when (forecast.trend) {
        Trend.RISING_FAST  -> GreenPhosphor to GreenFaint
        Trend.RISING       -> GreenPhosphor to GreenFaint
        Trend.STABLE       -> TextSecondary to SurfaceMid
        Trend.FALLING      -> RedAlert      to RedFaint
        Trend.FALLING_FAST -> RedAlert      to RedFaint
    }

    val icon = when (forecast.trend) {
        Trend.RISING_FAST  -> "▲▲"
        Trend.RISING       -> "▲"
        Trend.STABLE       -> "◆"
        Trend.FALLING      -> "▼"
        Trend.FALLING_FAST -> "▼▼"
    }

    val showWarning = forecast.trend == Trend.FALLING || forecast.trend == Trend.FALLING_FAST

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (showWarning) {
                WarningTriangle(color = accentColor, sizeDp = 36)
            } else {
                Text(
                    text = icon,
                    fontSize = 22.sp,
                    color = accentColor,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(48.dp)
                .background(accentColor.copy(alpha = 0.25f))
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = forecast.label.uppercase(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp,
                color = accentColor
            )
            Text(
                text = forecast.description,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                color = TextSecondary,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun WarningTriangle(color: Color, sizeDp: Int) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 2.5f * density

        val triangle = Path().apply {
            moveTo(w / 2f, h * 0.08f)
            lineTo(w * 0.96f, h * 0.92f)
            lineTo(w * 0.04f, h * 0.92f)
            close()
        }
        drawPath(triangle, color = color.copy(alpha = 0.15f), style = Fill)
        drawPath(triangle, color = color, style = Stroke(width = stroke))

        drawLine(
            color = color,
            start = Offset(w / 2f, h * 0.38f),
            end   = Offset(w / 2f, h * 0.67f),
            strokeWidth = stroke
        )
        drawCircle(color = color, radius = stroke * 0.9f, center = Offset(w / 2f, h * 0.76f))
    }
}

@Composable
private fun PressureChart(readings: List<PressureReading>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderColor, RoundedCornerShape(4.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "24H TREND",
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 3.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            val w = size.width
            val h = size.height
            val values = readings.map { it.hPa }
            val minVal = values.min() - 1.5f
            val maxVal = values.max() + 1.5f
            val range = (maxVal - minVal).coerceAtLeast(1f)

            fun xFor(i: Int) = i.toFloat() / (values.size - 1).coerceAtLeast(1) * w
            fun yFor(v: Float) = h - ((v - minVal) / range * h)

            repeat(4) { i ->
                val y = h * i / 3f
                drawLine(
                    color = BorderColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
            }

            val firstVal = values.first()
            val lastVal = values.last()
            val delta = lastVal - firstVal
            val lineColor = when {
                delta > 0.5f  -> GreenPhosphor
                delta < -0.5f -> RedAlert
                else          -> TextSecondary
            }
            val fillColor = when {
                delta > 0.5f  -> GreenPhosphor.copy(alpha = 0.08f)
                delta < -0.5f -> RedAlert.copy(alpha = 0.08f)
                else          -> TextSecondary.copy(alpha = 0.05f)
            }

            if (values.size >= 2) {
                val fillPath = Path().apply {
                    moveTo(xFor(0), h)
                    values.forEachIndexed { i, v -> lineTo(xFor(i), yFor(v)) }
                    lineTo(xFor(values.size - 1), h)
                    close()
                }
                drawPath(fillPath, color = fillColor, style = Fill)
            }

            if (values.size >= 2) {
                val linePath = Path().apply {
                    values.forEachIndexed { i, v ->
                        if (i == 0) moveTo(xFor(i), yFor(v))
                        else lineTo(xFor(i), yFor(v))
                    }
                }
                drawPath(linePath, color = lineColor, style = Stroke(width = 2.5f))
            }

            values.forEachIndexed { i, v ->
                drawCircle(
                    color = lineColor,
                    radius = 3f,
                    center = Offset(xFor(i), yFor(v))
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf(readings.first(), readings.last()).forEach { r ->
                Text(
                    text = fmt.format(Date(r.timestamp)),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun NeedMoreDataCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceMid)
            .border(1.dp, BorderColor, RoundedCornerShape(4.dp))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "COLLECTING DATA\nForecast available after ~3h of readings",
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun NoSensorCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(RedFaint)
            .border(1.dp, RedAlert.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "NO SENSOR DETECTED\nBarometric pressure sensor not found",
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
            color = RedAlert,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}