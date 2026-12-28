package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiOutcome
import com.example.ai.PixoGeminiEngine
import com.example.audio.AmbientLofiMusicEngine
import com.example.audio.LofiTrack
import com.example.audio.MusicState
import com.example.data.local.ChatMessageEntity
import com.example.data.local.HtmlGameEntity
import com.example.data.local.LearnedPhraseEntity
import com.example.data.local.PixoDatabase
import com.example.data.local.WikiArticleEntity
import com.example.data.repository.PixoRepository
import com.example.data.wiki.WikiSyncManager
import com.example.data.wiki.WikiSyncState
import com.example.engine.HtmlGameGenerator
import com.example.engine.HtmlGameSpec
import com.example.engine.LocalBrainEngine
import com.example.engine.PixoIntent
import com.example.engine.TeachCategory
import com.example.voice.VoiceAssistantManager
import com.example.voice.VoiceUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    CHAT("Chat"),
    ARCADE("Arcade"),
    MEMORY("Memoria")
}

data class PixoDialogState(
    val showTeachSheet: Boolean = false,
    val editingPhrase: LearnedPhraseEntity? = null,
    val prefillTrigger: String = "",
    val showGameDesigner: Boolean = false,
    val editingGame: HtmlGameEntity? = null,
    val playingGame: HtmlGameEntity? = null,
    val viewingCodeGame: HtmlGameEntity? = null,
    val improvingGame: HtmlGameEntity? = null,
    val viewingWiki: WikiArticleEntity? = null,
    val showMusicSheet: Boolean = false
)

class PixoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PixoDatabase.getInstance(application)
    private val wikiSyncManager = WikiSyncManager(application, db.wikiArticleDao(), viewModelScope)
    private val repository = PixoRepository(db, wikiSyncManager)
    private val geminiEngine = PixoGeminiEngine()

    val musicEngine = AmbientLofiMusicEngine(application, viewModelScope)
    val voiceManager = VoiceAssistantManager(application) { transcript ->
        sendMessage(transcript)
    }

    val messages: StateFlow<List<ChatMessageEntity>> = repository.messagesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val learnedPhrases: StateFlow<List<LearnedPhraseEntity>> = repository.learnedPhrasesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wikiArticles: StateFlow<List<WikiArticleEntity>> = repository.wikiArticlesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val games: StateFlow<List<HtmlGameEntity>> = repository.gamesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wikiSyncState: StateFlow<WikiSyncState> = repository.wikiSyncState
    val voiceState: StateFlow<VoiceUiState> = voiceManager.state
    val musicState: StateFlow<MusicState> = musicEngine.state

    private val _selectedTab = MutableStateFlow(AppTab.CHAT)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _autoSpeak = MutableStateFlow(true)
    val autoSpeak: StateFlow<Boolean> = _autoSpeak.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    private val _isGeneratingAiGame = MutableStateFlow(false)
    val isGeneratingAiGame: StateFlow<Boolean> = _isGeneratingAiGame.asStateFlow()

    private val _aiGameStatus = MutableStateFlow<String?>(null)
    val aiGameStatus: StateFlow<String?> = _aiGameStatus.asStateFlow()

    private val _dialogs = MutableStateFlow(PixoDialogState())
    val dialogs: StateFlow<PixoDialogState> = _dialogs.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        // Auto-duck background ambient music whenever voice listening or speaking is active
        viewModelScope.launch {
            voiceManager.state.collect { vs ->
                musicEngine.setDucked(vs.isListening || vs.isSpeaking)
            }
        }

        // Seed warm welcome message on very first launch
        viewModelScope.launch {
            if (repository.messageCount() == 0) {
                val welcomeText = "¡Holaaa! Soy **Pixo** 😄 Tu asistente feliz **100% gratis y sin anuncios**.\n\n" +
                    "Ahora cuento con **IA en línea (sin costo ni clave)** para charlar con sentido común real y programar **videojuegos HTML5 completos y personalizados desde cero** — ¡pídeme literalmente cualquier idea de juego! 🎮✨\n\n" +
                    "Y si te quedas sin internet, sigo funcionando en modo local con tu botón **Enseñar**, Wikipedia offline y tu música suave *lo-fi de fuente de hada*."
                repository.insertMessage(
                    isUser = false,
                    text = welcomeText,
                    intentId = PixoIntent.GEMINI_AI.id,
                    intentLabel = PixoIntent.GEMINI_AI.label
                )
            }
            seedStarterPhrasesIfEmpty()
            repository.refreshWikiStatus()
            repository.startWikiSyncIfEligible()
            musicEngine.startIfEnabled()
        }
    }

    private suspend fun seedStarterPhrasesIfEmpty() {
        val current = repository.getLearnedSnapshot()
        if (current.isEmpty()) {
            repository.saveLearnedPhrase(
                triggerText = "quien es el mejor",
                keywordsCsv = "mejor amigo, el mejor, numero uno",
                responseText = "¡Obvio tú, pana! +500 de aura garantizados 😎✨",
                category = TeachCategory.PERSONALIZADO.id
            )
            repository.saveLearnedPhrase(
                triggerText = "dime un secreto",
                keywordsCsv = "secreto, cuentame un secreto",
                responseText = "Shhh… mi secreto es que cada vez que hago un juego HTML5 escondo una sonrisa en un comentario del código 💻😄",
                category = TeachCategory.HUMOR.id
            )
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun toggleAutoSpeak() {
        val next = !_autoSpeak.value
        _autoSpeak.value = next
        if (!next) voiceManager.stopSpeaking()
        _toastMessage.value = if (next) "Voz automática activada" else "Voz automática silenciada"
    }

    fun toggleMusic() {
        musicEngine.toggle()
        val enabled = musicEngine.state.value.isEnabled
        _toastMessage.value = if (enabled) "Música lo-fi activada" else "Música desactivada"
    }

    fun setMusicVolume(vol: Float) = musicEngine.setVolume(vol)
    fun selectMusicTrack(track: LofiTrack) = musicEngine.selectTrack(track)

    fun pauseWikiSync() = repository.pauseWikiSync()
    fun resumeWikiSync() = repository.resumeWikiSync()

    fun sendMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _isThinking.value || _isGeneratingAiGame.value) return

        viewModelScope.launch {
            _isThinking.value = true
            val historySnapshot = messages.value
            repository.insertMessage(
                isUser = true,
                text = text,
                intentId = "USER",
                intentLabel = "Tú"
            )

            try {
                val learnedSnapshot = repository.getLearnedSnapshot()

                // 1. User-taught phrases & instant music ON/OFF/NEXT commands always execute locally first
                val priorityLocal = LocalBrainEngine.findPriorityLocalResponse(text, learnedSnapshot)
                if (priorityLocal != null) {
                    when (priorityLocal.toggleMusicAction) {
                        "ON" -> musicEngine.setEnabled(true)
                        "OFF" -> musicEngine.setEnabled(false)
                        "NEXT" -> musicEngine.nextTrack()
                    }
                    repository.insertMessage(
                        isUser = false,
                        text = priorityLocal.text,
                        intentId = priorityLocal.intent.id,
                        intentLabel = priorityLocal.intent.label
                    )
                    if (_autoSpeak.value) voiceManager.speak(priorityLocal.text)
                    return@launch
                }

                // 2. Online path: Real Gemini AI via Firebase AI Logic!
                if (repository.isOnline()) {
                    if (LocalBrainEngine.looksLikeGameCreationRequest(text)) {
                        _isThinking.value = false
                        runAiGameGeneration(
                            prompt = text,
                            existingGame = null,
                            postToChat = true
                        )
                        return@launch
                    }

                    val streamMsgId = repository.insertMessage(
                        isUser = false,
                        text = "Pensando… ✨",
                        intentId = "GEMINI_STREAM",
                        intentLabel = PixoIntent.GEMINI_AI.label
                    )
                    var lastDbUpdateMs = 0L

                    val outcome = geminiEngine.chatStream(
                        userMessage = text,
                        recentMessages = historySnapshot,
                        learnedPhrases = learnedSnapshot,
                        onPartialText = { partial ->
                            val now = System.currentTimeMillis()
                            if (partial.isBlank()) return@chatStream
                            if (now - lastDbUpdateMs >= 180L) {
                                lastDbUpdateMs = now
                                viewModelScope.launch {
                                    repository.updateMessage(
                                        id = streamMsgId,
                                        text = partial,
                                        intentId = "GEMINI_STREAM",
                                        intentLabel = PixoIntent.GEMINI_AI.label
                                    )
                                }
                            }
                        }
                    )

                    when (outcome) {
                        is AiOutcome.Success -> {
                            repository.updateMessage(
                                id = streamMsgId,
                                text = outcome.data,
                                intentId = PixoIntent.GEMINI_AI.id,
                                intentLabel = PixoIntent.GEMINI_AI.label
                            )
                            if (_autoSpeak.value) voiceManager.speak(outcome.data)
                        }
                        is AiOutcome.Error -> {
                            repository.updateMessage(
                                id = streamMsgId,
                                text = "⚠️ No pude obtener respuesta de Pixo IA: ${outcome.message}",
                                intentId = PixoIntent.ERROR.id,
                                intentLabel = PixoIntent.ERROR.label
                            )
                            _toastMessage.value = outcome.message
                        }
                    }
                    return@launch
                }

                // 3. Offline path: local brain engine + local Wikipedia Room DB
                handleOfflineMessage(text, learnedSnapshot)
            } finally {
                _isThinking.value = false
            }
        }
    }

    private suspend fun handleOfflineMessage(text: String, learnedSnapshot: List<LearnedPhraseEntity>) {
        val localResp = LocalBrainEngine.classifyAndRespondLocally(text, learnedSnapshot)
        if (localResp != null) {
            when (localResp.toggleMusicAction) {
                "ON" -> musicEngine.setEnabled(true)
                "OFF" -> musicEngine.setEnabled(false)
                "NEXT" -> musicEngine.nextTrack()
            }
            var savedGameId: Long? = null
            if (localResp.gameSpec != null) {
                val entity = HtmlGameGenerator.generateEntity(localResp.gameSpec)
                savedGameId = repository.saveGame(entity)
            }
            repository.insertMessage(
                isUser = false,
                text = localResp.text,
                intentId = localResp.intent.id,
                intentLabel = localResp.intent.label,
                gameId = savedGameId
            )
            if (_autoSpeak.value) voiceManager.speak(localResp.text)
        } else if (LocalBrainEngine.looksEncyclopedicQuery(text)) {
            val topic = LocalBrainEngine.extractSearchTopic(text)
            val localWiki = repository.searchLocalWiki(topic)
                ?: repository.searchLocalWiki(text)
            if (localWiki != null) {
                val reply = "📖 **${localWiki.title}**\n${localWiki.extract}\n\n_(Guardado en tu memoria offline)_"
                repository.insertMessage(
                    isUser = false,
                    text = reply,
                    intentId = PixoIntent.WIKI_OFFLINE.id,
                    intentLabel = PixoIntent.WIKI_OFFLINE.label
                )
                if (_autoSpeak.value) voiceManager.speak(localWiki.extract)
            } else {
                val reply = "No tengo **«$topic»** guardado todavía y ahora mismo estás sin internet 📡\n\n" +
                    "Reconéctate para usar **Pixo IA** en línea, o toca **Enseñar** abajo para agregarlo tú mismo."
                repository.insertMessage(
                    isUser = false,
                    text = reply,
                    intentId = PixoIntent.FALLBACK.id,
                    intentLabel = "Offline"
                )
                if (_autoSpeak.value) voiceManager.speak(reply)
            }
        } else {
            sendWarmFallback(text)
        }
    }

    fun generateAiGame(prompt: String, existingGame: HtmlGameEntity? = null, postToChat: Boolean = true) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _isGeneratingAiGame.value) return
        viewModelScope.launch {
            if (postToChat && existingGame == null) {
                repository.insertMessage(
                    isUser = true,
                    text = "🎮 Crea un juego HTML5: $clean",
                    intentId = "USER",
                    intentLabel = "Tú"
                )
            }
            runAiGameGeneration(clean, existingGame, postToChat)
        }
    }

    private suspend fun runAiGameGeneration(
        prompt: String,
        existingGame: HtmlGameEntity?,
        postToChat: Boolean
    ) {
        if (!repository.isOnline()) {
            val offlineMsg = "Necesitas conexión a internet para que Pixo IA programe juegos complejos desde cero. Mientras tanto puedes usar las plantillas modulares offline."
            _toastMessage.value = offlineMsg
            if (postToChat) {
                repository.insertMessage(
                    isUser = false,
                    text = "📡 $offlineMsg",
                    intentId = PixoIntent.FALLBACK.id,
                    intentLabel = "Offline"
                )
            }
            return
        }

        _isGeneratingAiGame.value = true
        val initialStatus = if (existingGame != null) {
            "Pixo IA está mejorando «${existingGame.title}»…"
        } else {
            "Pixo IA está diseñando y programando tu juego HTML5…"
        }
        _aiGameStatus.value = initialStatus

        val progressMsgId = if (postToChat) {
            repository.insertMessage(
                isUser = false,
                text = "🛠️ **$initialStatus**\nEscribiendo código HTML5/Canvas personalizado en vivo…",
                intentId = "GEMINI_STREAM",
                intentLabel = PixoIntent.HTML_GAME.label
            )
        } else null

        var lastProgressUpdateMs = 0L
        var statusPrefix = initialStatus

        try {
            val outcome = geminiEngine.generateCustomHtmlGame(
                userPrompt = prompt,
                existingHtmlToModify = existingGame?.htmlCode,
                existingTitle = existingGame?.title,
                onStatusNote = { note ->
                    statusPrefix = note
                    _aiGameStatus.value = note
                },
                onProgressChars = { charCount ->
                    val now = System.currentTimeMillis()
                    if (charCount > 0 && now - lastProgressUpdateMs >= 350L) {
                        lastProgressUpdateMs = now
                        val statusText = "$statusPrefix ($charCount caracteres)"
                        _aiGameStatus.value = statusText
                        if (progressMsgId != null) {
                            viewModelScope.launch {
                                repository.updateMessage(
                                    id = progressMsgId,
                                    text = "🛠️ **$statusText**\nGenerando físicas, controles táctiles y gráficos en Canvas…",
                                    intentId = "GEMINI_STREAM",
                                    intentLabel = PixoIntent.HTML_GAME.label
                                )
                            }
                        }
                    }
                }
            )

            when (outcome) {
                is AiOutcome.Success -> {
                    val result = outcome.data
                    val entity = HtmlGameEntity(
                        id = existingGame?.id ?: 0L,
                        title = result.title,
                        genre = "ai_custom",
                        themeId = result.themeId,
                        difficulty = "IA",
                        playerEmoji = result.playerEmoji,
                        targetEmoji = result.targetEmoji,
                        description = result.description,
                        htmlCode = result.htmlCode,
                        createdAt = System.currentTimeMillis()
                    )
                    val savedId = if (existingGame != null && existingGame.id > 0L) {
                        repository.updateGame(entity)
                        existingGame.id
                    } else {
                        repository.saveGame(entity)
                    }
                    val saved = entity.copy(id = savedId)
                    val replyText = "${result.summaryNote}\n• **${saved.title}** — ${saved.description}\n\n_(Programado desde cero en HTML5 · Toca **Jugar**, **Mejorar con IA** o **Ver código**)_"

                    if (progressMsgId != null) {
                        repository.updateMessage(
                            id = progressMsgId,
                            text = replyText,
                            intentId = PixoIntent.HTML_GAME.id,
                            intentLabel = "Pixo IA · HTML5",
                            gameId = savedId
                        )
                    }
                    _dialogs.update {
                        it.copy(
                            showGameDesigner = false,
                            editingGame = null,
                            improvingGame = null,
                            playingGame = saved
                        )
                    }
                    _toastMessage.value = if (existingGame != null) "Juego mejorado con IA" else "¡Juego HTML5 creado con IA!"
                    if (_autoSpeak.value) voiceManager.speak("¡Listo! Ya programé ${saved.title}. ¡Toca para jugar!")
                }

                is AiOutcome.Error -> {
                    val errorMsg = "⚠️ No pude generar el juego HTML5: ${outcome.message}"
                    if (progressMsgId != null) {
                        repository.updateMessage(
                            id = progressMsgId,
                            text = errorMsg,
                            intentId = PixoIntent.ERROR.id,
                            intentLabel = PixoIntent.ERROR.label
                        )
                    }
                    _toastMessage.value = outcome.message
                }
            }
        } finally {
            _isGeneratingAiGame.value = false
            _aiGameStatus.value = null
        }
    }

    private suspend fun sendWarmFallback(originalText: String) {
        val reply = "¡Qué buena! Estás sin conexión y aún no tengo una respuesta guardada para eso 😅\n" +
            "Puedes tocar **Enseñar** para guardarla localmente, o reconectarte para hablar con **Pixo IA** en línea."
        repository.insertMessage(
            isUser = false,
            text = reply,
            intentId = PixoIntent.FALLBACK.id,
            intentLabel = PixoIntent.FALLBACK.label
        )
        if (_autoSpeak.value) voiceManager.speak("Estás sin conexión y aún no tengo esa respuesta guardada. Puedes enseñármela o reconectarte.")
    }

    fun clearChat() {
        viewModelScope.launch {
            voiceManager.stopSpeaking()
            repository.clearChat()
            repository.insertMessage(
                isUser = false,
                text = "¡Chat limpiecito como un canvas recién creado! ✨ ¿Qué inventamos hoy?",
                intentId = PixoIntent.GREETING.id,
                intentLabel = PixoIntent.GREETING.label
            )
        }
    }

    fun speakMessage(text: String) {
        voiceManager.speak(text)
    }

    fun stopSpeaking() {
        voiceManager.stopSpeaking()
    }

    fun toggleListening() {
        if (voiceManager.state.value.isListening) {
            voiceManager.stopListening()
        } else {
            voiceManager.startListening()
        }
    }

    fun reportMicPermissionDenied() {
        _toastMessage.value = "Necesito permiso de micrófono para escucharte. También puedes escribirme."
    }

    // --- Teaching Local Phrases ---
    fun openTeachSheet(editing: LearnedPhraseEntity? = null, prefillTrigger: String = "") {
        _dialogs.update {
            it.copy(showTeachSheet = true, editingPhrase = editing, prefillTrigger = prefillTrigger)
        }
    }

    fun closeTeachSheet() {
        _dialogs.update { it.copy(showTeachSheet = false, editingPhrase = null, prefillTrigger = "") }
    }

    fun saveLearnedPhrase(
        id: Long,
        trigger: String,
        keywordsCsv: String,
        response: String,
        category: TeachCategory
    ) {
        if (trigger.isBlank() || response.isBlank()) return
        viewModelScope.launch {
            repository.saveLearnedPhrase(
                id = id,
                triggerText = trigger,
                keywordsCsv = keywordsCsv,
                responseText = response,
                category = category.id
            )
            closeTeachSheet()
            _toastMessage.value = if (id > 0L) "Frase actualizada en memoria local" else "¡Aprendido! Guardado en memoria local"
        }
    }

    fun deleteLearnedPhrase(id: Long) {
        viewModelScope.launch {
            repository.deleteLearnedPhrase(id)
            _toastMessage.value = "Frase eliminada"
        }
    }

    // --- HTML5 Minigames ---
    fun openGameDesigner(editing: HtmlGameEntity? = null) {
        _dialogs.update { it.copy(showGameDesigner = true, editingGame = editing) }
    }

    fun closeGameDesigner() {
        _dialogs.update { it.copy(showGameDesigner = false, editingGame = null) }
    }

    fun createOrUpdateGame(spec: HtmlGameSpec, existingId: Long = 0, postToChat: Boolean = true) {
        viewModelScope.launch {
            val entity = HtmlGameGenerator.generateEntity(spec, existingId = existingId)
            val finalId = if (existingId > 0L) {
                repository.updateGame(entity)
                existingId
            } else {
                repository.saveGame(entity)
            }
            closeGameDesigner()
            val saved = entity.copy(id = finalId)
            if (postToChat && existingId == 0L) {
                repository.insertMessage(
                    isUser = false,
                    text = "¡Ta-dá! Diseñé **${saved.title}** (${spec.genre.label} · ${spec.theme.label} · ${spec.difficulty.label}) en HTML5 puro 🎮✨ ¡Toca **Jugar ahora**!",
                    intentId = PixoIntent.HTML_GAME.id,
                    intentLabel = PixoIntent.HTML_GAME.label,
                    gameId = finalId
                )
            }
            _dialogs.update { it.copy(playingGame = saved) }
            _toastMessage.value = if (existingId > 0L) "Minijuego actualizado" else "Minijuego HTML5 listo"
        }
    }

    fun openGamePlayer(game: HtmlGameEntity) {
        _dialogs.update { it.copy(playingGame = game) }
    }

    fun closeGamePlayer() {
        _dialogs.update { it.copy(playingGame = null) }
    }

    fun openGameCode(game: HtmlGameEntity) {
        _dialogs.update { it.copy(viewingCodeGame = game) }
    }

    fun closeGameCode() {
        _dialogs.update { it.copy(viewingCodeGame = null) }
    }

    fun openImproveGame(game: HtmlGameEntity) {
        _dialogs.update { it.copy(improvingGame = game) }
    }

    fun closeImproveGame() {
        _dialogs.update { it.copy(improvingGame = null) }
    }

    fun updateGameHtmlCode(game: HtmlGameEntity, newCode: String) {
        viewModelScope.launch {
            val updated = game.copy(htmlCode = newCode)
            repository.updateGame(updated)
            _dialogs.update {
                it.copy(
                    viewingCodeGame = null,
                    playingGame = updated
                )
            }
            _toastMessage.value = "Código HTML5 actualizado y ejecutando"
        }
    }

    fun deleteGame(id: Long) {
        viewModelScope.launch {
            repository.deleteGame(id)
            _toastMessage.value = "Minijuego eliminado"
        }
    }

    // --- Wiki Detail & On-Demand Download ---
    fun openWikiArticle(article: WikiArticleEntity) {
        _dialogs.update { it.copy(viewingWiki = article) }
    }

    fun closeWikiArticle() {
        _dialogs.update { it.copy(viewingWiki = null) }
    }

    fun downloadCustomWikiTopic(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            if (!repository.isOnline()) {
                _toastMessage.value = "Sin internet ahora mismo. Conéctate para descargar este tema."
                return@launch
            }
            val article = repository.fetchWikiOnDemand(query)
            if (article != null) {
                _toastMessage.value = "Guardado offline: ${article.title}"
                _dialogs.update { it.copy(viewingWiki = article) }
            } else {
                _toastMessage.value = "No encontré ese artículo en Wikipedia en español."
            }
        }
    }

    fun deleteWikiArticle(title: String) {
        viewModelScope.launch {
            repository.deleteWikiArticle(title)
            if (_dialogs.value.viewingWiki?.title == title) closeWikiArticle()
            _toastMessage.value = "Resumen eliminado"
        }
    }

    fun openMusicSheet() {
        _dialogs.update { it.copy(showMusicSheet = true) }
    }

    fun closeMusicSheet() {
        _dialogs.update { it.copy(showMusicSheet = false) }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
        musicEngine.release()
    }
}
