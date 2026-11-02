package com.fytchx.ialauncher

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.text.InputType
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import kotlin.math.abs

class Account1 : AccountActivity() { override val slot = 0 }
class Account2 : AccountActivity() { override val slot = 1 }
class Account3 : AccountActivity() { override val slot = 2 }

/** One alt account: an isolated WebView running the browser version of IdleArc. */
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
    private var pickJs = ""
    private var draft: Goal? = null
    private var pickField = ""          // "cur" | "rate"
    private var choiceBar: View? = null
    private var logging = false
    private val petSel by lazy { PetSelect(this, web) }
    private var injectOnPageStart = false
    private var fileCb: ValueCallback<Array<Uri>?>? = null
    private val ui = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cfg = Config.load(this)
        logging = TrafficLog.enabled(this, slot)
        setTaskDescription(ActivityManager.TaskDescription(cfg.names[slot]))
        hookJs = assets.open("hook.js").bufferedReader().use { it.readText() }
        pickJs = assets.open("pick.js").bufferedReader().use { it.readText() }

        root = FrameLayout(this)
        web = WebView(this)
        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        root.addView(makeHandle())
        setContentView(root)

        setupWeb(web, main = true)

        if (cfg.gameUrl.isBlank()) {
            Toast.makeText(this, "Set the game URL in IdleArc Launcher first.", Toast.LENGTH_LONG).show()
            finish(); return
        }
        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(cfg.gameUrl)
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
        s.javaScriptCanOpenWindowsAutomatically = true
        s.setSupportMultipleWindows(true)
        // Look like regular Chrome rather than an embedded WebView (some logins refuse "wv").
        s.userAgentString = s.userAgentString
            .replace("; wv", "")
            .replace(Regex("Version/\\d+(\\.\\d+)* "), "")

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true)
        w.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)

        if (main) {
            w.addJavascriptInterface(Bridge(), "IALBridge")
            if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                WebViewCompat.addDocumentStartJavaScript(w, hookJs, setOf("*"))
            } else {
                injectOnPageStart = true
            }
        }

        w.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                if (main && injectOnPageStart) view.evaluateJavascript(hookJs, null)
            }
            override fun onPageFinished(view: WebView, url: String?) {
                if (main && injectOnPageStart) view.evaluateJavascript(hookJs, null)
                if (main) syncIncoming()
                CookieManager.getInstance().flush()
            }
            override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean {
                val scheme = req.url.scheme ?: return false
                if (scheme == "http" || scheme == "https" || scheme == "about" || scheme == "blob" || scheme == "data") return false
                try { startActivity(Intent(Intent.ACTION_VIEW, req.url)) } catch (_: Exception) {}
                return true
            }
        }

        w.webChromeClient = object : WebChromeClient() {
            // Login popups (Discord/Google OAuth etc.) open as an overlay WebView.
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
            override fun onCloseWindow(window: WebView) {
                if (window == popup) closePopup()
            }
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

    // ---------- request watching ----------

    inner class Bridge {
        @JavascriptInterface
        fun onReq(kind: String, method: String, url: String, body: String) {
            val r = Req(System.currentTimeMillis(), kind, method, url, body)
            ui.post { handle(r) }
        }

        @JavascriptInterface
        fun onPick(path: String, text: String) {
            ui.post { onPicked(path, text) }
        }

        @JavascriptInterface
        fun onSelScan(json: String) { ui.post { petSel.onScan(json) } }

        @JavascriptInterface
        fun onSelDone(json: String) { ui.post { petSel.onDone(json) } }
    }

    private fun handle(r: Req) {
        recent.addLast(r)
        while (recent.size > 800) recent.removeFirst()
        if (logging) TrafficLog.append(this, slot, r.kind, r.method, r.url, r.body)
        for (rule in cfg.rules) {
            if (!rule.matches(r.kind, r.method, r.url, r.body)) continue
            val last = lastFire[rule.id] ?: 0L
            if (r.t - last < 30_000) continue          // ignore retries / double-sends
            lastFire[rule.id] = r.t
            if (rule.hasChoices) {
                showChoice(rule)
            } else {
                Timers.start(this, slot, rule)
                toast("${cfg.names[slot]}: ${rule.name} timer started (${fmtMin(rule.cooldownMin)})")
            }
        }
    }

    // ---------- overlay menu ----------

    @SuppressLint("ClickableViewAccessibility")
    private fun makeHandle(): View {
        val size = dp(38)
        val v = TextView(this).apply {
            text = "☰"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            alpha = 0.55f
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(0xCC201830.toInt()) }
            layoutParams = FrameLayout.LayoutParams(size, size, Gravity.TOP or Gravity.END).apply {
                setMargins(0, dp(40), dp(6), 0)
            }
        }
        // Drag it anywhere so it doesn't cover a button; tap to open the menu.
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

    private fun showMenu() {
        val learning = learnStart > 0
        val items = arrayOf(
            "⇄  Switch account…",
            if (logging) "⏺ Logging ON — stop & review…" else "○ Record traffic (for bug hunting)…",
            if (learning) "■ Finish learning (show captured requests)" else "● Learn a timer…",
            "Start a timer manually…",
            "Material goal (when will I have enough?)…",
            "Select pets by rarity / type / bonus…",
            "Reload game",
            "Back to launcher",
        )
        AlertDialog.Builder(this)
            .setTitle(cfg.names[slot])
            .setItems(items) { _, which ->
                when (which) {
                    0 -> switchMenu()
                    1 -> loggingMenu()
                    2 -> if (learning) finishLearning() else beginLearning()
                    3 -> manualStart()
                    4 -> goalMenu()
                    5 -> petSel.begin()
                    6 -> web.reload()
                    7 -> startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            .show()
    }

    // ---------- quick alt switching ----------

    private fun switchMenu() {
        cfg = Config.load(this)
        val targets = (0 until SLOTS).filter { it != slot }
        val labels = targets.map { "→  ${cfg.names[it]}" } + "⌂  Launcher home"
        AlertDialog.Builder(this)
            .setTitle("Switch to")
            .setItems(labels.toTypedArray()) { _, i ->
                val intent = if (i < targets.size) Intent(this, accountClass(targets[i]))
                             else Intent(this, MainActivity::class.java)
                startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            .show()
    }

    // ---------- traffic logging (passive, for exploit review) ----------

    private fun loggingMenu() {
        if (!logging) {
            AlertDialog.Builder(this)
                .setTitle("Record traffic")
                .setMessage("Records what this account sends and receives, so you can review it afterwards " +
                    "for flaws to report. It does not change, resend, or automate anything.\n\n" +
                    "Turn it on, do the thing you want to inspect, then come back and stop to review or share the log.")
                .setPositiveButton("Start recording") { _, _ ->
                    logging = true
                    TrafficLog.setEnabled(this, slot, true)
                    syncIncoming()
                    toast("Recording ${cfg.names[slot]} traffic")
                }
                .setNegativeButton("Cancel", null)
                .show()
            return
        }
        val n = TrafficLog.count(this, slot)
        AlertDialog.Builder(this)
            .setTitle("Logging on — ${cfg.names[slot]}")
            .setMessage("$n entries captured so far.")
            .setPositiveButton("Stop") { _, _ ->
                logging = false
                TrafficLog.setEnabled(this, slot, false)
                syncIncoming()
                toast("Stopped. Export from the launcher home or here.")
            }
            .setNeutralButton("Share log") { _, _ -> shareLog() }
            .setNegativeButton("Keep recording", null)
            .show()
    }

    private fun shareLog() {
        val intent = TrafficLog.export(this, cfg.names)
        if (intent == null) { toast("Nothing logged yet"); return }
        startActivity(Intent.createChooser(intent, "Share traffic log"))
    }

    private fun beginLearning() {
        AlertDialog.Builder(this)
            .setTitle("Learn a timer")
            .setMessage("After you press Start, do the action in the game (e.g. attack the boss). " +
                "Then open this menu again and choose Finish learning. It also finishes on its own after 25 seconds.")
            .setPositiveButton("Start") { _, _ ->
                learnStart = System.currentTimeMillis()
                syncIncoming()
                toast("Recording… do the action now")
                ui.postDelayed({ if (learnStart > 0) finishLearning() }, 25_000)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** Tell the page whether to forward incoming live messages (only when needed, to stay light). */
    private fun syncIncoming() {
        val on = learnStart > 0 || logging || cfg.rules.any { it.kind == "ws-in" }
        web.evaluateJavascript("window.__ialIn=$on", null)
    }

    private val assetRx = Regex("[.](png|jpe?g|webp|gif|svg|ico|css|js|mjs|map|woff2?|ttf|otf|mp3|ogg|wav|mp4|webm)$", RegexOption.IGNORE_CASE)
    private fun isAsset(r: Req): Boolean {
        val path = Uri.parse(r.url).path ?: r.url
        return assetRx.containsMatchIn(path) || path.contains("/assets/") || path.contains("/static/")
    }

    // Live-connection messages all share one URL, so their identity is their content (numbers ignored).
    private fun key(r: Req): String {
        val base = r.kind + " " + r.method + " " + (Uri.parse(r.url).path ?: r.url)
        return if (r.kind.startsWith("ws")) base + " " + r.body.take(50).replace(Regex("[0-9]+"), "#") else base
    }

    private fun finishLearning(showAssets: Boolean = false, startAt: Long = 0) {
        val start = if (startAt > 0) startAt else learnStart
        learnStart = 0
        syncIncoming()
        val captured = recent.filter { it.t >= start }
        // Drop what the game was already doing before you pressed Start (heartbeats, polling).
        val baseline = recent.filter { it.t in (start - 60_000) until start }.map { key(it) }.toSet()
        val fresh = captured.filter { key(it) !in baseline }.ifEmpty { captured }
        val shown = if (showAssets) fresh else fresh.filter { !isAsset(it) }
        val hiddenAssets = fresh.size - shown.size
        // Live-connection messages first: that's most likely where IdleArc's actions and rewards are.
        val list = shown.distinctBy { key(it) }
            .sortedWith(compareBy<Req> { if (it.kind.startsWith("ws")) 0 else 1 }.thenBy { it.t })
            .take(60)
        if (list.isEmpty()) {
            AlertDialog.Builder(this).setTitle("Nothing captured")
                .setMessage("The game didn't send any requests during learning. Try again, and do the action right after pressing Start.")
                .setPositiveButton("OK", null).show()
            return
        }
        val labels = list.map { r ->
            val path = Uri.parse(r.url).path ?: r.url
            val b = if (r.body.isNotBlank()) "\n   " + r.body.take(120) else ""
            val what = when (r.kind) { "ws" -> "SENT"; "ws-in" -> "RECEIVED"; else -> "${r.method} $path" }
            "$what  (${r.kind})$b"
        }.toTypedArray()
        val dlg = AlertDialog.Builder(this)
            .setTitle("Which one was the action?")
            .setItems(labels) { _, i -> editRule(fromReq(list[i]), isNew = true) }
            .setNegativeButton("Cancel", null)
        if (!showAssets && hiddenAssets > 0) {
            dlg.setNeutralButton("Show $hiddenAssets images/files too") { _, _ -> finishLearning(true, start) }
        }
        dlg.show()
    }

    private fun fromReq(r: Req): Rule {
        val path = Uri.parse(r.url).path ?: r.url
        return if (r.kind.startsWith("ws")) {
            // Suggest a meaningful word from the message instead of its raw start.
            val words = listOf("boss", "dungeon", "raid", "guildstone", "guild_stone")
            val hit = words.firstOrNull { r.body.contains(it, true) }
            Rule(name = if (hit == "dungeon") "Dungeon" else "Boss", kind = r.kind, method = "", urlContains = "",
                bodyContains = hit ?: r.body.take(40))
        } else {
            Rule(name = "Boss", kind = "any", method = r.method, urlContains = path, bodyContains = "")
        }
    }

    private fun editRule(rule: Rule, isNew: Boolean) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun field(label: String, value: String, number: Boolean = false): EditText {
            box.addView(TextView(this).apply { text = label; alpha = 0.7f })
            val e = EditText(this).apply {
                setText(value)
                if (number) inputType = InputType.TYPE_CLASS_NUMBER
            }
            box.addView(e, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            return e
        }
        val name = field("Timer name", rule.name)
        val mins = field("Countdown minutes. One value (180), or several to pick each time (30, 120, 480)", rule.cooldownText())
        val method = field("Method (blank = any)", rule.method)
        val url = field("URL contains", rule.urlContains)
        val body = field("Body contains (optional)", rule.bodyContains)
        AlertDialog.Builder(this)
            .setTitle(if (isNew) "New timer" else "Edit timer")
            .setView(box)
            .setPositiveButton("Save") { _, _ ->
                rule.name = name.text.toString().ifBlank { "Timer" }
                rule.setCooldowns(mins.text.toString())
                rule.method = method.text.toString().trim()
                rule.urlContains = url.text.toString().trim()
                rule.bodyContains = body.text.toString().trim()
                val c = Config.load(this)
                c.rules.removeAll { it.id == rule.id }
                c.rules.add(rule)
                c.save(this)
                cfg = c
                syncIncoming()
                toast("Saved. It applies to all your alts.")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun manualStart() {
        cfg = Config.load(this)
        if (cfg.rules.isEmpty()) { toast("No timers yet. Use Learn first."); return }
        AlertDialog.Builder(this)
            .setTitle("Start which timer now?")
            .setItems(cfg.rules.map { "${it.name} (${it.cooldownLabel()})" }.toTypedArray()) { _, i ->
                val r = cfg.rules[i]
                if (r.hasChoices) showChoice(r) else {
                    Timers.start(this, slot, r)
                    toast("${r.name} timer started")
                }
            }
            .show()
    }

    // ---------- choice timers (dungeons) ----------

    /** Small bar at the bottom: "Dungeon started: 30m / 2h / 8h". Defaults to your last pick. */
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
            toast("${cfg.names[slot]}: ${rule.name} timer started (${fmtMin(min)})")
        }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(8), dp(8))
            background = GradientDrawable().apply { cornerRadius = dp(14).toFloat(); setColor(0xEE241D33.toInt()) }
            elevation = dp(8).toFloat()
        }
        bar.addView(TextView(this).apply {
            text = "${rule.name} cooldown?"; setTextColor(Color.WHITE); textSize = 14f
        }, LinearLayout.LayoutParams(0, -2, 1f))
        for (m in rule.choices) {
            bar.addView(TextView(this).apply {
                text = fmtMin(m); textSize = 15f; gravity = Gravity.CENTER
                setTextColor(if (m == rule.cooldownMin) Color.BLACK else Color.WHITE)
                background = GradientDrawable().apply {
                    cornerRadius = dp(10).toFloat()
                    setColor(if (m == rule.cooldownMin) 0xFFB48CFF.toInt() else 0x33FFFFFF)
                }
                setPadding(dp(14), dp(8), dp(14), dp(8))
                setOnClickListener { pick(m) }
            }, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = dp(6) })
        }
        root.addView(bar, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { setMargins(dp(10), 0, dp(10), dp(24)) })
        choiceBar = bar
        // Ignored? Use the highlighted (last used) one.
        ui.postDelayed({ pick(rule.cooldownMin) }, 20_000)
    }

    // ---------- material goals ----------

    private fun goalMenu() {
        val mine = Goals.load(this).filter { it.slot == slot }
        val labels = mine.map { g -> "${g.name}: ${fmtNum(g.estimateNow())} → ${fmtNum(g.target)}" } + "+ New goal"
        AlertDialog.Builder(this)
            .setTitle("Material goals")
            .setItems(labels.toTypedArray()) { _, i ->
                draft = if (i < mine.size) mine[i].copy() else Goal(slot = slot)
                goalDialog()
            }
            .show()
    }

    private fun goalDialog() {
        val g = draft ?: return
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun field(label: String, value: String, pick: String? = null): EditText {
            box.addView(TextView(this).apply { text = label; alpha = 0.7f; setPadding(0, dp(6), 0, 0) })
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val e = EditText(this).apply { setText(value) }
            row.addView(e, LinearLayout.LayoutParams(0, -2, 1f))
            box.addView(row)
            if (pick != null) {
                row.addView(TextView(this).apply {
                    text = "Read from screen"; setTextColor(0xFFB48CFF.toInt()); setPadding(dp(10), dp(10), 0, dp(10))
                    tag = pick
                })
            }
            return e
        }
        val name = field("Material", g.name)
        val cur = field("You have now", if (g.current > 0) fmtNum(g.current) else "", "cur")
        val rate = field("Gaining per hour", if (g.perHour > 0) fmtNum(g.perHour) else "", "rate")
        val target = field("Goal amount", if (g.target > 0) fmtNum(g.target) else "")
        box.addView(TextView(this).apply {
            alpha = 0.6f; textSize = 12f; setPadding(0, dp(8), 0, 0)
            text = "Tip: open the panel that shows the numbers first, then use Read from screen. " +
                "Read numbers update by themselves whenever that panel is open."
        })

        fun collect() {
            g.name = name.text.toString().trim()
            parseGameNumber(cur.text.toString())?.let { if (it != g.current) { g.current = it; g.updatedAt = System.currentTimeMillis() } }
            parseGameNumber(rate.text.toString())?.let { g.perHour = it }
            parseGameNumber(target.text.toString())?.let { g.target = it }
        }

        val dlg = AlertDialog.Builder(this)
            .setTitle("Material goal")
            .setView(box)
            .setPositiveButton("Save") { _, _ ->
                collect()
                if (g.target <= 0) { toast("Set a goal amount"); return@setPositiveButton }
                g.updatedAt = if (g.updatedAt == 0L) System.currentTimeMillis() else g.updatedAt
                Goals.put(this, g)
                val eta = g.eta()
                toast(if (eta == null) "Saved. No per-hour rate yet, so no ETA."
                      else "Saved. Ready in about ${fmtDuration(eta - System.currentTimeMillis())}.")
                draft = null
            }
            .setNeutralButton(if (Goals.load(this).any { it.id == g.id }) "Delete" else "Cancel") { _, _ ->
                if (Goals.load(this).any { it.id == g.id }) { Goals.remove(this, g.id); toast("Goal deleted") }
                draft = null
            }
            .create()

        // Wire the "Read from screen" links (they close the dialog and start the picker).
        for (i in 0 until box.childCount) {
            val row = box.getChildAt(i) as? LinearLayout ?: continue
            for (j in 0 until row.childCount) {
                val v = row.getChildAt(j)
                val which = v.tag as? String ?: continue
                v.setOnClickListener {
                    collect()
                    pickField = which
                    dlg.dismiss()
                    web.evaluateJavascript(pickJs, null)
                }
            }
        }
        dlg.show()
    }

    private fun onPicked(path: String, text: String) {
        val g = draft ?: return
        val v = parseGameNumber(text)
        if (v == null) {
            toast("No number found there. Try tapping right on the number.")
        } else when (pickField) {
            "cur" -> { g.current = v; g.curPath = path; g.updatedAt = System.currentTimeMillis() }
            "rate" -> { g.perHour = v; g.ratePath = path }
        }
        goalDialog()
    }

    /** While this alt is open, quietly re-read any taught numbers that are on screen. */
    private val goalTick = object : Runnable {
        override fun run() {
            refreshGoals()
            ui.postDelayed(this, 15_000)
        }
    }

    private fun refreshGoals() {
        val mine = Goals.load(this).filter { it.slot == slot && (it.curPath.isNotBlank() || it.ratePath.isNotBlank()) }
        if (mine.isEmpty()) return
        val paths = mine.flatMap { listOf(it.curPath, it.ratePath) }.filter { it.isNotBlank() }.distinct()
        val arr = org.json.JSONArray(paths).toString()
        val js = "(function(p){return JSON.stringify(p.map(function(s){try{var e=document.querySelector(s);" +
            "return e?(e.innerText||e.textContent||''):null}catch(x){return null}}))})($arr)"
        web.evaluateJavascript(js) { res ->
            try {
                // evaluateJavascript returns a JSON-encoded string of our JSON string.
                val texts = org.json.JSONArray(org.json.JSONTokener(res).nextValue() as String)
                val byPath = paths.indices.associate { paths[it] to texts.optString(it, "") }
                for (g in mine) {
                    var changed = false
                    byPath[g.curPath]?.let { t -> parseGameNumber(t)?.let { if (it != g.current) { g.current = it; g.updatedAt = System.currentTimeMillis(); changed = true } } }
                    byPath[g.ratePath]?.let { t -> parseGameNumber(t)?.let { if (it != g.perHour) { g.perHour = it; changed = true } } }
                    if (changed) Goals.put(this, g)
                }
            } catch (_: Exception) {}
        }
    }

    // ---------- lifecycle / perf ----------

    override fun onResume() {
        super.onResume()
        cfg = Config.load(this)
        web.resumeTimers()
        web.onResume()
        syncIncoming()
        ui.removeCallbacks(goalTick)
        ui.postDelayed(goalTick, 5_000)
    }

    override fun onPause() {
        ui.removeCallbacks(goalTick)
        web.onPause()
        // Each alt is its own process, so this only freezes JS for THIS alt while it's hidden.
        if (cfg.throttle) web.pauseTimers()
        CookieManager.getInstance().flush()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    override fun onDestroy() {
        closePopup()
        web.destroy()
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            popup != null -> if (popup!!.canGoBack()) popup!!.goBack() else closePopup()
            web.canGoBack() -> web.goBack()
            else -> moveTaskToBack(true)   // keep the alt alive instead of closing it
        }
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}

fun fmtMin(m: Int): String = if (m % 60 == 0) "${m / 60}h" else if (m > 60) "${m / 60}h ${m % 60}m" else "${m}m"
