package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatMessageEntity::class,
        LearnedPhraseEntity::class,
        WikiArticleEntity::class,
        HtmlGameEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PixoDatabase : RoomDatabase() {
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun learnedPhraseDao(): LearnedPhraseDao
    abstract fun wikiArticleDao(): WikiArticleDao
    abstract fun htmlGameDao(): HtmlGameDao

    companion object {
        @Volatile
        private var INSTANCE: PixoDatabase? = null

        fun getInstance(context: Context): PixoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PixoDatabase::class.java,
                    "pixo_offline_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
