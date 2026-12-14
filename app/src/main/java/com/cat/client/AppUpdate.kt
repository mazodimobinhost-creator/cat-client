package com.cat.client

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.zip.ZipFile
import kotlin.coroutines.coroutineContext

enum class ApkVariant(val suffix: String) {
    Universal("universal"),
    ArmeabiV7a("armeabi-v7a"),
    Arm64V8a("arm64-v8a"),
    X86("x86"),
    X86_64("x86_64"),
}

data class ReleaseAsset(val id: Long, val name: String, val url: String, val size: Long)

data class AppRelease(
    val version: String,
    val url: String,
    val apk: ReleaseAsset? = null,
    val checksums: ReleaseAsset? = null,
) {
    val downloadable: Boolean get() = apk != null && checksums != null
}

/** Why an update was refused after download — surfaced verbatim to the UI. */
enum class AppFailureReason { SIGNER, CHECKSUM, PACKAGE, VERSION, VARIANT, GENERIC }

class UpdateRejectedException(val reason: AppFailureReason, message: String) : IOException(message)

data class AppApkMetadata(
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val signerSha256: Set<String>,
    val variant: ApkVariant?,
)

object AppUpdatePolicy {
    /** `1.10.0` and pre-releases like `1.10.0-beta10` (the app ships betas!). */
    private val VERSION_REGEX = Regex("([0-9]+(?:\\.[0-9]+)*)(?:-([A-Za-z]+)([0-9]+))?")

    data class VersionParts(val core: List<Long>, val preName: String, val preNum: Long)

    fun normalizedVersion(version: String): String {
        val value = version.trim().let { if (it.startsWith("v", ignoreCase = true)) it.drop(1) else it }
        if (value.length > 100) return ""
        val m = VERSION_REGEX.matchEntire(value) ?: return ""
        val core = m.groupValues[1]
        if (core.split('.').any { it.toLongOrNull() == null }) return ""
        return if (m.groupValues[2].isEmpty()) core else core + "-" + m.groupValues[2] + m.groupValues[3]
    }

    fun isNewer(latestVersion: String, currentVersion: String): Boolean {
        val latest = parts(latestVersion) ?: return false
        val current = parts(currentVersion) ?: return false
        for (index in 0 until maxOf(latest.core.size, current.core.size)) {
            val comparison = latest.core.getOrElse(index) { 0L }.compareTo(current.core.getOrElse(index) { 0L })
            if (comparison != 0) return comparison > 0
        }
        // Same core numbers: a final release outranks its pre-release; two
        // pre-releases compare by their number (beta10 > beta9 — this is what
        // silently killed in-app updates before).
        val latestFinal = if (latest.preName.isEmpty()) 1 else 0
        val currentFinal = if (current.preName.isEmpty()) 1 else 0
        if (latestFinal != currentFinal) return latestFinal > currentFinal
        if (latest.preName != current.preName) return latest.preName > current.preName
        return latest.preNum > current.preNum
    }

    fun shouldPrompt(latest: String, current: String, skipped: String?): Boolean {
        if (!isNewer(latest, current)) return false
        if (skipped == null) return true
        // Skipping beta121 must suppress beta121 only, not every later beta that
        // shares the 1.10.0 core (beta125 was consequently invisible in-app).
        val latestNormalized = normalizedVersion(latest)
        val skippedNormalized = normalizedVersion(skipped)
        return latestNormalized.isNotEmpty() && latestNormalized != skippedNormalized
    }

    fun detectVariant(entries: Sequence<String>): ApkVariant? {
        val nativeLibrary = Regex("^lib/([^/]+)/libclash\\.so$")
        val nativeEntries = entries.mapNotNull { nativeLibrary.matchEntire(it)?.groupValues?.get(1) }
            .toList()
        val abis = nativeEntries.toSet()
        if (abis.size != nativeEntries.size) return null
        val variants = ApkVariant.entries.filter { it != ApkVariant.Universal }
        return when {
            abis == variants.map { it.suffix }.toSet() -> ApkVariant.Universal
            abis.size == 1 -> variants.singleOrNull { it.suffix == abis.single() }
            else -> null
        }
    }

