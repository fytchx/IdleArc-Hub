package com.fytchx.ialauncher

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.SystemClock
import android.view.Gravity
import android.app.Dialog
import android.content.res.ColorStateList
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.RippleDrawable
import android.view.KeyEvent
import android.view.Window
import android.widget.ScrollView
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import java.io.ByteArrayInputStream
import kotlin.math.abs

class Account1 : AccountActivity() { override val slot = 0 }
class Account2 : AccountActivity() { override val slot = 1 }
class Account3 : AccountActivity() { override val slot = 2 }

/** One alt: an isolated, performance-throttled WebView running the browser game. */
abstract class AccountActivity : Activity() {
    abstract val slot: Int

    private data class Req(val t: Long, val kind: String, val method: String, val url: String, val body: String)

    private lateinit var root: FrameLayout
    private lateinit var web: WebView
    private var popup: WebView? = null
    private var cfg = Config()
    private val recent = ArrayDeque<Req>()
    private val lastFire = HashMap<String, Long>()
    private var learnStart = 0L
    private var hookJs = ""
    private var perfJs = ""
    private var injectOnPageStart = false
    private var choiceBar: View? = null
    private var gearCard: View? = null
    private var logging = false
    private var fileCb: ValueCallback<Array<Uri>?>? = null
    private var learnFor = "timer"                 // timer | macro
    private var macros = mutableListOf<Macro>()
    private var dock: LinearLayout? = null
    private val lastRun = HashMap<String, Long>()
    private val ui = Handler(Looper.getMainLooper())

    // Might readout (expected damage in one strike), pinned at the top of the screen.
    private var mightBar: TextView? = null
    private var lastMight = Double.NaN
    private var mightFlashUntil = 0L
    private val mightPoll = object : Runnable {
        override fun run() {
            if (cfg.mightBar) requestMight()
            ui.postDelayed(this, 90_000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cfg = Config.load(this)
        logging = TrafficLog.enabled(this, slot)
        Timers.ensureChannel(this)
        setTaskDescription(ActivityManager.TaskDescription(cfg.names[slot]))
        hookJs = assets.open("hook.js").bufferedReader().use { it.readText() }
        perfJs = buildPerfJs()

        root = FrameLayout(this)
        web = WebView(this)
        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        root.addView(makeHandle())
        setContentView(root)
        macros = Macros.load(this)
        rebuildDock()
        ensureMightBar()

        setupWeb(web, main = true)
        askNotifPermission()

        if (cfg.gameUrl.isBlank()) {
            Toast.makeText(this, "Set the game URL in the launcher first.", Toast.LENGTH_LONG).show()
            finish(); return
        }
        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(cfg.gameUrl)
        }
    }

    private fun buildPerfJs(): String {
        if (!cfg.perfOn) return ""
        val scale = (cfg.renderScale.coerceIn(30, 100)) / 100.0
        return perfJs.ifEmpty { assets.open("perf.js").bufferedReader().use { it.readText() } }
            .replace("__FPS__", cfg.fpsCap.coerceIn(5, 60).toString())
            .replace("__SCALE__", scale.toString())
    }

    private fun askNotifPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    // ---------- WebView ----------

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWeb(w: WebView, main: Boolean) {
        val s = w.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        @Suppress("DEPRECATION")
        s.databaseEnabled = true
        s.mediaPlaybackRequiresUserGesture = false
        s.loadWithOverviewMode = true
        s.useWideViewPort = true
        s.setSupportZoom(false)
        s.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT   // reuse the cached game bundle
        s.javaScriptCanOpenWindowsAutomatically = true
        s.setSupportMultipleWindows(true)
        s.userAgentString = s.userAgentString
            .replace("; wv", "")
            .replace(Regex("Version/\\d+(\\.\\d+)* "), "")

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true)
        w.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
        w.setBackgroundColor(0xFF14111E.toInt())

        if (main) {
            w.addJavascriptInterface(Bridge(), "IALBridge")
            if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                if (perfJs.isNotEmpty() && cfg.perfOn)
                    WebViewCompat.addDocumentStartJavaScript(w, buildPerfJs(), setOf("*"))
                WebViewCompat.addDocumentStartJavaScript(w, hookJs, setOf("*"))
            } else {
                injectOnPageStart = true
            }
        }

