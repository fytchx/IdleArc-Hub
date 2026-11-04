package com.fytchx.ialauncher

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

data class StatDelta(val label: String, val delta: Double, val pct: Boolean)
data class ItemDelta(
    val name: String, val slot: String, val equippedName: String,
    val stats: List<StatDelta>, val up: Int, val down: Int, val isEquipped: Boolean,
)

/**
 * Turns an /api/items-page response into a per-item comparison against the item you have
 * equipped in that slot. Pure read of the data the game already sent; it computes nothing
 * about the game and sends nothing. Per-stat deltas are exact; it makes no single
 * "stronger" claim because the real damage formula is multiplicative.
 */
object GearCompare {

    fun parse(body: String): List<ItemDelta> {
        val o = try { JSONObject(body) } catch (e: Exception) { return emptyList() }
        val data = o.optJSONArray("data") ?: o.optJSONArray("items") ?: return emptyList()
        val bySlot = LinkedHashMap<String, MutableList<JSONObject>>()
        for (i in 0 until data.length()) {
            val it = data.optJSONObject(i) ?: continue
            val slot = it.optString("slot").ifBlank { it.optString("type") }
            bySlot.getOrPut(slot) { mutableListOf() }.add(it)
        }
        val out = ArrayList<ItemDelta>()
        for ((slot, items) in bySlot) {
            val equipped = items.firstOrNull { it.optBoolean("equipped", false) || !it.isNull("equipped_sub_slot") }
                ?: continue
            val eqMap = statMap(equipped)
            val eqName = equipped.optString("name", "Equipped")
            // equipped first so the card can show it as the baseline
            out.add(ItemDelta(eqName, slot, eqName, emptyList(), 0, 0, true))
            for (it in items) {
                if (it === equipped) continue
                val m = statMap(it)
                val deltas = ArrayList<StatDelta>()
                var up = 0; var down = 0
                for (k in (eqMap.keys + m.keys)) {
                    val d = (m[k]?.first ?: 0.0) - (eqMap[k]?.first ?: 0.0)
                    if (abs(d) < 1e-9) continue
                    deltas.add(StatDelta(k, d, m[k]?.second ?: eqMap[k]?.second ?: false))
                    if (d > 0) up++ else down++
                }
                deltas.sortByDescending { abs(it.delta) }
                out.add(ItemDelta(it.optString("name", "Item"), slot, eqName, deltas.take(8), up, down, false))
            }
        }
        return out
    }

    private fun statMap(item: JSONObject): Map<String, Pair<Double, Boolean>> {
        val m = LinkedHashMap<String, Pair<Double, Boolean>>()
        item.optJSONArray("affixes")?.let { a ->
            for (i in 0 until a.length()) {
                val af = a.optJSONObject(i) ?: continue
                if (af.optBoolean("dormant", false)) continue
                val label = af.optString("readable_bonus_name").ifBlank { af.optString("name") }
                if (label.isBlank()) continue
                val pct = af.optString("bonus_type") == "percentage"
                m[label] = ((m[label]?.first ?: 0.0) + num(af.opt("value"))) to pct
            }
        }
        item.optJSONObject("implicit_bonus")?.let {
            val t = it.optString("type").split('_').joinToString(" ") { w -> w.replaceFirstChar { c -> c.uppercase() } }
            if (t.isNotBlank()) m[t] = num(it.opt("value")) to false
        }
        val db = item.optString("drop_bonus_type", "")
        if (db.isNotBlank()) m["Drop Bonus"] = num(item.opt("drop_bonus_value")) to true
        return m
    }

    private fun num(v: Any?): Double = when (v) {
        is Int -> v.toDouble(); is Long -> v.toDouble(); is Double -> v
        is JSONArray -> if (v.length() > 0) (0 until v.length()).map { v.optDouble(it) }.average() else 0.0
        is String -> v.toDoubleOrNull() ?: 0.0
        else -> 0.0
    }

    fun fmt(d: Double, pct: Boolean): String {
        val sign = if (d > 0) "+" else ""
        val n = if (abs(d) >= 1000) "%,.0f".format(d) else if (d == Math.floor(d)) "%.0f".format(d) else "%.1f".format(d)
        return "$sign$n" + if (pct) "%" else ""
    }
}
