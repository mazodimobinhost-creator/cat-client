package com.cat.client

import android.content.res.ColorStateList
import android.os.SystemClock
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/** Separate one-button Auto on the anti-censorship tab: WARP, Opera, VeePN, Psiphon, Tor. */
internal fun MainActivity.buildEasyTapConnectCard(): View {
    val fa = appLanguagePreferenceStore.read() == AppLanguage.Persian
    fun t(f: String, e: String) = if (fa) f else e
    val panel = advancedSettingsPanel()
    panel.addView(
        TextView(this).apply {
            text = t("🟢 یک دکمه وصل (وارپ · اوپرا · وی‌پی‌ان · سایفون · تور)", "🟢 One-tap connect (WARP · Opera · VeePN · Psiphon · Tor)")
            textSize = 15f
            typeface = CatClientBodyBoldTypeface
            setTextColor(TEAL)
            layoutDirection = View.LAYOUT_DIRECTION_LOCALE
        },
        LinearLayout.LayoutParams(-1, -2),
    )
    panel.addView(
        advancedSectionDetail(
            t(
                "یک دکمه. اول وارپ، بعد اوپرا، بعد وی‌پی‌ان (پروکسی رایگان کت)، بعد سایفون، بعد تور اگر Orbot روشن باشد. اولی که تونل بالا بیاید می‌ماند.",
                "One button. WARP, then Opera, then VeePN, then Psiphon, then Tor if Orbot is up. The first tunnel that comes up stays.",
            ),
        ),
        LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) },
    )
    val status = TextView(this).apply {
        textSize = 12.5f
        typeface = CatClientBodyTypeface
        setTextColor(TEXT_SECONDARY)
        layoutDirection = View.LAYOUT_DIRECTION_LOCALE
        visibility = View.GONE
    }
    val btn = MaterialButton(this).apply {
        text = t("وصل شو", "Connect")
        isAllCaps = false
        textSize = 15f
        typeface = CatClientBodyBoldTypeface
        minHeight = dp(52)
        insetTop = 0
        insetBottom = 0
        cornerRadius = dp(12)
        backgroundTintList = ColorStateList.valueOf(TEAL)
        setTextColor(palette.onAccent)
        setOnClickListener {
            runEasyTapConnect { line ->
                status.visibility = if (line.isBlank()) View.GONE else View.VISIBLE
                status.text = line
            }
        }
    }
    panel.addView(btn, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    panel.addView(status, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    return panel
}

internal fun MainActivity.runEasyTapConnect(onStatus: ((String) -> Unit)? = null) {
    val fa = appLanguagePreferenceStore.read() == AppLanguage.Persian
    fun t(f: String, e: String) = if (fa) f else e
    fun status(line: String) {
        onStatus?.invoke(line)
    }
    if (buttonModel.state == VpnState.Started || buttonModel.state == VpnState.Starting) {
        easyTapJob?.cancel()
        easyTapJob = null
        if (buttonModel.state != VpnState.Stopped) startVpnService(Actions.DISCONNECT)
        status(t("قطع شد.", "Disconnected."))
        return
    }
    easyTapJob?.cancel()
    easyTapJob = activityScope.launch {
        try {
            status(t("⏳ در حال وصل…", "⏳ Connecting…"))
            Toast.makeText(
                this@runEasyTapConnect,
                t("⏳ یک دکمه: وارپ، اوپرا، وی‌پی‌ان، سایفون، تور.", "⏳ One tap: WARP, Opera, VeePN, Psiphon, Tor."),
                Toast.LENGTH_SHORT,
            ).show()
            val toml = java.io.File(filesDir, "aether.toml")
            if (!toml.exists() || toml.length() == 0L) {
                status(t("⏳ گرفتن کلید وارپ…", "⏳ Getting a WARP key…"))
                val cur = aetherPreferenceStore.read()
                val proxy = if (currentVpnServiceState == VpnState.Started) {
                    "socks5://127.0.0.1:${MihomoRuntimeDefaults.MIXED_PORT}"
                } else {
                    null
                }
                withContext(Dispatchers.IO) {
                    runCatching { AetherOperations.provision(cur.mode, toml, proxy, cur.ipScan) }
                }
            }
            val orbotReady = withContext(Dispatchers.IO) {
                val host = orbotEnginePreferenceStore.readHost()
                val port = orbotEnginePreferenceStore.readPort()
                OrbotProbe.probe(host, port).reachable
            }
            val engines = EasyTapConnectPlan.order(orbotReady)
            for ((i, engine) in engines.withIndex()) {
                val name = if (fa) EasyTapConnectPlan.labelFa(engine) else EasyTapConnectPlan.labelEn(engine)
                status(t("⏳ امتحان $name (${i + 1}/${engines.size})…", "⏳ Trying $name (${i + 1}/${engines.size})…"))
                if (buttonModel.state != VpnState.Stopped) {
                    startVpnService(Actions.DISCONNECT)
                    val until = SystemClock.elapsedRealtime() + 15_000L
                    while (buttonModel.state != VpnState.Stopped && SystemClock.elapsedRealtime() < until) delay(300)
                }
                val started = if (EasyTapConnectPlan.isAether(engine)) {
                    val ready = EasyTapConnectPlan.apply(aetherPreferenceStore.read(), engine)
                    aetherPreferenceStore.save(ready)
                    if (engine == EasyTapConnectPlan.Engine.TOR) orbotEnginePreferenceStore.setEnabled(true)
                    suspendCancellableCoroutine { cont ->
                        saveAetherConfigIntoMainSubscriptionList(ready, activateAetherEngine = true, replaceAll = true) {
                            connectCatWarpAfterSave()
                            if (cont.isActive) cont.resume(Unit)
                        }
                    }
                    true
                } else {
                    startEasyTapHttpsEngine(engine, fa) { status(it) }
                }
                if (!started) continue
                val until = SystemClock.elapsedRealtime() + EasyTapConnectPlan.waitMs(engine)
                var sawStarting = buttonModel.state == VpnState.Starting
                while (
                    EasyTapConnectPlan.keepWaiting(buttonModel.state.wireName, sawStarting) &&
                    SystemClock.elapsedRealtime() < until
                ) {
                    if (buttonModel.state == VpnState.Starting) sawStarting = true
                    delay(300)
                }
                if (buttonModel.state == VpnState.Started) {
                    status(t("✅ وصل شد با $name", "✅ Connected with $name"))
                    Toast.makeText(this@runEasyTapConnect, t("✅ وصل شد ($name)", "✅ Connected ($name)"), Toast.LENGTH_LONG).show()
                    return@launch
                }
            }
            status(t("هیچ موتوری تونل را بالا نیاورد.", "No engine brought the tunnel up."))
            Toast.makeText(
                this@runEasyTapConnect,
                t("هیچ موتوری وصل نشد. از تب سرورها کانفیگ خودت را وصل کن.", "Nothing connected. Use the Servers tab for your own config."),
                Toast.LENGTH_LONG,
            ).show()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            status(t("⚠️ ", "⚠️ ") + (e.message ?: e.javaClass.simpleName))
            Toast.makeText(this@runEasyTapConnect, t("⚠️ ", "⚠️ ") + (e.message ?: e.javaClass.simpleName), Toast.LENGTH_LONG).show()
        }
    }
}

internal suspend fun MainActivity.startEasyTapHttpsEngine(
    engine: EasyTapConnectPlan.Engine,
    fa: Boolean,
    status: (String) -> Unit,
): Boolean {
    fun t(f: String, e: String) = if (fa) f else e
    val store = FreeNetworkStore(this)
    val (subName, links, storedId) = when (engine) {
        EasyTapConnectPlan.Engine.OPERA -> {
            status(t("⏳ ثبت دستگاه اوپرا و گرفتن سرور…", "⏳ Registering with Opera and listing servers…"))
            val got = withContext(Dispatchers.IO) { runCatching { OperaEngine.fetchLinks(max = 6, fa = fa) }.getOrDefault(emptyList()) }
            Triple(OperaEngine.SUB_NAME, got, "")
        }
        EasyTapConnectPlan.Engine.VEEPN -> {
            status(t("⏳ گرفتن سرورهای وی‌پی‌ان…", "⏳ Getting VeePN servers…"))
            val regions = listOf("nl", "fr-prs", "us-va")
            val got = withContext(Dispatchers.IO) {
                runCatching { FreeNetworkBuilder.freeProxy(this@startEasyTapHttpsEngine, regions, fa).links }.getOrDefault(emptyList())
            }
            Triple("🆓 Cat Free Proxy", got, store.freeProxySubId)
        }
        else -> return false
    }
    if (links.isEmpty()) return false
    val text = if (engine == EasyTapConnectPlan.Engine.OPERA) {
        OperaEngine.subscriptionText(links)
    } else {
        FreeProxyPlanner.subscriptionText(links)
    }
    val subId = saveFreeSubscription(storedId, subName, text)
    if (engine == EasyTapConnectPlan.Engine.VEEPN) store.freeProxySubId = subId
    connectEasyTapSubscription(subId)
    return true
}

internal suspend fun MainActivity.connectEasyTapSubscription(subId: String) {
    val profiles = withContext(Dispatchers.IO) {
        userSubscriptionManager.cachedSnapshot(subId)?.catalog?.profiles.orEmpty()
    }
    val profile = profiles.firstOrNull() ?: return
    if (buttonModel.state != VpnState.Stopped) {
        startVpnService(Actions.DISCONNECT)
        val until = SystemClock.elapsedRealtime() + 15_000L
        while (buttonModel.state != VpnState.Stopped && SystemClock.elapsedRealtime() < until) delay(300)
    }
    userSubscriptionManager.select(subId)
    aetherPreferenceStore.save(aetherPreferenceStore.read().copy(enabled = false))
    orbotEnginePreferenceStore.setEnabled(false)
    onSubscriptionSelected()
    handleConnectionSelected(profile, emptySet())
    if (buttonModel.state == VpnState.Stopped) beginConnectFlow(Actions.CONNECT, autoNext = true)
}
