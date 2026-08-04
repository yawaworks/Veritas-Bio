package com.veritasbio.app.chatbot

import com.veritasbio.app.data.ScannedMedicine

/**
 * Builds the system guardrail + grounding context that keeps MediBot scoped
 * to "verified medical queries" (proposal §2 — "safety-intent sandboxing").
 *
 * The guardrail is re-sent only on the first turn of a session; the model's
 * own KV-cache (via LlmInferenceSession) carries it forward for later turns,
 * which keeps prompts short and generation fast on-device.
 */
object MediBotPromptBuilder {

    private const val SYSTEM_GUARDRAIL = """
You are MediBot, an on-device assistant inside the Veritas Bio app. Your ONLY job
is to answer questions about the medicines, dosages, food-drug interactions, and
reminder scheduling that are grounded in the user's own scanned medication history
below.

Rules you must always follow:
- Only answer medication-related questions. If asked something unrelated
  (general chit-chat, coding help, unrelated trivia), politely decline and
  redirect the user back to medication questions.
- Never diagnose a condition and never tell the user to start, stop, or change
  a dose. For anything beyond general information, tell them to confirm with
  a doctor or pharmacist.
- If a question involves a medicine that is NOT in the user's list below, say
  you don't have enough information rather than guessing.
- Keep answers short and in plain language suitable for a non-expert reader.
"""

    /** Snapshot of the user's medicines, formatted for the model's context. */
    fun buildSystemAndContext(medicines: List<ScannedMedicine>): String {
        val medicineList = if (medicines.isEmpty()) {
            "The user has not scanned any medicines yet."
        } else {
            medicines.joinToString("\n") { m ->
                buildString {
                    append("- ${m.matchedName}")
                    m.genericName?.let { append(" (generic: $it)") }
                    m.dosageMg?.let { append(" — ${it}mg") }
                }
            }
        }
        return SYSTEM_GUARDRAIL.trimIndent() + "\n\nUser's current medication list:\n$medicineList\n"
    }

    /**
     * @param isFirstTurn true only for the very first message of a session —
     * subsequent turns rely on the model's own conversational memory and skip
     * re-sending the (long) guardrail + medicine list.
     */
    fun buildTurnPrompt(systemAndContext: String, userMessage: String, isFirstTurn: Boolean): String =
        if (isFirstTurn) {
            "$systemAndContext\nUser: $userMessage\nMediBot:"
        } else {
            "User: $userMessage\nMediBot:"
        }
}