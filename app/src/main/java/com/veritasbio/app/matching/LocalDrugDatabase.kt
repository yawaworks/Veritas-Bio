package com.veritasbio.app.matching

data class DrugRecord(
    val brandName: String,
    val genericName: String?,
    val commonDosagesMg: List<String> = emptyList()
)

/**
 * Small hand-seeded reference list so the scan flow works out of the box.
 *
 * REPLACE THIS with a real dataset before Phase 1 demo:
 *   - Bulk-load India's NLEM (National List of Essential Medicines) as a
 *     bundled Room-prepopulated database, or
 *   - Call RxNorm / openFDA at build time to generate a local JSON asset.
 * Keeping matching fully on-device (no live API call per scan) is what
 * makes the offline claim real — fetch periodically, not per-scan.
 */
object LocalDrugDatabase {
    val seedData = listOf(
        DrugRecord("Paracetamol", "Acetaminophen", listOf("500", "650")),
        DrugRecord("Crocin", "Paracetamol", listOf("500", "650")),
        DrugRecord("Amoxicillin", "Amoxicillin", listOf("250", "500")),
        DrugRecord("Azithromycin", "Azithromycin", listOf("250", "500")),
        DrugRecord("Metformin", "Metformin", listOf("500", "850", "1000")),
        DrugRecord("Amlodipine", "Amlodipine Besylate", listOf("2.5", "5", "10")),
        DrugRecord("Atorvastatin", "Atorvastatin Calcium", listOf("10", "20", "40")),
        DrugRecord("Omeprazole", "Omeprazole", listOf("20", "40")),
        DrugRecord("Cetirizine", "Cetirizine Hydrochloride", listOf("10")),
        DrugRecord("Ibuprofen", "Ibuprofen", listOf("200", "400")),
        DrugRecord("Losartan", "Losartan Potassium", listOf("25", "50", "100")),
        DrugRecord("Warfarin", "Warfarin Sodium", listOf("1", "2", "5"))
    )
}
