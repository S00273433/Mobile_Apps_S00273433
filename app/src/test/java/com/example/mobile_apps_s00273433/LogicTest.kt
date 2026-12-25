package com.example.mobile_apps_s00273433

import com.example.mobile_apps_s00273433.sensors.LevelReading
import com.example.mobile_apps_s00273433.sensors.isLevel
import com.example.mobile_apps_s00273433.sensors.levelReading
import com.example.mobile_apps_s00273433.sensors.lowPass
import com.example.mobile_apps_s00273433.sensors.luxLabel
import com.example.mobile_apps_s00273433.util.validateTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

private fun tilted(degrees: Double): LevelReading {
    val r = Math.toRadians(degrees)
    return levelReading((9.81 * sin(r)).toFloat(), 0f, (9.81 * cos(r)).toFloat())
}

class LogicTest {

    @Test
    fun flatPhone_isLevel() {
        val reading = levelReading(0f, 0f, 9.81f)
        assertEquals(0f, reading.worstDegrees, 0.01f)
        assertTrue(isLevel(reading.worstDegrees))
    }

    @Test
    fun twoDegreeTilt_isMeasured_andNotLevel() {
        val reading = tilted(2.0)
        assertEquals(2f, reading.xDegrees, 0.05f)
        assertFalse(isLevel(reading.worstDegrees))
    }

    @Test
    fun halfDegreeTilt_isWithinTolerance() {
        assertTrue(isLevel(tilted(0.5).worstDegrees))
    }

    @Test
    fun lowPass_firstValuePassesThrough_thenMovesPartway() {
        val first = lowPass(floatArrayOf(10f), previous = null)
        assertEquals(10f, first[0], 0.0001f)
        val next = lowPass(floatArrayOf(20f), previous = first, alpha = 0.2f)
        assertEquals(12f, next[0], 0.0001f)
    }

    @Test
    fun luxLabel_matchesRanges() {
        assertEquals("Very dim", luxLabel(10f))
        assertEquals("Good for general work", luxLabel(300f))
        assertEquals("Bright: good for detailed work", luxLabel(800f))
    }

    @Test
    fun blankTitle_isRejected_normalTitleAccepted() {
        assertNotNull(validateTitle("   "))
        assertNull(validateTitle("Hang shelves"))
    }
}
