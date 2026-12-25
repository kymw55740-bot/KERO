package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val levelCode: String,
    val topicKey: String,
    val unitOrder: Int,
    val lessonOrder: Int,
    val isCustom: Boolean = false,
    val estimatedMinutes: Int = 5,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "sentences",
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("lessonId")],
)
data class SentenceEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val orderIndex: Int,
    val englishText: String,
    val arabicTranslation: String,
    val ipaGuide: String,
    val syllablesGuide: String,
    val stressedWords: String,
    val linkingNotes: String,
    val connectedSpeechNotes: String,
    val intonationNotes: String,
    val contractionsNotes: String,
    val isMastered: Boolean = false,
    val isSaved: Boolean = false,
    val practiceCount: Int = 0,
    val bestAccuracy: Int = -1,
    val lastRecordingPath: String? = null,
    val lastRecognizedText: String? = null,
    val lastPracticedAt: Long = 0L,
)

@Entity(
    tableName = "vocabulary",
    indices = [Index(value = ["normalizedWord"], unique = true)],
)
data class VocabularyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val normalizedWord: String,
    val meaningAr: String,
    val ipa: String,
    val exampleEn: String,
    val exampleAr: String,
    val sourceLessonId: String? = null,
    val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "daily_stats")
data class DailyStatEntity(
    @PrimaryKey val dateKey: String,
    val practiceSeconds: Int = 0,
    val sentencesPracticed: Int = 0,
    val repeatsCount: Int = 0,
    val accuracySum: Int = 0,
    val accuracySamples: Int = 0,
)

@Entity(tableName = "practice_logs")
data class PracticeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sentenceId: String,
    val levelCode: String,
    val accuracyPercent: Int,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis(),
)

data class LessonWithCounts(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val levelCode: String,
    val topicKey: String,
    val unitOrder: Int,
    val lessonOrder: Int,
    val isCustom: Boolean,
    val estimatedMinutes: Int,
    val totalSentences: Int,
    val masteredSentences: Int,
    val practicedSentences: Int,
)

data class SavedSentenceItem(
    val id: String,
    val lessonId: String,
    val lessonTitleAr: String,
    val levelCode: String,
    val englishText: String,
    val arabicTranslation: String,
    val isMastered: Boolean,
    val bestAccuracy: Int,
    val orderIndex: Int,
)