        w.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                if (main && injectOnPageStart) {
                    if (cfg.perfOn) view.evaluateJavascript(buildPerfJs(), null)
                    view.evaluateJavascript(hookJs, null)
                }
            }
            override fun onPageFinished(view: WebView, url: String?) {
                if (main && injectOnPageStart) view.evaluateJavascript(hookJs, null)
                if (main) {
                    syncIncoming()
                    // Populate the Might readout shortly after load, without opening the raid screen.
                    ui.postDelayed({ requestMight() }, 4000)
                }
                CookieManager.getInstance().flush()
            }
            // Skip the game's crash-reporter calls (Sentry) to save a little startup work.
            override fun shouldInterceptRequest(view: WebView, req: WebResourceRequest): WebResourceResponse? {
                val h = req.url.host ?: return null
                if (h.contains("sentry") || h.contains("ingest.")) {
                    return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                }
                if (cfg.assetCache) {
                    val url = req.url.toString()
                    val hasRange = req.requestHeaders.keys.any { it.equals("Range", true) }
                    if (AssetCache.cacheable(url, req.method, hasRange)) AssetCache.serve(this@AccountActivity, url)?.let { return it }
                }
                return null
            }
            override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean {
                val scheme = req.url.scheme ?: return false
                if (scheme == "http" || scheme == "https" || scheme == "about" || scheme == "blob" || scheme == "data") return false
                try { startActivity(Intent(Intent.ACTION_VIEW, req.url)) } catch (_: Exception) {}
                return true
            }
        }

        w.webChromeClient = object : WebChromeClient() {
            override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message): Boolean {
                closePopup()
                val child = WebView(this@AccountActivity)
                setupWeb(child, main = false)
                child.setBackgroundColor(Color.WHITE)
                root.addView(child, 1, FrameLayout.LayoutParams(-1, -1))
                popup = child
                (resultMsg.obj as WebView.WebViewTransport).webView = child
                resultMsg.sendToTarget()
                return true
            }
            override fun onCloseWindow(window: WebView) { if (window == popup) closePopup() }
            override fun onShowFileChooser(view: WebView, cb: ValueCallback<Array<Uri>?>, params: FileChooserParams): Boolean {
                fileCb?.onReceiveValue(null)
                fileCb = cb
                return try { startActivityForResult(params.createIntent(), 77); true }
                catch (e: Exception) { fileCb = null; false }
            }
        }
    }

    private fun closePopup() {
        popup?.let { root.removeView(it); it.destroy() }
        popup = null
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == 77) {
            fileCb?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data))
            fileCb = null
        } else {
            @Suppress("DEPRECATION")
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    // ---------- request watching (for timers) ----------

    inner class Bridge {
        @JavascriptInterface
        fun onReq(kind: String, method: String, url: String, body: String) {
            val r = Req(System.currentTimeMillis(), kind, method, url, body)
            ui.post { handle(r) }
        }

        @JavascriptInterface
        fun onMacro(id: String, status: Int, text: String) {
            ui.post { macroResult(id, status, text) }
        }
    }

    private fun syncIncoming() {
        val inOn = learnStart > 0 || logging || cfg.rules.any { it.kind == "ws-in" || it.kind == "any" }
        val wantStats = cfg.gearCompare || cfg.mightBar   // stats drive the swap card and the post-equip Might refresh
        web.evaluateJavascript("window.__ialIn=$inOn; window.__ialCapture=$logging; window.__ialGear=$wantStats", null)
    }

    private fun handle(r: Req) {
        if (logging) TrafficLog.append(this, slot, r.kind, r.method, r.url, r.body)
        if (r.kind == "might") { try { showMight(r.body) } catch (e: Exception) {}; return }
        if (r.kind == "gear-stats") {
            try { val ch = GearStats.ingest(this, slot, r.body); if (cfg.gearCompare && ch.isNotEmpty()) showSwapCard(ch) } catch (e: Exception) {}
            // Stats just changed, so the Might number has too. Re-read it so the top readout updates.
            if (cfg.mightBar) ui.postDelayed({ requestMight() }, 350)
            return
        }
        if (r.kind == "http-in") return   // responses are for the log only, not timers
        recent.addLast(r)
        while (recent.size > 800) recent.removeFirst()
        for (rule in cfg.rules) {
            if (!rule.enabled) continue
            if (!rule.matches(r.kind, r.method, r.url, r.body)) continue
            val last = lastFire[rule.id] ?: 0L
            if (r.t - last < 30_000) continue
            lastFire[rule.id] = r.t
            if (rule.hasChoices) showChoice(rule)
            else {
                Timers.start(this, slot, rule)
                toast("${rule.name}: timer started (${fmtMin(rule.cooldownMin)})")
            }
        }
    }

    // ---------- overlay handle + menu ----------

    @SuppressLint("ClickableViewAccessibility")
    private fun makeHandle(): View {
        val size = dp(40)
        val v = TextView(this).apply {
            text = "⇆"; textSize = 18f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); alpha = 0.7f
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(0xE62A2140.toInt()) }
            layoutParams = FrameLayout.LayoutParams(size, size, Gravity.TOP or Gravity.END).apply { setMargins(0, dp(44), dp(8), 0) }
        }
        var dx = 0f; var dy = 0f; var sx = 0f; var sy = 0f; var moved = false
        v.setOnTouchListener { view, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> { dx = view.x - e.rawX; dy = view.y - e.rawY; sx = e.rawX; sy = e.rawY; moved = false }
                MotionEvent.ACTION_MOVE -> {
                    if (abs(e.rawX - sx) > dp(6) || abs(e.rawY - sy) > dp(6)) moved = true
                    if (moved) { view.x = e.rawX + dx; view.y = e.rawY + dy }
                }
                MotionEvent.ACTION_UP -> if (!moved) showMenu()
            }
            true
        }
        return v
    }

    // ---------- menu palette ----------
    private val mAccent = 0xFFB9A3FF.toInt()
    private val mCardTop = 0xFF2A2142.toInt()
    private val mCard = 0xFF201A32.toInt()
    private val mChip = 0xFF342B52.toInt()
    private val mMuted = 0xFFB1A9C9.toInt()

    /** Pretty, colour-coded overlay. Top row = one-tap jump to the other characters. */
    private fun showMenu() {
        cfg = Config.load(this)
        val d = Dialog(this)
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        d.window?.setBackgroundDrawable(ColorDrawable(0x00000000))
        d.setCanceledOnTouchOutside(true)   // tap outside closes it, so it can't linger invisibly
        d.window?.apply {
            addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.5f)
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(mCardTop, mCard)).apply {
                cornerRadius = dp(22).toFloat(); setStroke(dp(1), 0x22FFFFFF)
            }
            setPadding(dp(18), dp(18), dp(18), dp(16))
        }

        // header
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(colorDot(cfg.colors[slot], 12))
        head.addView(mText(cfg.names[slot], 18f, bold = true).also { it.setPadding(dp(9), 0, 0, 0) })
        card.addView(head)

        // jump-to chips (the other characters), colour-coded, one tap
        card.addView(mLabel("JUMP TO"))
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (t in (0 until SLOTS).filter { it != slot }) {
            chips.addView(altChip(cfg.names[t], cfg.colors[t]) {
                d.dismiss(); startActivity(Intent(this, accountClass(t)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }, LinearLayout.LayoutParams(0, dp(52), 1f).apply { rightMargin = dp(8) })
        }
        chips.addView(altChip("⌂", mChip, textColor = Color.WHITE) {
            d.dismiss(); startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }, LinearLayout.LayoutParams(dp(52), dp(52)))
        card.addView(chips, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(2) })

        if (learnStart > 0) {
            card.addView(wideBtn("■  Finish learning — pick the action", mAccent, Color.BLACK) { d.dismiss(); finishLearning() })
        }

        // tucked-away groups
        card.addView(mLabel("ON THIS SCREEN"))
        card.addView(grid(
            Triple("▭▯", "Side by side") { d.dismiss(); sideBySideMenu() },
            Triple("⏱", "Timers") { d.dismiss(); timersMenu() },
            Triple("⚡", "Quick actions") { d.dismiss(); quickMenu() },
            Triple(if (logging) "⏺" else "○", "Record traffic") { d.dismiss(); loggingMenu() },
            Triple("↻", "Reload game") { d.dismiss(); web.reload() },
            Triple("⌂", "Launcher") { d.dismiss(); startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
        ))

        d.setContentView(ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(card, FrameLayout.LayoutParams(-1, -2).also { })
            setPadding(dp(14), dp(40), dp(14), dp(40))
        })
        d.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        d.show()
    }

    private fun timersMenu() {
        val learning = learnStart > 0
        val items = (if (learning) listOf("■ Finish learning") else listOf("＋ Learn a timer")) + "Start a timer now"
        AlertDialog.Builder(this).setTitle("Timers")
            .setItems(items.toTypedArray()) { _, i ->
                when (i) { 0 -> if (learning) finishLearning() else beginLearning("timer"); 1 -> manualStart() }
            }.show()
    }

    // ---------- menu view helpers ----------

    private fun mText(s: String, size: Float, bold: Boolean = false, color: Int = Color.WHITE) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); if (bold) typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    private fun mLabel(s: String) = mText(s, 11f, bold = true, color = mAccent).apply { letterSpacing = 0.14f; setPadding(dp(2), dp(16), 0, dp(7)) }
    private fun colorDot(c: Int, sizeDp: Int) = View(this).apply {
        background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(c) }
        layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
    }
    private fun rippleBg(base: Int, radiusDp: Int): RippleDrawable {
        val content = GradientDrawable().apply { cornerRadius = dp(radiusDp).toFloat(); setColor(base) }
        val mask = GradientDrawable().apply { cornerRadius = dp(radiusDp).toFloat(); setColor(Color.WHITE) }
        return RippleDrawable(ColorStateList.valueOf(0x55FFFFFF), content, mask)
    }
    private fun altChip(label: String, color: Int, textColor: Int = Color.BLACK, onTap: () -> Unit) = TextView(this).apply {
        text = label; textSize = 15f; gravity = Gravity.CENTER; setTextColor(textColor)
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        background = rippleBg(color, 14); isClickable = true
        maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END; setPadding(dp(6), 0, dp(6), 0)
        setOnClickListener { onTap() }
    }
    private fun wideBtn(label: String, bg: Int, fg: Int, onTap: () -> Unit) = TextView(this).apply {
        text = label; textSize = 14f; gravity = Gravity.CENTER; setTextColor(fg)
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        background = rippleBg(bg, 13); isClickable = true
        setPadding(0, dp(13), 0, dp(13))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) }
        setOnClickListener { onTap() }
    }
    private fun grid(vararg items: Triple<String, String, () -> Unit>): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        var row: LinearLayout? = null
        items.forEachIndexed { i, (icon, label, fn) ->
            if (i % 2 == 0) { row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }; col.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }) }
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                background = rippleBg(mChip, 13); isClickable = true
                setPadding(dp(14), dp(14), dp(12), dp(14))
                addView(mText(icon, 15f, color = mAccent))
                addView(mText(label, 14f).also { it.setPadding(dp(9), 0, 0, 0) })
                setOnClickListener { fn() }
            }
            row!!.addView(cell, LinearLayout.LayoutParams(0, -2, 1f).apply { if (i % 2 == 0) rightMargin = dp(8) })
        }
        if (items.size % 2 == 1) row!!.addView(View(this), LinearLayout.LayoutParams(0, -2, 1f))
        return col
    }

    /** Open another alt in Android split-screen next to this one (two accounts at once). */
    private fun sideBySideMenu() {
        cfg = Config.load(this)
        val targets = (0 until SLOTS).filter { it != slot }
        AlertDialog.Builder(this).setTitle("Open beside ${cfg.names[slot]}")
            .setItems(targets.map { cfg.names[it] }.toTypedArray()) { _, i ->
                val intent = Intent(this, accountClass(targets[i]))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
                try { startActivity(intent) } catch (e: Exception) {
                    toast("Couldn't split the screen here; open Recents and split manually.")
                    return@setItems
                }
                ui.postDelayed({
                    if (!isInMultiWindowMode) toast("If it opened full-screen, your phone may need split-screen started from Recents first.")
                }, 1200)
            }.show()
    }

    // ---------- traffic recording (bug hunting) ----------

    private fun loggingMenu() {
        if (!logging) {
            AlertDialog.Builder(this).setTitle("Record traffic")
                .setMessage("Records what this account sends and receives, including server responses, " +
                    "so you can review it for flaws to report. It changes nothing and sends nothing extra.\n\n" +
                    "Turn it on, do the thing you want to inspect, then stop and share the log.")
                .setPositiveButton("Start recording") { _, _ ->
                    logging = true; TrafficLog.setEnabled(this, slot, true); syncIncoming()
                    toast("Recording ${cfg.names[slot]}")
                }
                .setNegativeButton("Cancel", null).show()
            return
        }
        val size = TrafficLog.sizeLabel(TrafficLog.bytes(this, slot))
        AlertDialog.Builder(this).setTitle("Recording ${cfg.names[slot]}")
            .setMessage("$size captured so far. Full server responses are kept; images are skipped.")
            .setPositiveButton("Stop") { _, _ ->
                logging = false; TrafficLog.setEnabled(this, slot, false); syncIncoming()
                toast("Stopped. Share from here or the launcher home.")
            }
            .setNeutralButton("Share log") { _, _ -> TrafficLog.share(this, cfg.names) }
            .setNegativeButton("Keep recording", null).show()
    }

    // ---------- learn / manual ----------

    private fun beginLearning(mode: String) {
        val forMacro = mode == "macro"
        AlertDialog.Builder(this).setTitle(if (forMacro) "Learn a quick action" else "Learn a timer")
            .setMessage("Press Start, then do the thing in the game (attack a boss, start a dungeon). " +
                "Then open this menu and choose Finish. It also finishes on its own after 25 seconds.")
            .setPositiveButton("Start") { _, _ ->
                learnFor = mode
                learnStart = System.currentTimeMillis(); syncIncoming()
                toast("Recording… do it now")
                ui.postDelayed({ if (learnStart > 0) finishLearning() }, 25_000)
            }.setNegativeButton("Cancel", null).show()
    }

    private val assetRx = Regex("[.](png|jpe?g|webp|gif|svg|ico|css|js|mjs|map|woff2?|ttf|otf|mp3|ogg|wav|mp4|webm)$", RegexOption.IGNORE_CASE)
    private fun isAsset(r: Req): Boolean {
        val path = Uri.parse(r.url).path ?: r.url
        return assetRx.containsMatchIn(path) || path.contains("/assets/") || path.contains("/static/")
    }

    private fun key(r: Req): String {
        val base = r.kind + " " + r.method + " " + (Uri.parse(r.url).path ?: r.url)
        return if (r.kind.startsWith("ws")) base + " " + r.body.take(50).replace(Regex("[0-9]+"), "#") else base
    }

    private fun finishLearning(showAssets: Boolean = false, startAt: Long = 0) {
        val start = if (startAt > 0) startAt else learnStart
        learnStart = 0
        syncIncoming()
        val captured = recent.filter { it.t >= start }
        val baseline = recent.filter { it.t in (start - 60_000) until start }.map { key(it) }.toSet()
        val fresh = captured.filter { key(it) !in baseline }.ifEmpty { captured }
        val shown = if (showAssets) fresh else fresh.filter { !isAsset(it) }
        val hiddenAssets = fresh.size - shown.size
        val list = shown.distinctBy { key(it) }
            .sortedWith(compareBy<Req> { if (it.kind.startsWith("ws")) 0 else 1 }.thenBy { it.t })
            .take(60)
        if (list.isEmpty()) {
            AlertDialog.Builder(this).setTitle("Nothing captured")
                .setMessage("No game messages during learning. Try again and do the action right after Start.")
                .setPositiveButton("OK", null).show()
            return
        }
        val labels = list.map { r ->
            val path = Uri.parse(r.url).path ?: r.url
            val b = if (r.body.isNotBlank()) "\n   " + r.body.take(120) else ""
            val what = when (r.kind) { "ws" -> "SENT"; "ws-in" -> "RECEIVED"; else -> "${r.method} $path" }
            "$what  (${r.kind})$b"
        }.toTypedArray<CharSequence>()
        val dlg = AlertDialog.Builder(this).setTitle("Which one was the action?")
            .setItems(labels) { _, i ->
                val r = list[i]
                if (learnFor == "macro") {
                    if (r.kind != "fetch" && r.kind != "xhr") toast("Pick one of the requests (POST/GET), not a live message.")
                    else editMacro(Macro(name = (Uri.parse(r.url).lastPathSegment ?: "Action").replace('-', ' ')
                        .replaceFirstChar { it.uppercase() }, type = "request", method = r.method, url = r.url, body = r.body), isNew = true)
                } else editRule(fromReq(r), isNew = true)
            }
            .setNegativeButton("Cancel", null)
        if (!showAssets && hiddenAssets > 0) dlg.setNeutralButton("Show $hiddenAssets images/files") { _, _ -> finishLearning(true, start) }
        dlg.show()
    }

    private fun fromReq(r: Req): Rule {
        val path = Uri.parse(r.url).path ?: r.url
        return if (r.kind.startsWith("ws")) {
            val words = listOf("boss", "dungeon", "raid", "chest", "guildstone", "loot", "reward")
            val hit = words.firstOrNull { r.body.contains(it, true) }
            Rule(name = if (hit == "dungeon") "Dungeon" else hit?.replaceFirstChar { it.uppercase() } ?: "Timer",
                kind = r.kind, method = "", urlContains = "", bodyContains = hit ?: r.body.take(40))
        } else Rule(name = "Timer", kind = "any", method = r.method, urlContains = path, bodyContains = "")
    }

    private fun editRule(rule: Rule, isNew: Boolean) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun field(label: String, value: String): EditText {
            box.addView(TextView(this).apply { text = label; alpha = 0.7f; setPadding(0, dp(6), 0, 0) })
            val e = EditText(this).apply { setText(value) }
            box.addView(e, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            return e
        }
        val name = field("Timer name", rule.name)
        val mins = field("Countdown minutes. One (180), or several to pick each time (30, 120, 480)", rule.cooldownText())
        val method = field("Method (blank = any)", rule.method)
        val url = field("URL contains", rule.urlContains)
        val body = field("Message contains (optional)", rule.bodyContains)
        AlertDialog.Builder(this).setTitle(if (isNew) "New timer" else "Edit timer").setView(box)
            .setPositiveButton("Save") { _, _ ->
                rule.name = name.text.toString().ifBlank { "Timer" }
                rule.setCooldowns(mins.text.toString())
                rule.method = method.text.toString().trim()
                rule.urlContains = url.text.toString().trim()
                rule.bodyContains = body.text.toString().trim()
                val c = Config.load(this)
                c.rules.removeAll { it.id == rule.id }
                c.rules.add(rule); c.save(this); cfg = c; syncIncoming()
                toast("Saved. Works on all alts.")
            }.setNegativeButton("Cancel", null).show()
    }

    private fun manualStart() {
        cfg = Config.load(this)
        if (cfg.rules.isEmpty()) { toast("No timers yet. Use Learn first."); return }
        AlertDialog.Builder(this).setTitle("Start which timer now?")
            .setItems(cfg.rules.map { "${it.name} (${it.cooldownLabel()})" }.toTypedArray()) { _, i ->
                val r = cfg.rules[i]
                if (r.hasChoices) showChoice(r) else { Timers.start(this, slot, r); toast("${r.name}: timer started") }
            }.show()
    }

    // ---------- dungeon cooldown picker ----------

    private fun showChoice(rule: Rule) {
        choiceBar?.let { root.removeView(it) }
        var picked = false
        fun pick(min: Int) {
            if (picked) return
            picked = true
            choiceBar?.let { root.removeView(it) }; choiceBar = null
            val c = Config.load(this)
            c.rules.firstOrNull { it.id == rule.id }?.let { it.cooldownMin = min; c.save(this) }
            cfg = c
            Timers.start(this, slot, rule, min)
            toast("${rule.name}: timer started (${fmtMin(min)})")
        }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(10), dp(10))
            background = GradientDrawable().apply { cornerRadius = dp(16).toFloat(); setColor(0xF2241D33.toInt()) }
            elevation = dp(10).toFloat()
        }
        bar.addView(TextView(this).apply { text = "${rule.name} cooldown?"; setTextColor(Color.WHITE); textSize = 14f },
            LinearLayout.LayoutParams(0, -2, 1f))
        for (m in rule.choices) {
            bar.addView(TextView(this).apply {
                text = fmtMin(m); textSize = 15f; gravity = Gravity.CENTER
                setTextColor(if (m == rule.cooldownMin) Color.BLACK else Color.WHITE)
                background = GradientDrawable().apply {
                    cornerRadius = dp(12).toFloat()
                    setColor(if (m == rule.cooldownMin) 0xFFB9A3FF.toInt() else 0x33FFFFFF)
                }
                setPadding(dp(16), dp(9), dp(16), dp(9))
                setOnClickListener { pick(m) }
            }, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = dp(7) })
        }
        root.addView(bar, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { setMargins(dp(12), 0, dp(12), dp(26)) })
        choiceBar = bar
        ui.postDelayed({ pick(rule.cooldownMin) }, 20_000)
    }

    // ---------- quick actions (macros: one press = one action, never repeats) ----------

    private fun quickMenu() {
        macros = Macros.load(this)
        val labels = macros.map { "${it.name}   ·  ${it.keyLabel()}\n   ${it.summary()}" } +
            listOf("＋ New: tap a button on screen", "＋ New: learn an action (works from any screen)")
        AlertDialog.Builder(this).setTitle("Quick actions")
            .setItems(labels.toTypedArray<CharSequence>()) { _, i ->
                when {
                    i < macros.size -> editMacro(macros[i], isNew = false)
                    i == macros.size -> pickTapSpot(null)
                    else -> beginLearning("macro")
                }
            }.setNegativeButton("Close", null).show()
    }

    /** Dim overlay; the next tap on it records where the button is (as a fraction of the screen). */
    @SuppressLint("ClickableViewAccessibility")
    private fun pickTapSpot(existing: Macro?) {
        val cover = TextView(this).apply {
            text = "Tap the button you want this action to press"
            setTextColor(Color.WHITE); textSize = 16f; gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(120), dp(20), 0)
            setBackgroundColor(0x55000000)
        }
        cover.setOnTouchListener { v, e ->
            if (e.actionMasked == MotionEvent.ACTION_UP) {
                root.removeView(v)
                val m = existing ?: Macro(name = "Tap", type = "tap")
                m.fx = (e.x / v.width).coerceIn(0f, 1f); m.fy = (e.y / v.height).coerceIn(0f, 1f)
                editMacro(m, isNew = existing == null)
            }
            true
        }
        root.addView(cover, FrameLayout.LayoutParams(-1, -1))
    }

    private fun editMacro(m: Macro, isNew: Boolean) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun field(label: String, value: String): EditText {
            box.addView(TextView(this).apply { text = label; alpha = 0.7f; setPadding(0, dp(6), 0, 0) })
            val e = EditText(this).apply { setText(value) }
            box.addView(e, LinearLayout.LayoutParams(-1, -2)); return e
        }
        val name = field("Name", m.name)
        var method: EditText? = null; var url: EditText? = null; var body: EditText? = null
        if (m.type == "request") {
            method = field("Method", m.method)
            url = field("URL", m.url)
            body = field("Body (sent as-is; IDs in here can go stale)", m.body)
        } else {
            box.addView(TextView(this).apply {
                text = "Taps ${m.summary()} of the game screen. Only works where that button is."
                alpha = 0.7f; setPadding(0, dp(8), 0, 0)
            })
        }
        var key = m.keyCode
        val keyBtn = TextView(this).apply {
            text = "Key: ${m.keyLabel()}  (tap to change)"; textSize = 15f
            setPadding(0, dp(14), 0, dp(6)); setTextColor(0xFFB9A3FF.toInt())
        }
        keyBtn.setOnClickListener {
            AlertDialog.Builder(this).setTitle("Press a key")
                .setMessage("Volume up/down, or any key on a Bluetooth keyboard or controller.")
                .setNeutralButton("No key") { _, _ ->
                    key = KeyEvent.KEYCODE_UNKNOWN; keyBtn.text = "Key: no key  (tap to change)"
                }
                .setNegativeButton("Cancel", null)
                .create().apply {
                    setOnKeyListener { d, code, ev ->
                        if (code == KeyEvent.KEYCODE_BACK) return@setOnKeyListener false
                        if (ev.action == KeyEvent.ACTION_UP) {
                            key = code
                            keyBtn.text = "Key: ${Macro(keyCode = code).keyLabel()}  (tap to change)"
                            d.dismiss()
                        }
                        true
                    }
                }.show()
        }
        box.addView(keyBtn)
        val onDock = CheckBox(this).apply { text = "Show a button for it on screen"; isChecked = m.onDock }
        box.addView(onDock)

        val dlg = AlertDialog.Builder(this).setTitle(if (isNew) "New quick action" else "Edit quick action").setView(box)
            .setPositiveButton("Save") { _, _ ->
                m.name = name.text.toString().ifBlank { "Action" }
                method?.let { m.method = it.text.toString().trim().ifBlank { "POST" } }
                url?.let { m.url = it.text.toString().trim() }
                body?.let { m.body = it.text.toString() }
                m.keyCode = key; m.onDock = onDock.isChecked
                // One key, one action.
                if (key != KeyEvent.KEYCODE_UNKNOWN) Macros.load(this).filter { it.id != m.id && it.keyCode == key }
                    .forEach { it.keyCode = KeyEvent.KEYCODE_UNKNOWN; Macros.upsert(this, it) }
                Macros.upsert(this, m)
                macros = Macros.load(this); rebuildDock()
                toast("Saved. Works on all alts.")
            }
            .setNegativeButton("Cancel", null)
        if (!isNew) {
            dlg.setNeutralButton(if (m.type == "tap") "Re-pick spot / delete…" else "Delete") { _, _ ->
                if (m.type == "tap") {
                    AlertDialog.Builder(this).setItems(arrayOf("Re-pick the spot", "Delete")) { _, i ->
                        if (i == 0) pickTapSpot(m) else confirmDelete(m)
                    }.show()
                } else confirmDelete(m)
            }
        }
        dlg.show()
    }

    private fun confirmDelete(m: Macro) {
        AlertDialog.Builder(this).setMessage("Delete \"${m.name}\"?")
            .setPositiveButton("Delete") { _, _ -> Macros.delete(this, m.id); macros = Macros.load(this); rebuildDock() }
            .setNegativeButton("Cancel", null).show()
    }

    private fun runMacro(m: Macro) {
        val now = SystemClock.elapsedRealtime()
        if (now - (lastRun[m.id] ?: 0L) < 700) return     // a double-tap or bounce is still one press
        lastRun[m.id] = now
        if (m.type == "tap") {
            if (web.width == 0) return
            val x = m.fx * web.width; val y = m.fy * web.height
            val down = SystemClock.uptimeMillis()
            web.dispatchTouchEvent(MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x, y, 0).also { it.source = android.view.InputDevice.SOURCE_TOUCHSCREEN })
            ui.postDelayed({
                val up = SystemClock.uptimeMillis()
                web.dispatchTouchEvent(MotionEvent.obtain(down, up, MotionEvent.ACTION_UP, x, y, 0).also { it.source = android.view.InputDevice.SOURCE_TOUCHSCREEN })
            }, 60)
        } else {
            val js = "window.__ialReplay && window.__ialReplay(" +
                listOf(m.id, m.method, m.url, m.body).joinToString(",") { org.json.JSONObject.quote(it) } + ")"
            web.evaluateJavascript(js, null)
        }
    }

    private fun macroResult(id: String, status: Int, text: String) {
        val m = macros.firstOrNull { it.id == id } ?: return
        val msg = try { org.json.JSONObject(text).optString("message") } catch (_: Exception) { "" }
        toast(when {
            status in 200..299 -> "${m.name}: ${msg.ifBlank { "done" }}"
            status == 0 -> "${m.name}: couldn't send (${text.take(60)})"
            else -> "${m.name}: refused ($status) ${msg.take(80)}"
        })
    }

    private fun rebuildDock() {
        dock?.let { root.removeView(it) }; dock = null
        val shown = macros.filter { it.onDock }
        if (shown.isEmpty()) return
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (m in shown) {
            col.addView(TextView(this).apply {
                text = m.name.trim().take(2).uppercase(); textSize = 13f; gravity = Gravity.CENTER
                setTextColor(Color.WHITE); alpha = 0.75f
                background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(0xE6402F6B.toInt()) }
                setOnClickListener { runMacro(m) }
                setOnLongClickListener { editMacro(m, isNew = false); true }
            }, LinearLayout.LayoutParams(dp(36), dp(36)).apply { topMargin = dp(6) })
        }
        root.addView(col, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END).apply { setMargins(0, dp(90), dp(10), 0) })
        dock = col
    }

    /** Bound keys fire their action once per press; holding the key does not repeat it. */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val m = macros.firstOrNull { it.keyCode == event.keyCode && it.keyCode != KeyEvent.KEYCODE_UNKNOWN }
        if (m != null) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) runMacro(m)
            return true   // swallow it (e.g. so volume keys don't change the volume)
        }
        return super.dispatchKeyEvent(event)
    }

    // ---------- Might readout (expected damage in one strike) ----------

    /** Ask the page to re-read /api/raids/status; the Might comes back through the bridge. */
    private fun requestMight() {
        if (!cfg.mightBar) return
        web.evaluateJavascript("window.__ialMightFetch && window.__ialMightFetch()", null)
    }

    private fun ensureMightBar() {
        if (!cfg.mightBar) { mightBar?.let { root.removeView(it) }; mightBar = null; return }
        if (mightBar != null) return
        val tv = TextView(this).apply {
            textSize = 13f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            text = "Might  —"
            background = GradientDrawable().apply {
                cornerRadius = dp(13).toFloat(); setColor(0xDC18122B.toInt()); setStroke(dp(1), 0x55B9A3FF)
            }
            setPadding(dp(14), dp(6), dp(14), dp(6))
            alpha = 0.94f
            // tap = refresh now; long-press = hide (toggle back on from the launcher).
            setOnClickListener { requestMight(); toast("Refreshing Might…") }
            setOnLongClickListener {
                val c = Config.load(this@AccountActivity); c.mightBar = false; c.save(this@AccountActivity); cfg = c
                root.removeView(this); mightBar = null
                toast("Might readout hidden — turn it back on in the launcher")
                true
            }
        }
        root.addView(tv, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply { topMargin = dp(6) })
        mightBar = tv
    }

    /** New Might value from the game. Settles to the plain number; flashes the change on a swap. */
    private fun showMight(body: String) {
        val o = try { org.json.JSONObject(body) } catch (e: Exception) { return }
        val v = o.optString("might").toDoubleOrNull() ?: return
        if (!v.isFinite() || v <= 0) return
        ensureMightBar()
        val tv = mightBar ?: return
        val base = "Might  ${GearStats.big(v)}"
        val prev = lastMight
        if (prev.isFinite() && prev > 0 && abs(v - prev) > prev * 0.0005) {
            val pct = (v - prev) / prev * 100.0
            val up = pct > 0
            tv.text = base + "   " + (if (up) "▲ +" else "▼ ") + "%.1f%%".format(pct)
            tv.setTextColor(if (up) 0xFF7BE0A4.toInt() else 0xFFFF6B6B.toInt())
            mightFlashUntil = SystemClock.elapsedRealtime() + 6000
            ui.postDelayed({
                if (mightBar === tv && SystemClock.elapsedRealtime() >= mightFlashUntil) { tv.text = base; tv.setTextColor(Color.WHITE) }
            }, 6100)
        } else if (SystemClock.elapsedRealtime() >= mightFlashUntil) {
            tv.text = base; tv.setTextColor(Color.WHITE)
        }
        lastMight = v
    }

    /** Exact before/after across the key stats after an equip. Server numbers, not an estimate. */
    private fun showSwapCard(changes: List<GearStats.Change>) {
        gearCard?.let { root.removeView(it) }; gearCard = null
        val green = 0xFF7BE0A4.toInt(); val red = 0xFFFF6B6B.toInt(); val muted = 0xFFB1A9C9.toInt()
        val inner = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val headRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        headRow.addView(mText("Swap result (exact)", 15f, bold = true).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        headRow.addView(TextView(this).apply {
            text = "✕"; textSize = 17f; setTextColor(Color.WHITE); setPadding(dp(10), dp(2), dp(4), dp(2))
            setOnClickListener { gearCard?.let { v -> root.removeView(v) }; gearCard = null }
        })
        inner.addView(headRow)
        for (ch in changes) {
            val up = ch.pct > 0
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(5), 0, dp(5)) }
            row.addView(mText(ch.label, 13f).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
            row.addView(mText("${GearStats.big(ch.old)} → ${GearStats.big(ch.new)}", 13f, color = muted).also { it.setPadding(0, 0, dp(10), 0) })
            row.addView(mText((if (up) "+" else "") + "%.1f%%".format(ch.pct), 14f, bold = true, color = if (up) green else red))
            inner.addView(row)
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(12), dp(16), dp(12))
            background = GradientDrawable().apply { cornerRadius = dp(18).toFloat(); setColor(0xF5201730.toInt()); setStroke(dp(1), 0x33FFFFFF) }
            elevation = dp(12).toFloat()
            addView(ScrollView(this@AccountActivity).apply { isVerticalScrollBarEnabled = false; addView(inner) })
        }
        root.addView(card, FrameLayout.LayoutParams(-1, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM).apply {
            setMargins(dp(10), 0, dp(10), dp(20))
        })
        gearCard = card
        ui.postDelayed({ if (gearCard === card) { root.removeView(card); gearCard = null } }, 9000)
    }

    // ---------- lifecycle / perf ----------

    override fun onResume() {
        super.onResume()
        cfg = Config.load(this)
        logging = TrafficLog.enabled(this, slot)
        web.resumeTimers(); web.onResume(); syncIncoming()
        macros = Macros.load(this); rebuildDock()
        ensureMightBar()
        ui.removeCallbacks(mightPoll); ui.postDelayed(mightPoll, 90_000)
    }

    override fun onPause() {
        web.onPause()
        if (cfg.throttle) web.pauseTimers()
        ui.removeCallbacks(mightPoll)
        CookieManager.getInstance().flush()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); web.saveState(outState) }
    override fun onDestroy() { closePopup(); web.destroy(); super.onDestroy() }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            popup != null -> if (popup!!.canGoBack()) popup!!.goBack() else closePopup()
            web.canGoBack() -> web.goBack()
            else -> moveTaskToBack(true)
        }
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
