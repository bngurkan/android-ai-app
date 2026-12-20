package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SurahEntity::class,
        VerseEntity::class,
        HadithEntity::class,
        TafsirEntity::class,
        FiqhTopicEntity::class,
        DailyVerseEntity::class,
        BookmarkEntity::class,
        QuestionHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HakikatDatabase : RoomDatabase() {
    abstract fun hakikatDao(): HakikatDao

    companion object {
        @Volatile
        private var INSTANCE: HakikatDatabase? = null

        fun getInstance(context: Context): HakikatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HakikatDatabase::class.java,
                    "hakikat_knowledge.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
