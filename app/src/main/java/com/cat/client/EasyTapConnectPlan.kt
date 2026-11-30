package com.cat.client

/**
 * One-tap Auto: WARP, Opera, VeePN (Cat Free Proxy), Proton if this phone already
 * has Cat Proton configs, Psiphon, then Tor.
 * Sequential: only one TUN at a time; first engine that reaches Started wins.
 * Remembers which engine reached Started on this line (Wi-Fi vs operator) and
 * tries that first next time. Two misses in a row on that pick go back to default.
 */
internal object EasyTapConnectPlan {
    const val FAIL_LIMIT = 2
    const val LINE_UNKNOWN = "any"

    enum class Engine { WARP, OPERA, VEEPN, PROTON, PSIPHON, TOR }

    data class Memory(val preferred: Engine? = null, val failStreak: Int = 0)

    fun parseEngine(name: String?): Engine? {
        val key = name.orEmpty().trim()
        if (key.isEmpty()) return null
        return Engine.entries.firstOrNull { it.name.equals(key, ignoreCase = true) }
    }

    fun encodeMemory(memory: Memory): String {
        val n = memory.failStreak.coerceIn(0, FAIL_LIMIT)
        return (memory.preferred?.name.orEmpty()) + ":" + n
    }

    fun decodeMemory(raw: String?): Memory {
        val text = raw.orEmpty().trim()
        if (text.isEmpty()) return Memory()
        val name = text.substringBefore(':')
        val n = text.substringAfter(':', "0").toIntOrNull()?.coerceIn(0, FAIL_LIMIT) ?: 0
        return Memory(parseEngine(name), n)
    }

    fun lineKey(bucket: String): String = bucket.trim().ifBlank { LINE_UNKNOWN }

    fun defaultOrder(orbotReady: Boolean, protonReady: Boolean = false): List<Engine> =
        buildList {
            add(Engine.WARP)
            add(Engine.OPERA)
            add(Engine.VEEPN)
            if (protonReady) add(Engine.PROTON)
            add(Engine.PSIPHON)
            if (orbotReady) add(Engine.TOR)
        }

    fun order(orbotReady: Boolean): List<Engine> = defaultOrder(orbotReady, protonReady = false)

    fun order(
        orbotReady: Boolean,
        protonReady: Boolean,
        preferred: Engine? = null,
        failStreak: Int = 0,
    ): List<Engine> {
        val base = defaultOrder(orbotReady, protonReady)
        if (preferred == null || preferred !in base || failStreak >= FAIL_LIMIT) return base
        return listOf(preferred) + base.filter { it != preferred }
    }

    fun rememberSuccess(memory: Memory, engine: Engine): Memory = Memory(engine, 0)

    fun rememberFailure(memory: Memory, engine: Engine): Memory {
        if (memory.preferred != engine) return memory
        val n = memory.failStreak + 1
        return if (n >= FAIL_LIMIT) Memory() else Memory(memory.preferred, n)
    }

    fun isAether(engine: Engine): Boolean = engine == Engine.WARP || engine == Engine.PSIPHON || engine == Engine.TOR

    fun chainTarget(engine: Engine): String = when (engine) {
        Engine.WARP -> "none"
        Engine.PSIPHON -> "psiphon"
        Engine.TOR -> "tor"
        Engine.OPERA, Engine.VEEPN, Engine.PROTON -> "none"
    }

    fun waitMs(engine: Engine): Long = when (engine) {
        Engine.WARP -> 60_000L
        Engine.OPERA -> 50_000L
        Engine.VEEPN -> 50_000L
        Engine.PROTON -> 50_000L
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
        Engine.PROTON -> "پروتون"
        Engine.PSIPHON -> "سایفون"
        Engine.TOR -> "تور"
    }

    fun labelEn(engine: Engine): String = when (engine) {
        Engine.WARP -> "WARP"
        Engine.OPERA -> "Opera"
        Engine.VEEPN -> "VeePN"
        Engine.PROTON -> "Proton"
        Engine.PSIPHON -> "Psiphon"
        Engine.TOR -> "Tor"
    }
}
