package com.v2ray.ang.ui.main

import com.v2ray.ang.ui.mobile.main.component.chartScale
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
    @org.junit.Test
    fun levelsFollowThresholds() {
        org.junit.Assert.assertEquals(com.v2ray.ang.ui.mobile.main.component.PingLevel.Untested, com.v2ray.ang.ui.mobile.main.component.pingLevel(0))
        org.junit.Assert.assertEquals(com.v2ray.ang.ui.mobile.main.component.PingLevel.Failed, com.v2ray.ang.ui.mobile.main.component.pingLevel(-1))
        org.junit.Assert.assertEquals(com.v2ray.ang.ui.mobile.main.component.PingLevel.Good, com.v2ray.ang.ui.mobile.main.component.pingLevel(199))
        org.junit.Assert.assertEquals(com.v2ray.ang.ui.mobile.main.component.PingLevel.Medium, com.v2ray.ang.ui.mobile.main.component.pingLevel(200))
        org.junit.Assert.assertEquals(com.v2ray.ang.ui.mobile.main.component.PingLevel.High, com.v2ray.ang.ui.mobile.main.component.pingLevel(500))
    }

    @org.junit.Test
    fun durationFormatsAsClock() {
        org.junit.Assert.assertEquals("01:02:03", com.v2ray.ang.ui.mobile.main.component.formatDuration(3_723_000))
    }
}
