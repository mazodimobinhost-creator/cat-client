package com.cat.client

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PanelCatalogGuideTest {
    @Test fun nightlineZarpAndFoxholeAreGuidesNotUploadedWorkers() {
        val ids = CloudflareWorker.PANELS.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        listOf("zeus", "spider", "3x-ui", "nightline", "zarp", "foxhole").forEach { id ->
            val panel = CloudflareWorker.byId(id)!!
            assertEquals(id, CloudflareWorker.DeployKind.GUIDE, panel.deployKind)
            assertTrue(id, panel.url.startsWith("https://github.com/"))
        }
        assertEquals("https://github.com/youdidking/NightLine", CloudflareWorker.byId("nightline")!!.url)
        assertEquals("https://github.com/ZarpVPN/Zarp", CloudflareWorker.byId("zarp")!!.url)
        assertEquals("https://github.com/DierCohen/foxhole-vpn", CloudflareWorker.byId("foxhole")!!.url)
    }
}
