package com.cat.client

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** beta333 — one-tap remembers what worked on this line; Proton only with saved configs. */
class Beta333EasyTapLearnProtonTest {
    private fun src(name: String): String =
        listOf(File("src/main/java/com/cat/client/$name"), File("app/src/main/java/com/cat/client/$name"))
            .first { it.isFile }.readText()

    @Test
    fun versionIsBeta333() {
        val gradle = listOf(File("app/build.gradle.kts"), File("build.gradle.kts"))
            .first { it.isFile }.readText()
        assertTrue(gradle.contains("versionCode = 400"))
        assertTrue(gradle.contains("1.10.0-beta333"))
    }

    @Test
    fun defaultOrderUnchangedWithoutProton() {
        assertEquals(
            listOf(
                EasyTapConnectPlan.Engine.WARP,
                EasyTapConnectPlan.Engine.OPERA,
                EasyTapConnectPlan.Engine.VEEPN,
                EasyTapConnectPlan.Engine.PSIPHON,
            ),
            EasyTapConnectPlan.order(orbotReady = false),
        )
        assertEquals(
            listOf(
                EasyTapConnectPlan.Engine.WARP,
                EasyTapConnectPlan.Engine.OPERA,
                EasyTapConnectPlan.Engine.VEEPN,
                EasyTapConnectPlan.Engine.PROTON,
                EasyTapConnectPlan.Engine.PSIPHON,
                EasyTapConnectPlan.Engine.TOR,
            ),
            EasyTapConnectPlan.defaultOrder(orbotReady = true, protonReady = true),
        )
    }

    @Test
    fun learnedEngineGoesFirstUntilTwoMisses() {
        val operaFirst = EasyTapConnectPlan.order(
            orbotReady = false,
            protonReady = false,
            preferred = EasyTapConnectPlan.Engine.OPERA,
            failStreak = 0,
        )
        assertEquals(EasyTapConnectPlan.Engine.OPERA, operaFirst.first())
        assertEquals(
            listOf(
                EasyTapConnectPlan.Engine.OPERA,
                EasyTapConnectPlan.Engine.WARP,
                EasyTapConnectPlan.Engine.VEEPN,
                EasyTapConnectPlan.Engine.PSIPHON,
            ),
            operaFirst,
        )
        assertEquals(
            EasyTapConnectPlan.defaultOrder(orbotReady = false, protonReady = false),
            EasyTapConnectPlan.order(
                orbotReady = false,
                protonReady = false,
                preferred = EasyTapConnectPlan.Engine.OPERA,
                failStreak = EasyTapConnectPlan.FAIL_LIMIT,
            ),
        )
        assertEquals(
            EasyTapConnectPlan.defaultOrder(orbotReady = false, protonReady = true),
            EasyTapConnectPlan.order(
                orbotReady = false,
                protonReady = true,
                preferred = EasyTapConnectPlan.Engine.TOR,
                failStreak = 0,
            ),
        )
    }

    @Test
    fun protonOnlyWhenReadyAndIsNotAether() {
        assertFalse(EasyTapConnectPlan.defaultOrder(false, protonReady = false).contains(EasyTapConnectPlan.Engine.PROTON))
        assertTrue(EasyTapConnectPlan.defaultOrder(false, protonReady = true).contains(EasyTapConnectPlan.Engine.PROTON))
        assertFalse(EasyTapConnectPlan.isAether(EasyTapConnectPlan.Engine.PROTON))
        assertEquals(50_000L, EasyTapConnectPlan.waitMs(EasyTapConnectPlan.Engine.PROTON))
        assertEquals("پروتون", EasyTapConnectPlan.labelFa(EasyTapConnectPlan.Engine.PROTON))
        val off = EasyTapConnectPlan.apply(AetherSelection(enabled = true), EasyTapConnectPlan.Engine.PROTON)
        assertFalse(off.enabled)
    }

    @Test
    fun memoryEncodeRoundTripAndTwoMissesClear() {
        val empty = EasyTapConnectPlan.decodeMemory(null)
        assertNull(empty.preferred)
        assertEquals(0, empty.failStreak)
        val saved = EasyTapConnectPlan.Memory(EasyTapConnectPlan.Engine.OPERA, 1)
        assertEquals(saved, EasyTapConnectPlan.decodeMemory(EasyTapConnectPlan.encodeMemory(saved)))
        val win = EasyTapConnectPlan.rememberSuccess(saved, EasyTapConnectPlan.Engine.VEEPN)
        assertEquals(EasyTapConnectPlan.Engine.VEEPN, win.preferred)
        assertEquals(0, win.failStreak)
        val one = EasyTapConnectPlan.rememberFailure(EasyTapConnectPlan.Memory(EasyTapConnectPlan.Engine.OPERA, 0), EasyTapConnectPlan.Engine.OPERA)
        assertEquals(1, one.failStreak)
        assertEquals(EasyTapConnectPlan.Engine.OPERA, one.preferred)
        val two = EasyTapConnectPlan.rememberFailure(one, EasyTapConnectPlan.Engine.OPERA)
        assertNull(two.preferred)
        assertEquals(0, two.failStreak)
        val ignore = EasyTapConnectPlan.rememberFailure(one, EasyTapConnectPlan.Engine.WARP)
        assertEquals(one, ignore)
        assertEquals("any", EasyTapConnectPlan.lineKey(""))
        assertEquals("mci", EasyTapConnectPlan.lineKey("mci"))
    }

    @Test
    fun uiRemembersLineAndReusesProtonSub() {
        val ui = src("MainActivityEasyTap.kt")
        assertTrue(ui.contains("easyTapMemorySave"))
        assertTrue(ui.contains("rememberSuccess"))
        assertTrue(ui.contains("rememberFailure"))
        assertTrue(ui.contains("protonSubId"))
        assertTrue(ui.contains("EasyTapConnectPlan.Engine.PROTON"))
        assertTrue(ui.contains("protonReady"))
        assertFalse(Regex("(?m)^(private |internal )?va[lr] ").containsMatchIn(ui))
        assertFalse(src("EasyTapConnectPlan.kt").contains("src/engine"))
        assertTrue(src("EasyTapConnectPlan.kt").contains("FAIL_LIMIT = 2"))
    }
}
