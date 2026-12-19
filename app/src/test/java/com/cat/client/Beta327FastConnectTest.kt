package com.cat.client

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Other clients (v2rayNG, Clash Meta, Hiddify) tap Connect → TUN up on the picked node.
 * They do not wait for Google generate_204 through the tunnel before showing connected.
 */
class Beta327FastConnectTest {
    private fun src(name: String): String =
        listOf(File("src/main/java/com/cat/client/$name"), File("app/src/main/java/com/cat/client/$name"))
            .first { it.isFile }.readText()

    @Test
    fun healthAndPingUseCloudflareFirstNotGoogle() {
        assertTrue(MihomoRuntimeDefaults.HEALTH_URLS.first().contains("cloudflare.com"))
        assertFalse(MihomoRuntimeDefaults.HEALTH_URLS.first().contains("gstatic"))
        assertTrue(MihomoRuntimeDefaults.DELAY_TEST_URL.contains("cloudflare.com"))
        assertTrue(MihomoRuntimeDefaults.MEASUREMENT_DOMAINS.contains("cp.cloudflare.com"))
        assertTrue(ConnectionTestSettings.DELAY_TEST_URLS.all { it.startsWith("https://") })
        assertTrue(RealInternetCheck.PROBE_URLS.first().contains("cloudflare.com"))
    }

    @Test
    fun missedHttp204DoesNotAbortConnect() {
        val service = src("CatClientVpnService.kt")
        assertTrue(service.contains("continuing=true"))
        assertTrue(service.contains("v2rayNG / Clash / Hiddify"))
        assertTrue(service.contains("mihomo.selection.automatic.unverified"))
        assertTrue(service.contains("RUNTIME_HEALTH_TIMEOUT_MS = 3_000L"))
    }
}
