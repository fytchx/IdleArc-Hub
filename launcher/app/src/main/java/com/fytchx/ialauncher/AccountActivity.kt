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
    private var injectOnPageStart = false
    private var choiceBar: View? = null
    private var scanJs = ""
    private var watches: List<Watch> = emptyList()
    private var fileCb: ValueCallback<Array<Uri>?>? = null
    private val ui = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cfg = Config.load(this)
        Timers.ensureChannel(this)
        setTaskDescription(ActivityManager.TaskDescription(cfg.names[slot]))
        hookJs = assets.open("hook.js").bufferedReader().use { it.readText() }
        scanJs = assets.open("scan.js").bufferedReader().use { it.readText() }
        watches = Watches.load(this)

        root = FrameLayout(this)
        web = WebView(this)
        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        root.addView(makeHandle())
        setContentView(root)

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
        s.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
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
        fun onScan(json: String) { ui.post { this@AccountActivity.onScan(json) } }
    }

    /** Incoming live messages are heavier to forward, so only ask for them when something needs them. */
    private fun syncIncoming() {
        val on = learnStart > 0 ||
            cfg.rules.any { it.kind == "ws-in" || it.kind == "any" } ||
            watches.any { it.slot == slot && !it.done }
        web.evaluateJavascript("window.__ialIn=$on", null)
    }

    private fun handle(r: Req) {
        recent.addLast(r)
        while (recent.size > 800) recent.removeFirst()
        if (r.kind == "ws-in" && watches.any { it.slot == slot && !it.done }) {
            // Counting + the "ready" notification happen inside Watches; just refresh our cache.
            if (Watches.onMessage(this, slot, r.body)) watches = Watches.load(this)
        }
        for (rule in cfg.rules) {
            if (!rule.matches(r.kind, r.method, r.url, r.body)) continue
            val last = lastFire[rule.id] ?: 0L
            if (r.t - last < 30_000) continue          // ignore retries / double-sends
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
            text = "⇆"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            alpha = 0.7f
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(0xE62A2140.toInt()) }
            layoutParams = FrameLayout.LayoutParams(size, size, Gravity.TOP or Gravity.END).apply {
                setMargins(0, dp(44), dp(8), 0)
            }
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

    private fun showMenu() {
        val learning = learnStart > 0
        val items = arrayOf(
            "⇄  Switch account…",
            if (learning) "■ Finish learning (pick the action)" else "＋ Learn a timer…",
            "Start a timer now…",
            "⌁ Watch an upgrade (notify when ready)…",
            "Reload game",
            "Back to launcher",
        )
        AlertDialog.Builder(this)
            .setTitle(cfg.names[slot])
            .setItems(items) { _, which ->
                when (which) {
                    0 -> switchMenu()
                    1 -> if (learning) finishLearning() else beginLearning()
                    2 -> manualStart()
                    3 -> watchIntro()
                    4 -> web.reload()
                    5 -> startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            .show()
    }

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

    // ---------- learn / manual ----------

    private fun beginLearning() {
        AlertDialog.Builder(this)
            .setTitle("Learn a timer")
            .setMessage("Press Start, then do the thing in the game (attack a boss, start a dungeon, open a chest). " +
                "Then open this menu and choose Finish. It also finishes on its own after 25 seconds.")
            .setPositiveButton("Start") { _, _ ->
                learnStart = System.currentTimeMillis()
                syncIncoming()
                toast("Recording… do it now")
                ui.postDelayed({ if (learnStart > 0) finishLearning() }, 25_000)
            }
            .setNegativeButton("Cancel", null)
            .show()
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
        val dlg = AlertDialog.Builder(this)
            .setTitle("Which one was the action?")
            .setItems(labels) { _, i -> editRule(fromReq(list[i]), isNew = true) }
            .setNegativeButton("Cancel", null)
        if (!showAssets && hiddenAssets > 0) {
            dlg.setNeutralButton("Show $hiddenAssets images/files") { _, _ -> finishLearning(true, start) }
        }
        dlg.show()
    }

    private fun fromReq(r: Req): Rule {
        val path = Uri.parse(r.url).path ?: r.url
        return if (r.kind.startsWith("ws")) {
            val words = listOf("boss", "dungeon", "raid", "chest", "guildstone", "guild_stone", "loot", "reward")
            val hit = words.firstOrNull { r.body.contains(it, true) }
            Rule(name = hit?.replaceFirstChar { it.uppercase() } ?: "Timer",
                kind = r.kind, method = "", urlContains = "", bodyContains = hit ?: r.body.take(40))
        } else {
            Rule(name = "Timer", kind = "any", method = r.method, urlContains = path, bodyContains = "")
        }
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
                toast("Saved. Works on all alts.")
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
                    toast("${r.name}: timer started")
                }
            }
            .show()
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
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(10), dp(10))
            background = GradientDrawable().apply { cornerRadius = dp(16).toFloat(); setColor(0xF2241D33.toInt()) }
            elevation = dp(10).toFloat()
        }
        bar.addView(TextView(this).apply {
            text = "${rule.name} cooldown?"; setTextColor(Color.WHITE); textSize = 14f
        }, LinearLayout.LayoutParams(0, -2, 1f))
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

    // ---------- upgrade watcher (scan the Forge) ----------

    private fun watchIntro() {
        AlertDialog.Builder(this)
            .setTitle("Watch an upgrade")
            .setMessage("Open The Forge for the item you want to upgrade — the screen that lists the materials " +
                "with their have / need. Then tap Scan.\n\n" +
                "The launcher reads the whole list, watches the materials you're short on, and alerts you the " +
                "moment the last one fills — i.e. the item can be upgraded. It only reads the screen; it never plays for you.")
            .setPositiveButton("Scan the Forge") { _, _ -> web.evaluateJavascript(scanJs, null) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private data class Mat(val name: String, val have: Int, val need: Int) {
        val short get() = need > have
        fun label() = "$name — $have / $need" + if (short) "  (need ${need - have})" else "  ✓"
    }

    private fun onScan(json: String) {
        val o = org.json.JSONObject(json)
        var item = o.optString("item").ifBlank { "Gear" }
        val arr = o.optJSONArray("rows") ?: org.json.JSONArray()
        val mats = ArrayList<Mat>()
        for (i in 0 until arr.length()) {
            val r = arr.getJSONObject(i)
            val have = parseGameNumber(r.optString("have")) ?: continue
            val need = parseGameNumber(r.optString("need")) ?: continue
            mats.add(Mat(r.optString("name").trim(), have, need))
        }
        if (mats.isEmpty()) {
            AlertDialog.Builder(this).setTitle("No materials found")
                .setMessage("Open The Forge on the material list (the rows showing have / need), then Scan again.")
                .setPositiveButton("OK", null).show()
            return
        }
        // Pre-check the ones you're short on; let the user adjust.
        val labels = mats.map { it.label() }.toTypedArray<CharSequence>()
        val checked = BooleanArray(mats.size) { mats[it].short }
        AlertDialog.Builder(this)
            .setTitle("$item — watch which?")
            .setMultiChoiceItems(labels, checked) { _, i, on -> checked[i] = on }
            .setPositiveButton("Watch selected") { _, _ ->
                val chosen = mats.filterIndexed { i, _ -> checked[i] }
                if (chosen.isEmpty()) { toast("Nothing selected"); return@setPositiveButton }
                val group = java.util.UUID.randomUUID().toString().take(8)
                for (mt in chosen) {
                    Watches.put(this, Watch(
                        slot = slot, item = item, material = mt.name, match = normalize(mt.name),
                        have = mt.have, need = mt.need, group = group,
                    ))
                }
                watches = Watches.load(this)
                syncIncoming()
                val short = chosen.count { it.short }
                toast(if (short == 0) "Watching $item (already looks ready)"
                      else "Watching $item — $short material${if (short > 1) "s" else ""} to fill")
            }
            .setNeutralButton("Rename item") { _, _ -> renameThenScan(item, mats, checked) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun renameThenScan(item: String, mats: List<Mat>, checked: BooleanArray) {
        val e = EditText(this).apply { setText(item) }
        AlertDialog.Builder(this).setTitle("Item name (for the alert)")
            .setView(LinearLayout(this).apply { setPadding(dp(20), dp(8), dp(20), 0); addView(e, LinearLayout.LayoutParams(-1, -2)) })
            .setPositiveButton("OK") { _, _ ->
                val name = e.text.toString().trim().ifBlank { "Gear" }
                val group = java.util.UUID.randomUUID().toString().take(8)
                mats.forEachIndexed { i, mt ->
                    if (checked[i]) Watches.put(this, Watch(
                        slot = slot, item = name, material = mt.name, match = normalize(mt.name),
                        have = mt.have, need = mt.need, group = group,
                    ))
                }
                watches = Watches.load(this)
                syncIncoming()
                toast("Watching $name")
            }
            .setNegativeButton("Cancel", null).show()
    }

    // ---------- lifecycle / perf ----------

    override fun onResume() {
        super.onResume()
        cfg = Config.load(this)
        watches = Watches.load(this)
        web.resumeTimers()
        web.onResume()
        syncIncoming()
    }

    override fun onPause() {
        web.onPause()
        if (cfg.throttle) web.pauseTimers()   // own process, so only this hidden alt is frozen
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
            else -> moveTaskToBack(true)
        }
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
