package com.example

import com.example.audio.PronunciationAnalyzer
import com.example.data.local.DailyStatEntity
import com.example.data.model.WordMatchStatus
import com.example.data.repository.HamsaRepository
import com.example.data.seed.DictionarySeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class HamsaCoreUnitTest {

    @Test
    fun pronunciationAnalyzer_exactAndContractionMatch() {
        val result = PronunciationAnalyzer.analyze(
            originalSentence = "I'm learning English every day.",
            spokenText = "I am learning English every day",
        )
        assertEquals(100, result.accuracyPercent)
        assertEquals(5, result.matchedCount)
        assertTrue(result.alignedWords.all { it.status == WordMatchStatus.MATCHED })
    }

    @Test
    fun pronunciationAnalyzer_flagsMissedWordAndSuggestsTip() {
        val result = PronunciationAnalyzer.analyze(
            originalSentence = "Thank you so much for your receipt.",
            spokenText = "Thank you so much for",
        )
        assertTrue(result.accuracyPercent in 60..80)
        assertEquals(
            WordMatchStatus.MISSED,
            result.alignedWords.last().status,
        )
        assertTrue(result.suggestionsAr.isNotEmpty())
    }

    @Test
    fun sentenceSplitter_preservesAbbreviations() {
        val sentences = HamsaRepository.splitEnglishIntoSentences(
            "Dr. Smith arrived early today. Did you see him? Yes, I'm here!"
        )
        assertEquals(3, sentences.size)
        assertTrue(sentences[0].startsWith("Dr. Smith"))
    }

    @Test
    fun dictionaryLookup_findsKnownWordWithIpaAndExample() {
        val info = DictionarySeed.lookup("Delicious!")
        assertTrue(info.isInDictionary)
        assertEquals("delicious", info.normalizedWord)
        assertEquals("لذيذ", info.meaningAr)
        assertTrue(info.ipa.isNotBlank())
    }

    @Test
    fun streakCalculation_countsConsecutiveDaysIncludingToday() {
        val cal = Calendar.getInstance()
        val today = HamsaRepository.currentDateKey(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = HamsaRepository.currentDateKey(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val twoDaysAgo = HamsaRepository.currentDateKey(cal.time)

        val stats = listOf(
            DailyStatEntity(today, practiceSeconds = 120, sentencesPracticed = 3),
            DailyStatEntity(yesterday, practiceSeconds = 300, sentencesPracticed = 5),
            DailyStatEntity(twoDaysAgo, practiceSeconds = 60, sentencesPracticed = 1),
        )
        assertEquals(3, HamsaRepository.calculateStreak(stats))
    }
}
