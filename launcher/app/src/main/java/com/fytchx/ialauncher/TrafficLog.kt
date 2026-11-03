package com.fytchx.ialauncher

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Passive request/response recorder for the paid bug-hunting work.
 *
 * It only writes down what the game already sends and receives — it never forges,
 * edits, replays, or re-sends anything. Off by default, per alt. Read the log to
 * find places where the server trusts the client (a result the client reports, a
 * value the server echoes back unchecked, an action with no cooldown check), then
 * report it. Finding is the job; farming an exploit is not.
 */
object TrafficLog {
    private const val MAX_BYTES = 6_000_000L

    fun enabled(c: Context, slot: Int): Boolean =
        Store.read(c, "logflags.json")?.optBoolean("s$slot", false) ?: false

    fun setEnabled(c: Context, slot: Int, on: Boolean) {
        val o = Store.read(c, "logflags.json") ?: JSONObject()
        o.put("s$slot", on); Store.write(c, "logflags.json", o)
    }

    private fun file(c: Context, slot: Int) = File(c.filesDir, "traffic_$slot.jsonl")

    @Synchronized
    fun append(c: Context, slot: Int, kind: String, method: String, url: String, body: String) {
        val f = file(c, slot)
        if (f.exists() && f.length() > MAX_BYTES) {
            val keep = f.readLines().let { it.subList(it.size / 2, it.size) }
            f.writeText(keep.joinToString("\n", postfix = "\n"))
        }
        f.appendText(JSONObject()
            .put("t", System.currentTimeMillis()).put("kind", kind)
            .put("method", method).put("url", url).put("body", body).toString() + "\n")
    }

    fun count(c: Context, slot: Int): Int {
        val f = file(c, slot)
        return if (!f.exists()) 0 else f.readLines().count { it.isNotBlank() }
    }

    fun clear(c: Context, slot: Int) { file(c, slot).delete() }

    /** Merge every alt's log into one readable text file for a share sheet. */
    fun export(c: Context, names: List<String>): Intent? {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val out = File(c.cacheDir, "exports").apply { mkdirs() }.let { File(it, "idlearc-traffic-$stamp.txt") }
        val sb = StringBuilder("IdleArc traffic — $stamp\nPassive capture (sent + received). No request was modified.\n\n")
        val tf = SimpleDateFormat("HH:mm:ss", Locale.US)
        var total = 0
        for (slot in 0 until SLOTS) {
            val f = file(c, slot)
            if (!f.exists()) continue
            val lines = f.readLines().filter { it.isNotBlank() }
            if (lines.isEmpty()) continue
            sb.append("===== ${names.getOrElse(slot) { "Alt ${slot + 1}" }} (${lines.size}) =====\n")
            for (l in lines) {
                try {
                    val o = JSONObject(l)
                    val tag = when (o.optString("kind")) {
                        "ws" -> "WS→"; "ws-in" -> "WS←"; "http-in" -> "HTTP← ${o.optString("method")}"
                        else -> "${o.optString("method")}→"
                    }
                    sb.append(tf.format(Date(o.optLong("t")))).append("  ").append(tag).append("  ")
                        .append(stripHost(o.optString("url"))).append("\n")
                    val body = o.optString("body")
                    if (body.isNotBlank()) sb.append("    ").append(body.replace("\n", "\n    ")).append("\n")
                    total++
                } catch (_: Exception) {}
            }
            sb.append("\n")
        }
        if (total == 0) return null
        out.writeText(sb.toString())
        val uri = FileProvider.getUriForFile(c, c.packageName + ".files", out)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"; putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "IdleArc traffic log")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun stripHost(u: String): String { val i = u.indexOf("://"); return if (i >= 0) u.substring(i + 3) else u }
}
