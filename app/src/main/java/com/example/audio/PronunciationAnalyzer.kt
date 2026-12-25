package com.example.audio

import com.example.data.model.AlignedWord
import com.example.data.model.PronunciationResult
import com.example.data.model.WordMatchStatus
import kotlin.math.min

object PronunciationAnalyzer {

    private val contractionExpansions = mapOf(
        "i'm" to listOf("i", "am"),
        "you're" to listOf("you", "are"),
        "we're" to listOf("we", "are"),
        "they're" to listOf("they", "are"),
        "she's" to listOf("she", "is"),
        "he's" to listOf("he", "is"),
        "it's" to listOf("it", "is"),
        "that's" to listOf("that", "is"),
        "there's" to listOf("there", "is"),
        "i'll" to listOf("i", "will"),
        "we'll" to listOf("we", "will"),
        "i'd" to listOf("i", "would"),
        "i've" to listOf("i", "have"),
        "can't" to listOf("cannot"),
        "didn't" to listOf("did", "not"),
        "don't" to listOf("do", "not"),
        "doesn't" to listOf("does", "not"),
        "let's" to listOf("let", "us"),
    )

    private val silentLetterWords = mapOf(
        "honest" to "حرف h في honest صامت",
        "listens" to "حرف t في listens صامت",
        "receipt" to "حرف p في receipt صامت",
        "often" to "حرف t في often غالباً صامت",
        "wrap" to "حرف w في wrap صامت",
        "align" to "حرف g في align صامت",
        "subtle" to "حرف b في subtle صامت",
        "though" to "حرفا gh في though صامتان",
        "enough" to "حرفا gh في enough يُلفظان /f/",
        "headache" to "حرفا ch في headache يُلفظان /k/",
    )

    fun analyze(originalSentence: String, spokenText: String): PronunciationResult {
        val originalDisplayWords = originalSentence
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        val originalNorms = originalDisplayWords.map { cleanToken(it) }
        val spokenRawWords = spokenText
            .split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.isNotBlank() }
        val spokenNorms = normalizeSpokenWithContractions(spokenRawWords)

        val n = originalNorms.size
        val m = spokenNorms.size

