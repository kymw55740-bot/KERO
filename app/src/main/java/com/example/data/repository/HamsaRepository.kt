package com.example.data.repository

import com.example.data.local.DailyStatEntity
import com.example.data.local.HamsaDao
import com.example.data.local.LessonEntity
import com.example.data.local.LessonWithCounts
import com.example.data.local.PracticeLogEntity
import com.example.data.local.SavedSentenceItem
import com.example.data.local.SentenceEntity
import com.example.data.local.VocabularyEntity
import com.example.data.model.CefrLevel
import com.example.data.model.DashboardStats
import com.example.data.model.LevelProgressSummary
import com.example.data.model.WordLookupInfo
import com.example.data.seed.DictionarySeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class HamsaRepository(private val dao: HamsaDao) {

    val lessonsFlow: Flow<List<LessonWithCounts>> = dao.observeLessonsWithCounts()
    val savedSentencesFlow: Flow<List<SavedSentenceItem>> = dao.observeSavedSentences()
    val vocabularyFlow: Flow<List<VocabularyEntity>> = dao.observeVocabulary()
    val dailyStatsFlow: Flow<List<DailyStatEntity>> = dao.observeAllDailyStats()

    val dashboardStatsFlow: Flow<DashboardStats> = combine(
        dao.observeAllSentences(),
        dao.observeLessonsWithCounts(),
        dao.observeAllDailyStats(),
    ) { sentences, lessons, dailyStats ->
        val lessonLevelMap = lessons.associate { it.id to it.levelCode }
        val practiced = sentences.count { it.practiceCount > 0 }
        val mastered = sentences.count { it.isMastered }
        val totalRepeats = sentences.sumOf { it.practiceCount }
        val todayKey = currentDateKey()
        val todaySeconds = dailyStats.firstOrNull { it.dateKey == todayKey }?.practiceSeconds ?: 0
        val streak = calculateStreak(dailyStats)

        val scoredSentences = sentences.filter { it.bestAccuracy >= 0 }
        val avgAccuracy = if (scoredSentences.isNotEmpty()) {
            scoredSentences.map { it.bestAccuracy }.average().toInt()
        } else 0

        val levelSummaries = CefrLevel.entries.map { level ->
            val levelSentences = sentences.filter { lessonLevelMap[it.lessonId] == level.code }
            val levelScored = levelSentences.filter { it.bestAccuracy >= 0 }
            LevelProgressSummary(
                level = level,
                totalSentences = levelSentences.size,
                practicedSentences = levelSentences.count { it.practiceCount > 0 },
                masteredSentences = levelSentences.count { it.isMastered },
                averageAccuracy = if (levelScored.isNotEmpty()) {
                    levelScored.map { it.bestAccuracy }.average().toInt()
                } else 0,
            )
        }

        DashboardStats(
            practicedSentences = practiced,
            masteredSentences = mastered,
            totalSentences = sentences.size,
            totalRepeats = totalRepeats,
            todayPracticeSeconds = todaySeconds,
            streakDays = streak,
            averageAccuracy = avgAccuracy,
            levelSummaries = levelSummaries,
        )
    }

    fun observeLesson(lessonId: String): Flow<LessonEntity?> = dao.observeLessonById(lessonId)
    fun observeSentences(lessonId: String): Flow<List<SentenceEntity>> =
        dao.observeSentencesForLesson(lessonId)

    suspend fun setMastered(sentenceId: String, mastered: Boolean) {
        dao.updateMastered(sentenceId, mastered)
    }

    suspend fun setSaved(sentenceId: String, saved: Boolean) {
        dao.updateSaved(sentenceId, saved)
    }

    suspend fun recordPracticeActivity(
        sentenceId: String,
        levelCode: String,
        repeatsAdded: Int,
        durationSeconds: Int,
        accuracyPercent: Int? = null,
    ) {
        val now = System.currentTimeMillis()
        dao.recordPractice(sentenceId, repeatsAdded, now)

        val todayKey = currentDateKey()
        val existing = dao.getDailyStat(todayKey) ?: DailyStatEntity(dateKey = todayKey)
        val updated = existing.copy(
            practiceSeconds = existing.practiceSeconds + durationSeconds.coerceAtLeast(1),
            sentencesPracticed = existing.sentencesPracticed + 1,
            repeatsCount = existing.repeatsCount + repeatsAdded,
            accuracySum = existing.accuracySum + (accuracyPercent ?: 0),
            accuracySamples = existing.accuracySamples + if (accuracyPercent != null) 1 else 0,
        )
        dao.upsertDailyStat(updated)

        dao.insertPracticeLog(
            PracticeLogEntity(
                sentenceId = sentenceId,
                levelCode = levelCode,
                accuracyPercent = accuracyPercent ?: -1,
                durationSeconds = durationSeconds.coerceAtLeast(1),
                timestamp = now,
            )
        )
    }

    suspend fun saveRecordingPath(sentenceId: String, path: String?) {
        dao.updateRecordingPath(sentenceId, path)
    }

    suspend fun saveRecognitionResult(
        sentenceId: String,
        levelCode: String,
        recognizedText: String,
        accuracy: Int,
        durationSeconds: Int,
    ) {
        val now = System.currentTimeMillis()
        dao.updateRecognitionResult(sentenceId, recognizedText, accuracy, now)
        recordPracticeActivity(
            sentenceId = sentenceId,
            levelCode = levelCode,
            repeatsAdded = 1,
            durationSeconds = durationSeconds,
            accuracyPercent = accuracy,
        )
    }

    suspend fun saveVocabularyWord(info: WordLookupInfo, customMeaningAr: String, lessonId: String?) {
        val finalMeaning = customMeaningAr.trim().ifEmpty { info.meaningAr.ifEmpty { "كلمة محفوظة" } }
        dao.upsertVocabulary(
            VocabularyEntity(
                word = info.word,
                normalizedWord = info.normalizedWord,
                meaningAr = finalMeaning,
                ipa = info.ipa,
                exampleEn = info.exampleEn,
                exampleAr = info.exampleAr,
                sourceLessonId = lessonId,
                savedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun removeVocabularyWord(normalizedWord: String) {
        dao.deleteVocabularyByWord(normalizedWord)
    }

    suspend fun createCustomLesson(
        titleAr: String,
        levelCode: String,
        rawEnglishText: String,
        optionalArabicNotes: String,
    ): String? {
        val splitSentences = splitEnglishIntoSentences(rawEnglishText)
        if (splitSentences.isEmpty()) return null

        val lessonId = "custom_${UUID.randomUUID().toString().take(8)}"
        val arabicLines = optionalArabicNotes
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val lesson = LessonEntity(
            id = lessonId,
            titleAr = titleAr.trim().ifEmpty { "درس مخصص" },
            titleEn = "Custom Shadowing Practice",
            descriptionAr = "درس مخصص تم إنشاؤه من نصك (${splitSentences.size} جمل).",
            levelCode = levelCode,
            topicKey = "custom",
            unitOrder = 99,
            lessonOrder = 0,
            isCustom = true,
            estimatedMinutes = (splitSentences.size).coerceAtLeast(2).coerceAtMost(20),
        )

        val entities = splitSentences.mapIndexed { idx, sentence ->
            val words = sentence.split(Regex("\\s+")).filter { it.isNotBlank() }
            val syllables = words.joinToString(" • ") { DictionarySeed.estimateSyllables(it) }
            val stressed = words
                .filter { DictionarySeed.normalize(it).length >= 5 }
                .take(4)
                .joinToString(" • ") { it.uppercase(Locale.ENGLISH).replace(Regex("[^A-Z']"), "") }
                .ifBlank { "الكلمات المفتاحية داخل الجملة" }

            val contractionsFound = words.filter { it.contains("'") }
            val contractionNote = if (contractionsFound.isNotEmpty()) {
                "اختصارات موجودة في الجملة: ${contractionsFound.joinToString("، ")} — انطقها كمقطع متصل واحد."
            } else {
                "لا توجد اختصارات كتابية؛ ركّز على إيقاع الجملة الطبيعي."
            }

            SentenceEntity(
                id = "${lessonId}_$idx",
                lessonId = lessonId,
                orderIndex = idx,
                englishText = sentence,
                arabicTranslation = arabicLines.getOrNull(idx)
                    ?: "نص مخصص — اضغط على أي كلمة لمعرفة معناها والنطق الصوتي.",
                ipaGuide = "تحليل تلقائي تقريبي — استمع للنطق الأصلي لمطابقة النبرة.",
                syllablesGuide = syllables,
                stressedWords = stressed,
                linkingNotes = "اربط نهاية كل كلمة ساكنة ببداية الكلمة التالية إذا بدأت بحرف متحرك.",
                connectedSpeechNotes = "خفّف الكلمات الوظيفية القصيرة (to, a, the, of, and) عند الترديد السريع.",
                intonationNotes = if (sentence.trimEnd().endsWith("?")) {
                    "تنتهي بعلامة استفهام: جرّب رفع النبرة قليلاً لأسئلة Yes/No أو خفضها لأسئلة Wh."
                } else {
                    "جملة خبرية: حافظ على نغمة متزنة تنخفض بهدوء في الكلمة الأخيرة."
                },
                contractionsNotes = contractionNote,
            )
        }

        dao.insertLesson(lesson)
        dao.insertSentences(entities)
        return lessonId
    }

    suspend fun deleteCustomLesson(lessonId: String) {
        dao.deleteCustomLesson(lessonId)
    }

    companion object {
        fun currentDateKey(date: Date = Date()): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
        }

        fun splitEnglishIntoSentences(rawText: String): List<String> {
            val cleaned = rawText
                .replace("\r\n", "\n")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (cleaned.isEmpty()) return emptyList()

            val protected = cleaned
                .replace(Regex("\\b(Mr|Mrs|Ms|Dr|Prof|St|Jr|Sr|e\\.g|i\\.e|etc)\\.", RegexOption.IGNORE_CASE)) {
                    it.value.dropLast(1) + "<DOT>"
                }

            val parts = protected
                .split(Regex("(?<=[.!?])\\s+"))
                .map { it.replace("<DOT>", ".").trim() }
                .filter { it.length >= 2 }

            return if (parts.isNotEmpty()) parts else listOf(cleaned)
        }

        fun calculateStreak(stats: List<DailyStatEntity>): Int {
            val activeDates = stats
                .filter { it.practiceSeconds > 0 || it.sentencesPracticed > 0 }
                .map { it.dateKey }
                .toSet()
            if (activeDates.isEmpty()) return 0

            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val cal = Calendar.getInstance()
            val today = fmt.format(cal.time)
            if (today !in activeDates) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                if (fmt.format(cal.time) !in activeDates) return 0
            }

            var streak = 0
            while (fmt.format(cal.time) in activeDates) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            return streak
        }
    }
}
