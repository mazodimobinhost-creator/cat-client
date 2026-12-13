package com.cat.client

import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Beta334WarpHuntAether25FeedTest {

    private fun repoFile(vararg rel: String): File =
        rel.map(::File).first { it.isFile }

    @Test fun handshakeViaAcceptsAnyIsoCountry() {
        assertEquals("TR", Aether25.handshakeVia("tr"))
        assertEquals("JP", Aether25.handshakeVia("JP"))
        assertEquals("AE", Aether25.handshakeVia("ae"))
        assertEquals(null, Aether25.handshakeVia("IR"))
        assertEquals(null, Aether25.handshakeVia("XX"))
        assertEquals("NL", Aether25.nat64("nl"))
        assertEquals(null, Aether25.nat64("TR"))
        assertTrue(FoxCountryNames.codes().containsAll(listOf("DE", "TR", "JP", "AE", "US")))
        assertFalse(FoxCountryNames.codes().contains("IR"))
    }

    @Test fun handshakeViaAndNat64RoundTripInAetherUri() {
        val sel = Aether25.applyToSelection(
            AetherSelection(
                enabled = true,
                mode = AetherMode.MasqueHttp2,
                handshakeVia = "de",
                nat64 = "gb",
                profileName = "Cat-25",
            ),
        )
        assertEquals("DE", sel.handshakeVia)
        assertEquals("h3", sel.masqueTransport)
        assertEquals("GB", sel.nat64)
        val uri = sel.toAetherUri()
        assertTrue(uri, uri.contains("handshake_via=DE"))
        assertTrue(uri, uri.contains("nat64=GB"))
        val parsed = AetherSelection.fromAetherUri(uri)!!
        assertEquals("DE", parsed.handshakeVia)
        assertEquals("GB", parsed.nat64)
        assertEquals("h3", parsed.masqueTransport)
    }

    @Test fun nativeJsonKeepsFirstMasqueSniAndListsTheRest() {
        val json = JSONObject(
            AetherRuntimeConfig(
                AetherMode.MasqueHttp2,
                File("/tmp/aether-25.json"),
                masqueSni = "www.cloudflare.com, www.visa.com",
                handshakeVia = "DE",
                nat64 = "NL",
            ).toNativeJson(),
        )
        assertEquals("www.cloudflare.com", json.getString("masqueSni"))
        assertTrue(json.getString("masqueSniList").contains("www.visa.com"))
        assertEquals("DE", json.getString("handshakeVia"))
        assertEquals("NL", json.getString("nat64"))
        assertFalse(json.optString("masqueSni").contains(","))
    }

    @Test fun warpHuntSeedsPublicUdpPeersAndAmneziaUris() {
        val peers = WarpEndpointHunt.candidates()
        assertTrue(peers.size >= 10)
        peers.forEach {
            assertTrue(it, AetherOperations.isSafePublicPeer(it) || CatWarpFreePlanner.keepExactPeer(it) != null)
            assertFalse(it.contains(":80"))
        }
        val uris = WarpEndpointHunt.huntUris(listOf("162.159.192.1:2408"))
        assertTrue(uris.any { it.startsWith("awg://") && "162.159.192.1:2408" in it })
        assertTrue(uris.any { "jc=5" in it || "i1=" in it })
    }

    @Test fun protonSocksPortsAndAnyCountryLabel() {
        assertTrue(ProtonFreePlanner.LOCAL_SOCKS_PORTS.contains(2080))
        assertTrue(ProtonFreePlanner.LOCAL_SOCKS_PORTS.contains(1819))
        assertTrue(ProtonFreePlanner.rowLabel("# TR-FREE#1", "TR-FREE#1.conf", fa = true).contains("ترکیه"))
        assertEquals("TR", ProtonFreePlanner.countryOfConf("", "TR-FREE#1.conf"))
    }

    @Test fun freeFeedsIncludePublicMixAndPsiphonGainedEastAsia() {
        val ids = FreeConfigs.sources().map { it.id }
        listOf(
            "v2raycollector-iran", "multiproxy-fetcher", "proxycollector",
            "solispirit", "hin-vpn", "ermaozi", "openray", "cidvpn",
        ).forEach { assertTrue(it, ids.contains(it)) }
        assertTrue(PsiphonCarrierConfig.DEFAULT_REGIONS.contains("HK"))
        assertTrue(PsiphonCarrierConfig.DEFAULT_REGIONS.contains("KR"))
        assertTrue(PsiphonCarrierConfig.DEFAULT_REGIONS.contains("AE"))
        assertTrue(repoFile("vps/any-linux.sh", "../vps/any-linux.sh").isFile)
    }

    @Test fun panelLocFetchPullsCountryFeedOnDemand() {
        val worker = repoFile(
            "app/src/main/assets/panels/catclient.worker.js",
            "src/main/assets/panels/catclient.worker.js",
        ).readText()
        assertTrue(worker.contains("async function locFetchCountryFeed"))
        assertTrue(worker.contains("wanwushequ/ProxyIP@main/' + code + '.txt"))
        assertTrue(worker.contains("tr.diam4.ggff.net:443"))
        assertTrue(worker.contains("handshake_via="))
        assertTrue(worker.contains("nat64="))
        assertTrue(worker.contains("id=\"locFetchAll\""))
        assertTrue(worker.contains("turkeycentral|TR|Istanbul"))
        assertTrue(worker.contains("var CAT_ISO="))
        assertTrue(worker.contains("function aeFillCountries"))
        val panel = repoFile("cat-panel.html", "../cat-panel.html").readText()
        assertTrue(panel.contains("id=\"aeNat64\""))
        assertTrue(panel.contains("id=\"aeHs\""))
        assertTrue(panel.contains("id=\"aeRegion\""))
        assertTrue(panel.contains("id=\"locFetchAll\""))
        assertTrue(panel.contains("var CAT_ISO="))
    }

    @Test fun freeConfigPortOfReadsVlessAndVmess() {
        assertEquals(443, FreeConfigs.portOf("vless://uuid@example.com:443?type=tcp#x"))
        assertEquals(8443, FreeConfigs.portOf("trojan://pass@1.2.3.4:8443#n"))
        val vmess = "vmess://" + java.util.Base64.getEncoder().encodeToString(
            """{"add":"example.com","port":2053,"id":"a","aid":0}""".toByteArray(),
        )
        assertEquals(2053, FreeConfigs.portOf(vmess))
        assertTrue(FreeConfigs.isSafePublicLink("vless://uuid@example.com:443"))
    }
}
