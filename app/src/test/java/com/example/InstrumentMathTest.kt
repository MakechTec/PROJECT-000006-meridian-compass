package com.example

import com.example.sensor.InstrumentMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstrumentMathTest {

    @Test
    fun normalizeHeadingDegrees_wrapsNegativeAndOverflowValues() {
        assertEquals(0f, InstrumentMath.normalizeHeadingDegrees(360f), 0.001f)
        assertEquals(270f, InstrumentMath.normalizeHeadingDegrees(-90f), 0.001f)
        assertEquals(45f, InstrumentMath.normalizeHeadingDegrees(405f), 0.001f)
        assertEquals(0f, InstrumentMath.normalizeHeadingDegrees(Float.NaN), 0.001f)
    }

    @Test
    fun cardinalDirection_mapsAllEightSectorsAccurately() {
        assertEquals("N", InstrumentMath.cardinalDirection(0f))
        assertEquals("N", InstrumentMath.cardinalDirection(350f))
        assertEquals("NE", InstrumentMath.cardinalDirection(45f))
        assertEquals("E", InstrumentMath.cardinalDirection(90f))
        assertEquals("SE", InstrumentMath.cardinalDirection(135f))
        assertEquals("S", InstrumentMath.cardinalDirection(180f))
        assertEquals("SW", InstrumentMath.cardinalDirection(225f))
        assertEquals("W", InstrumentMath.cardinalDirection(270f))
        assertEquals("NW", InstrumentMath.cardinalDirection(315f))
    }

    @Test
    fun smoothAngleDegrees_takesShortestPathAcrossNorth() {
        val smoothed = InstrumentMath.smoothAngleDegrees(current = 358f, target = 2f, alpha = 0.5f)
        assertEquals(0f, smoothed, 0.01f)

        val reverseSmoothed = InstrumentMath.smoothAngleDegrees(current = 2f, target = 358f, alpha = 0.5f)
        assertEquals(0f, reverseSmoothed, 0.01f)
    }

    @Test
    fun computeTiltDegrees_flatReturnsZero() {
        val (xTilt, yTilt) = InstrumentMath.computeTiltDegrees(0f, 0f, 9.81f)
        assertEquals(0f, xTilt, 0.01f)
        assertEquals(0f, yTilt, 0.01f)
        assertTrue(InstrumentMath.isLevel(xTilt, yTilt))
    }

    @Test
    fun computeTiltDegrees_tiltedReturnsExpectedSignsAndNonLevel() {
        val (xTilt, yTilt) = InstrumentMath.computeTiltDegrees(4.9f, -2.5f, 8.1f)
        assertTrue(xTilt > 20f)
        assertTrue(yTilt < -10f)
        assertFalse(InstrumentMath.isLevel(xTilt, yTilt))
    }

    @Test
    fun formattingFunctions_produceExpectedStrings() {
        assertEquals("0.0°", InstrumentMath.formatHeadingDegrees(359.98f))
        assertEquals("142.5°", InstrumentMath.formatHeadingDegrees(142.54f))
        assertEquals("+0.00°", InstrumentMath.formatSignedDegrees(-0.001f))
        assertEquals("+4.25°", InstrumentMath.formatSignedDegrees(4.25f))
        assertEquals("-3.75°", InstrumentMath.formatSignedDegrees(-3.75f))
        assertEquals("37.7749", InstrumentMath.formatCoordinate(37.77491))
        assertEquals("-122.4194", InstrumentMath.formatCoordinate(-122.41942))
    }
}
