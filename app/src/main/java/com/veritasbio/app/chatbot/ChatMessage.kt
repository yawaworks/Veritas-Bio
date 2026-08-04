package com.veritasbio.app.chatbot

/**
 * A single turn in the MediBot conversation. BOT messages get created empty
 * and then mutated as streamed tokens arrive — see MediBotViewModel.
 */
data class ChatMessage(
    val role: Role,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis()
) {
    enum class Role { USER, BOT }
}