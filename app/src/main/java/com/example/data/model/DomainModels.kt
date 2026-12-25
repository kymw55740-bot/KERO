package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LevelA1Color
import com.example.ui.theme.LevelA2Color
import com.example.ui.theme.LevelB1Color
import com.example.ui.theme.LevelB2Color
import com.example.ui.theme.LevelC1Color

enum class CefrLevel(
    val code: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeColor: Color,
) {
    A1("A1", "مبتدئ", "جمل قصيرة وتواصل أساسي", LevelA1Color),
    A2("A2", "مبتدئ متقدم", "مواقف يومية مألوفة", LevelA2Color),
    B1("B1", "متوسط", "حوارات طبيعية وتعبير واضح", LevelB1Color),
    B2("B2", "متوسط متقدم", "طلاقة ومناقشة أفكار متنوعة", LevelB2Color),
    C1("C1", "متقدم", "خطاب مهني وأكاديمي متقن", LevelC1Color);

    companion object {
        fun fromCode(code: String): CefrLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: A1
    }
}

enum class LessonTopic(val key: String, val labelAr: String) {
    GREETINGS("greetings", "التعارف والمحادثات"),
    FAMILY("family", "الأسرة والأصدقاء"),
    FOOD("food", "الطعام والشراب"),
    WORK_STUDY("work_study", "العمل والدراسة"),
    TRAVEL("travel", "السفر والمواصلات"),
    SHOPPING("shopping", "التسوق"),
    HEALTH("health", "الصحة اليومية"),
    DAILY_LIFE("daily_life", "مواقف يومية"),
    BUSINESS("business", "تعاملات العمل"),
    ACADEMIC("academic", "المحادثات الأكاديمية"),
    CUSTOM("custom", "دروسي المخصصة");

    companion object {
        fun fromKey(key: String): LessonTopic =
            entries.firstOrNull { it.key == key } ?: DAILY_LIFE
    }
}

enum class ThemeMode(val key: String, val labelAr: String) {
    SYSTEM("system", "تلقائي"),
    LIGHT("light", "نهاري"),
    DARK("dark", "ليلي");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class AccentPreference(val tag: String, val labelAr: String, val shortLabel: String) {
    US("en-US", "أمريكية", "US"),
    UK("en-GB", "بريطانية", "UK");

    companion object {
        fun fromTag(tag: String): AccentPreference =
            if (tag.equals("en-GB", ignoreCase = true)) UK else US
    }
}

enum class VoiceGenderPreference(val key: String, val labelAr: String) {
    ANY("any", "تلقائي"),
    FEMALE("female", "صوت امرأة"),
    MALE("male", "صوت رجل");

    companion object {
        fun fromKey(key: String): VoiceGenderPreference =
            entries.firstOrNull { it.key == key } ?: ANY
    }
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: AccentPreference = AccentPreference.US,
    val voiceGender: VoiceGenderPreference = VoiceGenderPreference.ANY,
    val preferredVoiceName: String = "",
    val speechRate: Float = 0.9f,
    val repeatCount: Int = 2,
    val pauseSeconds: Float = 2.0f,
    val dailyGoalMinutes: Int = 15,
    val lastLessonId: String = "a1_greetings_1",
)

data class WordLookupInfo(
    val word: String,
    val normalizedWord: String,
    val meaningAr: String,
    val ipa: String,
    val exampleEn: String,
    val exampleAr: String,
    val syllableHint: String,
    val isInDictionary: Boolean,
)

enum class WordMatchStatus {
    MATCHED,
    CLOSE,
    MISSED,
}

data class AlignedWord(
    val originalWord: String,
    val spokenWord: String?,
    val status: WordMatchStatus,
)

data class PronunciationResult(
    val spokenText: String,
    val alignedWords: List<AlignedWord>,
    val extraWords: List<String>,
    val matchedCount: Int,
    val totalCount: Int,
    val accuracyPercent: Int,
    val suggestionsAr: List<String>,
)

data class LevelProgressSummary(
    val level: CefrLevel,
    val totalSentences: Int,
    val practicedSentences: Int,
    val masteredSentences: Int,
    val averageAccuracy: Int,
)

data class DashboardStats(
    val practicedSentences: Int = 0,
    val masteredSentences: Int = 0,
    val totalSentences: Int = 0,
    val totalRepeats: Int = 0,
    val todayPracticeSeconds: Int = 0,
    val streakDays: Int = 0,
    val averageAccuracy: Int = 0,
    val levelSummaries: List<LevelProgressSummary> = emptyList(),
)
