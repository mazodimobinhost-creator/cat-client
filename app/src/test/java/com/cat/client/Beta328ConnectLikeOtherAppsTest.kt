package com.cat.client

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Aras, v2rayNG, V2Box, PatchNG: last saved node → TUN up. No subscription download,
 * no app-list scan, no HTTP 204 before Connected, and a missed 204 does not tear the tunnel down.
 */
class Beta328ConnectLikeOtherAppsTest {
    private fun src(name: String): String =
        listOf(File("src/main/java/com/cat/client/$name"), File("app/src/main/java/com/cat/client/$name"))
            .first { it.isFile }.readText()

    @Test
    fun connectUsesCachedSubscriptionAndSkipsAppScanWhenSplitTunnelOff() {
        val config = src("CatClientConfig.kt")
        assertTrue(config.contains("fun snapshotForVpnConnect"))
        assertTrue(config.contains("origin=cache"))
        val service = src("CatClientVpnService.kt")
        assertTrue(service.contains("snapshotForVpnConnect"))
        assertTrue(service.contains("settings.mode == SplitTunnelMode.Off"))
        assertTrue(service.contains("v2rayNG / V2Box / Aras / PatchNG"))
        assertTrue(service.contains("connectFirst=true"))
        assertTrue(service.contains("keepTunnel=true"))
        assertFalse(service.contains("refreshVpn(eventPrefix = \"selfHeal\""))
    }

    @Test
    fun missedHttp204KeepsConnectedLikeOtherApps() {
        assertEquals(VpnState.Started, PostConnectHealthPolicy.preservedRuntimeState(false, -1))
        assertEquals(VpnState.Started, PostConnectHealthPolicy.preservedRuntimeState(true, -1))
        assertEquals(VpnState.Started, PostConnectHealthPolicy.preservedRuntimeState(true, 204))
        assertFalse(PostConnectHealthPolicy.shouldRecover(2, 10_000L, 0L))
        assertTrue(MihomoRuntimeDefaults.HEALTH_URLS.first().contains("cloudflare.com"))
    }

    @Test
    fun tunUsesMixedStackForLowerRtt() {
        val service = src("CatClientVpnService.kt")
        assertTrue(service.contains("MIHOMO_TUN_STACK = \"mixed\""))
        assertFalse(service.contains("MIHOMO_TUN_STACK = \"gvisor\""))
    }
}
