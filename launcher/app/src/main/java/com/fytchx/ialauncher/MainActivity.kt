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
    private var cfg = Config()

    private val bg = 0xFF14111E.toInt()
    private val card = 0xFF211B30.toInt()
    private val card2 = 0xFF2A2340.toInt()
    private val accent = 0xFFB9A3FF.toInt()
    private val good = 0xFF7BE0A4.toInt()
    private val muted = 0xFFB4ADC6.toInt()

    private var watchBox: LinearLayout? = null
    private var ticks = 0
    private val tick = object : Runnable {
        override fun run() {
            refreshStatus()
            if (ticks++ % 2 == 0) refreshWatches()
            ui.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(22), dp(16), dp(36))
        }
        setContentView(ScrollView(this).apply { setBackgroundColor(bg); addView(content) })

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
        cfg = Config.load(this)
        build()
        publishShortcuts()
        ui.post(tick)
        if (cfg.gameUrl.isBlank()) editUrl()
    }

    override fun onPause() { ui.removeCallbacks(tick); super.onPause() }

    // ---------- UI ----------

    private fun build() {
        content.removeAllViews()
        content.addView(text("IdleArc Launcher", 25f, bold = true))
        content.addView(text("Run your alts with timers and heads-up alerts.", 13f, color = muted).also { pad(it, b = 12) })

        notifState()?.let { content.addView(it) }

        content.addView(section("ACCOUNTS"))
        for (slot in 0 until SLOTS) content.addView(accountCard(slot))

        content.addView(section("TIMERS"))
        if (cfg.rules.isEmpty()) {
            content.addView(hint("No timers yet. Open an alt, tap ⇆ → Learn a timer, then do the action " +
                "(attack a boss, start a dungeon, grab loot). For dungeons, enter 30, 120, 480 and pick one each time."))
        }
        for (r in cfg.rules) content.addView(timerCard(r))

        content.addView(section("UPGRADE WATCHES"))
        watchBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(watchBox)
        refreshWatches()

        content.addView(section("SETTINGS"))
        content.addView(settingsCard())
    }

    private fun refreshWatches() {
        val box = watchBox ?: return
        box.removeAllViews()
        val list = Watches.load(this)
        if (list.isEmpty()) {
            box.addView(hint("None. In an alt, open the Forge, tap ⌁ Watch an upgrade, and pick the material row you're short on."))
            return
        }
        for (w in list) {
            val c = cardBox()
            val who = cfg.names.getOrElse(w.slot) { "Alt ${w.slot + 1}" }
            c.addView(text("$who · ${w.item.ifBlank { "Gear" }}", 15f, bold = true))
            val line = if (w.done) "${w.material}: ready (${w.need}/${w.need})"
                       else "${w.material}: ${w.current()}/${w.need}  ·  ${w.remaining()} to go"
            c.addView(text(line, 13f, color = if (w.done) good else muted).also { pad(it, t = 1) })
            c.addView(buttons(b("Remove") { Watches.remove(this, w.id); refreshWatches() }))
            box.addView(c)
        }
    }

    private fun notifState(): View? {
        val granted = Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        val exactOk = Build.VERSION.SDK_INT < 31 || getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
        val c = cardBox()
        c.addView(text("Notifications", 15f, bold = true))
        if (!granted) {
            c.addView(text("Off — turn them on so timers can alert you.", 13f, color = 0xFFFFB4A0.toInt()).also { pad(it, t = 2) })
            c.addView(buttons(b("Allow notifications") {
                if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
                else startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
            }))
        } else {
            c.addView(text(if (exactOk) "On. Tap test to see a pop-up." else "On, but exact alarms are off, so timers may be a few minutes late.",
                13f, color = if (exactOk) good else 0xFFFFD79A.toInt()).also { pad(it, t = 2) })
            val row = ArrayList<Pair<String, () -> Unit>>()
            row.add(b("Send test") { Timers.notifyTest(this); toast("Sent — look at the top of your screen") })
            if (!exactOk) row.add(b("Fix exact alarms") {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            })
            c.addView(buttons(*row.toTypedArray()))
        }
        return c
    }

    private fun accountCard(slot: Int): View {
        val c = cardBox()
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(dot(accent))
        head.addView(text(cfg.names[slot], 17f, bold = true).also { it.setPadding(dp(8), 0, 0, 0) })
        c.addView(head)
        val st = text("", 13f, color = muted)
        statusViews[slot] = st
        c.addView(st.also { pad(it, t = 2) })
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

    private fun timerCard(r: Rule): View {
        val c = cardBox()
        c.addView(text("${r.name} · ${r.cooldownLabel()}", 15f, bold = true))
        c.addView(text(listOf(r.kind, r.method, r.urlContains, r.bodyContains).filter { it.isNotBlank() }.joinToString("  ·  "),
            12f, color = muted).also { pad(it, t = 1) })
        c.addView(buttons(b("Delete") {
            AlertDialog.Builder(this).setMessage("Delete timer \"${r.name}\"?")
                .setPositiveButton("Delete") { _, _ ->
                    for (s in 0 until SLOTS) Timers.stop(this, s, r.id)
                    cfg.rules.remove(r); cfg.save(this); build()
                }.setNegativeButton("Cancel", null).show()
        }))
        return c
    }

    private fun settingsCard(): View {
        val set = cardBox()
        set.addView(text("Game URL", 13f, color = muted))
        set.addView(text(cfg.gameUrl.ifBlank { "not set" }, 14f))
        set.addView(buttons(b("Change URL") { editUrl() }))
        set.addView(text("Remind every ${cfg.nagMin} min until you act (max ${cfg.maxNags}×)", 13f).also { pad(it, t = 10) })
        set.addView(buttons(b("Change") { editNag() }))
        set.addView(Switch(this).apply {
            text = "Freeze alts in the background (saves battery)"
            setTextColor(Color.WHITE)
            isChecked = cfg.throttle
            setOnCheckedChangeListener { _, on -> cfg.throttle = on; cfg.save(this@MainActivity) }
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
        val e = EditText(this).apply {
            setText(cfg.gameUrl.ifBlank { "https://" }); inputType = InputType.TYPE_TEXT_VARIATION_URI
        }
        AlertDialog.Builder(this).setTitle("IdleArc web address").setView(wrap(e))
            .setPositiveButton("Save") { _, _ ->
                var u = e.text.toString().trim()
                if (u.isNotBlank() && !u.startsWith("http")) u = "https://$u"
                cfg.gameUrl = u; cfg.save(this); build()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun editNag() {
        val e = EditText(this).apply { setText(cfg.nagMin.toString()); inputType = InputType.TYPE_CLASS_NUMBER }
        AlertDialog.Builder(this).setTitle("Reminder interval (minutes, 0 = once)").setView(wrap(e))
            .setPositiveButton("Save") { _, _ ->
                cfg.nagMin = e.text.toString().toIntOrNull()?.coerceIn(0, 600) ?: 15
                cfg.save(this); build()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun rename(slot: Int) {
        val e = EditText(this).apply { setText(cfg.names[slot]) }
        AlertDialog.Builder(this).setTitle("Rename").setView(wrap(e))
            .setPositiveButton("Save") { _, _ ->
                cfg.names[slot] = e.text.toString().ifBlank { "Alt ${slot + 1}" }
                cfg.save(this); build(); publishShortcuts()
            }.setNegativeButton("Cancel", null).show()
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
        text = s; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun section(s: String) = text(s, 12f, bold = true, color = accent).apply {
        letterSpacing = 0.12f; setPadding(dp(4), dp(22), 0, dp(6))
    }

    private fun hint(s: String) = text(s, 13f, color = muted).apply { setPadding(dp(4), 0, dp(4), 0) }

    private fun dot(color: Int) = View(this).apply {
        background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }
        layoutParams = LinearLayout.LayoutParams(dp(9), dp(9))
    }

    private fun cardBox() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(13), dp(16), dp(12))
        background = GradientDrawable().apply {
            cornerRadius = dp(16).toFloat(); setColor(card)
            setStroke(dp(1), 0x14FFFFFF)
        }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(10) }
    }

    private fun b(label: String, fn: () -> Unit): Pair<String, () -> Unit> = label to fn

    private fun buttons(vararg bs: Pair<String, () -> Unit>) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.START
        setPadding(0, dp(8), 0, 0)
        for ((i, pair) in bs.withIndex()) {
            addView(Button(this@MainActivity).apply {
                text = pair.first; isAllCaps = false; textSize = 13f
                setTextColor(if (i == 0) Color.BLACK else accent)
                background = GradientDrawable().apply {
                    cornerRadius = dp(10).toFloat()
                    setColor(if (i == 0) accent else card2)
                }
                stateListAnimator = null
                setPadding(dp(14), dp(4), dp(14), dp(4))
                minWidth = 0; minimumWidth = 0
                minHeight = dp(38); minimumHeight = dp(38)
                setOnClickListener { pair.second() }
            }, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) })
        }
    }

    private fun wrap(v: View) = LinearLayout(this).apply { setPadding(dp(20), dp(8), dp(20), 0); addView(v, LinearLayout.LayoutParams(-1, -2)) }

    private fun pad(v: View, t: Int = 0, b: Int = 0) { v.setPadding(v.paddingLeft, dp(t), v.paddingRight, dp(b)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun hms(ms: Long): String {
        val s = ms / 1000
        return "ready in %d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
    }
}
