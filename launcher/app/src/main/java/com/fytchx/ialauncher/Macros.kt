package com.fytchx.ialauncher

import android.content.Context
import android.view.KeyEvent
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * A quick action: one press of a key or dock button = one action in the game.
 *
 * Kept deliberately to "macro" territory (IdleArc allows macros, not bots): nothing
 * repeats, loops, chains or fires on a schedule. Key auto-repeat is ignored, and each
 * action has a short cooldown so a held or double-tapped key can't spam it.
 *
 *  - tap:     taps a saved spot on the screen (fx/fy are fractions of the game view),
 *             exactly like your finger would. Works for any button, but only on the
 *             screen where that button is.
 *  - request: re-sends an action the game sent before (learned like a timer), from any
 *             screen. Good for actions with a fixed body (start a boss fight, a dungeon).
 *             Actions whose body names specific items (reforging particular runes) go
 *             stale, so use a tap for those.
 */
data class Macro(
    val id: String = UUID.randomUUID().toString().take(8),
    var name: String = "Action",
    var type: String = "tap",        // tap | request
    var fx: Float = 0.5f,
    var fy: Float = 0.5f,
    var method: String = "POST",
    var url: String = "",
    var body: String = "",
    var keyCode: Int = KeyEvent.KEYCODE_UNKNOWN,
    var onDock: Boolean = true,
) {
    fun keyLabel(): String =
        if (keyCode == KeyEvent.KEYCODE_UNKNOWN) "no key"
        else KeyEvent.keyCodeToString(keyCode).removePrefix("KEYCODE_").replace('_', ' ').lowercase()

    fun summary(): String = when (type) {
        "request" -> "$method ${android.net.Uri.parse(url).path ?: url}"
        else -> "tap at ${(fx * 100).toInt()}%, ${(fy * 100).toInt()}%"
    }

    fun toJson() = JSONObject()
        .put("id", id).put("name", name).put("type", type).put("fx", fx.toDouble()).put("fy", fy.toDouble())
        .put("method", method).put("url", url).put("body", body)
        .put("keyCode", keyCode).put("onDock", onDock)

    companion object {
        fun from(o: JSONObject) = Macro(
            o.optString("id"), o.optString("name", "Action"), o.optString("type", "tap"),
            o.optDouble("fx", 0.5).toFloat(), o.optDouble("fy", 0.5).toFloat(),
            o.optString("method", "POST"), o.optString("url"), o.optString("body"),
            o.optInt("keyCode", KeyEvent.KEYCODE_UNKNOWN), o.optBoolean("onDock", true),
        )
    }
}

/** Quick actions are shared by every alt, like timers. Stored apart from config.json. */
object Macros {
    private const val FILE = "macros.json"

    fun load(c: Context): MutableList<Macro> {
        val a = Store.read(c, FILE)?.optJSONArray("macros") ?: return mutableListOf()
        return MutableList(a.length()) { Macro.from(a.getJSONObject(it)) }
    }

    fun save(c: Context, list: List<Macro>) {
        Store.write(c, FILE, JSONObject().put("macros", JSONArray().also { a -> list.forEach { a.put(it.toJson()) } }))
    }

    fun upsert(c: Context, m: Macro) {
        val l = load(c); l.removeAll { it.id == m.id }; l.add(m); save(c, l)
    }

    fun delete(c: Context, id: String) { save(c, load(c).filter { it.id != id }) }
}