    fun variantOfApk(file: File): ApkVariant? = ZipFile(file).use { archive ->
        detectVariant(archive.entries().asSequence().filterNot { it.isDirectory }.map { it.name })
    }

    fun validateApk(candidate: AppApkMetadata, installed: AppApkMetadata, release: AppRelease) {
        if (candidate.packageName != installed.packageName || candidate.packageName.isBlank()) {
            throw UpdateRejectedException(AppFailureReason.PACKAGE, "Update package does not match this app")
        }
        val releaseVersion = normalizedVersion(release.version)
        if (releaseVersion.isEmpty() || normalizedVersion(candidate.versionName) != releaseVersion ||
            !isNewer(release.version, installed.versionName) || candidate.versionCode <= installed.versionCode
        ) {
            throw UpdateRejectedException(AppFailureReason.VERSION, "Update version does not match the newer release")
        }
        if (candidate.signerSha256.isEmpty() || installed.signerSha256.isEmpty()) {
            throw UpdateRejectedException(AppFailureReason.SIGNER, "Update APK signing certificate could not be read")
        }
        if (candidate.signerSha256 != installed.signerSha256) {
            throw UpdateRejectedException(AppFailureReason.SIGNER, "Update signing certificate does not match this app")
        }
        if (candidate.variant == null || candidate.variant != installed.variant) {
            throw UpdateRejectedException(AppFailureReason.VARIANT, "Update APK type does not match this app")
        }
    }

    private fun parts(version: String): VersionParts? {
        val normalized = normalizedVersion(version)
        if (normalized.isEmpty()) return null
        val m = VERSION_REGEX.matchEntire(normalized) ?: return null
        return VersionParts(
            core = m.groupValues[1].split('.').map { it.toLong() },
            preName = m.groupValues[2].lowercase(),
            preNum = m.groupValues[3].toLongOrNull() ?: 0L,
        )
    }
}

object GitHubReleaseClient {
    /**
     * Prefer the newer of GitHub's /releases list and docs/latest-release.json.
     * The list succeeding used to hide a newer pointer (beta337 never appeared
     * in-app while Latest was still beta336).
     */
    suspend fun latest(variant: ApkVariant?): AppRelease = withContext(Dispatchers.IO) {
        coroutineScope {
            val api = async { runCatching { parseReleaseList(fetchReleasesJson(), variant) } }
            val pointer = async {
                runCatching { parseLatestPointer(repositoryFile(LATEST_POINTER_PATH, 8_192), variant) }
            }
            val github = api.await()
            val fromPointer = pointer.await()
            try {
                pickNewerRelease(github.getOrNull(), fromPointer.getOrNull())
            } catch (error: IOException) {
                throw github.exceptionOrNull() ?: fromPointer.exceptionOrNull() ?: error
            }
        }
    }

    internal fun pickNewerRelease(github: AppRelease?, pointer: AppRelease?): AppRelease {
        if (github != null && pointer != null) {
            return if (AppUpdatePolicy.isNewer(pointer.version, github.version)) pointer else github
        }
        if (github != null) return github
        if (pointer != null) return pointer
        throw IOException("GitHub has no downloadable Cat Client release")
    }

    /** GitHub's /releases/latest excludes every pre-release. Cat Client itself
     * ships beta builds, so that endpoint incorrectly told beta116 users they
     * were current while beta121 existed. The list is newest-first; accept the
     * first non-draft release that has this device's signed APK + checksums. */
    fun parseReleaseList(json: String, variant: ApkVariant?): AppRelease {
        try {
            val releases = JSONArray(json)
            var lastError: IOException? = null
            for (index in 0 until releases.length()) {
                val item = releases.optJSONObject(index) ?: continue
                if (item.optBoolean("draft", false)) continue
                try {
                    val release = parseRelease(item.toString(), variant)
                    if (release.downloadable) return release
                } catch (error: IOException) { lastError = error }
            }
            throw lastError ?: IOException("GitHub has no downloadable Cat Client release")
        } catch (error: JSONException) {
            throw IOException("GitHub release list was invalid", error)
        }
    }

