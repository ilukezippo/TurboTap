package com.ilukezippo.turbotap

import android.content.Context

/** All settings, stored in SharedPreferences. */
object Prefs {
    const val PRESS_MS = 12L          // how long each tap stays down
    private const val FILE = "turbotap"

    data class Snapshot(
        val tapsPerSecond: Int = 10,
        val spreadDp: Int = 6,
        val randomTiming: Boolean = true,
        val stopEnabled: Boolean = false,
        val stopValue: Int = 1000,
        val stopUnitMinutes: Boolean = false,
    )

    private fun sp(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun snapshot(c: Context) = sp(c).run {
        Snapshot(
            tapsPerSecond = getInt("cps", 10).coerceIn(1, 25),
            spreadDp = getInt("spread", 6).coerceIn(0, 40),
            randomTiming = getBoolean("randomTiming", true),
            stopEnabled = getBoolean("stopEnabled", false),
            stopValue = getInt("stopValue", 1000),
            stopUnitMinutes = getBoolean("stopMinutes", false),
        )
    }

    fun save(c: Context, s: Snapshot) = sp(c).edit()
        .putInt("cps", s.tapsPerSecond)
        .putInt("spread", s.spreadDp)
        .putBoolean("randomTiming", s.randomTiming)
        .putBoolean("stopEnabled", s.stopEnabled)
        .putInt("stopValue", s.stopValue)
        .putBoolean("stopMinutes", s.stopUnitMinutes)
        .apply()

    fun volumeStop(c: Context) = sp(c).getBoolean("volumeStop", true)
    fun setVolumeStop(c: Context, on: Boolean) = sp(c).edit().putBoolean("volumeStop", on).apply()

    /** Target positions (window x,y) so they come back where you left them. */
    fun targets(c: Context): List<Pair<Int, Int>> =
        sp(c).getString("targets", "").orEmpty().split(";").mapNotNull { item ->
            val xy = item.split(",")
            if (xy.size == 2) xy[0].toIntOrNull()?.let { x -> xy[1].toIntOrNull()?.let { y -> x to y } } else null
        }

    fun saveTargets(c: Context, list: List<Pair<Int, Int>>) =
        sp(c).edit().putString("targets", list.joinToString(";") { "${it.first},${it.second}" }).apply()

    fun autoUpdateCheck(c: Context) = sp(c).getBoolean("autoUpdate", true)
}
