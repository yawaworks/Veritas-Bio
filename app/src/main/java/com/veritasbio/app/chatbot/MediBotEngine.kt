package com.veritasbio.app.chatbot

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInference.LlmInferenceOptions
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession.LlmInferenceSessionOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.io.File

/**
 * Thin wrapper around MediaPipe's on-device LLM Inference API, running a
 * quantized Gemma 3 (1B/4B) `.task` bundle fully offline — the "real
 * offline-first AI" referenced in the proposal (§4.2).
 *
 * NOTE: the MediaPipe GenAI API has moved fast across releases. Method/class
 * names here match `com.google.mediapipe:tasks-genai` as of late 2025 —
 * double-check against the current MediaPipe LLM Inference docs for Android
 * before you build, in case a newer release renamed anything.
 *
 * The model file itself is NOT bundled in the repo (multi-GB, doesn't belong
 * in git) — see MODEL_SETUP.md at the repo root for how to obtain and push it.
 */
class MediBotEngine(private val context: Context) {

    private var llmInference: LlmInference? = null
    private var session: LlmInferenceSession? = null

    val isModelAvailable: Boolean
        get() = modelFile().exists()

    private fun modelFile(): File =
        File(context.getExternalFilesDir(null), MODEL_FILENAME)

    /**
     * Loads the model from local storage. This does real disk I/O and model
     * warm-up — always call from a background dispatcher (see
     * MediBotViewModel.loadModel). Returns false if the model file isn't
     * present on the device yet, rather than throwing.
     */
    fun initialize(): Boolean {
        if (llmInference != null) return true
        val file = modelFile()
        if (!file.exists()) return false

        val options = LlmInferenceOptions.builder()
            .setModelPath(file.absolutePath)
            .setMaxTokens(1024)
            .setMaxTopK(64)
            .build()

        llmInference = LlmInference.createFromOptions(context, options)
        openSession()
        return true
    }

    private fun openSession() {
        val engine = llmInference ?: return
        val sessionOptions = LlmInferenceSessionOptions.builder()
            .setTopK(40)
            .setTemperature(0.7f)
            .setRandomSeed(0)
            .build()
        session = LlmInferenceSession.createFromOptions(engine, sessionOptions)
    }

    /** Clears conversational memory (KV cache) — call when the user starts a fresh chat. */
    fun resetConversation() {
        session?.close()
        openSession()
    }

    /**
     * Streams a response as incremental text chunks. `prompt` should already
     * include the system guardrail + medication context on the first turn —
     * see MediBotPromptBuilder. The session retains prior turns internally,
     * so later prompts only need the new user message.
     */
    fun generateResponseStream(prompt: String): Flow<String> = callbackFlow {
        val activeSession = session
        if (activeSession == null) {
            close(IllegalStateException("MediBot model not loaded — call initialize() first"))
            return@callbackFlow
        }
        activeSession.addQueryChunk(prompt)
        activeSession.generateResponseAsync { partialResult, done ->
            trySend(partialResult)
            if (done) close()
        }
        awaitClose { /* session lifecycle is managed explicitly via close()/resetConversation() */ }
    }

    fun close() {
        session?.close()
        llmInference?.close()
        session = null
        llmInference = null
    }

    companion object {
        // Gemma 3 1B, int4-quantized .task bundle — good balance of quality vs.
        // footprint for phones with 4GB+ RAM. Swap for the 4B variant on higher-
        // end devices if quality matters more than load time. See MODEL_SETUP.md.
        const val MODEL_FILENAME = "gemma3-1b-it-int4.task"
    }
}