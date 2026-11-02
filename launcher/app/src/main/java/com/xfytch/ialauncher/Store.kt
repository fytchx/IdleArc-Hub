package com.xfytch.ialauncher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

const val SLOTS = 3

/** A pattern that, when the game page sends a matching request, starts a countdown. */
data class Rule(
    val id: String = UUID.randomUUID().toString().take(8),
    var name: String = "Boss",
    var kind: String = "any",        // fetch | xhr | ws | any
    var method: String = "",         // e.g. POST; empty = any
    var urlContains: String = "",
    var bodyContains: String = "",
    var cooldownMin: Int = 180,
    /** If more than one, you pick the cooldown each time (e.g. dungeons: 30 / 120 / 480). */
    var choices: MutableList<Int> = mutableListOf(),
) {
    val hasChoices get() = choices.size > 1

    /** "180" or "30, 120, 480" */
    fun cooldownText() = if (hasChoices) choices.joinToString(", ") else cooldownMin.toString()
    fun cooldownLabel() = if (hasChoices) choices.joinToString(" / ") { fmtMin(it) } else fmtMin(cooldownMin)

    fun setCooldowns(text: String) {
        val list = text.split(',', '/', ' ').mapNotNull { it.trim().toIntOrNull() }
            .map { it.coerceIn(1, 7 * 24 * 60) }.distinct()
        if (list.isEmpty()) return
        choices = if (list.size > 1) list.toMutableList() else mutableListOf()
        // For choice timers, cooldownMin remembers your last pick (used as the default).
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
        .put("cooldownMin", cooldownMin)
        .put("choices", JSONArray(choices))

    companion object {
        fun from(o: JSONObject) = Rule(
            o.optString("id"), o.optString("name", "Timer"), o.optString("kind", "any"),
            o.optString("method"), o.optString("urlContains"), o.optString("bodyContains"),
            o.optInt("cooldownMin", 180),
            o.optJSONArray("choices")?.let { a -> MutableList(a.length()) { a.optInt(it) } } ?: mutableListOf(),
        )
    }
}

class Config(
    var gameUrl: String = "https://idlearc.com/app/",
    var nagMin: Int = 30,
    var maxNags: Int = 12,
    var throttle: Boolean = true,
    val names: MutableList<String> = MutableList(SLOTS) { "Alt ${it + 1}" },
    val rules: MutableList<Rule> = mutableListOf(),
) {
    fun save(c: Context) {
        val o = JSONObject()
            .put("gameUrl", gameUrl).put("nagMin", nagMin).put("maxNags", maxNags)
            .put("throttle", throttle)
            .put("names", JSONArray(names))
            .put("rules", JSONArray().also { a -> rules.forEach { a.put(it.toJson()) } })
        Store.write(c, "config.json", o)
    }

    companion object {
        fun load(c: Context): Config {
            val o = Store.read(c, "config.json") ?: return Config()
            val cfg = Config(
                o.optString("gameUrl").ifBlank { "https://idlearc.com/app/" }, o.optInt("nagMin", 30), o.optInt("maxNags", 12),
                o.optBoolean("throttle", true),
            )
            o.optJSONArray("names")?.let { a ->
                for (i in 0 until minOf(a.length(), SLOTS)) cfg.names[i] = a.optString(i, cfg.names[i])
            }
            o.optJSONArray("rules")?.let { a ->
                for (i in 0 until a.length()) cfg.rules.add(Rule.from(a.getJSONObject(i)))
            }
            return cfg
        }
    }
}

data class TimerState(var readyAt: Long, var nagging: Boolean = false, var nagCount: Int = 0)

/**
 * Tiny JSON-file store. Files are re-read on every access because the alt
 * accounts run in separate processes and SharedPreferences doesn't sync across them.
 */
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
