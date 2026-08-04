package com.veritasbio.app.matching

/**
 * Matches noisy OCR text against a reference drug list using Levenshtein
 * distance. Threshold of 1-2 edits (per the original design) handles
 * common OCR noise: "Amoxicilin" -> "Amoxicillin", "Paracetamdl" -> "Paracetamol".
 *
 * Phase 2 upgrade path: add phonetic matching (Soundex/Double Metaphone) and
 * on-device sentence embeddings (MiniLM) for semantic matches edit-distance
 * alone can't catch — see the architecture notes in the project doc.
 */
data class MatchResult(
    val matchedName: String,
    val genericName: String?,
    val distance: Int,
    val confidence: Float   // 1f = exact match, decreasing with edit distance
)

object FuzzyMatcher {

    private const val MAX_ACCEPTABLE_DISTANCE = 2

    fun findBestMatch(ocrText: String, reference: List<DrugRecord> = LocalDrugDatabase.seedData): MatchResult? {
        val cleaned = normalize(ocrText)
        if (cleaned.isBlank()) return null

        // Try matching against every word/phrase window in the OCR text,
        // not just the whole blob, since packaging text is noisy and multi-line.
        val candidateTokens = buildCandidateTokens(cleaned)

        var best: Pair<DrugRecord, Int>? = null
        for (token in candidateTokens) {
            for (drug in reference) {
                val dist = levenshtein(token, normalize(drug.brandName))
                val genericDist = drug.genericName?.let { levenshtein(token, normalize(it)) } ?: Int.MAX_VALUE
                val minDist = minOf(dist, genericDist)
                if (minDist <= MAX_ACCEPTABLE_DISTANCE && (best == null || minDist < best!!.second)) {
                    best = drug to minDist
                }
            }
        }

        return best?.let { (drug, dist) ->
            val confidence = 1f - (dist.toFloat() / (drug.brandName.length.coerceAtLeast(1)))
            MatchResult(
                matchedName = drug.brandName,
                genericName = drug.genericName,
                distance = dist,
                confidence = confidence.coerceIn(0f, 1f)
            )
        }
    }

    private fun buildCandidateTokens(text: String): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.length >= 3 }
        val bigrams = words.zipWithNext { a, b -> "$a $b" }
        return words + bigrams
    }

    private fun normalize(s: String): String =
        s.lowercase().trim().replace(Regex("[^a-z0-9 ]"), "")

    /** Classic dynamic-programming Levenshtein distance. */
    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j

        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,       // deletion
                    dp[i][j - 1] + 1,       // insertion
                    dp[i - 1][j - 1] + cost // substitution
                )
            }
        }
        return dp[a.length][b.length]
    }
}
