package com.veritasbio.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * A scheduled reminder tied to a scanned/added medicine.
 * hourOfDay / minute define a daily repeating alarm (AlarmManager handles the
 * actual OS-level scheduling — see reminders/AlarmScheduler.kt).
 */
@Entity(
    tableName = "medicine_reminder",
    foreignKeys = [
        ForeignKey(
            entity = ScannedMedicine::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MedicineReminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val hourOfDay: Int,     // 0-23
    val minute: Int,        // 0-59
    val label: String,      // e.g. "After breakfast"
    val isEnabled: Boolean = true
)
