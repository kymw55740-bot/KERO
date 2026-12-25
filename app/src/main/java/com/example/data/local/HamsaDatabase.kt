package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.seed.CurriculumSeed

@Database(
    entities = [
        LessonEntity::class,
        SentenceEntity::class,
        VocabularyEntity::class,
        DailyStatEntity::class,
        PracticeLogEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HamsaDatabase : RoomDatabase() {
    abstract fun dao(): HamsaDao

    suspend fun ensureSeeded() {
        if (dao().countLessons() == 0) {
            dao().insertLessons(CurriculumSeed.lessons)
            dao().insertSentences(CurriculumSeed.sentences)
        }
    }

    companion object {
        @Volatile
        private var instance: HamsaDatabase? = null

        fun getInstance(context: Context): HamsaDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HamsaDatabase::class.java,
                    "hamsa_shadowing.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
