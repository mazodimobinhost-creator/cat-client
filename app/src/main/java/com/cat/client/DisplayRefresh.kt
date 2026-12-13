package com.cat.client

import android.app.Activity
import android.os.Build
import android.view.View

/**
 * Prefer the panel's highest refresh rate (120 Hz on phones that have it).
 * Android otherwise often caps the app at 60 Hz even on a 120 Hz display, which is the lag
 * people feel when scrolling the home screen and the in-app panel.
 */
internal object DisplayRefresh {
    data class ModeChoice(
        val id: Int,
        val refreshHz: Float,
        val width: Int = 0,
        val height: Int = 0,
    )

    fun pickHighest(
        modes: List<ModeChoice>,
        screenWidth: Int = 0,
        screenHeight: Int = 0,
    ): ModeChoice? {
        if (modes.isEmpty()) return null
        val same = if (screenWidth > 0 && screenHeight > 0) {
            modes.filter { (it.width == 0 && it.height == 0) || (it.width == screenWidth && it.height == screenHeight) }
        } else {
            modes
        }
        val pool = same.ifEmpty { modes }
        return pool.maxWithOrNull(compareBy<ModeChoice> { it.refreshHz }.thenBy { it.width * it.height })
    }

    fun applyTo(activity: Activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        } ?: return
        val current = display.mode
        val modes = display.supportedModes.map { mode ->
            ModeChoice(mode.modeId, mode.refreshRate, mode.physicalWidth, mode.physicalHeight)
        }
        val best = pickHighest(modes, current.physicalWidth, current.physicalHeight) ?: return
        val params = activity.window.attributes
        var changed = false
        if (params.preferredDisplayModeId != best.id) {
            params.preferredDisplayModeId = best.id
            changed = true
        }
        if (params.preferredRefreshRate != best.refreshHz) {
            params.preferredRefreshRate = best.refreshHz
            changed = true
        }
        if (changed) activity.window.attributes = params
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                activity.window.decorView.setFrameRate(
                    best.refreshHz,
                    View.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE,
                )
            }
        }
    }
}
