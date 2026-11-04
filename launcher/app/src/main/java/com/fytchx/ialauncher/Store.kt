package com.fytchx.ialauncher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

const val SLOTS = 3

/** A pattern that, when the game sends/receives a matching message, starts a countdown. */
data class Rule(
    val id: String = UUID.randomUUID().toString().take(8),
    var name: String = "Boss",
    var kind: String = "any",        // fetch | xhr | ws | ws-in | any
    var method: String = "",         // e.g. POST; empty = any
    var urlContains: String = "",
    var bodyContains: String = "",
    var cooldownMin: Int = 180,
    /** If more than one, you pick the cooldown each time it fires (dungeons: 30 / 120 / 480). */
    var choices: MutableList<Int> = mutableListOf(),
    var enabled: Boolean = true,
) {
    val hasChoices get() = choices.size > 1

    fun cooldownText() = if (hasChoices) choices.joinToString(", ") else cooldownMin.toString()
    fun cooldownLabel() = if (hasChoices) choices.joinToString(" / ") { fmtMin(it) } else fmtMin(cooldownMin)

    fun setCooldowns(text: String) {
        val list = text.split(',', '/', ' ').mapNotNull { it.trim().toIntOrNull() }
            .map { it.coerceIn(1, 7 * 24 * 60) }.distinct()
        if (list.isEmpty()) return
        choices = if (list.size > 1) list.toMutableList() else mutableListOf()
        if (list.size == 1 || cooldownMin !in list) cooldownMin = list.first()
    }

    fun matches(kind: String, method: String, url: String, body: String): Boolean {
        if (urlContains.isBlank() && bodyContains.isBlank()) return false
        if (this.kind != "any" && this.kind != kind) return false
        if (this.method.isNotBlank() && !this.method.equals(method, true)) return false
        if (urlContains.isNotBlank() && !url.contains(urlContains, true)) return false
        if (bodyContains.isNotBlank() && !body.contains(bodyContains, true)) return false
        return true
    }

    fun toJson() = JSONObject()
        .put("id", id).put("name", name).put("kind", kind).put("method", method)
        .put("urlContains", urlContains).put("bodyContains", bodyContains)
        .put("cooldownMin", cooldownMin).put("choices", JSONArray(choices)).put("enabled", enabled)

    companion object {
        fun from(o: JSONObject) = Rule(
            o.optString("id"), o.optString("name", "Timer"), o.optString("kind", "any"),
            o.optString("method"), o.optString("urlContains"), o.optString("bodyContains"),
            o.optInt("cooldownMin", 180),
            o.optJSONArray("choices")?.let { a -> MutableList(a.length()) { a.optInt(it) } } ?: mutableListOf(),
            o.optBoolean("enabled", true),
        )
    }
}

val DEFAULT_COLORS = listOf(0xFF8B6FFF.toInt(), 0xFF53B7FF.toInt(), 0xFF57D9A3.toInt())

class Config(
    var gameUrl: String = "https://idlearc.com/app/",
    var nagMin: Int = 15,
    var maxNags: Int = 20,
    var throttle: Boolean = true,
    var perfOn: Boolean = true,
    var fpsCap: Int = 20,          // frames/sec the game is allowed to redraw
    var renderScale: Int = 60,     // % of native resolution the game renders at
    var assetCache: Boolean = true,  // cache the engine + art on disk, shared across alts
    var gearCompare: Boolean = true, // pop the exact before/after card when you equip a piece
    var mightBar: Boolean = true,    // pin the Might (expected damage) readout at the top of the screen
    val names: MutableList<String> = MutableList(SLOTS) { "Alt ${it + 1}" },
    val colors: MutableList<Int> = DEFAULT_COLORS.toMutableList(),
    val rules: MutableList<Rule> = mutableListOf(),
) {
    fun save(c: Context) {
        val o = JSONObject()
            .put("gameUrl", gameUrl).put("nagMin", nagMin).put("maxNags", maxNags)
            .put("throttle", throttle).put("perfOn", perfOn).put("fpsCap", fpsCap).put("renderScale", renderScale).put("assetCache", assetCache).put("gearCompare", gearCompare).put("mightBar", mightBar)
            .put("names", JSONArray(names))
            .put("colors", JSONArray(colors))
            .put("rules", JSONArray().also { a -> rules.forEach { a.put(it.toJson()) } })
        Store.write(c, "config.json", o)
    }

    companion object {
        fun load(c: Context): Config {
            val o = Store.read(c, "config.json") ?: return Config()
            val cfg = Config(
                o.optString("gameUrl").ifBlank { "https://idlearc.com/app/" },
                o.optInt("nagMin", 15), o.optInt("maxNags", 20), o.optBoolean("throttle", true),
                o.optBoolean("perfOn", true), o.optInt("fpsCap", 20), o.optInt("renderScale", 60),
                o.optBoolean("assetCache", true), o.optBoolean("gearCompare", true),
                o.optBoolean("mightBar", true),
            )
            o.optJSONArray("names")?.let { a ->
                for (i in 0 until minOf(a.length(), SLOTS)) cfg.names[i] = a.optString(i, cfg.names[i])
            }
            o.optJSONArray("colors")?.let { a ->
                for (i in 0 until minOf(a.length(), SLOTS)) cfg.colors[i] = a.optInt(i, cfg.colors[i])
            }
            o.optJSONArray("rules")?.let { a ->
                for (i in 0 until a.length()) cfg.rules.add(Rule.from(a.getJSONObject(i)))
            }
            return cfg
        }
    }
}

data class TimerState(var readyAt: Long, var nagging: Boolean = false, var nagCount: Int = 0)

/** Tiny JSON-file store; re-read on access because alts run in separate processes. */
object Store {
    private val lock = Any()

    fun read(c: Context, name: String): JSONObject? = synchronized(lock) {
        val f = File(c.filesDir, name)
        if (!f.exists()) return null
        return try { JSONObject(f.readText()) } catch (e: Exception) { null }
    }

    fun write(c: Context, name: String, o: JSONObject) = synchronized(lock) {
        val f = File(c.filesDir, name)
        val tmp = File(c.filesDir, "$name.tmp")
        tmp.writeText(o.toString())
        if (!tmp.renameTo(f)) { f.writeText(o.toString()); tmp.delete() }
    }

    fun loadTimers(c: Context, slot: Int): MutableMap<String, TimerState> {
        val o = read(c, "timers_$slot.json") ?: return mutableMapOf()
        val m = mutableMapOf<String, TimerState>()
        for (k in o.keys()) {
            val t = o.getJSONObject(k)
            m[k] = TimerState(t.optLong("readyAt"), t.optBoolean("nagging"), t.optInt("nagCount"))
        }
        return m
    }

    fun saveTimers(c: Context, slot: Int, m: Map<String, TimerState>) {
        val o = JSONObject()
        m.forEach { (k, t) ->
            o.put(k, JSONObject().put("readyAt", t.readyAt).put("nagging", t.nagging).put("nagCount", t.nagCount))
        }
        write(c, "timers_$slot.json", o)
    }
}

fun fmtMin(m: Int): String = when {
    m % 60 == 0 -> "${m / 60}h"
    m > 60 -> "${m / 60}h ${m % 60}m"
    else -> "${m}m"
}
