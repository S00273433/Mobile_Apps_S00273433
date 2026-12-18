package com.example.mobile_apps_s00273433.sensors

import java.util.Locale
import kotlin.math.*

const val LEVEL_TOLERANCE_DEG = 1.0f

data class LevelReading(val xDegrees: Float, val yDegrees: Float)
{
    val worstDegrees: Float get() = max(abs(xDegrees), abs(yDegrees))
}

fun lowPass(input: FloatArray, previous: FloatArray?, alpha: Float = 0.15f):
        FloatArray {
    if (previous == null) return input.copyOf()
    return FloatArray(input.size) { i -> previous[i] + alpha * (input[i] -
            previous[i]) }
}

fun levelReading(x: Float, y: Float, z: Float): LevelReading = LevelReading(
    xDegrees = toDegrees(atan2(x, abs(z))),
    yDegrees = toDegrees(atan2(y, abs(z))),
)

fun isLevel(degrees: Float): Boolean = abs(degrees) <= LEVEL_TOLERANCE_DEG

fun luxLabel(lux: Float): String = when {
    lux < 50f -> "Very dim"
    lux < 200f -> "Dim: too dark for detailed work"
    lux < 500f -> "Good for general work"
    else -> "Bright: good for detailed work"
}

fun formatDegrees(degrees: Float): String = String.format(Locale.US, "%.1f°",abs(degrees))

private fun toDegrees(radians: Float): Float =
    Math.toDegrees(radians.toDouble()).toFloat()