    /**
     * Download a plain source asset (panel / wizard worker) from the latest
     * GitHub release. Same URL shape the wizard uses, same host allow-list.
     */
    suspend fun releaseAsset(name: String, maxBytes: Int): String {
        if (!name.matches(Regex("[A-Za-z0-9._-]{1,80}"))) {
            throw IOException("GitHub asset name is invalid")
        }
        // GitHub's /releases/latest/download excludes pre-releases, exactly like
        // /releases/latest. Resolve the asset from the newest non-draft release
        // first, otherwise the repair/update buttons silently reinstall an old
        // Worker even though the APK itself is current. The list URL itself is
        // also mirrored: api.github.com is often blocked in Iran.
        val direct = resolveReleaseAssetUrl(fetchReleasesJson(), name)
        return readMirroredAsset(direct, maxBytes)
    }

    /** A file straight from the repository active branch via jsDelivr or raw GitHub —
     * reachable on most Iranian networks and always the freshest committed copy. */
    suspend fun repositoryFile(path: String, maxBytes: Int): String {
        require(path.matches(Regex("[A-Za-z0-9/._-]{1,160}"))) { "Repository path is invalid" }
        val candidates = listOf(
            "https://cdn.jsdelivr.net/gh/$GITHUB_OWNER/$GITHUB_REPOSITORY@$ACTIVE_BRANCH/$path",
            "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPOSITORY/$ACTIVE_BRANCH/$path",
            "https://ghproxy.net/https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPOSITORY/$ACTIVE_BRANCH/$path",
            "https://cdn.jsdelivr.net/gh/$GITHUB_OWNER/$GITHUB_REPOSITORY@main/$path",
            "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPOSITORY/main/$path",
        )
        var lastError: IOException? = null
        for (url in candidates) {
            try {
                return readText(url, maxBytes, asset = true)
            } catch (error: IOException) {
                lastError = error
            }
        }
        throw (lastError ?: IOException("Repository file download failed"))
    }

    internal fun resolveReleaseAssetUrl(json: String, name: String): String {
        try {
            val releases = JSONArray(json)
            for (releaseIndex in 0 until releases.length()) {
                val release = releases.optJSONObject(releaseIndex) ?: continue
                if (release.optBoolean("draft", true)) continue
                val tag = release.optString("tag_name")
                if (AppUpdatePolicy.normalizedVersion(tag).isEmpty()) continue
                val assets = release.optJSONArray("assets") ?: continue
                for (assetIndex in 0 until assets.length()) {
                    val asset = assets.optJSONObject(assetIndex) ?: continue
                    if (asset.optString("name") != name || asset.optString("state") != "uploaded") continue
                    val url = asset.optString("browser_download_url")
                    requireAssetUrl(url, tag, name)
                    return url
                }
            }
            throw IOException("GitHub release asset is unavailable")
        } catch (error: JSONException) {
            throw IOException("GitHub release list was invalid", error)
        }
    }

    suspend fun expectedSha256(release: AppRelease): String = withContext(Dispatchers.IO) {
        val apk = release.apk ?: throw IOException("Release APK is not uploaded yet")
        val checksums = release.checksums ?: throw IOException("Release checksums are not uploaded yet")
        requireAssetUrl(checksums.url, release.version, "SHA256SUMS")
        requireAssetUrl(apk.url, release.version, apk.name)
        parseChecksum(readMirroredAsset(checksums.url, 65_536), apk.name)
    }

    suspend fun releaseAssetSha256(assetName: String): String? = withContext(Dispatchers.IO) {
        val sumsText = runCatching { releaseAsset("SHA256SUMS", 65_536) }.getOrNull() ?: return@withContext null
        runCatching { parseChecksum(sumsText, assetName) }.getOrNull()
    }

