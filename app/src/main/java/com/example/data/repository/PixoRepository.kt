package com.example.data.repository

import com.example.data.local.ChatMessageEntity
import com.example.data.local.HtmlGameEntity
import com.example.data.local.LearnedPhraseEntity
import com.example.data.local.PixoDatabase
import com.example.data.local.WikiArticleEntity
import com.example.data.wiki.WikiSyncManager
import com.example.data.wiki.WikiSyncState
import com.example.engine.TextUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class PixoRepository(
    private val db: PixoDatabase,
    private val wikiSyncManager: WikiSyncManager
) {
    val messagesFlow: Flow<List<ChatMessageEntity>> = db.chatMessageDao().observeAll()
    val learnedPhrasesFlow: Flow<List<LearnedPhraseEntity>> = db.learnedPhraseDao().observeAll()
    val wikiArticlesFlow: Flow<List<WikiArticleEntity>> = db.wikiArticleDao().observeAll()
    val wikiCountFlow: Flow<Int> = db.wikiArticleDao().observeCount()
    val gamesFlow: Flow<List<HtmlGameEntity>> = db.htmlGameDao().observeAll()
    val wikiSyncState: StateFlow<WikiSyncState> = wikiSyncManager.syncState

    fun isOnline(): Boolean = wikiSyncManager.hasNetworkConnection()

    fun startWikiSyncIfEligible() = wikiSyncManager.startIfEligible()
    fun pauseWikiSync() = wikiSyncManager.pause()
    fun resumeWikiSync() = wikiSyncManager.resume()
    fun refreshWikiStatus() = wikiSyncManager.refreshStatusOnly()

    suspend fun messageCount(): Int = db.chatMessageDao().count()

    suspend fun insertMessage(
        isUser: Boolean,
        text: String,
        intentId: String,
        intentLabel: String,
        gameId: Long? = null
    ): Long {
        return db.chatMessageDao().insert(
            ChatMessageEntity(
                isUser = isUser,
                text = text,
                intentId = intentId,
                intentLabel = intentLabel,
                gameId = gameId,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateMessage(
        id: Long,
        text: String,
        intentId: String,
        intentLabel: String,
        gameId: Long? = null
    ) {
        db.chatMessageDao().updateMessage(
            id = id,
            text = text,
            intentId = intentId,
            intentLabel = intentLabel,
            gameId = gameId
        )
    }

    suspend fun clearChat() = db.chatMessageDao().clearAll()

    suspend fun getLearnedSnapshot(): List<LearnedPhraseEntity> = db.learnedPhraseDao().getAllSnapshot()

    suspend fun saveLearnedPhrase(
        id: Long = 0,
        triggerText: String,
        keywordsCsv: String,
        responseText: String,
        category: String
    ): Long {
        val cleanTrigger = triggerText.trim()
        val cleanResponse = responseText.trim()
        val cleanKeywords = keywordsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(", ")
        val entity = LearnedPhraseEntity(
            id = id,
            triggerText = cleanTrigger,
            normalizedTrigger = TextUtils.normalize(cleanTrigger),
            keywordsCsv = cleanKeywords,
            responseText = cleanResponse,
            category = category,
            createdAt = System.currentTimeMillis()
        )
        return if (id > 0L) {
            db.learnedPhraseDao().update(entity)
            id
        } else {
            db.learnedPhraseDao().insert(entity)
        }
    }

    suspend fun deleteLearnedPhrase(id: Long) = db.learnedPhraseDao().deleteById(id)

    suspend fun searchLocalWiki(query: String): WikiArticleEntity? {
        val normalized = TextUtils.normalize(query)
        if (normalized.length < 2) return null

        db.wikiArticleDao().findExact(normalized)?.let { return it }

        val tokens = TextUtils.tokenize(query)
        if (tokens.isEmpty()) return null

        val indexEntries = db.wikiArticleDao().getIndexEntries()
        var bestTitle: String? = null
        var bestScore = 0.0

        for (entry in indexEntries) {
            val titleNorm = entry.normalizedTitle
            val titleTokens = TextUtils.tokenize(titleNorm)
            var score = 0.0

            if (normalized.contains(titleNorm) && titleNorm.length >= 3) {
                score += 6.0
            } else if (titleNorm.contains(normalized) && normalized.length >= 3) {
                score += 5.0
            }

            for (tok in tokens) {
                if (tok in titleTokens) {
                    score += 3.0
                } else if (tok.length >= 4 && titleNorm.contains(tok)) {
                    score += 1.5
                }
            }

            if (score > bestScore) {
                bestScore = score
                bestTitle = entry.title
            }
        }

        return if (bestTitle != null && bestScore >= 3.0) {
            db.wikiArticleDao().getByTitle(bestTitle)
        } else {
            null
        }
    }

    suspend fun fetchWikiOnDemand(query: String): WikiArticleEntity? =
        wikiSyncManager.fetchSingleTopicOnDemand(query)

    suspend fun deleteWikiArticle(title: String) = db.wikiArticleDao().deleteByTitle(title)

    suspend fun saveGame(game: HtmlGameEntity): Long = db.htmlGameDao().insert(game)

    suspend fun updateGame(game: HtmlGameEntity) = db.htmlGameDao().update(game)

    suspend fun getGameById(id: Long): HtmlGameEntity? = db.htmlGameDao().getById(id)

    suspend fun deleteGame(id: Long) = db.htmlGameDao().deleteById(id)
}