        // LCS alignment DP
        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) {
            for (j in m - 1 downTo 0) {
                dp[i][j] = if (isExactOrExpandedMatch(originalNorms[i], spokenNorms, j) > 0) {
                    1 + dp[i + 1][j + isExactOrExpandedMatch(originalNorms[i], spokenNorms, j)]
                } else {
                    maxOf(dp[i + 1][j], dp[i][j + 1])
                }
            }
        }

        val aligned = mutableListOf<AlignedWord>()
        val usedSpokenIndices = mutableSetOf<Int>()
        var i = 0
        var j = 0
        while (i < n) {
            val matchSpan = if (j < m) isExactOrExpandedMatch(originalNorms[i], spokenNorms, j) else 0
            if (matchSpan > 0) {
                val matchedText = spokenNorms.subList(j, j + matchSpan).joinToString(" ")
                repeat(matchSpan) { usedSpokenIndices.add(j + it) }
                aligned.add(AlignedWord(originalDisplayWords[i], matchedText, WordMatchStatus.MATCHED))
                i++
                j += matchSpan
            } else if (j < m && dp[i][j + 1] > dp[i + 1][j]) {
                j++
            } else {
                // Check nearby close phonetic match among unused spoken tokens
                val closeIdx = findCloseMatch(originalNorms[i], spokenNorms, usedSpokenIndices, j)
                if (closeIdx != null) {
                    usedSpokenIndices.add(closeIdx)
                    aligned.add(
                        AlignedWord(
                            originalWord = originalDisplayWords[i],
                            spokenWord = spokenNorms[closeIdx],
                            status = WordMatchStatus.CLOSE,
                        )
                    )
                } else {
                    aligned.add(
                        AlignedWord(
                            originalWord = originalDisplayWords[i],
                            spokenWord = null,
                            status = WordMatchStatus.MISSED,
                        )
                    )
                }
                i++
            }
        }

        val extraWords = spokenNorms.filterIndexed { idx, _ -> idx !in usedSpokenIndices }
        val matchedCount = aligned.count { it.status == WordMatchStatus.MATCHED }
        val closeCount = aligned.count { it.status == WordMatchStatus.CLOSE }
        val scoreFloat = if (n == 0) 0f else ((matchedCount + closeCount * 0.5f) / n) * 100f
        val accuracy = scoreFloat.toInt().coerceIn(0, 100)

        val suggestions = buildSuggestions(aligned, accuracy)

        return PronunciationResult(
            spokenText = spokenText.trim(),
            alignedWords = aligned,
            extraWords = extraWords,
            matchedCount = matchedCount,
            totalCount = n,
            accuracyPercent = accuracy,
            suggestionsAr = suggestions,
        )
    }

    private fun cleanToken(word: String): String =
        word.lowercase()
            .replace(Regex("^[^a-z0-9']+|[^a-z0-9']+$"), "")
            .trim()

    private fun normalizeSpokenWithContractions(words: List<String>): List<String> =
        words.map { cleanToken(it) }.filter { it.isNotEmpty() }

    private fun isExactOrExpandedMatch(orig: String, spoken: List<String>, startIdx: Int): Int {
        if (orig == spoken[startIdx]) return 1
        val expanded = contractionExpansions[orig]
        if (expanded != null && startIdx + expanded.size <= spoken.size) {
            if (expanded.indices.all { spoken[startIdx + it] == expanded[it] }) {
                return expanded.size
            }
        }
        // Reverse: spoken contraction matching original first token is handled in close match
        val spokenExp = contractionExpansions[spoken[startIdx]]
        if (spokenExp != null && spokenExp.firstOrNull() == orig) return 1
        // Handle "cannot" <-> "can't"
        if ((orig == "can't" && spoken[startIdx] == "cannot") ||
            (orig == "cannot" && spoken[startIdx] == "can't")
        ) return 1
        return 0
    }

    private fun findCloseMatch(
        orig: String,
        spoken: List<String>,
        used: Set<Int>,
        hintIdx: Int,
    ): Int? {
        if (orig.length <= 2) return null
        val start = (hintIdx - 2).coerceAtLeast(0)
        val end = (hintIdx + 3).coerceAtMost(spoken.size - 1)
        for (idx in start..end) {
            if (idx in used) continue
            val candidate = spoken[idx]
            val dist = levenshtein(orig, candidate)
            val maxAllowed = if (orig.length <= 5) 1 else 2
            if (dist <= maxAllowed) return idx
        }
        return null
    }

    private fun levenshtein(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        if (m == 0) return n
        if (n == 0) return m
        val prev = IntArray(n + 1) { it }
        val curr = IntArray(n + 1)
        for (i in 1..m) {
            curr[0] = i
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
            }
            System.arraycopy(curr, 0, prev, 0, n + 1)
        }
        return prev[n]
    }

    private fun buildSuggestions(aligned: List<AlignedWord>, accuracy: Int): List<String> {
        val tips = mutableListOf<String>()
        val troubled = aligned.filter { it.status != WordMatchStatus.MATCHED }

        if (accuracy >= 90 && troubled.isEmpty()) {
            tips.add("أداء ممتاز! جرّب الآن رفع السرعة قليلاً إلى 1.1x لمحاكاة الإيقاع الطبيعي.")
            tips.add("استخدم زر المقارنة الصوتية للتأكد من تطابق النغمة والتشديد وليس الكلمات فقط.")
            return tips
        }

        for (item in troubled) {
            val clean = cleanToken(item.originalWord)
            silentLetterWords[clean]?.let { note ->
                if (tips.size < 4) tips.add("انتبه: $note.")
            }
            if (clean.contains("th") && tips.none { it.contains("th") }) {
                tips.add("صوت th في «${item.originalWord}» يحتاج لإخراج طرف اللسان بلطف بين الأسنان.")
            }
            if (clean.contains("'") && tips.none { it.contains("الاختصار") }) {
                tips.add("تدرّب على نطق الاختصار «${item.originalWord}» كمقطع واحد سلس بدلاً من فصله.")
            }
            if (clean.endsWith("ed") && clean.length > 3 && tips.none { it.contains("-ed") }) {
                tips.add("راجع نهاية -ed في «${item.originalWord}»؛ غالباً تُنطق /t/ أو /d/ وليس مقطعاً منفصلاً.")
            }
        }

        if (troubled.size >= 3) {
            tips.add("خفّض سرعة الصوت إلى 0.75x وكرّر الجملة مرتين مع التوقّف لالتقاط الكلمات التي سقطت.")
        } else if (troubled.isNotEmpty()) {
            val wordsList = troubled.take(3).joinToString("، ") { it.originalWord }
            tips.add("اضغط على الكلمات ($wordsList) للاستماع إلى كل واحدة منفردة وتدرب على مقاطعها الصوتية.")
        }

        if (tips.isEmpty()) {
            tips.add("أداء جيد جداً! أعد الترديد مرة أخرى مع تقليل وقت الصمت لتعزيز الطلاقة.")
        }
        return tips.take(4)
    }
}
