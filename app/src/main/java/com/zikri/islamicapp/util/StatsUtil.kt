package com.zikri.islamicapp.util

import com.zikri.islamicapp.data.DayStat
import com.zikri.islamicapp.data.UserState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object StatsUtil {

    fun today(state: UserState, sel: (DayStat) -> Int): Int =
        sel(state.stats[AppUtil.todayKey()] ?: DayStat())

    fun weekTotal(state: UserState, sel: (DayStat) -> Int): Int =
        (0..6).sumOf { sel(state.stats[AppUtil.todayKey(-it)] ?: DayStat()) }

    fun monthTotal(state: UserState, sel: (DayStat) -> Int): Int =
        (0..29).sumOf { sel(state.stats[AppUtil.todayKey(-it)] ?: DayStat()) }

    fun lastDays(state: UserState, n: Int, sel: (DayStat) -> Int): List<Pair<String, Int>> {
        val fmt = SimpleDateFormat("d/M", Locale.US)
        return (n - 1 downTo 0).map { off ->
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, -off)
            val key = AppUtil.todayKey(-off)
            val v = sel(state.stats[key] ?: DayStat())
            fmt.format(c.time) to v
        }
    }

    /** Aggregates the last 30 days into 6 buckets of 5 days (oldest first). */
    fun monthBuckets(state: UserState, sel: (DayStat) -> Int): List<Pair<String, Int>> {
        val days = lastDays(state, 30, sel)
        return days.chunked(5).mapIndexed { idx, chunk ->
            "أ${idx + 1}" to chunk.sumOf { it.second }
        }
    }

    fun streakDays(state: UserState, sel: (DayStat) -> Int): Int {
        var streak = 0
        for (off in 0..400) {
            val v = sel(state.stats[AppUtil.todayKey(-off)] ?: DayStat())
            if (v > 0) streak++ else {
                if (off == 0) continue
                break
            }
        }
        return streak
    }
}
