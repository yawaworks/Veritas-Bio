package com.veritasbio.app

import android.app.Application
import com.veritasbio.app.data.AppDatabase
import com.veritasbio.app.data.MedicineRepository
import com.veritasbio.app.reminders.NotificationHelper

class VeritasBioApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: MedicineRepository by lazy { MedicineRepository(database.medicineDao()) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
    }
}
