package com.ilukezippo.turbotap

import android.content.Context
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 * Checks GitHub for a newer Android release. The Windows and Android apps share the
 * ilukezippo/TurboTap repo: Android releases are tagged "android-v1.1" etc.
 */
object UpdateChecker {
    const val REPO = "ilukezippo/TurboTap"
    private const val TAG_PREFIX = "android-v"
    const val REPO_URL = "https://github.com/$REPO"

    sealed class Result {
        data class Newer(val version: String, val url: String) : Result()
        object UpToDate : Result()
        data class Failed(val reason: String) : Result()
    }

    fun currentVersion(c: Context): String =
        c.packageManager.getPackageInfo(c.packageName, 0).versionName ?: "1.0"

    private fun parts(v: String) = Regex("\\d+").findAll(v).map { it.value.toInt() }.toList()

    private fun isNewer(latest: String, current: String): Boolean {
        val a = parts(latest); val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }; val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    fun check(c: Context, done: (Result) -> Unit) {
        val current = currentVersion(c)
        thread(isDaemon = true) {
            val result = try {
                val conn = URL("https://api.github.com/repos/$REPO/releases?per_page=30").openConnection() as HttpURLConnection
                conn.setRequestProperty("Accept", "application/vnd.github+json")
                conn.setRequestProperty("User-Agent", "TurboTap-Android/$current")
                conn.connectTimeout = 10_000
                conn.readTimeout = 10_000
                if (conn.responseCode != 200) {
                    Result.Failed("HTTP ${conn.responseCode}")
                } else {
                    val list = JSONArray(conn.inputStream.bufferedReader().readText())
                    var best: Result = Result.UpToDate
                    var bestVer = current
                    for (i in 0 until list.length()) {
                        val rel = list.getJSONObject(i)
                        val tag = rel.optString("tag_name")
                        if (rel.optBoolean("draft") || rel.optBoolean("prerelease") ||
                            !tag.startsWith(TAG_PREFIX, ignoreCase = true)) continue
                        val ver = tag.substring(TAG_PREFIX.length)
                        if (!isNewer(ver, bestVer)) continue
                        var url = rel.optString("html_url", "$REPO_URL/releases")
                        val assets = rel.optJSONArray("assets")
                        if (assets != null) for (j in 0 until assets.length()) {
                            val a = assets.getJSONObject(j)
                            if (a.optString("name").endsWith(".apk", ignoreCase = true)) {
                                url = a.optString("browser_download_url", url); break
                            }
                        }
                        best = Result.Newer(ver, url)
                        bestVer = ver
                    }
                    best
                }
            } catch (e: Exception) {
                Result.Failed("offline?")
            }
            done(result)
        }
    }
}
