package com.cat.client

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeConfigsRegistryBridgeTest {
    @Test fun reviewedV2goSourcesReachExistingFreeConfigUiPipeline() {
        val sources = FreeConfigs.sources()
        val vless = sources.single { it.id == "v2go-vless" }
        val trojan = sources.single { it.id == "v2go-trojan" }
        assertTrue(vless.urls.any { it == CommunitySourceRegistry.sources.single { source -> source.id == vless.id }.url })
        assertTrue(trojan.urls.any { it == CommunitySourceRegistry.sources.single { source -> source.id == trojan.id }.url })
        assertEquals(250, vless.limit)
        assertEquals(250, trojan.limit)
        assertFalse(vless.urls.any { it.startsWith("http://") })
    }

    @Test fun keepsExistingFeedsAndAddsCommunityAndConfigForge() {
        val ids = FreeConfigs.sources().map { it.id }
        val kept = listOf(
            "freevlessnode", "v2go-vless", "v2go-trojan", "morpheusadam", "morpheusadam-iran",
            "radikal", "epodonios", "aliilapro", "mahdibland", "aras-free-warp",
        )
        val added = listOf(
            "radikal-top100", "mahdibland-v2ray", "barry-far", "hiztin-1", "hiztin-2",
            "igareck-rus", "zieng2", "ripaojiedian", "pawdroid", "peasoft", "roosterkid",
            "aviamastersgh", "free-nodes-io", "lalatinahub", "alirewa", "radarhub",
            "configforge-all", "configforge-vless",
            "v2raycollector-iran", "multiproxy-fetcher", "proxycollector",
            "solispirit", "hin-vpn", "ermaozi", "openray", "cidvpn",
        )
        kept.forEach { assertTrue(it, ids.contains(it)) }
        added.forEach { assertTrue(it, ids.contains(it)) }
        assertEquals(ids.size, ids.distinct().size)
        FreeConfigs.sources().forEach { source ->
            assertTrue(source.id, source.urls.isNotEmpty() && source.urls.all { it.startsWith("https://") })
        }
        assertTrue(
            FreeConfigs.sources().single { it.id == "configforge-all" }.urls.any {
                it.contains("ShatakVPN/ConfigForge-V2Ray") && it.contains("configs/all.txt")
            },
        )
    }
}
