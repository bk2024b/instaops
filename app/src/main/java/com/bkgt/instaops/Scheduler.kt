package com.bkgt.instaops

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.Instant

/**
 * Uses AlarmManager.setAlarmClock(): precise even in Doze, no special permission needed
 * (Android shows a small alarm icon in the status bar while one is pending).
 */
object Scheduler {
    const val ACTION_SLOT = "com.bkgt.instaops.SLOT"
    const val ACTION_BREAK = "com.bkgt.instaops.BREAK"
    private const val CODE_SLOT = 1001
    private const val CODE_BREAK = 1002
    private const val CODE_SHOW = 1003

    private fun pending(ctx: Context, action: String, code: Int, extras: (Intent) -> Unit = {}): PendingIntent {
        val i = Intent(ctx, ReminderReceiver::class.java).setAction(action)
        extras(i)
        return PendingIntent.getBroadcast(
            ctx, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun showIntent(ctx: Context): PendingIntent =
        PendingIntent.getActivity(
            ctx, CODE_SHOW, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )

    fun scheduleNext(ctx: Context) {
        Repo.init(ctx)
        val s = Repo.settings.value
        val am = ctx.getSystemService(AlarmManager::class.java)
        am.cancel(pending(ctx, ACTION_SLOT, CODE_SLOT))
        if (!s.remindersOn) return
        val n = Plan.nextReminder(s, System.currentTimeMillis()) ?: return
        val op = pending(ctx, ACTION_SLOT, CODE_SLOT) {
            it.putExtra("slot", n.second)
            it.putExtra("slotTime", n.third.toInstant().toEpochMilli())
        }
        am.setAlarmClock(AlarmManager.AlarmClockInfo(n.first, showIntent(ctx)), op)
    }

    fun startBreak(ctx: Context) {
        Repo.init(ctx)
        val end = System.currentTimeMillis() + Repo.settings.value.breakMinutes * 60_000L
        Repo.setBreakEnd(end)
        val am = ctx.getSystemService(AlarmManager::class.java)
        am.setAlarmClock(
            AlarmManager.AlarmClockInfo(end, showIntent(ctx)),
            pending(ctx, ACTION_BREAK, CODE_BREAK)
        )
    }

    fun cancelBreak(ctx: Context) {
        Repo.init(ctx)
        ctx.getSystemService(AlarmManager::class.java).cancel(pending(ctx, ACTION_BREAK, CODE_BREAK))
        Repo.setBreakEnd(0L)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Repo.init(ctx)
        when (intent.action) {
            Scheduler.ACTION_SLOT -> {
                val slot = intent.getIntExtra("slot", 0)
                val slotMs = intent.getLongExtra("slotTime", System.currentTimeMillis())
                val s = Repo.settings.value
                val date = Instant.ofEpochMilli(slotMs).atZone(Plan.zone(s)).toLocalDate()
                val names = Plan.rotation(date.toEpochDay(), slot).map { s.accountNames[it] }
                val time = s.slots.getOrElse(slot) { "" }
                Notif.show(
                    ctx,
                    2000 + slot,
                    "Posting slot $time in ${s.leadMinutes} min",
                    "Order: ${names.joinToString(" → ")}\n${s.reelsPerSlot} reels each, then log out."
                )
                Scheduler.scheduleNext(ctx)
            }
            Scheduler.ACTION_BREAK -> {
                Repo.setBreakEnd(0L)
                Notif.show(ctx, 2900, "Break over", "Time to open the next account.")
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) Scheduler.scheduleNext(ctx)
    }
}
