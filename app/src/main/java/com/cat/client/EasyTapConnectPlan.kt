package com.cat.client

/**
 * One-tap Auto: WARP, Opera, VeePN (Cat Free Proxy), Psiphon, then Tor.
 * Sequential: only one TUN at a time; first engine that reaches Started wins.
 */
internal object EasyTapConnectPlan {
    enum class Engine { WARP, OPERA, VEEPN, PSIPHON, TOR }

    fun order(orbotReady: Boolean): List<Engine> =
        buildList {
            add(Engine.WARP)
            add(Engine.OPERA)
            add(Engine.VEEPN)
            add(Engine.PSIPHON)
            if (orbotReady) add(Engine.TOR)
        }

    fun isAether(engine: Engine): Boolean = engine == Engine.WARP || engine == Engine.PSIPHON || engine == Engine.TOR

    fun chainTarget(engine: Engine): String = when (engine) {
        Engine.WARP -> "none"
        Engine.PSIPHON -> "psiphon"
        Engine.TOR -> "tor"
        Engine.OPERA, Engine.VEEPN -> "none"
    }

    fun waitMs(engine: Engine): Long = when (engine) {
        Engine.WARP -> 60_000L
        Engine.OPERA -> 50_000L
        Engine.VEEPN -> 50_000L
        Engine.PSIPHON -> 95_000L
        Engine.TOR -> 60_000L
    }

    /**
     * Keep polling while this engine is still trying.
     * [wireName] is [VpnState.wireName]. Stop on Started, or once Starting was
     * seen and the attempt ended (Stopped / Error / …).
     */
    fun keepWaiting(wireName: String, sawStarting: Boolean): Boolean = when {
        wireName == "Started" -> false
        sawStarting && wireName != "Starting" -> false
        else -> true
    }

    fun apply(current: AetherSelection, engine: Engine): AetherSelection {
        if (!isAether(engine)) return current.copy(enabled = false)
        val chain = chainTarget(engine)
        return current.copy(
            enabled = true,
            chainTarget = chain,
            mode = AetherSelection.simplifyModeForChain(current.mode, chain),
            exitLocation = if (engine == Engine.WARP) current.exitLocation else "foreign",
            psiphonRegion = if (engine == Engine.PSIPHON) "" else current.psiphonRegion,
            profileName = when (engine) {
                Engine.WARP -> "Cat one-tap WARP"
                Engine.PSIPHON -> "Cat one-tap Psiphon"
                Engine.TOR -> "Cat one-tap Tor"
                else -> current.profileName
            },
        )
    }

    fun labelFa(engine: Engine): String = when (engine) {
        Engine.WARP -> "وارپ"
        Engine.OPERA -> "اوپرا"
        Engine.VEEPN -> "وی‌پی‌ان"
        Engine.PSIPHON -> "سایفون"
        Engine.TOR -> "تور"
    }

    fun labelEn(engine: Engine): String = when (engine) {
        Engine.WARP -> "WARP"
        Engine.OPERA -> "Opera"
        Engine.VEEPN -> "VeePN"
        Engine.PSIPHON -> "Psiphon"
        Engine.TOR -> "Tor"
    }
}
