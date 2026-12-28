package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeAll(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity): Long

    @Query("UPDATE chat_messages SET text = :text, intentId = :intentId, intentLabel = :intentLabel, gameId = :gameId WHERE id = :id")
    suspend fun updateMessage(id: Long, text: String, intentId: String, intentLabel: String, gameId: Long?)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun count(): Int
}

@Dao
interface LearnedPhraseDao {
    @Query("SELECT * FROM learned_phrases ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<LearnedPhraseEntity>>

    @Query("SELECT * FROM learned_phrases ORDER BY createdAt DESC")
    suspend fun getAllSnapshot(): List<LearnedPhraseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(phrase: LearnedPhraseEntity): Long

    @Update
    suspend fun update(phrase: LearnedPhraseEntity)

    @Query("DELETE FROM learned_phrases WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WikiArticleDao {
    @Query("SELECT * FROM wiki_articles ORDER BY fetchedAt DESC")
    fun observeAll(): Flow<List<WikiArticleEntity>>

    @Query("SELECT COUNT(*) FROM wiki_articles")
    fun observeCount(): Flow<Int>

    @Query("SELECT title FROM wiki_articles")
    suspend fun getDownloadedTitles(): List<String>

    @Query("SELECT * FROM wiki_articles WHERE normalizedTitle = :normalized LIMIT 1")
    suspend fun findExact(normalized: String): WikiArticleEntity?

    @Query("SELECT title, normalizedTitle, category FROM wiki_articles")
    suspend fun getIndexEntries(): List<WikiIndexEntry>

    @Query("SELECT * FROM wiki_articles WHERE title = :title LIMIT 1")
    suspend fun getByTitle(title: String): WikiArticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(article: WikiArticleEntity)

    @Query("DELETE FROM wiki_articles WHERE title = :title")
    suspend fun deleteByTitle(title: String)
}

data class WikiIndexEntry(
    val title: String,
    val normalizedTitle: String,
    val category: String
)

@Dao
interface HtmlGameDao {
    @Query("SELECT * FROM html_games ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<HtmlGameEntity>>

    @Query("SELECT * FROM html_games WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): HtmlGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(game: HtmlGameEntity): Long

    @Update
    suspend fun update(game: HtmlGameEntity)

    @Query("DELETE FROM html_games WHERE id = :id")
    suspend fun deleteById(id: Long)
}
