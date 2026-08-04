package com.veritasbio.app.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.veritasbio.app.VeritasBioApp
import com.veritasbio.app.data.MedicineReminder
import com.veritasbio.app.data.ScannedMedicine
import com.veritasbio.app.matching.FuzzyMatcher
import com.veritasbio.app.ocr.OcrHelper
import com.veritasbio.app.reminders.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ScanUiState {
    object Idle : ScanUiState()
    object Processing : ScanUiState()
    data class Matched(val ocrText: String, val medicineId: Long, val name: String, val confidence: Float) : ScanUiState()
    data class NoMatch(val ocrText: String) : ScanUiState()
    data class Error(val message: String) : ScanUiState()
}

/**
 * Binds UI triggers (scan, add reminder, toggle reminder) to the repository
 * and reactive Room flows — the "Logic/State Layer" from the architecture doc.
 */
class MediScanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as VeritasBioApp).repository

    val medicines = repository.allMedicines
    val activeReminders = repository.activeReminders

    private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    /** Runs OCR on the captured bitmap, fuzzy-matches it, and stores the result. */
    fun processScannedImage(bitmap: Bitmap) {
        _scanState.value = ScanUiState.Processing
        viewModelScope.launch {
            try {
                val ocrText = OcrHelper.recognizeText(bitmap)
                val match = FuzzyMatcher.findBestMatch(ocrText)

                if (match == null) {
                    _scanState.value = ScanUiState.NoMatch(ocrText)
                    return@launch
                }

                val medicine = ScannedMedicine(
                    rawOcrText = ocrText,
                    matchedName = match.matchedName,
                    genericName = match.genericName,
                    matchConfidence = match.confidence,
                    scannedAtEpochMs = System.currentTimeMillis()
                )
                val id = repository.addMedicine(medicine)
                _scanState.value = ScanUiState.Matched(ocrText, id, match.matchedName, match.confidence)
            } catch (e: Exception) {
                _scanState.value = ScanUiState.Error(e.message ?: "OCR failed")
            }
        }
    }

    fun resetScanState() {
        _scanState.value = ScanUiState.Idle
    }

    /** One-shot lookup for a detail screen — not reactive, call again if the record may have changed. */
    suspend fun getMedicineOnce(id: Long) = repository.getMedicine(id)

    /** Reactive reminder list scoped to a single medicine, for the detail screen. */
    fun remindersForMedicine(medicineId: Long) = repository.remindersForMedicine(medicineId)

    fun addReminder(medicineId: Long, hourOfDay: Int, minute: Int, label: String) {
        viewModelScope.launch {
            val reminder = MedicineReminder(
                medicineId = medicineId,
                hourOfDay = hourOfDay,
                minute = minute,
                label = label
            )
            val id = repository.addReminder(reminder)
            AlarmScheduler.schedule(getApplication(), id, hourOfDay, minute)
        }
    }

    fun toggleReminder(reminder: MedicineReminder) {
        viewModelScope.launch {
            repository.toggleReminder(reminder)
            if (reminder.isEnabled) {
                AlarmScheduler.cancel(getApplication(), reminder.id)
            } else {
                AlarmScheduler.schedule(getApplication(), reminder.id, reminder.hourOfDay, reminder.minute)
            }
        }
    }

    fun deleteReminder(reminder: MedicineReminder) {
        viewModelScope.launch {
            AlarmScheduler.cancel(getApplication(), reminder.id)
            repository.deleteReminder(reminder)
        }
    }
}
