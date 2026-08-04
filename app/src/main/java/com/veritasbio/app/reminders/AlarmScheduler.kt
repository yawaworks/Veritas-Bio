package com.veritasbio.app.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/**
 * Schedules OS-level alarms that fire even when the app is closed or the
 * device is idle, using setAlarmClock() — the highest-priority alarm type
 * on Android, which bypasses Doze and battery-saver restrictions.
 */
object AlarmScheduler {

    private fun pendingIntentFor(context: Context, reminderId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminderId)
        }
        return PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(context: Context, reminderId: Long, hourOfDay: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerTime = nextTriggerTimeMillis(hourOfDay, minute)
        val pendingIntent = pendingIntentFor(context, reminderId)

        val showIntent = pendingIntentFor(context, reminderId) // reused for the alarm-clock "show" action
        val info = AlarmManager.AlarmClockInfo(triggerTime, showIntent)
        alarmManager.setAlarmClock(info, pendingIntent)
    }

    fun cancel(context: Context, reminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntentFor(context, reminderId))
    }

    /** Reschedules the same reminder for tomorrow — called from ReminderReceiver after it fires. */
    fun rescheduleForNextDay(context: Context, reminderId: Long, hourOfDay: Int, minute: Int) {
        schedule(context, reminderId, hourOfDay, minute)
    }

    private fun nextTriggerTimeMillis(hourOfDay: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (trigger.before(now)) {
            trigger.add(Calendar.DAY_OF_YEAR, 1)
        }
        return trigger.timeInMillis
    }
}
