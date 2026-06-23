package com.robertwchen.plushbrain.state

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.robertwchen.plushbrain.PlushApp
import com.robertwchen.plushbrain.core.ChatMessage
import com.robertwchen.plushbrain.core.PlushConfig
import com.robertwchen.plushbrain.core.PlushState
import com.robertwchen.plushbrain.core.Role
import com.robertwchen.plushbrain.core.toLlmConfig
import com.robertwchen.plushbrain.engine.LlmEngine
import com.robertwchen.plushbrain.engine.LlmEngineFactory
import com.robertwchen.plushbrain.plush.PlushController
import com.robertwchen.plushbrain.plush.PlushControllerFactory
import com.robertwchen.plushbrain.voice.AndroidSttVoiceInput
import com.robertwchen.plushbrain.voice.TextDebugVoiceInput
import com.robertwchen.plushbrain.voice.VoiceInput
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Everything the UI needs to render one frame. */
data class PlushUiState(
    val state: PlushState = PlushState.IDLE,
    val sealName: String = "Mochi",
    val userText: String = "",
    val replyText: String = "",
    val errorMessage: String? = null,
    val micMode: String = "text_debug",
)

/**
 * Orchestrates the conversation loop: drives the [PlushStateMachine], runs the
 * [LlmEngine], speaks via [com.robertwchen.plushbrain.voice.VoiceOutput], and
 * mirrors state to the [PlushController]. Rebuilds its capabilities when the
 * config changes.
 */
class PlushViewModel(app: Application) : AndroidViewModel(app) {

    private val locator = getApplication<PlushApp>().locator
    private val configRepo = locator.configRepo
    private val voiceOutput = locator.voiceOutput

    private val machine = PlushStateMachine()
    private val history = mutableListOf<ChatMessage>()

    private var config: PlushConfig = configRepo.load()
    private var llm: LlmEngine = LlmEngineFactory.create(config.llm)
    private var voiceInput: VoiceInput = TextDebugVoiceInput()
    private var plush: PlushController = PlushControllerFactory.create(config.esp32)

    private var loopJob: Job? = null

    private val _ui = MutableStateFlow(PlushUiState())
    val ui: StateFlow<PlushUiState> = _ui.asStateFlow()

    /** Where the active config is persisted (shown in Admin). */
    val configPath: String get() = configRepo.activePath

    init {
        applyConfig(config)
        viewModelScope.launch {
            machine.state.collect { s -> _ui.update { it.copy(state = s) } }
        }
        startLoop()
    }

    /** Called by the debug text field when the user sends a line. */
    fun submitText(text: String) {
        (voiceInput as? TextDebugVoiceInput)?.submit(text)
    }

    fun currentConfig(): PlushConfig = config

    fun saveConfig(newConfig: PlushConfig) {
        configRepo.save(newConfig)
        applyConfig(newConfig)
        restartLoop()
    }

    private fun applyConfig(cfg: PlushConfig) {
        config = cfg
        llm = LlmEngineFactory.create(cfg.llm)
        viewModelScope.launch {
            runCatching { llm.loadModel(cfg.llm.modelPath, cfg.llm.toLlmConfig()) }
                .onFailure { Log.w(TAG, "loadModel failed (using current engine)", it) }
        }
        voiceOutput.configure(cfg.voice.ttsSpeed, cfg.voice.ttsPitch)
        voiceInput = when (cfg.voice.micMode) {
            "android_stt" -> AndroidSttVoiceInput(getApplication())
            else -> TextDebugVoiceInput()
        }
        plush = PlushControllerFactory.create(cfg.esp32)
        viewModelScope.launch { runCatching { plush.connect() } }
        _ui.update { it.copy(sealName = cfg.seal.name, micMode = cfg.voice.micMode) }
    }

    private fun startLoop() {
        loopJob = viewModelScope.launch {
            while (isActive) {
                machine.transitionTo(PlushState.IDLE)
                val text = try {
                    if (config.voice.micMode == "off") {
                        delay(1000)
                        ""
                    } else {
                        voiceInput.listenOnce()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "listen failed", e)
                    ""
                }
                if (text.isNotBlank()) runTurn(text)
            }
        }
    }

    private fun restartLoop() {
        loopJob?.cancel()
        startLoop()
    }

    private suspend fun runTurn(userText: String) {
        val text = userText.trim()
        if (text.isBlank()) return

        machine.transitionTo(PlushState.LISTENING)
        runCatching { plush.setState(PlushState.LISTENING) }
        history.add(ChatMessage(Role.USER, text))
        _ui.update { it.copy(userText = text, replyText = "", errorMessage = null) }
        delay(140)

        try {
            machine.transitionTo(PlushState.THINKING)
            runCatching { plush.setState(PlushState.THINKING) }

            val builder = StringBuilder()
            llm.generate(buildMessages()).collect { chunk ->
                builder.append(chunk)
                _ui.update { it.copy(replyText = builder.toString().trim()) }
            }
            val reply = builder.toString().trim().ifBlank { "..." }
            history.add(ChatMessage(Role.ASSISTANT, reply))
            trimHistory()

            machine.transitionTo(PlushState.TALKING)
            runCatching { plush.setState(PlushState.TALKING) }
            voiceOutput.speak(reply)

            machine.transitionTo(PlushState.IDLE)
            runCatching { plush.setState(PlushState.IDLE) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "turn failed", e)
            _ui.update { it.copy(errorMessage = e.message ?: "Something went wrong") }
            machine.transitionTo(PlushState.ERROR)
            runCatching { plush.setState(PlushState.ERROR) }
            delay(1800)
            machine.transitionTo(PlushState.IDLE)
            runCatching { plush.setState(PlushState.IDLE) }
        }
    }

    private fun buildMessages(): List<ChatMessage> =
        listOf(ChatMessage(Role.SYSTEM, config.seal.systemPrompt)) + history.takeLast(MAX_HISTORY)

    private fun trimHistory() {
        while (history.size > MAX_HISTORY) history.removeAt(0)
    }

    override fun onCleared() {
        super.onCleared()
        loopJob?.cancel()
        runCatching { voiceOutput.stop() }
    }

    private companion object {
        const val TAG = "PlushViewModel"
        const val MAX_HISTORY = 12
    }
}
