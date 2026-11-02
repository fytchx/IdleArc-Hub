package com.fytchx.ialauncher

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * "Tell me when this item can be upgraded." Anchored to the forge's real have/need for the
 * limiting material (e.g. Voidflame Brand 249/285), then it counts that material's drops from
 * the live messages while you farm, and alerts the moment you've got enough. Passive: it only
 * reads messages, never sends or automates anything.
 */
data class Watch(
    val id: String = UUID.randomUUID().toString().take(8),
    var slot: Int = 0,
    var item: String = "",        // what you're upgrading, e.g. "Amulet"
    var material: String = "",    // human name, e.g. "Voidflame Brand"
    var match: String = "",       // normalized token searched for in drop messages
    var have: Int = 0,
    var need: Int = 0,
    var counted: Int = 0,
    var done: Boolean = false,
    var group: String = "",      // materials captured together for one item share this
) {
    fun current() = have + counted
    fun remaining() = (need - current()).coerceAtLeast(0)
    fun groupKey() = if (group.isNotBlank()) group else id

    fun toJson() = JSONObject()
        .put("id", id).put("slot", slot).put("item", item).put("material", material)
        .put("match", match).put("have", have).put("need", need).put("counted", counted)
        .put("done", done).put("group", group)

    companion object {
        fun from(o: JSONObject) = Watch(
            o.optString("id"), o.optInt("slot"), o.optString("item"), o.optString("material"),
            o.optString("match"), o.optInt("have"), o.optInt("need"), o.optInt("counted"),
            o.optBoolean("done"), o.optString("group"),
        )
    }
}

object Watches {
    fun load(c: Context): MutableList<Watch> {
        val a = Store.read(c, "watches.json")?.optJSONArray("w") ?: return mutableListOf()
        return MutableList(a.length()) { Watch.from(a.getJSONObject(it)) }
    }

    fun save(c: Context, list: List<Watch>) {
        Store.write(c, "watches.json", JSONObject().put("w", JSONArray().also { a -> list.forEach { a.put(it.toJson()) } }))
    }

    fun put(c: Context, w: Watch) {
        val list = load(c)
        list.removeAll { it.id == w.id }
        list.add(w)
        save(c, list)
    }

    fun remove(c: Context, id: String) {
        save(c, load(c).filterNot { it.id == id })
        c.getSystemService(NotificationManager::class.java).cancel(notifId(id))
    }

    fun notifId(id: String) = 500_000 + (id.hashCode() and 0xFFFF)

    /** Count a drop against every live watch for this slot; alert any that just crossed. */
    fun onMessage(c: Context, slot: Int, body: String): Boolean {
        val norm = normalize(body)
        if (norm.isEmpty()) return false
        var changed = false
        val list = load(c)
        val justDone = ArrayList<Watch>()
        for (w in list) {
            if (w.slot != slot || w.done || w.match.isBlank()) continue
            if (!norm.contains(w.match)) continue
            w.counted += 1
            changed = true
            if (w.current() >= w.need) { w.done = true; justDone.add(w) }
        }
        if (changed) save(c, list)
        // One alert per item: fire when the LAST short material in a group fills.
        for (w in justDone) {
            val group = list.filter { it.groupKey() == w.groupKey() }
            if (group.all { it.done }) notifyGroupReady(c, group)
        }
        return changed
    }

    private fun notifyGroupReady(c: Context, group: List<Watch>) {
        Timers.ensureChannel(c)
        val cfg = Config.load(c)
        val w = group.first()
        val who = cfg.names.getOrElse(w.slot) { "Alt ${w.slot + 1}" }
        val open = PendingIntent.getActivity(
            c, notifId(w.groupKey()),
            Intent(c, accountClass(w.slot)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val title = "$who: ${w.item.ifBlank { "Gear" }} ready to upgrade"
        val text = if (group.size == 1) "${w.material} reached ${w.need}. Stop farming and swap back."
                   else "All materials ready (${group.joinToString(", ") { it.material }}). Stop farming and swap back."
        val n = Notification.Builder(c, Timers.CHANNEL)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setPriority(Notification.PRIORITY_HIGH)
            .setDefaults(Notification.DEFAULT_ALL)
            .build()
        c.getSystemService(NotificationManager::class.java).notify(notifId(w.groupKey()), n)
    }
}

/** lowercase, alphanumeric only — so "Voidflame Brand" / "voidflame-brand" / "voidflameBrand" all match. */
fun normalize(s: String): String = buildString {
    for (ch in s) if (ch.isLetterOrDigit()) append(ch.lowercaseChar())
}

private val SUFFIX = mapOf("k" to 1e3, "m" to 1e6, "b" to 1e9, "t" to 1e12)
private val NUM = Regex("""(\d[\d,]*(?:\.\d+)?)\s*([kmbt])?""", RegexOption.IGNORE_CASE)

/** "249" -> 249, "4.17K" -> 4170. */
fun parseGameNumber(text: String): Int? {
    val m = NUM.find(text) ?: return null
    val base = m.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
    val mult = SUFFIX[m.groupValues[2].lowercase()] ?: 1.0
    return (base * mult).toInt()
}

/** Pulls have/need out of a forge material row like "Voidflame Brand … 249/285". */
fun parseHaveNeed(text: String): Pair<Int, Int>? {
    val m = Regex("""([\d.,]+\s*[kmbt]?)\s*/\s*([\d.,]+\s*[kmbt]?)""", RegexOption.IGNORE_CASE).find(text) ?: return null
    val have = parseGameNumber(m.groupValues[1]) ?: return null
    val need = parseGameNumber(m.groupValues[2]) ?: return null
    return have to need
}
