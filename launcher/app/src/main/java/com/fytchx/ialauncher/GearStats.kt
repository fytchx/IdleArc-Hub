package com.fytchx.ialauncher

import android.content.Context
import org.json.JSONObject
import kotlin.math.abs

/**
 * Remembers each alt's last total stats (from the dashboard and from equip responses).
 * When you swap a piece, /api/equip-item returns your full recomputed stats, so the
 * before/after it shows is the server's own exact number, not an estimate.
 */
object GearStats {
    // label, json key, whether higher is better (all true here), and whether it's a big number
    private val FIELDS = listOf(
        Field("Attack damage", "ad", true), Field("Retaliation", "retal", true),
        Field("Defense", "def", true), Field("Crit chance", "crit", false),
        Field("Crit damage", "critDmg", false), Field("Double hit", "dh", false),
        Field("Double damage", "dd", false), Field("Max health", "hp", true),
    )
    private data class Field(val label: String, val key: String, val big: Boolean)

    data class Change(val label: String, val old: Double, val new: Double, val pct: Double, val big: Boolean)

    fun current(c: Context, slot: Int): JSONObject? = Store.read(c, "gearstats_$slot.json")
    fun currentAdMax(c: Context, slot: Int): Double? =
        current(c, slot)?.optDouble("ad")?.takeIf { it.isFinite() && it > 0 }

    /** Store the new snapshot; return the stats that changed (exact before/after), else empty. */
    fun ingest(c: Context, slot: Int, body: String): List<Change> {
        val d = try { JSONObject(body) } catch (e: Exception) { return emptyList() }
        val now = JSONObject()
        now.put("ad", arrMax(d.optJSONArray("ad")))
        for (k in listOf("retal", "def", "crit", "critDmg", "dh", "dd", "hp", "gs"))
            now.put(k, d.optDouble(k, Double.NaN))
        val adNow = now.optDouble("ad")
        if (!adNow.isFinite() || adNow <= 0) return emptyList()   // ignore junk payloads

        val prev = current(c, slot)
        Store.write(c, "gearstats_$slot.json", now)
        if (prev == null) return emptyList()

        val out = ArrayList<Change>()
        for (f in FIELDS) {
            val o = prev.optDouble(f.key, Double.NaN); val n = now.optDouble(f.key, Double.NaN)
            if (!o.isFinite() || !n.isFinite() || o <= 0) continue
            val diff = n - o
            if (abs(diff) < abs(o) * 0.001) continue
            out.add(Change(f.label, o, n, diff / o * 100, f.big))
        }
        return out
    }

    private fun arrMax(a: org.json.JSONArray?): Double {
        if (a == null) return Double.NaN
        val v = a.optDouble(1); return if (v.isFinite()) v else a.optDouble(0)
    }

    fun big(v: Double): String {
        if (!v.isFinite()) return "?"
        if (abs(v) < 1000) return if (v == Math.floor(v)) "%.0f".format(v) else "%.1f".format(v)
        val units = listOf("K" to 1e3, "M" to 1e6, "B" to 1e9, "T" to 1e12, "Qa" to 1e15, "Qi" to 1e18, "Sx" to 1e21, "Sp" to 1e24)
        val (s, dv) = units.lastOrNull { abs(v) >= it.second } ?: units.first()
        return ("%.2f".format(v / dv)).trimEnd('0').trimEnd('.') + s
    }
}
