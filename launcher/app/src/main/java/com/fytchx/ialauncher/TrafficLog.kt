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
 * Passive request/response recorder for exploit review.
 *
 * It ONLY writes down what the game page already sends and receives — it never
 * forges, edits, replays or re-sends anything. Off by default, toggled per alt.
 * The point is to read the traffic afterwards and spot places where the server
 * trusts the client (results the client reports, skipped cooldown checks, values
 * never re-validated), then REPORT them. Finding is the job; farming is not.
 */
object TrafficLog {
    private const val MAX_BYTES = 4_000_000L   // ~4 MB per alt, then it rotates

    fun enabled(c: Context, slot: Int): Boolean =
        Store.read(c, "logflags.json")?.optBoolean("s$slot", false) ?: false

    fun setEnabled(c: Context, slot: Int, on: Boolean) {
        val o = Store.read(c, "logflags.json") ?: JSONObject()
        o.put("s$slot", on)
        Store.write(c, "logflags.json", o)
    }

    fun anyEnabled(c: Context): Boolean =
        (0 until SLOTS).any { enabled(c, slot = it) }

    private fun file(c: Context, slot: Int) = File(c.filesDir, "traffic_$slot.jsonl")

    @Synchronized
    fun append(c: Context, slot: Int, kind: String, method: String, url: String, body: String) {
        val f = file(c, slot)
        if (f.exists() && f.length() > MAX_BYTES) {
            // Keep the most recent half instead of growing without bound.
            val keep = f.readLines().let { it.subList(it.size / 2, it.size) }
            f.writeText(keep.joinToString("\n", postfix = "\n"))
        }
        val line = JSONObject()
            .put("t", System.currentTimeMillis())
            .put("kind", kind).put("method", method).put("url", url).put("body", body)
        f.appendText(line.toString() + "\n")
    }

    fun count(c: Context, slot: Int): Int {
        val f = file(c, slot)
        if (!f.exists()) return 0
        return f.readLines().count { it.isNotBlank() }
    }

    fun clear(c: Context, slot: Int) { file(c, slot).delete() }

    /** Merge every alt's log into one readable text file and hand it to a share sheet. */
    fun export(c: Context, names: List<String>): Intent? {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val out = File(c.cacheDir, "exports").apply { mkdirs() }.let { File(it, "idlearc-traffic-$stamp.txt") }
        val sb = StringBuilder()
        sb.append("IdleArc traffic log — $stamp\n")
        sb.append("Passive capture (what the client sent / received). No request was modified.\n\n")
        var total = 0
        val tf = SimpleDateFormat("HH:mm:ss", Locale.US)
        for (slot in 0 until SLOTS) {
            val f = file(c, slot)
            if (!f.exists()) continue
            val lines = f.readLines().filter { it.isNotBlank() }
            if (lines.isEmpty()) continue
            sb.append("===== ${names.getOrElse(slot) { "Alt ${slot + 1}" }} (${lines.size}) =====\n")
            for (l in lines) {
                try {
                    val o = JSONObject(l)
                    val dir = when (o.optString("kind")) {
                        "ws" -> "WS→"; "ws-in" -> "WS←"; else -> o.optString("method")
                    }
                    sb.append(tf.format(Date(o.optLong("t")))).append("  ")
                        .append(dir).append("  ").append(shortUrl(o.optString("url"))).append("\n")
                    val body = o.optString("body")
                    if (body.isNotBlank()) sb.append("    ").append(body).append("\n")
                    total++
                } catch (_: Exception) {}
            }
            sb.append("\n")
        }
        if (total == 0) return null
        out.writeText(sb.toString())
        val uri = FileProvider.getUriForFile(c, c.packageName + ".files", out)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "IdleArc traffic log")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun shortUrl(u: String): String {
        val i = u.indexOf("://")
        return if (i >= 0) u.substring(i + 3) else u
    }
}
