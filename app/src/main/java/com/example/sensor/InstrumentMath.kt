package com.example.sensor

import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

object InstrumentMath {

    private val CARDINALS = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")

    fun normalizeHeadingDegrees(degrees: Float): Float {
        if (degrees.isNaN() || degrees.isInfinite()) return 0f
        var normalized = degrees % 360f
        if (normalized < 0f) normalized += 360f
        if (normalized >= 360f) normalized -= 360f
        return normalized
    }

    fun cardinalDirection(degrees: Float): String {
        val normalized = normalizeHeadingDegrees(degrees)
        val index = ((normalized + 22.5f) / 45f).toInt() % CARDINALS.size
        return CARDINALS[index]
    }

    fun smoothAngleDegrees(current: Float, target: Float, alpha: Float = 0.18f): Float {
        val currentNorm = normalizeHeadingDegrees(current)
        val targetNorm = normalizeHeadingDegrees(target)
        var delta = targetNorm - currentNorm
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        return normalizeHeadingDegrees(currentNorm + alpha * delta)
    }

    fun computeTiltDegrees(gx: Float, gy: Float, gz: Float): Pair<Float, Float> {
        val yzMag = hypot(gy.toDouble(), gz.toDouble())
        val xzMag = hypot(gx.toDouble(), gz.toDouble())
        val xDeg = Math.toDegrees(atan2(gx.toDouble(), yzMag)).toFloat().coerceIn(-90f, 90f)
        val yDeg = Math.toDegrees(atan2(gy.toDouble(), xzMag)).toFloat().coerceIn(-90f, 90f)
        return xDeg to yDeg
    }

    fun isLevel(xTiltDeg: Float, yTiltDeg: Float, thresholdDeg: Float = 1.5f): Boolean {
        return hypot(xTiltDeg.toDouble(), yTiltDeg.toDouble()) < thresholdDeg
    }

    fun formatHeadingDegrees(degrees: Float): String {
        val normalized = normalizeHeadingDegrees(degrees)
        // Round to 1 decimal place and handle 360.0 -> 0.0
        val tenths = (normalized * 10f).roundToInt() % 3600
        return String.format(Locale.US, "%.1f°", tenths / 10f)
    }

    fun formatSignedDegrees(degrees: Float): String {
        val safe = if (degrees.isNaN() || degrees.isInfinite()) 0f else degrees
        val hundredths = (safe * 100f).roundToInt()
        if (hundredths == 0) {
            return "+0.00°"
        }
        val sign = if (hundredths > 0) "+" else "-"
        val absValue = abs(hundredths) / 100f
        return String.format(Locale.US, "%s%.2f°", sign, absValue)
    }

    fun formatCoordinate(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "--.----"
        return String.format(Locale.US, "%.4f", value)
    }
}
