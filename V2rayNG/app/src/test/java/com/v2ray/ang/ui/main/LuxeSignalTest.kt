package com.v2ray.ang.ui.main

import com.v2ray.ang.ui.mobile.main.component.PingLevel
import com.v2ray.ang.ui.mobile.main.component.chartScale
import com.v2ray.ang.ui.mobile.main.component.formatDuration
import com.v2ray.ang.ui.mobile.main.component.pingLevel
import com.v2ray.ang.ui.mobile.main.component.tail
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LuxeSignalTest {
    @Test
    fun scaleKeepsFloorAndRoundsUp() {
        assertEquals(150f, chartScale(emptyList(), 150f, 50f))
        assertEquals(150f, chartScale(listOf(90f), 150f, 50f))
        assertEquals(250f, chartScale(listOf(90f, 201f), 150f, 50f))
    }

    @Test
    fun tailKeepsNewestValues() {
        assertEquals(listOf(3f, 4f), listOf(1f, 2f, 3f, 4f).tail(2))
        assertEquals(listOf(1f), listOf(1f).tail(5))
    }
}

class LuxePingLevelTest {
    @Test
    fun levelsFollowThresholds() {
        assertEquals(PingLevel.Untested, pingLevel(0))
        assertEquals(PingLevel.Failed, pingLevel(-1))
        assertEquals(PingLevel.Good, pingLevel(199))
        assertEquals(PingLevel.Medium, pingLevel(200))
        assertEquals(PingLevel.High, pingLevel(500))
    }

    @Test
    fun durationFormatsAsClock() {
        assertEquals("01:02:03", formatDuration(3_723_000))
    }
}
