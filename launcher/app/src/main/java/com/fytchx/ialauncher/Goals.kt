package com.fytchx.ialauncher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.ceil

const val MAIN_SLOT = -1   // goals for your main account (numbers typed in by hand)

/**
 * "When will I have N of this material?" Current amount + per-hour rate + target → ETA.
 * curPath / ratePath are page locations taught by tapping, so the numbers refresh
 * themselves whenever that panel is open in the alt.
 */
data class Goal(
    val id: String = UUID.randomUUID().toString().take(8),
    var slot: Int = 0,
    var name: String = "",
    var current: Double = 0.0,
    var perHour: Double = 0.0,
    var target: Double = 0.0,
    var updatedAt: Long = System.currentTimeMillis(),
    var curPath: String = "",
    var ratePath: String = "",
    var notified: Boolean = false,
) {
    /** Estimated amount right now, assuming the per-hour rate held since the last reading. */
    fun estimateNow(now: Long = System.currentTimeMillis()) =
        current + perHour * (now - updatedAt) / 3_600_000.0

    /** Wall-clock time the target is reached, or null if the rate is 0 / unknown. */
    fun eta(): Long? {
        if (current >= target) return updatedAt
        if (perHour <= 0) return null
        return updatedAt + ceil((target - current) / perHour * 3_600_000.0).toLong()
    }

    fun toJson() = JSONObject()
        .put("id", id).put("slot", slot).put("name", name)
        .put("current", current).put("perHour", perHour).put("target", target)
        .put("updatedAt", updatedAt).put("curPath", curPath).put("ratePath", ratePath)
        .put("notified", notified)

    companion object {
        fun from(o: JSONObject) = Goal(
            o.optString("id"), o.optInt("slot"), o.optString("name"),
            o.optDouble("current", 0.0), o.optDouble("perHour", 0.0), o.optDouble("target", 0.0),
            o.optLong("updatedAt"), o.optString("curPath"), o.optString("ratePath"),
            o.optBoolean("notified"),
        )
    }
}

object Goals {
    fun load(c: Context): MutableList<Goal> {
        val a = Store.read(c, "goals.json")?.optJSONArray("goals") ?: return mutableListOf()
        return MutableList(a.length()) { Goal.from(a.getJSONObject(it)) }
    }

    fun save(c: Context, list: List<Goal>) {
        Store.write(c, "goals.json", JSONObject().put("goals", JSONArray().also { a -> list.forEach { a.put(it.toJson()) } }))
    }

    /** Insert/replace a goal and (re)schedule its notification. */
    fun put(c: Context, g: Goal) {
        val list = load(c)
        val old = list.firstOrNull { it.id == g.id }
        // Re-arm the notification for a new/changed goal, or if a fresh reading shows
        // you're actually still short (the earlier estimate was too optimistic).
        val stillShort = g.current < g.target && (g.eta() ?: Long.MAX_VALUE) > System.currentTimeMillis()
        g.notified = when {
            old == null || old.target != g.target -> false
            stillShort -> false
            else -> old.notified
        }
        list.removeAll { it.id == g.id }
        list.add(g)
        save(c, list)
        schedule(c, g)
    }

    fun remove(c: Context, id: String) {
        val list = load(c)
        list.removeAll { it.id == id }
        save(c, list)
        Timers.cancelAlarm(c, MAIN_SLOT, "goal-$id")
        c.getSystemService(android.app.NotificationManager::class.java).cancel(Timers.notifId(MAIN_SLOT, "goal-$id"))
    }

    fun schedule(c: Context, g: Goal) {
        val ruleKey = "goal-${g.id}"
        val eta = g.eta()
        if (eta == null || g.notified) { Timers.cancelAlarm(c, MAIN_SLOT, ruleKey); return }
        Timers.schedule(c, MAIN_SLOT, ruleKey, maxOf(eta, System.currentTimeMillis() + 3_000))
    }

    fun rescheduleAll(c: Context) = load(c).forEach { schedule(c, it) }
}

// ---------- number parsing / formatting in IdleArc's style (3.8K, 33.25B, 5.18Qi) ----------

private val SUFFIX = linkedMapOf(
    "K" to 1e3, "M" to 1e6, "B" to 1e9, "T" to 1e12, "Qa" to 1e15, "Q" to 1e15, "Qi" to 1e18,
    "Sx" to 1e21, "Sp" to 1e24, "Oc" to 1e27, "No" to 1e30, "Dc" to 1e33,
)
private val NUM = Regex("""(\d[\d,]*(?:\.\d+)?)\s*(Qa|Qi|Sx|Sp|Oc|No|Dc|[KkMBTQ])?(?![a-z])""")

/** First number in the text, with suffix. "3.8K/2" → 3800.0, "+1.2K/h" → 1200.0 */
fun parseGameNumber(text: String): Double? {
    val m = NUM.find(text) ?: return null
    val base = m.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
    val suf = m.groupValues[2].let { if (it == "k") "K" else it }
    return base * (SUFFIX[suf] ?: 1.0)
}

fun fmtNum(v: Double): String {
    if (v < 1000) return if (v == Math.floor(v)) v.toLong().toString() else "%.1f".format(v)
    val order = listOf("K" to 1e3, "M" to 1e6, "B" to 1e9, "T" to 1e12, "Qa" to 1e15, "Qi" to 1e18, "Sx" to 1e21)
    val (s, d) = order.last { v >= it.second }
    return "%.2f".format(v / d).trimEnd('0').trimEnd('.') + s
}

fun fmtDuration(ms: Long): String {
    if (ms <= 0) return "now"
    val m = ms / 60_000
    val d = m / 1440; val h = (m % 1440) / 60; val mm = m % 60
    return when {
        d > 0 -> "${d}d ${h}h"
        h > 0 -> "${h}h ${mm}m"
        else -> "${maxOf(mm, 1)}m"
    }
}
