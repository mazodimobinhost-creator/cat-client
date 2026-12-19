package com.cat.client

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DisplayRefreshTest {
    @Test
    fun picksHighestRefreshAtCurrentResolution() {
        val best = DisplayRefresh.pickHighest(
            listOf(
                DisplayRefresh.ModeChoice(1, 60f, 1080, 2400),
                DisplayRefresh.ModeChoice(2, 120f, 1080, 2400),
                DisplayRefresh.ModeChoice(3, 90f, 1080, 2400),
                DisplayRefresh.ModeChoice(4, 144f, 1440, 3200),
            ),
            screenWidth = 1080,
            screenHeight = 2400,
        )
        assertEquals(2, best!!.id)
        assertEquals(120f, best.refreshHz, 0.01f)
    }

    @Test
    fun emptyModesYieldNull() {
        assertNull(DisplayRefresh.pickHighest(emptyList()))
    }

    @Test
    fun unmatchedSizeFallsBackToGlobalHighest() {
        val best = DisplayRefresh.pickHighest(
            listOf(
                DisplayRefresh.ModeChoice(1, 60f, 720, 1600),
                DisplayRefresh.ModeChoice(2, 120f, 1080, 2400),
            ),
            screenWidth = 1440,
            screenHeight = 3200,
        )
        assertEquals(2, best!!.id)
    }
}
