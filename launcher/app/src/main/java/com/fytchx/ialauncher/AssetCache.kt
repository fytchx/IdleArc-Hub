package com.fytchx.ialauncher

import android.content.Context
import android.webkit.WebResourceResponse
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Shared on-disk cache for the game's static files (the Flutter engine, images, fonts).
 * Every alt runs in its own process but they share the app's cache dir, so a file fetched
 * by one alt is served instantly to the others and across restarts. This is the main
 * load-time win: the engine and art download once total instead of once per alt per open.
 *
 * Only immutable static files are cached. Anything dynamic (the /api calls) is never touched,
 * so game state is always live. Every path is guarded; on any trouble it falls back to a
 * normal network load, so it can slow nothing down, only speed re-opens up.
 */
object AssetCache {
    private const val MAX = 24L * 1024 * 1024          // skip anything bigger than this
    private const val TTL = 14L * 24 * 3600 * 1000     // re-fetch after two weeks
    private val EXTS = setOf(
        "webp", "png", "jpg", "jpeg", "gif", "svg", "ico", "bmp",
        "woff", "woff2", "ttf", "otf", "wasm", "js", "mjs", "css", "json", "map",
    )
    private val locks = HashMap<String, Any>()

    private fun dir(c: Context) = File(c.cacheDir, "game-cache").apply { mkdirs() }

    fun cacheable(url: String, method: String, hasRange: Boolean): Boolean {
        if (hasRange || !method.equals("GET", true)) return false
        val path = url.substringBefore('?').substringBefore('#')
        val ext = path.substringAfterLast('.', "").lowercase()
        if (ext !in EXTS) return false
        return path.contains("/assets/") || path.contains("/app/") || ext == "wasm" || ext == "js" ||
            ext == "webp" || ext == "png" || ext == "woff2" || ext == "woff" || ext == "ttf" || ext == "otf"
    }

    private fun key(url: String): String {
        val d = MessageDigest.getInstance("SHA-1").digest(url.substringBefore('#').toByteArray())
        return d.joinToString("") { "%02x".format(it) }
    }

    /** Serve from disk, or fetch-store-then-serve. Returns null to let the WebView load normally. */
    fun serve(c: Context, url: String): WebResourceResponse? {
        return try {
            val k = key(url)
            cachedResponse(c, k)?.let { return it }
            val lock = synchronized(locks) { locks.getOrPut(k) { Any() } }
            synchronized(lock) {
                cachedResponse(c, k)?.let { return it }   // another thread may have filled it
                fetchStore(c, url, k)
                cachedResponse(c, k)
            }
        } catch (e: Exception) { null }
    }

    private fun cachedResponse(c: Context, k: String): WebResourceResponse? {
        val f = File(dir(c), k); val m = File(dir(c), "$k.m")
        if (!f.exists() || !m.exists()) return null
        if (System.currentTimeMillis() - f.lastModified() > TTL) { f.delete(); m.delete(); return null }
        val mime = m.readText().ifBlank { "application/octet-stream" }
        return resp(mime, FileInputStream(f))
    }

    private fun fetchStore(c: Context, url: String, k: String) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000; readTimeout = 20000; instanceFollowRedirects = true
                setRequestProperty("Accept", "*/*")
            }
            if (conn.responseCode != 200) return
            val len = conn.contentLengthLong
            if (len in 1..Long.MAX_VALUE && len > MAX) return
            val mime = conn.contentType?.substringBefore(';')?.trim()?.ifBlank { null } ?: guessMime(url)
            val tmp = File(dir(c), "$k.tmp")
            var total = 0L
            conn.inputStream.use { ins ->
                FileOutputStream(tmp).use { out ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val n = ins.read(buf); if (n < 0) break
                        total += n
                        if (total > MAX) { out.close(); tmp.delete(); return }
                        out.write(buf, 0, n)
                    }
                }
            }
            tmp.renameTo(File(dir(c), k))
            File(dir(c), "$k.m").writeText(mime)
        } catch (e: Exception) {
            runCatching { File(dir(c), "$k.tmp").delete() }
        } finally { conn?.disconnect() }
    }

    private fun resp(mime: String, ins: java.io.InputStream): WebResourceResponse {
        val enc = if (mime.startsWith("text") || mime.contains("json") || mime.contains("javascript") || mime.contains("css")) "utf-8" else null
        return WebResourceResponse(mime, enc, ins).apply {
            setStatusCodeAndReasonPhrase(200, "OK")
            responseHeaders = mapOf(
                "Cache-Control" to "public, max-age=1209600",
                "Access-Control-Allow-Origin" to "*",
            )
        }
    }

    private fun guessMime(url: String) = when (url.substringBefore('?').substringAfterLast('.').lowercase()) {
        "webp" -> "image/webp"; "png" -> "image/png"; "jpg", "jpeg" -> "image/jpeg"; "gif" -> "image/gif"
        "svg" -> "image/svg+xml"; "ico" -> "image/x-icon"
        "woff2" -> "font/woff2"; "woff" -> "font/woff"; "ttf" -> "font/ttf"; "otf" -> "font/otf"
        "wasm" -> "application/wasm"; "js", "mjs" -> "application/javascript"; "css" -> "text/css"
        "json", "map" -> "application/json"
        else -> "application/octet-stream"
    }

    fun clear(c: Context) { runCatching { dir(c).listFiles()?.forEach { it.delete() } } }

    fun size(c: Context): Long = runCatching { dir(c).listFiles()?.sumOf { it.length() } ?: 0L }.getOrDefault(0L)
}
