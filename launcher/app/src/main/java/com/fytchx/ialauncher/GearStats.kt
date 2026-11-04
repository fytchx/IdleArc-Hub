package com.fytchx.ialauncher

import android.content.Context
import org.json.JSONObject
import kotlin.math.abs

/**
 * Remembers each alt's last total stats from the dashboard, so when you actually swap gear
 * the launcher can show the exact before and after. These numbers are the server's own, so
 * they're exact, not an estimate.
 */
object GearStats {
    data class Snap(val adMax: Double, val def: Double, val retal: Double, val gearScore: Double, val raw: String)

    fun load(c: Context, slot: Int): Snap? {
        val o = Store.read(c, "gearstats_$slot.json") ?: return null
        return Snap(o.optDouble("adMax"), o.optDouble("def"), o.optDouble("retal"), o.optDouble("gs"), o.optString("raw"))
    }

    /** Store the new snapshot; return a before/after line if the damage changed, else null. */
    fun ingest(c: Context, slot: Int, body: String): String? {
        val d = try { JSONObject(body) } catch (e: Exception) { return null }
        val ad = d.optJSONArray("ad")
        val adMax = (ad?.optDouble(1) ?: return null).takeIf { it.isFinite() && it > 0 } ?: return null
        val prev = load(c, slot)
        Store.write(c, "gearstats_$slot.json", JSONObject()
            .put("adMax", adMax).put("def", d.optDouble("def")).put("retal", d.optDouble("retal"))
            .put("gs", d.optDouble("gs")).put("raw", body))
        if (prev == null || !prev.adMax.isFinite() || prev.adMax <= 0) return null
        val diff = adMax - prev.adMax
        if (!diff.isFinite() || abs(diff) < prev.adMax * 0.001) return null   // ignore noise
        val pct = diff / prev.adMax * 100
        val sign = if (diff > 0) "+" else ""
        return "Attack damage: ${big(prev.adMax)} → ${big(adMax)} ($sign${"%.1f".format(pct)}%)"
    }

    fun big(v: Double): String {
        if (!v.isFinite()) return "?"
        if (v < 1000) return "%.0f".format(v)
        val units = listOf("K" to 1e3, "M" to 1e6, "B" to 1e9, "T" to 1e12, "Qa" to 1e15, "Qi" to 1e18, "Sx" to 1e21)
        val (s, dv) = units.lastOrNull { v >= it.second } ?: units.first()
        return ("%.2f".format(v / dv)).trimEnd('0').trimEnd('.') + s
    }
}
