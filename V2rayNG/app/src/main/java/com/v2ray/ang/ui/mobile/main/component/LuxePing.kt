package com.v2ray.ang.ui.mobile.main.component

import android.os.SystemClock
import com.v2ray.ang.dto.UrlContentRequest
import com.v2ray.ang.handler.SettingsManager
import com.v2ray.ang.util.HttpUtil

/**
 * Time in milliseconds for one small request through the running proxy, or null if it failed.
 * Blocking: call it off the main thread.
 */
internal fun probeDelayMillis(): Long? {
    val port = SettingsManager.getHttpPort()
    if (port == 0) return null
    val start = SystemClock.elapsedRealtime()
    val body = HttpUtil.getUrlContent(
        UrlContentRequest(
            url = SettingsManager.getDelayTestUrl(),
            timeout = 3000,
            httpPort = port,
            proxyUsername = SettingsManager.getSocksUsername(),
            proxyPassword = SettingsManager.getSocksPassword()
        )
    ) ?: return null
    return SystemClock.elapsedRealtime() - start
}
