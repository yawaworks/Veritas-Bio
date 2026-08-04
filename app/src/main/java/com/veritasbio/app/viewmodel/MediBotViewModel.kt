package com.veritasbio.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.veritasbio.app.VeritasBioApp
import com.veritasbio.app.chatbot.ChatMessage
import com.veritasbio.app.chatbot.MediBotEngine
import com.veritasbio.app.chatbot.MediBotPromptBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class MediBotUiState {
    object ModelNotLoaded : MediBotUiState()
    object Loading : MediBotUiState()
    object Ready : MediBotUiState()
    data class Error(val message: String) : MediBotUiState()
}

/**
 * Binds MediBotEngine (on-device Gemma via MediaPipe) to the chat screen,
 * following the same repository-backed pattern as MediScanViewModel. Grounds
 * every session in the user's actual scanned medication list so answers stay
 * inside the safety-sandboxed scope described in the proposal.
 */
class MediBotViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as VeritasBioApp).repository
    private val engine = MediBotEngine(application)

    private val _uiState = MutableStateFlow<MediBotUiState>(MediBotUiState.ModelNotLoaded)
    val uiState: StateFlow<MediBotUiState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private var systemAndContext: String = ""
    private var turnCount = 0

    /** Loads the model file + takes a one-shot snapshot of the medication list for grounding. */
    fun loadModel() {
        if (_uiState.value == MediBotUiState.Ready) return
        _uiState.value = MediBotUiState.Loading
        viewModelScope.launch {
            try {
                val loaded = withContext(Dispatchers.IO) { engine.initialize() }
                if (!loaded) {
                    _uiState.value = MediBotUiState.Error(
                        "MediBot's model isn't on this device yet. See MODEL_SETUP.md to " +
                                "download and push the Gemma .task file, then reopen this screen."
                    )
                    return@launch
                }
                val medicines = repository.allMedicines.first()
                systemAndContext = MediBotPromptBuilder.buildSystemAndContext(medicines)
                _uiState.value = MediBotUiState.Ready
            } catch (e: Exception) {
                _uiState.value = MediBotUiState.Error(e.message ?: "Failed to load MediBot")
            }
        }
    }

    fun sendMessage(userText: String) {
        if (userText.isBlank() || _uiState.value != MediBotUiState.Ready) return

        _messages.value = _messages.value + ChatMessage(ChatMessage.Role.USER, userText)

        val prompt = MediBotPromptBuilder.buildTurnPrompt(systemAndContext, userText, turnCount == 0)
        turnCount++

        val botMessageIndex = _messages.value.size
        _messages.value = _messages.value + ChatMessage(ChatMessage.Role.BOT, "")

        viewModelScope.launch {
            try {
                var accumulated = ""
                engine.generateResponseStream(prompt).collect { chunk ->
                    accumulated += chunk
                    replaceMessageAt(botMessageIndex, ChatMessage(ChatMessage.Role.BOT, accumulated))
                }
            } catch (e: Exception) {
                replaceMessageAt(
                    botMessageIndex,
                    ChatMessage(ChatMessage.Role.BOT, "Sorry, I couldn't generate a response (${e.message}).")
                )
            }
        }
    }

    private fun replaceMessageAt(index: Int, message: ChatMessage) {
        val updated = _messages.value.toMutableList()
        if (index in updated.indices) {
            updated[index] = message
            _messages.value = updated
        }
    }

    fun resetChat() {
        engine.resetConversation()
        _messages.value = emptyList()
        turnCount = 0
    }

    override fun onCleared() {
        super.onCleared()
        engine.close()
    }
}