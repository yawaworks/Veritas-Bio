package com.veritasbio.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.veritasbio.app.VeritasBioApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * AlarmManager alarms are cleared on reboot — this restores every enabled
 * reminder so nothing silently stops firing after the phone restarts.
 */
class BootRescheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val app = context.applicationContext as VeritasBioApp
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val reminders = app.database.medicineDao().getAllActiveRemindersOnce()
                reminders.forEach {
                    AlarmScheduler.schedule(context, it.id, it.hourOfDay, it.minute)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
