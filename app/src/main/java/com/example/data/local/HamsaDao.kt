package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HamsaDao {

    @Query(
        """
        SELECT l.id, l.titleAr, l.titleEn, l.descriptionAr, l.levelCode, l.topicKey,
               l.unitOrder, l.lessonOrder, l.isCustom, l.estimatedMinutes,
               COUNT(s.id) AS totalSentences,
               COALESCE(SUM(CASE WHEN s.isMastered = 1 THEN 1 ELSE 0 END), 0) AS masteredSentences,
               COALESCE(SUM(CASE WHEN s.practiceCount > 0 THEN 1 ELSE 0 END), 0) AS practicedSentences
        FROM lessons l
        LEFT JOIN sentences s ON s.lessonId = l.id
        GROUP BY l.id
        ORDER BY l.isCustom DESC, l.unitOrder ASC, l.lessonOrder ASC
        """
    )
    fun observeLessonsWithCounts(): Flow<List<LessonWithCounts>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    fun observeLessonById(lessonId: String): Flow<LessonEntity?>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: String): LessonEntity?

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun countLessons(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(lesson: LessonEntity)

    @Query("DELETE FROM lessons WHERE id = :lessonId AND isCustom = 1")
    suspend fun deleteCustomLesson(lessonId: String)

    @Query("SELECT * FROM sentences WHERE lessonId = :lessonId ORDER BY orderIndex ASC")
    fun observeSentencesForLesson(lessonId: String): Flow<List<SentenceEntity>>

    @Query("SELECT * FROM sentences")
    fun observeAllSentences(): Flow<List<SentenceEntity>>

    @Query(
        """
        SELECT s.id, s.lessonId, l.titleAr AS lessonTitleAr, l.levelCode,
               s.englishText, s.arabicTranslation, s.isMastered, s.bestAccuracy, s.orderIndex
        FROM sentences s
        INNER JOIN lessons l ON l.id = s.lessonId
        WHERE s.isSaved = 1
        ORDER BY s.lastPracticedAt DESC, s.orderIndex ASC
        """
    )
    fun observeSavedSentences(): Flow<List<SavedSentenceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentences(sentences: List<SentenceEntity>)

    @Query("UPDATE sentences SET isMastered = :mastered WHERE id = :sentenceId")
    suspend fun updateMastered(sentenceId: String, mastered: Boolean)

    @Query("UPDATE sentences SET isSaved = :saved WHERE id = :sentenceId")
    suspend fun updateSaved(sentenceId: String, saved: Boolean)

    @Query(
        """
        UPDATE sentences
        SET practiceCount = practiceCount + :repeatsAdded,
            lastPracticedAt = :timestamp
        WHERE id = :sentenceId
        """
    )
    suspend fun recordPractice(sentenceId: String, repeatsAdded: Int, timestamp: Long)

    @Query("UPDATE sentences SET lastRecordingPath = :path WHERE id = :sentenceId")
    suspend fun updateRecordingPath(sentenceId: String, path: String?)

    @Query(
        """
        UPDATE sentences
        SET lastRecognizedText = :recognizedText,
            bestAccuracy = CASE WHEN :accuracy > bestAccuracy THEN :accuracy ELSE bestAccuracy END,
            lastPracticedAt = :timestamp
        WHERE id = :sentenceId
        """
    )
    suspend fun updateRecognitionResult(
        sentenceId: String,
        recognizedText: String,
        accuracy: Int,
        timestamp: Long,
    )

    @Query("SELECT * FROM vocabulary ORDER BY savedAt DESC")
    fun observeVocabulary(): Flow<List<VocabularyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocabulary(entity: VocabularyEntity)

    @Query("DELETE FROM vocabulary WHERE normalizedWord = :normalizedWord")
    suspend fun deleteVocabularyByWord(normalizedWord: String)

    @Query("SELECT * FROM daily_stats ORDER BY dateKey DESC")
    fun observeAllDailyStats(): Flow<List<DailyStatEntity>>

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyStat(dateKey: String): DailyStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStat(stat: DailyStatEntity)

    @Insert
    suspend fun insertPracticeLog(log: PracticeLogEntity)

    @Query("SELECT * FROM practice_logs ORDER BY timestamp DESC LIMIT 100")
    fun observeRecentLogs(): Flow<List<PracticeLogEntity>>
}
