package com.cat.client

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** beta340: scanner page-load quality, custom-domain attach helpers, MCI/Irancell SNI pick. */
class Beta340PageLoadAndDomainTest {
    @Test
    fun customDomainRejectsPlatformNamesAndJunk() {
        assertEquals("vpn.example.com", WorkerCustomDomain.normalizeHost("https://VPN.Example.com/path"))
        assertEquals("vpn.example.com", WorkerCustomDomain.normalizeHost("vpn.example.com:443"))
        assertEquals(null, WorkerCustomDomain.normalizeHost("catpanel.workers.dev"))
        assertEquals(null, WorkerCustomDomain.normalizeHost("foo.pages.dev"))
        assertEquals(null, WorkerCustomDomain.normalizeHost("x.vercel.app"))
        assertEquals(null, WorkerCustomDomain.normalizeHost("not a host"))
        assertEquals(listOf("vpn.example.com", "example.com"), WorkerCustomDomain.zoneCandidates("vpn.example.com"))
    }

    @Test
    fun panelSniPrefersCustomDomainOverWorkersDev() {
        assertEquals(
            "vpn.example.com",
            PanelSniPick.preferred(listOf("catpanel.workers.dev", "vpn.example.com", "skk.moe")),
        )
        assertEquals("catpanel.workers.dev", PanelSniPick.preferred(listOf("catpanel.workers.dev")))
        assertEquals(
            listOf("vpn.example.com", "catpanel.workers.dev"),
            PanelSniPick.ranked(listOf("catpanel.workers.dev", "vpn.example.com")),
        )
    }

    @Test
    fun speedWithoutPageLoadNeverOutranksAWorkingPage() {
        val speedOnly = IpScanner.ScanResult(
            ip = "188.114.98.1", pingMs = 20, sni = "speed.cloudflare.com",
            tlsOk = true, verifyTls = true, speedBps = 8_000_000, uploadBps = 3_000_000, pageOk = false,
        )
        val page = IpScanner.ScanResult(
            ip = "104.16.1.1", pingMs = 80, sni = "vpn.example.com",
            tlsOk = true, verifyTls = true, speedBps = 400_000, pageOk = true, pageStatus = 200,
        )
        val ranked = listOf(speedOnly, page).sortedWith(IpScanner.qualityComparator())
        assertEquals("104.16.1.1", ranked.first().ip)
        assertEquals(listOf(page), IpScanner.verifiedForPanel(listOf(speedOnly, page)))
        assertTrue(speedOnly.score <= 48)
        assertTrue(page.score >= speedOnly.score)
    }

    @Test
    fun pageOkWithoutWebsocketLosesToARealTunnel() {
        val pageOnly = IpScanner.ScanResult(
            ip = "104.16.1.1", pingMs = 40, sni = "vpn.example.com",
            tlsOk = true, verifyTls = true, pageOk = true, pageStatus = 200, wsOk = false,
        )
        val tunnel = IpScanner.ScanResult(
            ip = "104.16.2.2", pingMs = 90, sni = "vpn.example.com",
            tlsOk = true, verifyTls = true, pageOk = true, pageStatus = 200, wsOk = true, wsStatus = 101,
        )
        val ranked = listOf(pageOnly, tunnel).sortedWith(IpScanner.qualityComparator())
        assertEquals("104.16.2.2", ranked.first().ip)
        assertEquals(listOf(tunnel), IpScanner.verifiedForPanel(listOf(pageOnly, tunnel)))
        assertTrue(pageOnly.score <= 56)
        assertTrue(tunnel.score >= pageOnly.score)
    }

    @Test
    fun panelLikeSniIsTheWorkerOrCustomDomainNotSpeedTest() {
        assertTrue(IpScanner.isPanelLikeSni("catpanel.workers.dev"))
        assertTrue(IpScanner.isPanelLikeSni("vpn.example.com"))
        assertFalse(IpScanner.isPanelLikeSni("skk.moe"))
        assertFalse(IpScanner.isPanelLikeSni("speed.cloudflare.com"))
        assertFalse(IpScanner.isPanelLikeSni("1.2.3.4"))
    }

    @Test
    fun mciAndIrancellStartingRangesStayScannable() {
        val mci = OperatorScanHints.startRanges(MobileCarrier.MCI.id)
        val irancell = OperatorScanHints.startRanges(MobileCarrier.IRANCELL.id)
        assertTrue(mci.any { it.contains(':') })
        assertTrue(mci.any { it.startsWith("104.16.") })
        assertTrue(irancell.any { it.startsWith("188.114.") })
        assertTrue((mci + irancell).all { Regex("^\\d{1,3}(\\.\\d{1,3}){3}(/\\d{1,2})?$").matches(it) || (it.contains(':') && Regex("^[0-9a-fA-F:]+$").matches(it)) })
    }

    @Test
    fun panelSourceHasAttachRouteAndVersion() {
        val w = listOf(
            java.io.File("app/src/main/assets/panels/catclient.worker.js"),
            java.io.File("src/main/assets/panels/catclient.worker.js"),
        ).first { it.isFile }.readText()
        assertTrue(w.contains("CAT_PANEL_VERSION = '6.98.8'"))
        // CI copies the minified paste artifact over catclient.worker.js before JVM tests.
        if (w.contains("lean single-file")) {
            assertTrue(w.contains("/api/domain-attach"))
            assertTrue(w.contains("function attachWorkerDomain"))
            assertTrue(w.contains("id=\"btnDomAttach\""))
            assertTrue(w.contains("fallbackHost"))
            assertTrue(w.contains("function normalizeCustomCdns"))
            assertTrue(w.contains("function operatorPoolIps"))
            assertTrue(w.contains("['fastly','gcore','akamai']"))
            assertTrue(w.contains("id=\"cdnSave\""))
            assertTrue(w.contains("id=\"opMciIps\""))
            assertTrue(w.contains("?op=mci"))
            assertTrue(w.contains("customCdns"))
        }
    }
}
