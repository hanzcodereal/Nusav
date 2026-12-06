package com.hanzdev.nusav.update

import com.hanzdev.nusav.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val version: String,
    val pageUrl: String,
    val apkUrl: String?
)

sealed interface UpdateResult {
    data object Idle : UpdateResult
    data object Checking : UpdateResult
    data object UpToDate : UpdateResult
    data class Available(val release: ReleaseInfo) : UpdateResult
    data class Failed(val reason: String) : UpdateResult
}

object UpdateChecker {

    private const val TIMEOUT_MS = 10_000

    fun check(currentVersion: String): UpdateResult {
        val release = fetchLatestRelease()
        return if (isNewer(release.version, currentVersion)) {
            UpdateResult.Available(release)
        } else {
            UpdateResult.UpToDate
        }
    }

    private fun fetchLatestRelease(): ReleaseInfo {
        val url = URL("https://api.github.com/repos/${BuildConfig.GITHUB_REPOSITORY}/releases/latest")
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "Nusav/${BuildConfig.VERSION_NAME}")

            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("GitHub merespons HTTP $code")
            }

            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val tag = json.getString("tag_name")
            val pageUrl = json.getString("html_url")

            var apkUrl: String? = null
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (index in 0 until assets.length()) {
                    val asset = assets.getJSONObject(index)
                    if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }
            }

            return ReleaseInfo(
                version = normalizeVersion(tag),
                pageUrl = pageUrl,
                apkUrl = apkUrl
            )
        } finally {
            connection.disconnect()
        }
    }

    fun isNewer(latest: String, current: String): Boolean {
        val latestParts = parseVersion(latest)
        val currentParts = parseVersion(current)
        val size = maxOf(latestParts.size, currentParts.size)
        for (index in 0 until size) {
            val latestPart = latestParts.getOrElse(index) { 0 }
            val currentPart = currentParts.getOrElse(index) { 0 }
            if (latestPart != currentPart) return latestPart > currentPart
        }
        return false
    }

    private fun normalizeVersion(raw: String): String = raw.trim().removePrefix("v").removePrefix("V")

    private fun parseVersion(raw: String): List<Int> =
        normalizeVersion(raw)
            .substringBefore('-')
            .split('.')
            .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
}
