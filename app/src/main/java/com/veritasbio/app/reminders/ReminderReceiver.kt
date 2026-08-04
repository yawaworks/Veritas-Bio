package com.veritasbio.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.veritasbio.app.VeritasBioApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        if (reminderId == -1L) return

        val app = context.applicationContext as VeritasBioApp
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = app.database.medicineDao()
                // Look up the reminder + medicine so the notification can show a real name.
                val reminders = dao.getAllActiveRemindersOnce()
                val reminder = reminders.firstOrNull { it.id == reminderId }
                val medicineName = reminder?.let { dao.getMedicineById(it.medicineId)?.matchedName }
                    ?: "your medicine"
                val label = reminder?.label ?: "Time for your dose"

                NotificationHelper.showReminderNotification(
                    context = context,
                    reminderId = reminderId,
                    title = "Reminder: $medicineName",
                    body = label
                )

                // Reschedule for tomorrow at the same time (daily repeating reminder).
                reminder?.let {
                    AlarmScheduler.rescheduleForNextDay(context, it.id, it.hourOfDay, it.minute)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
