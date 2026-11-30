package com.cat.client

/**
 * One-tap Auto on Cat's own engines (WARP → Psiphon → Tor).
 * Sequential: only one TUN at a time; first engine that reaches Started wins.
 *
 * Wait budgets match the engines (not a short UI poll). Psiphon is Cat's own
 * library: the chain tries a direct SOCKS first so it does not need WARP.
 */
internal object EasyTapConnectPlan {
    enum class Engine { WARP, PSIPHON, TOR }

    fun order(orbotReady: Boolean): List<Engine> =
        buildList {
            add(Engine.WARP)
            add(Engine.PSIPHON)
            if (orbotReady) add(Engine.TOR)
        }

    fun chainTarget(engine: Engine): String = when (engine) {
        Engine.WARP -> "none"
        Engine.PSIPHON -> "psiphon"
        Engine.TOR -> "tor"
    }

    fun waitMs(engine: Engine): Long = when (engine) {
        Engine.WARP -> 60_000L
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
            },
        )
    }

    fun labelFa(engine: Engine): String = when (engine) {
        Engine.WARP -> "وارپ"
        Engine.PSIPHON -> "سایفون"
        Engine.TOR -> "تور"
    }

    fun labelEn(engine: Engine): String = when (engine) {
        Engine.WARP -> "WARP"
        Engine.PSIPHON -> "Psiphon"
        Engine.TOR -> "Tor"
    }
}