    fun parseRelease(json: String, variant: ApkVariant?): AppRelease {
        try {
            val response = JSONObject(json)
            if (response.optBoolean("draft", false)) {
                throw IOException("GitHub release is a draft")
            }
            val tag = response.getString("tag_name")
            val version = AppUpdatePolicy.normalizedVersion(tag)
            if (version.isEmpty() || tag != tag.trim()) throw IOException("GitHub release version is invalid")
            val releaseUrl = response.getString("html_url")
            val apkName = variant?.let { "CatClient-V$version-${it.suffix}.apk" }
            val assets = response.getJSONArray("assets")
            val selected = mutableMapOf<String, ReleaseAsset?>()
            for (index in 0 until assets.length()) {
                val asset = assets.getJSONObject(index)
                val name = asset.getString("name")
                if (name != apkName && name != "SHA256SUMS") continue
                if (selected.containsKey(name)) throw IOException("GitHub release contains duplicate assets")
                selected[name] = null
                if (asset.getString("state") != "uploaded") continue
                val id = positiveLong(asset, "id")
                val size = positiveLong(asset, "size")
                val url = asset.getString("browser_download_url")
                selected[name] = ReleaseAsset(id, name, url, size)
            }
            return AppRelease(tag, releaseUrl, selected[apkName], selected["SHA256SUMS"])
                .also { validateRelease(it, variant) }
        } catch (error: JSONException) {
            throw IOException("GitHub release response was invalid", error)
        }
    }

    fun parseChecksum(text: String, assetName: String): String {
        val checksumLine = Regex("^([a-fA-F0-9]{64}) [ *](.+)$")
        val matches = text.lineSequence().filter { it.isNotBlank() }.map { line ->
            checksumLine.matchEntire(line.removeSuffix("\r"))
                ?: throw IOException("Release checksum file is malformed")
        }.filter { it.groupValues[2] == assetName }.map { it.groupValues[1].lowercase() }.toList()
        return matches.singleOrNull() ?: throw IOException("Release checksum is missing or duplicated")
    }

    fun validateRelease(release: AppRelease, variant: ApkVariant?) {
        val version = AppUpdatePolicy.normalizedVersion(release.version)
        if (version.isEmpty() || release.version != release.version.trim()) {
            throw IOException("GitHub release version is invalid")
        }
        requireRepositoryUrl(release.url, "/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases/tag/${release.version}")
        for ((asset, expectedName) in listOf(
            release.apk to variant?.let { "CatClient-V$version-${it.suffix}.apk" },
            release.checksums to "SHA256SUMS",
        )) {
            if (asset == null) continue
            if (asset.id <= 0 || asset.size < 0 || asset.name != expectedName) {
                throw IOException("GitHub release asset is invalid")
            }
            requireAssetUrl(asset.url, release.version, asset.name)
        }
    }

    internal fun requireAssetUrl(url: String, tag: String, name: String) {
        requireRepositoryUrl(url, "/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases/download/$tag/$name")
    }

    private fun positiveLong(json: JSONObject, key: String): Long {
        val value = json.get(key)
        if (value !is Int && value !is Long) throw IOException("GitHub release asset $key is invalid")
        return (value as Number).toLong().takeIf { it > 0 }
            ?: throw IOException("GitHub release asset $key is invalid")
    }

    private fun requireRepositoryUrl(url: String, path: String) {
        val uri = checkedUri(url)
        if (uri.host != "github.com" || uri.rawPath != path || uri.rawQuery != null) {
            throw IOException("GitHub release URL is invalid")
        }
    }

    private fun checkedUri(url: String): URI {
        val uri = try {
            URI(url)
        } catch (error: Exception) {
            throw IOException("GitHub release URL is invalid", error)
        }
        if (uri.scheme != "https" || uri.userInfo != null || uri.port != -1 || uri.fragment != null || uri.host == null) {
            throw IOException("GitHub release URL is invalid")
        }
        return uri
    }

