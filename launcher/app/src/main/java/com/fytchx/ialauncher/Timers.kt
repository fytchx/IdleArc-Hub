package com.fytchx.ialauncher

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build

fun accountClass(slot: Int): Class<*> = when (slot) {
    0 -> Account1::class.java
    1 -> Account2::class.java
    else -> Account3::class.java
}

object Timers {
    const val CHANNEL = "timers_v2"
    const val ACTION_FIRE = "com.fytchx.ialauncher.FIRE"
    const val ACTION_DISMISS = "com.fytchx.ialauncher.DISMISS"

    /** High-importance channel so notifications pop as heads-up (like a chat message). */
    fun ensureChannel(c: Context) {
        val nm = c.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL) == null) {
            val ch = NotificationChannel(CHANNEL, "Timers ready", NotificationManager.IMPORTANCE_HIGH)
            ch.description = "Boss, dungeon and loot timers on your alts"
            ch.enableVibration(true)
            ch.vibrationPattern = longArrayOf(0, 220, 140, 220)
            ch.enableLights(true)
            ch.setShowBadge(true)
            val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val attrs = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
            ch.setSound(sound, attrs)
            nm.createNotificationChannel(ch)
        }
    }

    fun notifId(slot: Int, ruleId: String) = slot * 100_000 + (ruleId.hashCode() and 0xFFFF)

    private fun intent(c: Context, action: String, slot: Int, ruleId: String) =
        Intent(c, TimerReceiver::class.java)
            .setAction(action)
            .setData(Uri.parse("ial://timer/$slot/$ruleId"))
            .putExtra("slot", slot)
            .putExtra("rule", ruleId)

    private fun firePi(c: Context, slot: Int, ruleId: String, flags: Int = PendingIntent.FLAG_UPDATE_CURRENT): PendingIntent? =
        PendingIntent.getBroadcast(c, 0, intent(c, ACTION_FIRE, slot, ruleId), flags or PendingIntent.FLAG_IMMUTABLE)

    fun schedule(c: Context, slot: Int, ruleId: String, at: Long) {
        val am = c.getSystemService(AlarmManager::class.java)
        val pi = firePi(c, slot, ruleId)!!
        val exactOk = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (exactOk) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }

    fun cancelAlarm(c: Context, slot: Int, ruleId: String) {
        val pi = firePi(c, slot, ruleId, PendingIntent.FLAG_NO_CREATE) ?: return
        c.getSystemService(AlarmManager::class.java).cancel(pi)
        pi.cancel()
    }

    /** Start (or restart) a countdown for this alt. Called when a matching message is seen. */
    fun start(c: Context, slot: Int, rule: Rule, minutes: Int = rule.cooldownMin): Long {
        val readyAt = System.currentTimeMillis() + minutes * 60_000L
        val m = Store.loadTimers(c, slot)
        m[rule.id] = TimerState(readyAt)
        Store.saveTimers(c, slot, m)
        c.getSystemService(NotificationManager::class.java).cancel(notifId(slot, rule.id))
        schedule(c, slot, rule.id, readyAt)
        return readyAt
    }

    fun stop(c: Context, slot: Int, ruleId: String) {
        val m = Store.loadTimers(c, slot)
        m.remove(ruleId)
        Store.saveTimers(c, slot, m)
        cancelAlarm(c, slot, ruleId)
        c.getSystemService(NotificationManager::class.java).cancel(notifId(slot, ruleId))
    }

    /** Alarms don't survive reboots or app updates; put them back. */
    fun rescheduleAll(c: Context) {
        val now = System.currentTimeMillis()
        for (slot in 0 until SLOTS) {
            for ((id, t) in Store.loadTimers(c, slot)) {
                schedule(c, slot, id, if (t.nagging || t.readyAt < now) now + 5_000 else t.readyAt)
            }
        }
    }

    fun notifyReady(c: Context, slot: Int, rule: Rule, nagCount: Int) {
        ensureChannel(c)
        val cfg = Config.load(c)
        val open = PendingIntent.getActivity(
            c, notifId(slot, rule.id),
            Intent(c, accountClass(slot)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val dismiss = PendingIntent.getBroadcast(
            c, 0, intent(c, ACTION_DISMISS, slot, rule.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val text = if (nagCount <= 1) "Ready now — tap to open ${cfg.names[slot]}."
                   else "Still waiting on you (reminder $nagCount)."
        val n = Notification.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle("${cfg.names[slot]}: ${rule.name} ready")
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setPriority(Notification.PRIORITY_HIGH)
            .setDefaults(Notification.DEFAULT_ALL)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(Notification.Action.Builder(null as android.graphics.drawable.Icon?, "Stop reminding", dismiss).build())
            .build()
        c.getSystemService(NotificationManager::class.java).notify(notifId(slot, rule.id), n)
    }

    /** Instant heads-up so you can confirm notifications work without waiting for a timer. */
    fun notifyTest(c: Context) {
        ensureChannel(c)
        val open = PendingIntent.getActivity(
            c, 999, Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = Notification.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle("Test notification")
            .setContentText("If this popped up with sound, timers will too.")
            .setStyle(Notification.BigTextStyle().bigText("If this popped up at the top of your screen with sound, your timer notifications will work the same way."))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setPriority(Notification.PRIORITY_HIGH)
            .setDefaults(Notification.DEFAULT_ALL)
            .build()
        c.getSystemService(NotificationManager::class.java).notify(424242, n)
    }
}

class TimerReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val slot = i.getIntExtra("slot", -1)
        val ruleId = i.getStringExtra("rule") ?: return
        if (slot !in 0 until SLOTS) return
        when (i.action) {
            Timers.ACTION_DISMISS -> Timers.stop(c, slot, ruleId)
            Timers.ACTION_FIRE -> {
                val cfg = Config.load(c)
                val m = Store.loadTimers(c, slot)
                val t = m[ruleId] ?: return
                val rule = cfg.rules.firstOrNull { it.id == ruleId }
                if (rule == null) { Timers.stop(c, slot, ruleId); return }
                val now = System.currentTimeMillis()
                if (!t.nagging && now < t.readyAt - 2_000) {   // fired early (inexact alarm) – wait
                    Timers.schedule(c, slot, ruleId, t.readyAt); return
                }
                t.nagging = true
                t.nagCount += 1
                Store.saveTimers(c, slot, m)
                Timers.notifyReady(c, slot, rule, t.nagCount)
                if (cfg.nagMin > 0 && t.nagCount <= cfg.maxNags) {
                    Timers.schedule(c, slot, ruleId, now + cfg.nagMin * 60_000L)
                }
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) = Timers.rescheduleAll(c)
}
