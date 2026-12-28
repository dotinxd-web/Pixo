package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isUser: Boolean,
    val text: String,
    val intentId: String = "SALUDO",
    val intentLabel: String = "Saludo",
    val gameId: Long? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "learned_phrases")
data class LearnedPhraseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val triggerText: String,
    val normalizedTrigger: String,
    val keywordsCsv: String = "",
    val responseText: String,
    val category: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wiki_articles")
data class WikiArticleEntity(
    @PrimaryKey val title: String,
    val normalizedTitle: String,
    val extract: String,
    val category: String,
    val sourceUrl: String = "",
    val fetchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "html_games")
data class HtmlGameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val genre: String,
    val themeId: String,
    val difficulty: String,
    val playerEmoji: String,
    val targetEmoji: String,
    val description: String,
    val htmlCode: String,
    val createdAt: Long = System.currentTimeMillis()
)
