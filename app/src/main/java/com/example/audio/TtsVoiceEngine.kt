package com.example.audio

import android.content.Context
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.model.AccentPreference
import com.example.data.model.UserSettings
import com.example.data.model.VoiceGenderPreference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class TtsVoiceOption(
    val name: String,
    val label: String,
    val localeTag: String,
    val isNetwork: Boolean,
    val genderHint: VoiceGenderPreference,
)

class TtsVoiceEngine(
    context: Context,
    private val scope: CoroutineScope,
) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var loopJob: Job? = null
    private var wordTimerJob: Job? = null
    private var currentOnFinished: (() -> Unit)? = null
    private var currentSentenceWords: List<String> = emptyList()
    private var currentWordRanges: List<IntRange> = emptyList()
    private var receivedRangeStart = false

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeWordIndex = MutableStateFlow(-1)
    val activeWordIndex: StateFlow<Int> = _activeWordIndex.asStateFlow()

    private val _currentRepeat = MutableStateFlow(0)
    val currentRepeat: StateFlow<Int> = _currentRepeat.asStateFlow()

    private val _totalRepeats = MutableStateFlow(0)
    val totalRepeats: StateFlow<Int> = _totalRepeats.asStateFlow()

    private val _pauseCountdownSeconds = MutableStateFlow(0)
    val pauseCountdownSeconds: StateFlow<Int> = _pauseCountdownSeconds.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<TtsVoiceOption>>(emptyList())
    val availableVoices: StateFlow<List<TtsVoiceOption>> = _availableVoices.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var utteranceCompletedFlag = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                setupListener()
                refreshVoices()
                _isReady.value = true
                _errorMessage.value = null
            } else {
                isInitialized = false
                _isReady.value = false
                _errorMessage.value = "تعذّر تهيئة محرك النطق الصوتي (TTS) على هذا الجهاز. تأكد من تثبيت خدمات Google Speech."
            }
        }
    }

    private fun setupListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                receivedRangeStart = false
                scope.launch(Dispatchers.Main) {
                    _isSpeaking.value = true
                }
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                if (utteranceId?.startsWith("shadow_") == true) {
                    receivedRangeStart = true
                    wordTimerJob?.cancel()
                    val idx = currentWordRanges.indexOfFirst { start in it || (start >= it.first && start <= it.last + 1) }
                    if (idx >= 0) {
                        scope.launch(Dispatchers.Main) {
                            _activeWordIndex.value = idx
                        }
                    }
                }
            }

            override fun onDone(utteranceId: String?) {
                utteranceCompletedFlag = true
                wordTimerJob?.cancel()
                if (utteranceId?.startsWith("word_") == true) {
                    scope.launch(Dispatchers.Main) {
                        _isSpeaking.value = false
                        _activeWordIndex.value = -1
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                utteranceCompletedFlag = true
                wordTimerJob?.cancel()
                scope.launch(Dispatchers.Main) {
                    _isSpeaking.value = false
                    _errorMessage.value = "حدث خطأ أثناء تشغيل الصوت الإنجليزي."
                }
            }
        })
    }

    fun refreshVoices() {
        val engine = tts ?: return
        val voices = try {
            engine.voices?.filter { it.locale?.language.equals("en", ignoreCase = true) }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        val options = voices
            .sortedWith(
                compareBy<Voice>(
                    { !it.locale.country.equals("US", true) && !it.locale.country.equals("GB", true) },
                    { it.isNetworkConnectionRequired },
                    { it.name },
                )
            )
            .take(18)
            .mapIndexed { idx, v ->
                val accent = if (v.locale.country.equals("GB", true)) "بريطاني" else "أمريكي"
                val gender = inferGender(v.name)
                val genderAr = when (gender) {
                    VoiceGenderPreference.FEMALE -> "أنثى"
                    VoiceGenderPreference.MALE -> "رجل"
                    VoiceGenderPreference.ANY -> "طبيعي"
                }
                TtsVoiceOption(
                    name = v.name,
                    label = "$accent • $genderAr #${idx + 1}",
                    localeTag = "${v.locale.language}-${v.locale.country}",
                    isNetwork = v.isNetworkConnectionRequired,
                    genderHint = gender,
                )
            }
        _availableVoices.value = options
    }

    private fun inferGender(voiceName: String): VoiceGenderPreference {
        val lower = voiceName.lowercase(Locale.US)
        return when {
            listOf("female", "sfg", "tpd", "samantha", "karen", "serena", "victoria", "emma", "olivia", "ava")
                .any { lower.contains(it) } -> VoiceGenderPreference.FEMALE
            listOf("male", "tpf", "iom", "daniel", "oliver", "alex", "tom", "arthur", "james", "guy")
                .any { lower.contains(it) } -> VoiceGenderPreference.MALE
            else -> VoiceGenderPreference.ANY
        }
    }

    private fun applyVoiceSettings(settings: UserSettings) {
        val engine = tts ?: return
        val locale = if (settings.accent == AccentPreference.UK) Locale.UK else Locale.US
        engine.language = locale
        engine.setSpeechRate(settings.speechRate.coerceIn(0.5f, 1.5f))
        engine.setPitch(1.0f)

        val voices = try {
            engine.voices?.filter { it.locale?.language.equals("en", ignoreCase = true) }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        if (voices.isEmpty()) return

        val chosen: Voice? = when {
            settings.preferredVoiceName.isNotBlank() ->
                voices.firstOrNull { it.name == settings.preferredVoiceName }
            else -> {
                val accentMatches = voices.filter {
                    it.locale.country.equals(
                        if (settings.accent == AccentPreference.UK) "GB" else "US",
                        ignoreCase = true,
                    )
                }.ifEmpty { voices }
                when (settings.voiceGender) {
                    VoiceGenderPreference.FEMALE ->
                        accentMatches.firstOrNull { inferGender(it.name) == VoiceGenderPreference.FEMALE }
                            ?: accentMatches.firstOrNull()
                    VoiceGenderPreference.MALE ->
                        accentMatches.firstOrNull { inferGender(it.name) == VoiceGenderPreference.MALE }
                            ?: accentMatches.firstOrNull()
                    VoiceGenderPreference.ANY -> accentMatches.firstOrNull()
                }
            }
        }
        if (chosen != null) {
            try {
                engine.voice = chosen
            } catch (_: Exception) {
                // Keep default locale voice
            }
        }
    }

    fun speakWord(word: String, settings: UserSettings) {
        stop()
        if (!isInitialized) {
            _errorMessage.value = "محرك الصوت غير جاهز بعد، انتظر لحظة وحاول مجدداً."
            return
        }
        applyVoiceSettings(settings.copy(speechRate = (settings.speechRate * 0.9f).coerceAtLeast(0.6f)))
        val result = tts?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "word_${System.currentTimeMillis()}")
        if (result == TextToSpeech.ERROR) {
            _errorMessage.value = "تعذّر نطق الكلمة حالياً."
        }
    }

    fun speakShadowing(
        text: String,
        settings: UserSettings,
        repeatOverride: Int? = null,
        pauseOverrideSeconds: Float? = null,
        onLoopFinished: (() -> Unit)? = null,
    ) {
        stop()
        if (!isInitialized) {
            _errorMessage.value = "محرك النطق الصوتي غير متاح حالياً على هذا الجهاز."
            return
        }
        _errorMessage.value = null
        currentOnFinished = onLoopFinished

        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        currentSentenceWords = words
        currentWordRanges = buildWordRanges(text, words)

        val repeats = (repeatOverride ?: settings.repeatCount).coerceIn(1, 5)
        val pauseSec = (pauseOverrideSeconds ?: settings.pauseSeconds).coerceIn(0.5f, 6.0f)

        _totalRepeats.value = repeats

        loopJob = scope.launch(Dispatchers.Main) {
            for (rep in 1..repeats) {
                _currentRepeat.value = rep
                _pauseCountdownSeconds.value = 0
                _isSpeaking.value = true
                _activeWordIndex.value = 0
                utteranceCompletedFlag = false

                applyVoiceSettings(settings)
                val utteranceId = "shadow_${System.currentTimeMillis()}_$rep"
                val status = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                if (status == TextToSpeech.ERROR) {
                    _errorMessage.value = "تعذّر تشغيل صوت الجملة. تحقق من إعدادات الصوت في الجهاز."
                    break
                }

                // Launch fallback word highlighter for engines that don't invoke onRangeStart
                wordTimerJob?.cancel()
                wordTimerJob = scope.launch(Dispatchers.Main) {
                    val baseMsPerWord = (360f / settings.speechRate.coerceIn(0.5f, 1.5f)).toLong()
                    for (idx in words.indices) {
                        if (receivedRangeStart) break
                        _activeWordIndex.value = idx
                        val lengthBoost = (words[idx].length * 18L)
                        delay(baseMsPerWord + lengthBoost)
                    }
                }

                val maxWaitMs = (words.size * (950f / settings.speechRate) + 4500f).toLong()
                val startTime = System.currentTimeMillis()
                while (!utteranceCompletedFlag && System.currentTimeMillis() - startTime < maxWaitMs) {
                    delay(80)
                }
                wordTimerJob?.cancel()
                _activeWordIndex.value = -1
                _isSpeaking.value = false

                if (rep < repeats) {
                    var remainingMs = (pauseSec * 1000).toLong()
                    while (remainingMs > 0) {
                        _pauseCountdownSeconds.value = ((remainingMs + 999) / 1000).toInt()
                        val step = minOf(250L, remainingMs)
                        delay(step)
                        remainingMs -= step
                    }
                    _pauseCountdownSeconds.value = 0
                }
            }

            _currentRepeat.value = 0
            _totalRepeats.value = 0
            _activeWordIndex.value = -1
            _pauseCountdownSeconds.value = 0
            _isSpeaking.value = false
            val cb = currentOnFinished
            currentOnFinished = null
            cb?.invoke()
        }
    }

    private fun buildWordRanges(fullText: String, words: List<String>): List<IntRange> {
        val ranges = mutableListOf<IntRange>()
        var cursor = 0
        for (word in words) {
            val found = fullText.indexOf(word, startIndex = cursor)
            if (found >= 0) {
                ranges.add(found until (found + word.length))
                cursor = found + word.length
            } else {
                ranges.add(cursor until cursor)
            }
        }
        return ranges
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun stop() {
        loopJob?.cancel()
        loopJob = null
        wordTimerJob?.cancel()
        wordTimerJob = null
        currentOnFinished = null
        utteranceCompletedFlag = true
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isSpeaking.value = false
        _activeWordIndex.value = -1
        _currentRepeat.value = 0
        _totalRepeats.value = 0
        _pauseCountdownSeconds.value = 0
    }

    fun release() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        isInitialized = false
        _isReady.value = false
    }
}
