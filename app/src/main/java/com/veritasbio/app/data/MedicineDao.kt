package com.veritasbio.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {

    // ---- ScannedMedicine ----

    @Insert
    suspend fun insertMedicine(medicine: ScannedMedicine): Long

    @Update
    suspend fun updateMedicine(medicine: ScannedMedicine)

    @Delete
    suspend fun deleteMedicine(medicine: ScannedMedicine)

    @Query("SELECT * FROM scanned_medicine ORDER BY scannedAtEpochMs DESC")
    fun getAllMedicines(): Flow<List<ScannedMedicine>>

    @Query("SELECT * FROM scanned_medicine WHERE id = :id")
    suspend fun getMedicineById(id: Long): ScannedMedicine?

    // ---- MedicineReminder ----

    @Insert
    suspend fun insertReminder(reminder: MedicineReminder): Long

    @Update
    suspend fun updateReminder(reminder: MedicineReminder)

    @Delete
    suspend fun deleteReminder(reminder: MedicineReminder)

    @Query("SELECT * FROM medicine_reminder WHERE isEnabled = 1 ORDER BY hourOfDay, minute")
    fun getActiveReminders(): Flow<List<MedicineReminder>>

    @Query("SELECT * FROM medicine_reminder WHERE medicineId = :medicineId")
    fun getRemindersForMedicine(medicineId: Long): Flow<List<MedicineReminder>>

    @Query("SELECT * FROM medicine_reminder WHERE isEnabled = 1")
    suspend fun getAllActiveRemindersOnce(): List<MedicineReminder>
}