    private suspend fun readText(initialUrl: String, maxBytes: Int, asset: Boolean): String {
        var url = initialUrl
        repeat(5) {
            coroutineContext.ensureActive()
            val uri = checkedUri(url)
            if (asset) {
                if (uri.host !in ASSET_HOSTS) {
                    throw IOException("GitHub asset redirected to an invalid host")
                }
            } else if (!isAllowedReleasesFetch(url)) {
                throw IOException("GitHub API redirected to an invalid URL")
            }
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = if (asset) 12_000 else 10_000
            connection.readTimeout = if (asset) 30_000 else 20_000
            connection.instanceFollowRedirects = false
            val proxy = uri.host in PROXY_HOSTS
            if (asset) {
                connection.setRequestProperty("Accept", "application/octet-stream")
            } else {
                connection.setRequestProperty("Accept", if (proxy) "application/json,text/plain,*/*" else "application/vnd.github+json")
                if (!proxy) connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            }
            connection.setRequestProperty("User-Agent", if (asset) ASSET_UA else "Cat Client/${BuildConfig.VERSION_NAME}")
            try {
                val status = connection.responseCode
                if (status in setOf(301, 302, 303, 307, 308)) {
                    val location = connection.getHeaderField("Location") ?: throw IOException("GitHub redirect has no URL")
                    val next = uri.resolve(location)
                    val toHost = next.host ?: throw IOException("GitHub redirect has no host")
                    if (asset) {
                        if (!followAssetRedirect(uri.host, toHost)) throw IOException("GitHub asset redirected to an invalid host")
                    } else if (!isAllowedReleasesFetch(next.toString()) || !followApiRedirect(uri.host, toHost)) {
                        throw IOException("GitHub API redirected to an invalid URL")
                    }
                    url = next.toString()
                } else {
                    if (status !in 200..299) throw IOException("GitHub release request failed: $status")
                    if (connection.contentLengthLong > maxBytes) throw IOException("GitHub response is too large")
                    return connection.inputStream.use { input ->
                        val output = ByteArrayOutputStream()
                        val buffer = ByteArray(8_192)
                        while (true) {
                            coroutineContext.ensureActive()
                            val count = input.read(buffer)
                            if (count == -1) break
                            if (output.size() + count > maxBytes) throw IOException("GitHub response is too large")
                            output.write(buffer, 0, count)
                        }
                        output.toString(Charsets.UTF_8.name())
                    }
                }
            } finally {
                connection.disconnect()
            }
        }
        throw IOException("GitHub release redirected too many times")
    }

    private suspend fun fetchReleasesJson(): String =
        firstSuccessful(RELEASES_URLS) { readText(it, 2_097_152, asset = false) }

    private suspend fun readMirroredAsset(githubUrl: String, maxBytes: Int): String =
        firstSuccessful(assetUrlCandidates(githubUrl)) { readText(it, maxBytes, asset = true) }

    /**
     * github.com (VPN / unfiltered) raced with gh-proxy / kkgithub (filtered lines).
     * First URL that answers wins; a hung mirror must not block GitHub, and the reverse.
     */
    internal fun assetUrlCandidates(githubUrl: String): List<String> {
        val prefixed = ASSET_MIRRORS.map { it + githubUrl }
        val rewritten = REWRITE_HOSTS.map { githubUrl.replaceFirst("https://github.com/", "https://$it/") }
        return (listOf(githubUrl) + prefixed + rewritten).distinct()
    }

    /** First success among [candidates]; others are cancelled. VPN and no-VPN hit different hosts. */
    internal suspend fun <T> firstSuccessful(candidates: List<String>, block: suspend (String) -> T): T = coroutineScope {
        val result = CompletableDeferred<T>()
        val failed = java.util.concurrent.atomic.AtomicInteger(0)
        val jobs = candidates.map { url ->
            launch(Dispatchers.IO) {
                try {
                    result.complete(block(url))
                } catch (error: Exception) {
                    if (failed.incrementAndGet() >= candidates.size) {
                        result.completeExceptionally(error)
                    }
                }
            }
        }
        try {
            result.await()
        } finally {
            jobs.forEach { it.cancel() }
        }
    }

    /** kkgithub first — gh-proxy.com is often blocked on the same lines as github.com. */
    internal fun browserAssetUrl(githubUrl: String): String =
        githubUrl.replaceFirst("https://github.com/", "https://kkgithub.com/")

    internal fun browserLatestReleaseUrl(): String =
        "https://kkgithub.com/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases/latest"

