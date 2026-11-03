package com.fytchx.ialauncher

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Passive request/response recorder for the paid bug-hunting work.
 *
 * It only writes down what the game already sends and receives — it never forges,
 * edits, replays, or re-sends anything. Off by default, per alt. Read the log to
 * find places where the server trusts the client (a result the client reports, a
 * value the server echoes back unchecked, an action with no cooldown check), then
 * report it. Finding is the job; farming an exploit is not.
 *
 * Storage: each alt writes full bodies to traffic_N.jsonl. When that passes
 * ROTATE_BYTES it becomes traffic_N.old.jsonl (replacing any older one), so a long
 * session keeps roughly the last 2 × ROTATE_BYTES without ever loading the file into memory.
 * Writes run on one background thread so the game's UI thread never waits on disk.
 */
object TrafficLog {
    private const val ROTATE_BYTES = 40_000_000L
    private val io = Executors.newSingleThreadExecutor()

    fun enabled(c: Context, slot: Int): Boolean =
        Store.read(c, "logflags.json")?.optBoolean("s$slot", false) ?: false

    fun setEnabled(c: Context, slot: Int, on: Boolean) {
        val o = Store.read(c, "logflags.json") ?: JSONObject()
        o.put("s$slot", on); Store.write(c, "logflags.json", o)
    }

    private fun file(c: Context, slot: Int) = File(c.filesDir, "traffic_$slot.jsonl")
    private fun old(c: Context, slot: Int) = File(c.filesDir, "traffic_$slot.old.jsonl")

    fun append(c: Context, slot: Int, kind: String, method: String, url: String, body: String) {
        val app = c.applicationContext
        val line = JSONObject()
            .put("t", System.currentTimeMillis()).put("kind", kind)
            .put("method", method).put("url", url).put("body", body).toString() + "\n"
        io.execute {
            try {
                val f = file(app, slot)
                if (f.exists() && f.length() > ROTATE_BYTES) {
                    val o = old(app, slot); o.delete(); f.renameTo(o)
                }
                f.appendText(line)
            } catch (_: Exception) {}
        }
    }

    /** Bytes on disk for one alt (cheap; safe to call from the UI thread). */
    fun bytes(c: Context, slot: Int): Long =
        listOf(old(c, slot), file(c, slot)).sumOf { if (it.exists()) it.length() else 0L }

    fun sizeLabel(bytes: Long): String = when {
        bytes <= 0 -> "nothing"
        bytes < 1_000_000 -> "${bytes / 1000} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)
    }

    /** Build the export off the UI thread (big logs take a few seconds), then open the share sheet. */
    fun share(a: android.app.Activity, names: List<String>) {
        android.widget.Toast.makeText(a, "Packing log…", android.widget.Toast.LENGTH_SHORT).show()
        Thread {
            val i = try { export(a, names) } catch (_: Exception) { null }
            a.runOnUiThread {
                if (i == null) android.widget.Toast.makeText(a, "Nothing logged yet", android.widget.Toast.LENGTH_SHORT).show()
                else a.startActivity(Intent.createChooser(i, "Share traffic log"))
            }
        }.start()
    }

    fun clear(c: Context, slot: Int) {
        try { io.submit { file(c, slot).delete(); old(c, slot).delete() }.get() } catch (_: Exception) {}
    }

    /**
     * Pack every alt's log into one zip for a share sheet:
     *  - raw/<alt>.jsonl  full, untruncated entries, one JSON object per line (for analysis)
     *  - readable.txt     the same thing laid out by time, for skimming by eye
     * Returns null when there's nothing to export.
     */
    fun export(c: Context, names: List<String>): Intent? {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val dir = File(c.cacheDir, "exports").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }   // don't let old exports pile up in cache
        val out = File(dir, "idlearc-traffic-$stamp.zip")
        val tf = SimpleDateFormat("HH:mm:ss", Locale.US)
        var total = 0

        // Make sure queued writes have landed before reading.
        try { io.submit {}.get() } catch (_: Exception) {}

        ZipOutputStream(out.outputStream().buffered()).use { zip ->
            for (slot in 0 until SLOTS) {
                val parts = listOf(old(c, slot), file(c, slot)).filter { it.exists() && it.length() > 0 }
                if (parts.isEmpty()) continue
                val name = safe(names.getOrElse(slot) { "Alt ${slot + 1}" })
                zip.putNextEntry(ZipEntry("raw/$name.jsonl"))
                for (p in parts) p.inputStream().buffered().use { it.copyTo(zip) }
                zip.closeEntry()
            }

            zip.putNextEntry(ZipEntry("readable.txt"))
            val w = zip.bufferedWriter()
            w.write("IdleArc traffic — $stamp\nPassive capture (sent + received). No request was modified.\n\n")
            for (slot in 0 until SLOTS) {
                val parts = listOf(old(c, slot), file(c, slot)).filter { it.exists() && it.length() > 0 }
                if (parts.isEmpty()) continue
                w.write("===== ${names.getOrElse(slot) { "Alt ${slot + 1}" }} =====\n")
                for (p in parts) p.bufferedReader().useLines { lines ->
                    for (l in lines) {
                        if (l.isBlank()) continue
                        try {
                            val o = JSONObject(l)
                            val tag = when (o.optString("kind")) {
                                "ws" -> "WS→"; "ws-in" -> "WS←"; "http-in" -> "HTTP← ${o.optString("method")}"
                                else -> "${o.optString("method")}→"
                            }
                            w.write(tf.format(Date(o.optLong("t")))); w.write("  "); w.write(tag); w.write("  ")
                            w.write(stripHost(o.optString("url"))); w.write("\n")
                            val body = o.optString("body")
                            if (body.isNotBlank()) { w.write("    "); w.write(body.replace("\n", "\n    ")); w.write("\n") }
                            total++
                        } catch (_: Exception) {}
                    }
                }
                w.write("\n")
            }
            w.flush()
            zip.closeEntry()
        }
        if (total == 0) { out.delete(); return null }

        val uri = FileProvider.getUriForFile(c, c.packageName + ".files", out)
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"; putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "IdleArc traffic log $stamp")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun safe(s: String) = s.replace(Regex("[^A-Za-z0-9._-]+"), "_").ifBlank { "alt" }
    private fun stripHost(u: String): String { val i = u.indexOf("://"); return if (i >= 0) u.substring(i + 3) else u }
}
