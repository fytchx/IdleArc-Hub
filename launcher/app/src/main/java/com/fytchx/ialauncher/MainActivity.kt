package com.fytchx.ialauncher

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.Icon
import android.graphics.drawable.RippleDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val ui = Handler(Looper.getMainLooper())
    private val statusViews = arrayOfNulls<TextView>(SLOTS)
    private lateinit var content: LinearLayout
    private var cfg = Config()

    private val bgTop = 0xFF191230.toInt()
    private val bgBot = 0xFF0E0B18.toInt()
    private val card = 0xFF241D38.toInt()
    private val cardTop = 0xFF2A2142.toInt()
    private val chip = 0xFF322A4E.toInt()
    private val accent = 0xFFB9A3FF.toInt()
    private val crystal = 0xFF8B6FFF.toInt()
    private val good = 0xFF7BE0A4.toInt()
    private val warn = 0xFFFFD79A.toInt()
    private val rec = 0xFFFF6B6B.toInt()
    private val muted = 0xFFB1A9C9.toInt()

    private val tick = object : Runnable {
        override fun run() { refreshStatus(); ui.postDelayed(this, 1000) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bgTop; window.navigationBarColor = bgBot
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(20), dp(16), dp(40))
        }
        val scroll = ScrollView(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(bgTop, bgBot))
            isVerticalScrollBarEnabled = false
            addView(content)
        }
        setContentView(scroll)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onRequestPermissionsResult(rc: Int, p: Array<out String>, r: IntArray) {
        super.onRequestPermissionsResult(rc, p, r); build()
    }

    override fun onResume() {
        super.onResume()
        cfg = Config.load(this); build(); publishShortcuts(); ui.post(tick)
        if (cfg.gameUrl.isBlank()) editUrl()
    }

    override fun onPause() { ui.removeCallbacks(tick); super.onPause() }

    // ---------- UI ----------

    private fun build() {
        content.removeAllViews()
        content.addView(header())

        notifState()?.let { content.addView(it) }

        content.addView(section("ACCOUNTS"))
        for (slot in 0 until SLOTS) content.addView(accountCard(slot))

        content.addView(section("TIMERS"))
        if (cfg.rules.isEmpty())
            content.addView(hint("No timers yet. Open an alt, tap ⇆ → Learn a timer, then do the action (boss, dungeon)."))
        for (r in cfg.rules) content.addView(timerCard(r))

        content.addView(section("BUG HUNTING"))
        content.addView(bugCard())

        content.addView(section("PERFORMANCE"))
        content.addView(perfCard())

        content.addView(section("SETTINGS"))
        content.addView(settingsCard())
    }

    private fun header(): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(2), 0, 0, dp(6))
        addView(ImageView(this@MainActivity).apply { setImageResource(R.drawable.ic_fg) },
            LinearLayout.LayoutParams(dp(40), dp(40)))
        addView(LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0)
            addView(text("IdleArc Launcher", 23f, bold = true))
            addView(text("Alts, timers and alerts, tuned to run light.", 12.5f, color = muted))
        })
    }

    private fun notifState(): View? {
        val granted = Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        val exactOk = Build.VERSION.SDK_INT < 31 || getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
        if (granted && exactOk) {
            // Quietly fine: a slim bar instead of a whole card.
            val c = cardBox()
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(text("Notifications on", 14f, bold = true), LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(ghost("Send test") { Timers.notifyTest(this); toast("Sent, look at the top of your screen") })
            c.addView(row)
            return c
        }
        val c = cardBox()
        c.addView(text("Notifications", 15f, bold = true))
        if (!granted) {
            c.addView(text("Off. Turn them on so timers can alert you.", 13f, color = rec).also { pad(it, t = 2) })
            c.addView(buttons(b("Allow notifications") {
                if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
                else startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
            }))
        } else {
            c.addView(text("On, but exact alarms are off, so timers may be a few minutes late.", 13f, color = warn).also { pad(it, t = 2) })
            c.addView(buttons(
                b("Send test") { Timers.notifyTest(this); toast("Sent") },
                b("Fix exact alarms") { startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName"))) },
            ))
        }
        return c
    }

    private fun accountCard(slot: Int): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = cardBg()
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) }
        }
        root.addView(View(this).apply {
            background = GradientDrawable().apply { cornerRadius = dp(3).toFloat(); setColor(cfg.colors[slot]) }
        }, LinearLayout.LayoutParams(dp(4), -1).apply { setMargins(dp(10), dp(12), 0, dp(12)) })

        val c = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(12), dp(14), dp(12)) }
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(text(cfg.names[slot], 17f, bold = true))
        if (TrafficLog.enabled(this, slot)) {
            head.addView(dot(rec).also { (it.layoutParams as LinearLayout.LayoutParams).leftMargin = dp(8) })
            head.addView(text("REC", 10f, bold = true, color = rec).also { it.setPadding(dp(4), 0, 0, 0) })
        }
        c.addView(head)
        val st = text("", 13f, color = muted); statusViews[slot] = st
        c.addView(st.also { pad(it, t = 3) })
        c.addView(buttons(
            b("Open") { startActivity(Intent(this, accountClass(slot)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
            b("Rename") { rename(slot) },
            b("Colour") { pickColor(slot) },
            b("Home icon") { pinShortcut(slot) },
        ))
        root.addView(c, LinearLayout.LayoutParams(0, -2, 1f))
        return root
    }

    private fun timerCard(r: Rule): View {
        val c = cardBox()
        c.alpha = if (r.enabled) 1f else 0.55f
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(text("${r.name} · ${r.cooldownLabel()}", 15f, bold = true).also { it.layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        head.addView(Switch(this).apply {
            isChecked = r.enabled
            setOnCheckedChangeListener { _, on ->
                r.enabled = on; cfg.save(this@MainActivity)
                if (!on) for (s in 0 until SLOTS) Timers.stop(this@MainActivity, s, r.id)
                build()
            }
        })
        c.addView(head)
        c.addView(text(listOf(r.kind, r.method, r.urlContains, r.bodyContains).filter { it.isNotBlank() }.joinToString("  ·  "),
            12f, color = muted).also { pad(it, t = 1) })
        c.addView(buttons(
            b("Edit") { editRule(r) },
            b("Delete") {
                AlertDialog.Builder(this).setMessage("Delete timer \"${r.name}\"?")
                    .setPositiveButton("Delete") { _, _ ->
                        for (s in 0 until SLOTS) Timers.stop(this, s, r.id)
                        cfg.rules.remove(r); cfg.save(this); build()
                    }.setNegativeButton("Cancel", null).show()
            },
        ))
        return c
    }

    private fun editRule(r: Rule) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun field(label: String, value: String): EditText {
            box.addView(text(label, 13f, color = muted).also { pad(it, t = 6) })
            val e = EditText(this).apply { setText(value) }
            box.addView(e); return e
        }
        val name = field("Name", r.name)
        val mins = field("Countdown minutes (one, or several like 30, 120, 480)", r.cooldownText())
        val body = field("Message contains", r.bodyContains)
        val url = field("URL contains", r.urlContains)
        AlertDialog.Builder(this).setTitle("Edit timer").setView(box)
            .setPositiveButton("Save") { _, _ ->
                r.name = name.text.toString().ifBlank { "Timer" }
                r.setCooldowns(mins.text.toString())
                r.bodyContains = body.text.toString().trim()
                r.urlContains = url.text.toString().trim()
                cfg.save(this); build()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun bugCard(): View {
        val c = cardBox()
        val recording = (0 until SLOTS).filter { TrafficLog.enabled(this, it) }
        val total = (0 until SLOTS).sumOf { TrafficLog.bytes(this, it) }
        c.addView(text(
            if (recording.isEmpty()) "Not recording. In an alt: ⇆ → Record traffic."
            else "Recording: ${recording.joinToString(", ") { cfg.names[it] }}",
            13f, color = if (recording.isEmpty()) muted else good))
        c.addView(text("${TrafficLog.sizeLabel(total)} captured (sent + full server responses, images skipped). " +
            "Share packs it as a zip. Passive; nothing is modified.", 12f, color = muted).also { pad(it, t = 2) })
        c.addView(buttons(
            b("Share log") { TrafficLog.share(this, cfg.names) },
            b("Clear log") {
                AlertDialog.Builder(this).setMessage("Delete all captured traffic?")
                    .setPositiveButton("Delete") { _, _ -> (0 until SLOTS).forEach { TrafficLog.clear(this, it) }; build() }
                    .setNegativeButton("Cancel", null).show()
            },
        ))
        return c
    }

    private fun perfCard(): View {
        val c = cardBox()
        c.addView(Switch(this).apply {
            text = "Performance mode (run the game lighter)"; setTextColor(Color.WHITE)
            isChecked = cfg.perfOn
            setOnCheckedChangeListener { _, on -> cfg.perfOn = on; cfg.save(this@MainActivity); build() }
        })
        if (cfg.perfOn) {
            c.addView(slider("Frame cap", cfg.fpsCap, 5, 60, "fps") { cfg.fpsCap = it; cfg.save(this) })
            c.addView(slider("Render resolution", cfg.renderScale, 30, 100, "%") { cfg.renderScale = it; cfg.save(this) })
            c.addView(text("Lower is lighter and more responsive while multitasking, but choppier and softer. " +
                "Applies when an alt reloads (reopen it or ⇆ → Reload game).", 12f, color = muted).also { pad(it, t = 8) })
        }
        c.addView(Switch(this).apply {
            text = "Cache game files (faster re-opens)"; setTextColor(Color.WHITE)
            isChecked = cfg.assetCache
            setOnCheckedChangeListener { _, on -> cfg.assetCache = on; cfg.save(this@MainActivity); build() }
            pad(this, t = 10)
        })
        if (cfg.assetCache) {
            val sz = AssetCache.size(this)
            c.addView(text("${TrafficLog.sizeLabel(sz)} cached. The engine and art download once and are shared by all alts.",
                12f, color = muted).also { pad(it, t = 2) })
            c.addView(buttons(b("Clear game cache") { AssetCache.clear(this); build(); toast("Cleared") }))
        }
        return c
    }

    private fun settingsCard(): View {
        val set = cardBox()
        set.addView(text("Game URL", 13f, color = muted))
        set.addView(text(cfg.gameUrl.ifBlank { "not set" }, 14f))
        set.addView(buttons(b("Change URL") { editUrl() }))
        set.addView(text("Remind every ${cfg.nagMin} min until you act (max ${cfg.maxNags}×)", 13f).also { pad(it, t = 12) })
        set.addView(buttons(b("Change") { editNag() }))
        set.addView(Switch(this).apply {
            text = "Freeze alts in the background (saves battery)"; setTextColor(Color.WHITE)
            isChecked = cfg.throttle
            setOnCheckedChangeListener { _, on -> cfg.throttle = on; cfg.save(this@MainActivity) }
            pad(this, t = 8)
        })
        set.addView(Switch(this).apply {
            text = "Might readout at top of screen (expected damage)"; setTextColor(Color.WHITE)
            isChecked = cfg.mightBar
            setOnCheckedChangeListener { _, on -> cfg.mightBar = on; cfg.save(this@MainActivity) }
            pad(this, t = 8)
        })
        set.addView(Switch(this).apply {
            text = "Swap result card on equip (exact before/after)"; setTextColor(Color.WHITE)
            isChecked = cfg.gearCompare
            setOnCheckedChangeListener { _, on -> cfg.gearCompare = on; cfg.save(this@MainActivity) }
            pad(this, t = 8)
        })
        return set
    }

    private fun refreshStatus() {
        val now = System.currentTimeMillis()
        for (slot in 0 until SLOTS) {
            val v = statusViews[slot] ?: continue
            val timers = Store.loadTimers(this, slot)
            if (timers.isEmpty()) { v.text = "No timers running"; continue }
            v.text = timers.entries.joinToString("\n") { (id, t) ->
                val name = cfg.rules.firstOrNull { it.id == id }?.name ?: "Timer"
                val left = t.readyAt - now
                if (left <= 0) "$name: READY" else "$name: ${hms(left)}"
            }
        }
    }

    // ---------- dialogs ----------

    private fun editUrl() {
        val e = EditText(this).apply { setText(cfg.gameUrl.ifBlank { "https://" }); inputType = InputType.TYPE_TEXT_VARIATION_URI }
        AlertDialog.Builder(this).setTitle("IdleArc web address").setView(wrap(e))
            .setPositiveButton("Save") { _, _ ->
                var u = e.text.toString().trim(); if (u.isNotBlank() && !u.startsWith("http")) u = "https://$u"
                cfg.gameUrl = u; cfg.save(this); build()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun editNag() {
        val e = EditText(this).apply { setText(cfg.nagMin.toString()); inputType = InputType.TYPE_CLASS_NUMBER }
        AlertDialog.Builder(this).setTitle("Reminder interval (minutes, 0 = once)").setView(wrap(e))
            .setPositiveButton("Save") { _, _ -> cfg.nagMin = e.text.toString().toIntOrNull()?.coerceIn(0, 600) ?: 15; cfg.save(this); build() }
            .setNegativeButton("Cancel", null).show()
    }

    private fun rename(slot: Int) {
        val e = EditText(this).apply { setText(cfg.names[slot]) }
        AlertDialog.Builder(this).setTitle("Rename").setView(wrap(e))
            .setPositiveButton("Save") { _, _ ->
                cfg.names[slot] = e.text.toString().ifBlank { "Alt ${slot + 1}" }; cfg.save(this); build(); publishShortcuts()
            }.setNegativeButton("Cancel", null).show()
    }

    private val swatches = listOf(
        0xFF8B6FFF, 0xFF53B7FF, 0xFF57D9A3, 0xFFFFC75A, 0xFFFF7A6B,
        0xFFFF6FB5, 0xFF9AE05A, 0xFF4ED6D6, 0xFFB4A0FF, 0xFFE0E0E0,
    ).map { it.toInt() }

    private fun pickColor(slot: Int) {
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(10), dp(16), dp(4)) }
        var row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        grid.addView(row)
        val dlgRef = arrayOfNulls<AlertDialog>(1)
        swatches.forEachIndexed { i, col ->
            if (i % 5 == 0 && i != 0) { row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }; grid.addView(row) }
            row.addView(View(this).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL; setColor(col)
                    if (col == cfg.colors[slot]) setStroke(dp(3), Color.WHITE)
                }
                setOnClickListener {
                    cfg.colors[slot] = col; cfg.save(this@MainActivity); build(); publishShortcuts()
                    toast("Colour set. Tap Home icon to place it."); dlgRef[0]?.dismiss()
                }
            }, LinearLayout.LayoutParams(dp(44), dp(44)).apply { setMargins(dp(6), dp(6), dp(6), dp(6)) })
        }
        dlgRef[0] = AlertDialog.Builder(this).setTitle("${cfg.names[slot]} colour").setView(grid).setNegativeButton("Close", null).create()
        dlgRef[0]!!.show()
    }

    // ---------- shortcuts ----------

    private fun altIconBitmap(slot: Int): Bitmap {
        val sz = 192
        val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = cfg.colors[slot]
        cv.drawRoundRect(RectF(8f, 8f, (sz - 8).toFloat(), (sz - 8).toFloat()), 44f, 44f, p)
        p.color = 0x33000000
        cv.drawRoundRect(RectF(8f, 8f, (sz - 8).toFloat(), (sz - 8).toFloat()), 44f, 44f,
            Paint(p).apply { style = Paint.Style.STROKE; strokeWidth = 4f })
        p.color = Color.WHITE; p.textAlign = Paint.Align.CENTER; p.textSize = 104f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val fm = p.fontMetrics
        cv.drawText((slot + 1).toString(), sz / 2f, sz / 2f - (fm.ascent + fm.descent) / 2f, p)
        return bmp
    }

    private fun shortcut(slot: Int): ShortcutInfo =
        ShortcutInfo.Builder(this, "acct$slot")
            .setShortLabel(cfg.names[slot])
            .setLongLabel("IdleArc · ${cfg.names[slot]}")
            .setIcon(Icon.createWithBitmap(altIconBitmap(slot)))
            .setIntent(Intent(this, accountClass(slot)).setAction(Intent.ACTION_VIEW))
            .build()

    private fun publishShortcuts() {
        try {
            val sm = getSystemService(ShortcutManager::class.java)
            val list = (0 until SLOTS).map { shortcut(it) }
            sm.dynamicShortcuts = list; sm.updateShortcuts(list)
        } catch (_: Exception) {}
    }

    private fun pinShortcut(slot: Int) {
        val sm = getSystemService(ShortcutManager::class.java)
        if (sm.isRequestPinShortcutSupported) sm.requestPinShortcut(shortcut(slot), null)
        else toast("Long-press the app icon to add shortcuts.")
    }

    // ---------- view helpers ----------

    private fun text(s: String, size: Float, bold: Boolean = false, color: Int = Color.WHITE) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun section(s: String) = text(s, 12f, bold = true, color = accent).apply { letterSpacing = 0.14f; setPadding(dp(4), dp(24), 0, dp(4)) }
    private fun hint(s: String) = text(s, 13f, color = muted).apply { setPadding(dp(4), 0, dp(4), 0) }
    private fun dot(color: Int) = View(this).apply {
        background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }
        layoutParams = LinearLayout.LayoutParams(dp(9), dp(9))
    }

    private fun slider(label: String, value: Int, min: Int, max: Int, unit: String, onChange: (Int) -> Unit): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(10), 0, 0) }
        val lbl = text("$label: $value $unit", 13f)
        box.addView(lbl)
        box.addView(SeekBar(this).apply {
            this.max = max - min; progress = (value - min).coerceIn(0, max - min)
            progressTintList = ColorStateList.valueOf(accent); thumbTintList = ColorStateList.valueOf(accent)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) { lbl.text = "$label: ${p + min} $unit" }
                override fun onStartTrackingTouch(sb: SeekBar) {}
                override fun onStopTrackingTouch(sb: SeekBar) { onChange(sb.progress + min) }
            })
        })
        return box
    }

    private fun cardBg() = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(cardTop, card)).apply {
        cornerRadius = dp(18).toFloat(); setStroke(dp(1), 0x1AFFFFFF)
    }

    private fun cardBox() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(14), dp(16), dp(13))
        background = cardBg(); elevation = dp(2).toFloat()
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(10) }
    }

    private fun b(label: String, fn: () -> Unit): Pair<String, () -> Unit> = label to fn

    private fun ripple(base: Int, radius: Float): RippleDrawable {
        val content = GradientDrawable().apply { cornerRadius = radius; setColor(base) }
        val mask = GradientDrawable().apply { cornerRadius = radius; setColor(Color.WHITE) }
        return RippleDrawable(ColorStateList.valueOf(0x55FFFFFF), content, mask)
    }

    private fun ghost(label: String, fn: () -> Unit) = Button(this).apply {
        text = label; isAllCaps = false; textSize = 13f; setTextColor(accent)
        background = ripple(chip, dp(11).toFloat()); stateListAnimator = null
        setPadding(dp(14), dp(4), dp(14), dp(4)); minWidth = 0; minimumWidth = 0; minHeight = dp(40); minimumHeight = dp(40)
        setOnClickListener { fn() }
    }

    private fun buttons(vararg bs: Pair<String, () -> Unit>) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.START
        setPadding(0, dp(10), 0, 0)
        for ((i, pair) in bs.withIndex()) {
            addView(Button(this@MainActivity).apply {
                text = pair.first; isAllCaps = false; textSize = 13f
                setTextColor(if (i == 0) Color.BLACK else accent)
                background = ripple(if (i == 0) accent else chip, dp(11).toFloat())
                stateListAnimator = null
                setPadding(dp(16), dp(4), dp(16), dp(4)); minWidth = 0; minimumWidth = 0; minHeight = dp(40); minimumHeight = dp(40)
                setOnClickListener { pair.second() }
            }, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8); topMargin = dp(4) })
        }
    }

    private fun wrap(v: View) = LinearLayout(this).apply { setPadding(dp(20), dp(8), dp(20), 0); addView(v, LinearLayout.LayoutParams(-1, -2)) }
    private fun pad(v: View, t: Int = 0, b: Int = 0) { v.setPadding(v.paddingLeft, dp(t), v.paddingRight, dp(b)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun hms(ms: Long): String { val s = ms / 1000; return "ready in %d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60) }
}
