package com.fytchx.ialauncher

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.Icon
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
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val ui = Handler(Looper.getMainLooper())
    private val statusViews = arrayOfNulls<TextView>(SLOTS)
    private lateinit var content: LinearLayout
    private var goalsBox: LinearLayout? = null
    private var goalTicks = 0
    private var cfg = Config()

    private val bg = 0xFF16121F.toInt()
    private val card = 0xFF241D33.toInt()
    private val accent = 0xFFB48CFF.toInt()

    private val tick = object : Runnable {
        override fun run() {
            refreshStatus()
            if (++goalTicks % 30 == 0) refreshGoals()
            ui.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(20), dp(16), dp(32))
        }
        setContentView(ScrollView(this).apply { setBackgroundColor(bg); addView(content) })

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        cfg = Config.load(this)
        build()
        publishShortcuts()
        ui.post(tick)
        if (cfg.gameUrl.isBlank()) editUrl()
    }

    override fun onPause() {
        ui.removeCallbacks(tick)
        super.onPause()
    }

    // ---------- UI ----------

    private fun build() {
        content.removeAllViews()
        content.addView(text("IdleArc Launcher", 24f, bold = true))
        content.addView(text("Alts in their own isolated sessions, with timers.", 13f, alpha = 0.6f).also { pad(it, b = 12) })

        if (Build.VERSION.SDK_INT >= 31 && !getSystemService(AlarmManager::class.java).canScheduleExactAlarms()) {
            content.addView(warn("Exact alarms are off, so timers may run a few minutes late. Tap to allow.") {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            })
        }

        for (slot in 0 until SLOTS) content.addView(accountCard(slot))

        content.addView(text("Timers", 18f, bold = true).also { pad(it, t = 20, b = 4) })
        if (cfg.rules.isEmpty()) {
            content.addView(text("None yet. Open an alt, tap ☰ → Learn a timer, then attack a boss or start a dungeon. " +
                "For dungeons, enter the countdown as 30, 120, 480 and you'll pick one each time.", 13f, alpha = 0.6f))
        }
        for (r in cfg.rules) {
            val row = cardBox()
            row.addView(text("${r.name} · ${r.cooldownLabel()}", 15f, bold = true))
            row.addView(text(listOf(r.kind, r.method, r.urlContains, r.bodyContains).filter { it.isNotBlank() }.joinToString("  ·  "), 12f, alpha = 0.6f))
            row.addView(buttons(
                b("Delete") {
                    AlertDialog.Builder(this).setMessage("Delete timer \"${r.name}\"?")
                        .setPositiveButton("Delete") { _, _ ->
                            for (s in 0 until SLOTS) Timers.stop(this, s, r.id)
                            cfg.rules.remove(r); cfg.save(this); build()
                        }.setNegativeButton("Cancel", null).show()
                },
            ))
            content.addView(row)
        }

        content.addView(text("Material goals", 18f, bold = true).also { pad(it, t = 20, b = 4) })
        goalsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(goalsBox)
        content.addView(buttons(b("+ Goal for main account (type numbers in)") { editMainGoal(Goal(slot = MAIN_SLOT)) }))
        refreshGoals()

        content.addView(text("Bug hunting", 18f, bold = true).also { pad(it, t = 20, b = 4) })
        val log = cardBox()
        val recording = (0 until SLOTS).filter { TrafficLog.enabled(this, it) }
        val counts = (0 until SLOTS).map { TrafficLog.count(this, it) }
        val totalLogged = counts.sum()
        log.addView(text(
            if (recording.isEmpty()) "Not recording. Turn it on inside an alt (☰ → Record traffic)."
            else "Recording: ${recording.joinToString(", ") { cfg.names[it] }}",
            13f, alpha = 0.85f))
        log.addView(text("$totalLogged entries captured. Passive only — nothing is sent or changed.", 12f, alpha = 0.55f).also { pad(it, t = 2) })
        log.addView(buttons(
            b("Share log") {
                val intent = TrafficLog.export(this, cfg.names)
                if (intent == null) toast("Nothing logged yet")
                else startActivity(Intent.createChooser(intent, "Share traffic log"))
            },
            b("Clear log") {
                AlertDialog.Builder(this).setMessage("Delete all captured traffic?")
                    .setPositiveButton("Delete") { _, _ -> (0 until SLOTS).forEach { TrafficLog.clear(this, it) }; build() }
                    .setNegativeButton("Cancel", null).show()
            },
        ))
        content.addView(log)

        content.addView(text("Settings", 18f, bold = true).also { pad(it, t = 20, b = 4) })
        val set = cardBox()
        set.addView(text("Game URL", 13f, alpha = 0.6f))
        set.addView(text(cfg.gameUrl.ifBlank { "not set" }, 14f))
        set.addView(buttons(b("Change URL") { editUrl() }))
        set.addView(text("Remind again every ${cfg.nagMin} min until you start it (max ${cfg.maxNags}×)", 13f, alpha = 0.8f).also { pad(it, t = 10) })
        set.addView(buttons(b("Change") { editNag() }))
        set.addView(Switch(this).apply {
            text = "Freeze alts while they're in the background (saves battery/CPU)"
            setTextColor(Color.WHITE)
            isChecked = cfg.throttle
            setOnCheckedChangeListener { _, on -> cfg.throttle = on; cfg.save(this@MainActivity) }
            pad(this, t = 10)
        })
        content.addView(set)
    }

    private fun accountCard(slot: Int): View {
        val c = cardBox()
        c.addView(text(cfg.names[slot], 17f, bold = true))
        val st = text("", 13f, alpha = 0.8f)
        statusViews[slot] = st
        c.addView(st)
        c.addView(buttons(
            b("Open") { startActivity(Intent(this, accountClass(slot)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
            b("Rename") { rename(slot) },
            b("Home icon") { pinShortcut(slot) },
            b("Clear timers") {
                Store.loadTimers(this, slot).keys.toList().forEach { Timers.stop(this, slot, it) }
                refreshStatus()
            },
        ))
        return c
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
                if (left <= 0) "$name: READY" else "$name: ready in ${hms(left)}"
            }
        }
    }

    private fun refreshGoals() {
        val box = goalsBox ?: return
        box.removeAllViews()
        val goals = Goals.load(this)
        if (goals.isEmpty()) {
            box.addView(text("None yet. In an alt: ☰ → Material goal, open the game's materials panel, " +
                "and use Read from screen for \"have now\" and \"per hour\".", 13f, alpha = 0.6f))
            return
        }
        val now = System.currentTimeMillis()
        for (g in goals.sortedBy { it.eta() ?: Long.MAX_VALUE }) {
            val who = if (g.slot in 0 until SLOTS) cfg.names[g.slot] else "Main"
            val c = cardBox()
            c.addView(text("$who · ${g.name.ifBlank { "Material" }}", 15f, bold = true))
            val eta = g.eta()
            val line = when {
                g.estimateNow(now) >= g.target -> "~${fmtNum(g.target)} reached (estimated). Go check."
                eta == null -> "${fmtNum(g.current)} / ${fmtNum(g.target)} · no per-hour rate"
                else -> "~${fmtNum(g.estimateNow(now))} / ${fmtNum(g.target)} at ${fmtNum(g.perHour)}/h · ready in ${fmtDuration(eta - now)}"
            }
            c.addView(text(line, 13f, alpha = 0.85f))
            c.addView(text("Last reading ${fmtDuration(now - g.updatedAt)} ago" +
                if (g.curPath.isNotBlank()) " · auto-reads in ${who}" else "", 11f, alpha = 0.5f))
            c.addView(buttons(
                b("Update numbers") { editMainGoal(g) },
                b("Delete") { Goals.remove(this, g.id); refreshGoals() },
            ))
            box.addView(c)
        }
    }

    /** Type-in goal editor (works for the main account, or to correct an alt's numbers). */
    private fun editMainGoal(g: Goal) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun field(label: String, v: String): EditText {
            box.addView(TextView(this).apply { text = label; alpha = 0.7f; setPadding(0, dp(6), 0, 0) })
            return EditText(this).apply { setText(v) }.also { box.addView(it) }
        }
        val name = field("Material", g.name)
        val cur = field("You have now (e.g. 3.8K)", if (g.current > 0) fmtNum(g.current) else "")
        val rate = field("Gaining per hour", if (g.perHour > 0) fmtNum(g.perHour) else "")
        val target = field("Goal amount", if (g.target > 0) fmtNum(g.target) else "")
        AlertDialog.Builder(this)
            .setTitle(if (g.slot == MAIN_SLOT) "Main account goal" else "Update goal")
            .setView(box)
            .setPositiveButton("Save") { _, _ ->
                g.name = name.text.toString().trim()
                parseGameNumber(cur.text.toString())?.let { g.current = it; g.updatedAt = System.currentTimeMillis() }
                parseGameNumber(rate.text.toString())?.let { g.perHour = it }
                parseGameNumber(target.text.toString())?.let { g.target = it }
                if (g.target > 0) Goals.put(this, g)
                refreshGoals()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------- dialogs ----------

    private fun editUrl() {
        val e = EditText(this).apply {
            setText(cfg.gameUrl.ifBlank { "https://" })
            inputType = InputType.TYPE_TEXT_VARIATION_URI
        }
        AlertDialog.Builder(this)
            .setTitle("IdleArc web address")
            .setMessage("The URL you use to play IdleArc in a browser.")
            .setView(wrap(e))
            .setPositiveButton("Save") { _, _ ->
                var u = e.text.toString().trim()
                if (u.isNotBlank() && !u.startsWith("http")) u = "https://$u"
                cfg.gameUrl = u; cfg.save(this); build()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun editNag() {
        val e = EditText(this).apply { setText(cfg.nagMin.toString()); inputType = InputType.TYPE_CLASS_NUMBER }
        AlertDialog.Builder(this)
            .setTitle("Reminder interval (minutes, 0 = only once)")
            .setView(wrap(e))
            .setPositiveButton("Save") { _, _ ->
                cfg.nagMin = e.text.toString().toIntOrNull()?.coerceIn(0, 600) ?: 30
                cfg.save(this); build()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun rename(slot: Int) {
        val e = EditText(this).apply { setText(cfg.names[slot]) }
        AlertDialog.Builder(this)
            .setTitle("Rename")
            .setView(wrap(e))
            .setPositiveButton("Save") { _, _ ->
                cfg.names[slot] = e.text.toString().ifBlank { "Alt ${slot + 1}" }
                cfg.save(this); build(); publishShortcuts()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------- shortcuts ----------

    private fun shortcut(slot: Int): ShortcutInfo =
        ShortcutInfo.Builder(this, "acct$slot")
            .setShortLabel(cfg.names[slot])
            .setLongLabel("IdleArc · ${cfg.names[slot]}")
            .setIcon(Icon.createWithResource(this, R.mipmap.ic_launcher))
            .setIntent(Intent(this, accountClass(slot)).setAction(Intent.ACTION_VIEW))
            .build()

    private fun publishShortcuts() {
        try {
            val sm = getSystemService(ShortcutManager::class.java)
            val list = (0 until SLOTS).map { shortcut(it) }
            sm.dynamicShortcuts = list
            sm.updateShortcuts(list)
        } catch (_: Exception) {}
    }

    private fun pinShortcut(slot: Int) {
        val sm = getSystemService(ShortcutManager::class.java)
        if (sm.isRequestPinShortcutSupported) sm.requestPinShortcut(shortcut(slot), null)
        else Toast.makeText(this, "Your launcher doesn't support this. Long-press the app icon instead.", Toast.LENGTH_LONG).show()
    }

    // ---------- view helpers ----------

    private fun text(s: String, size: Float, bold: Boolean = false, alpha: Float = 1f) = TextView(this).apply {
        text = s; textSize = size; setTextColor(Color.WHITE); this.alpha = alpha
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun cardBox() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(12), dp(14), dp(10))
        background = GradientDrawable().apply { cornerRadius = dp(14).toFloat(); setColor(card) }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(10) }
    }

    private fun b(label: String, fn: () -> Unit): Pair<String, () -> Unit> = label to fn

    private fun buttons(vararg bs: Pair<String, () -> Unit>) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.START
        setPadding(0, dp(6), 0, 0)
        for ((label, fn) in bs) {
            addView(Button(this@MainActivity).apply {
                text = label; isAllCaps = false; textSize = 13f
                setTextColor(accent)
                background = null
                minWidth = 0; minimumWidth = 0
                setPadding(dp(4), 0, dp(12), 0)
                setOnClickListener { fn() }
            })
        }
    }

    private fun warn(s: String, onTap: () -> Unit) = text(s, 13f).apply {
        setPadding(dp(12), dp(10), dp(12), dp(10))
        background = GradientDrawable().apply { cornerRadius = dp(10).toFloat(); setColor(0xFF4A2A2A.toInt()) }
        setOnClickListener { onTap() }
    }

    private fun wrap(v: View) = LinearLayout(this).apply { setPadding(dp(20), dp(8), dp(20), 0); addView(v, LinearLayout.LayoutParams(-1, -2)) }

    private fun pad(v: View, t: Int = 0, b: Int = 0) { v.setPadding(v.paddingLeft, dp(t), v.paddingRight, dp(b)) }

    private fun toast(t: String) = Toast.makeText(this, t, Toast.LENGTH_SHORT).show()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun hms(ms: Long): String {
        val s = ms / 1000
        return "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
    }
}
