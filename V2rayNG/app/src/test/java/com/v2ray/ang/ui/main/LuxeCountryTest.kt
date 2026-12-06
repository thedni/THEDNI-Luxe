package com.v2ray.ang.ui.main

import com.v2ray.ang.dto.ConnectionTestResult
import com.v2ray.ang.ui.mobile.main.MainStatus
import com.v2ray.ang.ui.mobile.main.component.countryCodeFromEndpoint
import com.v2ray.ang.ui.mobile.main.component.countryCodeFromRemarks
import com.v2ray.ang.ui.mobile.main.component.displayedCountryCode
import com.v2ray.ang.ui.mobile.main.component.flagEmoji
import com.v2ray.ang.ui.mobile.main.component.pingBarFraction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class LuxeCountryTest {
    @Test
    fun readsFlagEmojiAndNamesInBothLanguages() {
        assertEquals("CA", countryCodeFromRemarks("${flagEmoji("CA")} server 1"))
        assertEquals("DE", countryCodeFromRemarks("VIP-Germany-2"))
        assertEquals("FI", countryCodeFromRemarks("سرور فنلاند"))
        assertEquals("NL", countryCodeFromRemarks("هلند ویژه"))
        assertEquals("GB", countryCodeFromRemarks("UK | fast"))
    }

    @Test
    fun doesNotGuessFromPartsOfWords() {
        assertNull(countryCodeFromRemarks("Ukraine"))
        assertNull(countryCodeFromRemarks("my server"))
        assertNull(countryCodeFromRemarks(null))
    }

    @Test
    fun exitCountryWinsOnlyWhileRunning() {
        val tested = MainStatus.ConnectionTest(ConnectionTestResult(delayMillis = 90, country = "us"))
        assertEquals("US", displayedCountryCode(true, tested, "Germany"))
        assertEquals("DE", displayedCountryCode(false, tested, "Germany"))
        assertEquals("FR", countryCodeFromEndpoint("France"))
    }

    @Test
    fun pingBarGrowsWithSpeed() {
        assertEquals(0f, pingBarFraction(0))
        assertEquals(0.12f, pingBarFraction(-1))
        assertEquals(0.12f, pingBarFraction(5000))
        assertEquals(0.9f, pingBarFraction(150), 0.001f)
    }
}

class LuxeMapInfoTest {
    @org.junit.jupiter.api.Test
    fun trafficIsReadFromRemarks() {
        org.junit.jupiter.api.Assertions.assertEquals("85.63 GB", com.v2ray.ang.ui.mobile.main.component.trafficFromRemarks("vip_137574 85.63 GB"))
        org.junit.jupiter.api.Assertions.assertNull(com.v2ray.ang.ui.mobile.main.component.trafficFromRemarks("All Net - Tunnel 2"))
    }
}
