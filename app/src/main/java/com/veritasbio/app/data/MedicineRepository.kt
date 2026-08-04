package com.veritasbio.app.data

import kotlinx.coroutines.flow.Flow

/**
 * Thin repository so the ViewModel never talks to the DAO directly.
 * This is the seam where Phase 2/3 (food + cosmetics) will plug in
 * their own repositories behind the same pattern.
 */
class MedicineRepository(private val dao: MedicineDao) {

    val allMedicines: Flow<List<ScannedMedicine>> = dao.getAllMedicines()
    val activeReminders: Flow<List<MedicineReminder>> = dao.getActiveReminders()

    suspend fun addMedicine(medicine: ScannedMedicine): Long = dao.insertMedicine(medicine)

    suspend fun deleteMedicine(medicine: ScannedMedicine) = dao.deleteMedicine(medicine)

    suspend fun addReminder(reminder: MedicineReminder): Long = dao.insertReminder(reminder)

    suspend fun deleteReminder(reminder: MedicineReminder) = dao.deleteReminder(reminder)

    suspend fun toggleReminder(reminder: MedicineReminder) =
        dao.updateReminder(reminder.copy(isEnabled = !reminder.isEnabled))

    fun remindersForMedicine(medicineId: Long): Flow<List<MedicineReminder>> =
        dao.getRemindersForMedicine(medicineId)

    suspend fun getMedicine(id: Long): ScannedMedicine? = dao.getMedicineById(id)

    suspend fun allActiveRemindersOnce(): List<MedicineReminder> = dao.getAllActiveRemindersOnce()
}