    internal fun parseLatestPointer(json: String, variant: ApkVariant?): AppRelease {
        val obj = JSONObject(json)
        val tag = obj.optString("tag").trim()
        val version = AppUpdatePolicy.normalizedVersion(tag)
        if (version.isEmpty() || !tag.startsWith("v")) throw IOException("latest-release.json tag is invalid")
        val html = "https://github.com/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases/tag/$tag"
        val apkName = variant?.let { "CatClient-V$version-${it.suffix}.apk" }
        val apk = apkName?.let {
            ReleaseAsset(
                1,
                it,
                "https://github.com/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases/download/$tag/$it",
                obj.optLong("size", 0L).coerceAtLeast(0L),
            )
        }
        val sums = ReleaseAsset(
            1,
            "SHA256SUMS",
            "https://github.com/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases/download/$tag/SHA256SUMS",
            obj.optLong("checksumsSize", 609L).coerceAtLeast(1L),
        )
        return AppRelease(tag, html, apk, sums).also { validateRelease(it, variant) }
    }

    /**
     * GET the APK through the first host that answers (github.com with VPN, a mirror without).
     * Bytes go to [dest] as they arrive so the UI can show progress instead of "preparing".
     */
    suspend fun downloadAsset(githubUrl: String, dest: File, expectedSize: Long) {
        require(expectedSize == 0L || expectedSize in 1..400L * 1024 * 1024) { "GitHub asset size is invalid" }
        val all = assetUrlCandidates(githubUrl)
        val winner = runCatching {
            firstSuccessful(all) { url ->
                if (!probeAsset(url)) throw IOException("GitHub asset is not reachable")
                url
            }
        }.getOrNull()
        val order = if (winner == null) all else listOf(winner) + all.filter { it != winner }
        var lastError: IOException? = null
        for (candidate in order) {
            try {
                downloadOneAsset(candidate, dest, expectedSize)
                return
            } catch (error: IOException) {
                lastError = error
                runCatching { dest.delete() }
            }
        }
        throw lastError ?: IOException("GitHub asset download failed")
    }

    private suspend fun downloadOneAsset(url0: String, dest: File, expectedSize: Long) {
        var url = url0
        repeat(5) {
            coroutineContext.ensureActive()
            val uri = checkedUri(url)
            if (uri.host !in ASSET_HOSTS) throw IOException("GitHub asset redirected to an invalid host")
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = 15_000
            connection.readTimeout = 120_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/octet-stream")
            connection.setRequestProperty("User-Agent", ASSET_UA)
            try {
                val status = connection.responseCode
                if (status in setOf(301, 302, 303, 307, 308)) {
                    val location = connection.getHeaderField("Location") ?: throw IOException("GitHub redirect has no URL")
                    val next = uri.resolve(location)
                    val toHost = next.host ?: throw IOException("GitHub redirect has no host")
                    if (!followAssetRedirect(uri.host, toHost)) throw IOException("GitHub asset redirected to an invalid host")
                    url = next.toString()
                    return@repeat
                }
                if (status !in 200..299) throw IOException("GitHub release request failed: $status")
                val parent = dest.parentFile
                if (parent != null && !parent.isDirectory && !parent.mkdirs()) throw IOException("Cannot create update storage")
                dest.delete()
                val maxCopy = if (expectedSize > 0) expectedSize else 400L * 1024 * 1024
                connection.inputStream.use { input ->
                    dest.outputStream().use { output ->
                        val buffer = ByteArray(65_536)
                        var copied = 0L
                        while (true) {
                            coroutineContext.ensureActive()
                            val count = input.read(buffer)
                            if (count == -1) break
                            copied += count
                            if (copied > maxCopy) throw IOException("Update APK is larger than its release asset")
                            output.write(buffer, 0, count)
                            if (copied % (256L * 1024L) < buffer.size) output.flush()
                        }
                        output.fd.sync()
                        if (expectedSize > 0) {
                            if (copied != expectedSize) throw IOException("Update APK size does not match the release")
                        } else if (copied < 5_000_000L) {
                            throw IOException("Update APK is too small")
                        }
                    }
                }
                return
            } finally {
                connection.disconnect()
            }
        }
        throw IOException("GitHub release redirected too many times")
    }

