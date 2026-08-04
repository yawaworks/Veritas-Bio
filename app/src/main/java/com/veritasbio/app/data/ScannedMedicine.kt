package com.veritasbio.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A medicine the user has scanned or manually added.
 * matchedName / matchConfidence come from FuzzyMatcher resolving noisy OCR text
 * against the local drug reference list.
 */
@Entity(tableName = "scanned_medicine")
data class ScannedMedicine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rawOcrText: String,          // exactly what OCR read off the package
    val matchedName: String,         // resolved drug name after fuzzy matching
    val genericName: String? = null,
    val dosageMg: String? = null,
    val matchConfidence: Float,      // 0f-1f, from FuzzyMatcher
    val scannedAtEpochMs: Long,
    val notes: String? = null
)