    suspend fun reachableAssetUrl(githubUrl: String): String = withContext(Dispatchers.IO) {
        val candidates = assetUrlCandidates(githubUrl)
        for (candidate in candidates) {
            if (probeAsset(candidate)) return@withContext candidate
        }
        candidates.first()
    }

    private fun probeAsset(url: String): Boolean {
        val uri = try {
            checkedUri(url)
        } catch (_: IOException) {
            return false
        }
        if (uri.host !in ASSET_HOSTS) return false
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 4_000
        connection.readTimeout = 4_000
        connection.instanceFollowRedirects = false
        connection.requestMethod = "GET"
        connection.setRequestProperty("Range", "bytes=0-255")
        connection.setRequestProperty("User-Agent", ASSET_UA)
        return try {
            val status = connection.responseCode
            if (status in setOf(301, 302, 303, 307, 308)) {
                val location = connection.getHeaderField("Location") ?: return false
                val toHost = runCatching { uri.resolve(location).host }.getOrNull() ?: return false
                return followAssetRedirect(uri.host, toHost)
            }
            status in 200..399 || status == 405 || status == 501
        } catch (_: Exception) {
            false
        } finally {
            connection.disconnect()
        }
    }

    private fun followAssetRedirect(fromHost: String, toHost: String): Boolean {
        if (toHost !in ASSET_HOSTS) return false
        if (fromHost in PROXY_HOSTS && toHost in GITHUB_DIRECT_HOSTS) return false
        return true
    }

    private fun followApiRedirect(fromHost: String, toHost: String): Boolean {
        if (fromHost in PROXY_HOSTS && toHost == "api.github.com") return false
        return true
    }

    internal fun isAllowedReleasesFetch(url: String): Boolean {
        val uri = try {
            checkedUri(url)
        } catch (_: IOException) {
            return false
        }
        if (uri.host == "api.github.com") return uri.rawPath == RELEASES_PATH
        if (uri.host in ASSET_HOSTS) {
            val inner = uri.rawPath.trimStart('/')
            return inner == "https://api.github.com$RELEASES_PATH" ||
                inner.startsWith("https://api.github.com$RELEASES_PATH?")
        }
        return false
    }

    private const val GITHUB_OWNER = "mazodimobinhost-creator"
    private const val GITHUB_REPOSITORY = "cat-client"
    private const val ACTIVE_BRANCH = "arena/c5b36768-cat-client"
    private const val LATEST_POINTER_PATH = "docs/latest-release.json"
    private val RELEASES_PATH = "/repos/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases"
    private const val ASSET_UA =
        "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
    private val RELEASES_URLS = listOf(
        "https://gh-proxy.com/https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases?per_page=20",
        "https://cdn.gh-proxy.com/https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases?per_page=20",
        "https://github.akams.cn/https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases?per_page=20",
        "https://ghproxy.net/https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases?per_page=20",
        "https://ghfast.top/https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases?per_page=20",
        "https://ghps.cc/https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases?per_page=20",
        "https://ghproxy.link/https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases?per_page=20",
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPOSITORY/releases?per_page=20",
    )
    private val PROXY_HOSTS = setOf(
        "gh-proxy.com",
        "cdn.gh-proxy.com",
        "github.akams.cn",
        "ghproxy.net",
        "ghproxy.link",
        "mirror.ghproxy.com",
        "ghfast.top",
        "ghps.cc",
        "kkgithub.com",
        "bgithub.xyz",
    )
    private val GITHUB_DIRECT_HOSTS = setOf(
        "github.com",
        "raw.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "objects.githubusercontent.com",
    )
    private val ASSET_HOSTS = GITHUB_DIRECT_HOSTS + PROXY_HOSTS + setOf("cdn.jsdelivr.net")

    private val ASSET_MIRRORS = listOf(
        "https://gh-proxy.com/",
        "https://cdn.gh-proxy.com/",
        "https://github.akams.cn/",
        "https://ghproxy.net/",
        "https://ghfast.top/",
        "https://ghps.cc/",
        "https://ghproxy.link/",
        "https://mirror.ghproxy.com/",
    )
    private val REWRITE_HOSTS = listOf("kkgithub.com", "bgithub.xyz")
}
