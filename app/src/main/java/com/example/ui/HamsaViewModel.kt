package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioRecorderPlayer
import com.example.audio.PronunciationAnalyzer
import com.example.audio.SpeechRecognitionEngine
import com.example.audio.TtsVoiceEngine
import com.example.audio.TtsVoiceOption
import com.example.data.local.DailyStatEntity
import com.example.data.local.HamsaDatabase
import com.example.data.local.LessonEntity
import com.example.data.local.LessonWithCounts
import com.example.data.local.SavedSentenceItem
import com.example.data.local.SentenceEntity
import com.example.data.local.VocabularyEntity
import com.example.data.model.AccentPreference
import com.example.data.model.DashboardStats
import com.example.data.model.PronunciationResult
import com.example.data.model.ThemeMode
import com.example.data.model.UserSettings
import com.example.data.model.VoiceGenderPreference
import com.example.data.model.WordLookupInfo
import com.example.data.preferences.SettingsRepository
import com.example.data.repository.HamsaRepository
import com.example.data.seed.DictionarySeed
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val labelAr: String) {
    HOME("الرئيسية"),
    LIBRARY("الدروس"),
    SAVED("المحفوظات"),
    SETTINGS("الإعدادات"),
}

data class StudioSessionState(
    val lessonId: String? = null,
    val currentIndex: Int = 0,
    val isComparing: Boolean = false,
    val comparePhaseAr: String = "",
    val selectedWordInfo: WordLookupInfo? = null,
    val latestResultsBySentence: Map<String, PronunciationResult> = emptyMap(),
    val showPronunciationGuide: Boolean = false,
    val recordingStartedAtMs: Long = 0L,
    val lastRecordingDurationSec: Int = 0,
    val snackbarMessage: String? = null,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HamsaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = HamsaDatabase.getInstance(application)
    private val repository = HamsaRepository(database.dao())
    private val settingsRepository = SettingsRepository(application)

    val ttsEngine = TtsVoiceEngine(application, viewModelScope)
    val recorderPlayer = AudioRecorderPlayer(application, viewModelScope)
    val speechEngine = SpeechRecognitionEngine(application)

    private val _isDbReady = MutableStateFlow(false)
    val isDbReady: StateFlow<Boolean> = _isDbReady.asStateFlow()

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _libraryLevelFilter = MutableStateFlow<String?>(null)
    val libraryLevelFilter: StateFlow<String?> = _libraryLevelFilter.asStateFlow()

    private val _studioState = MutableStateFlow(StudioSessionState())
    val studioState: StateFlow<StudioSessionState> = _studioState.asStateFlow()

    private val _showCreateCustomDialog = MutableStateFlow(false)
    val showCreateCustomDialog: StateFlow<Boolean> = _showCreateCustomDialog.asStateFlow()

    val settings: StateFlow<UserSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val lessons: StateFlow<List<LessonWithCounts>> = repository.lessonsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedSentences: StateFlow<List<SavedSentenceItem>> = repository.savedSentencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vocabulary: StateFlow<List<VocabularyEntity>> = repository.vocabularyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyStats: StateFlow<List<DailyStatEntity>> = repository.dailyStatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardStats: StateFlow<DashboardStats> = repository.dashboardStatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    val activeLesson: StateFlow<LessonEntity?> = _studioState
        .flatMapLatest { state ->
            val id = state.lessonId
            if (id != null) repository.observeLesson(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeSentences: StateFlow<List<SentenceEntity>> = _studioState
        .flatMapLatest { state ->
            val id = state.lessonId
            if (id != null) repository.observeSentences(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableVoices: StateFlow<List<TtsVoiceOption>> = ttsEngine.availableVoices

    init {
        viewModelScope.launch {
            database.ensureSeeded()
            _isDbReady.value = true
        }
    }

    fun selectTab(tab: AppTab) {
        stopAllAudio()
        _selectedTab.value = tab
    }

    fun setLibraryLevelFilter(levelCode: String?) {
        _libraryLevelFilter.value = levelCode
    }

    fun openLibraryForLevel(levelCode: String) {
        stopAllAudio()
        _libraryLevelFilter.value = levelCode
        _selectedTab.value = AppTab.LIBRARY
    }

    fun openLesson(lessonId: String, initialIndex: Int = 0) {
        stopAllAudio()
        _studioState.value = _studioState.value.copy(
            lessonId = lessonId,
            currentIndex = initialIndex.coerceAtLeast(0),
            isComparing = false,
            comparePhaseAr = "",
            selectedWordInfo = null,
            snackbarMessage = null,
        )
        viewModelScope.launch {
            settingsRepository.setLastLessonId(lessonId)
        }
    }

    fun closeStudio() {
        stopAllAudio()
        _studioState.value = _studioState.value.copy(
            lessonId = null,
            isComparing = false,
            comparePhaseAr = "",
            selectedWordInfo = null,
        )
    }

    fun goToSentence(index: Int) {
        val list = activeSentences.value
        if (list.isEmpty()) return
        stopAllAudio()
        val safeIdx = index.coerceIn(0, list.lastIndex)
        _studioState.value = _studioState.value.copy(
            currentIndex = safeIdx,
            selectedWordInfo = null,
            comparePhaseAr = "",
            isComparing = false,
        )
    }

    fun stopAllAudio() {
        ttsEngine.stop()
        recorderPlayer.stopPlayback()
        if (recorderPlayer.isRecording.value) {
            recorderPlayer.stopRecording()
        }
        speechEngine.stopListening()
        _studioState.value = _studioState.value.copy(
            isComparing = false,
            comparePhaseAr = "",
        )
    }

    fun playCurrentSentence(repeatOnceOnly: Boolean = false) {
        val sentence = currentSentence() ?: return
        val lesson = activeLesson.value
        stopAllAudio()
        val currentSettings = settings.value
        val repeats = if (repeatOnceOnly) 1 else currentSettings.repeatCount

        ttsEngine.speakShadowing(
            text = sentence.englishText,
            settings = currentSettings,
            repeatOverride = repeats,
            onLoopFinished = {
                viewModelScope.launch {
                    val approxSec = (sentence.englishText.split(" ").size * 0.45f * repeats /
                        currentSettings.speechRate).toInt().coerceAtLeast(2)
                    repository.recordPracticeActivity(
                        sentenceId = sentence.id,
                        levelCode = lesson?.levelCode ?: "A1",
                        repeatsAdded = repeats,
                        durationSeconds = approxSec,
                    )
                }
            },
        )
    }

    fun speakWord(word: String) {
        recorderPlayer.stopPlayback()
        speechEngine.stopListening()
        ttsEngine.speakWord(word, settings.value)
    }

    fun toggleRecording() {
        val sentence = currentSentence() ?: return
        if (recorderPlayer.isRecording.value) {
            val savedPath = recorderPlayer.stopRecording()
            val dur = (((System.currentTimeMillis() - _studioState.value.recordingStartedAtMs) / 1000L)
                .toInt()).coerceAtLeast(1)
            if (savedPath != null) {
                viewModelScope.launch {
                    repository.saveRecordingPath(sentence.id, savedPath)
                    repository.recordPracticeActivity(
                        sentenceId = sentence.id,
                        levelCode = activeLesson.value?.levelCode ?: "A1",
                        repeatsAdded = 1,
                        durationSeconds = dur,
                    )
                }
                _studioState.value = _studioState.value.copy(
                    lastRecordingDurationSec = dur,
                    snackbarMessage = "تم حفظ تسجيلك الصوتي (${dur} ث). يمكنك الآن الاستماع والمقارنة.",
                )
            }
        } else {
            stopAllAudio()
            val started = recorderPlayer.startRecording(sentence.id)
            if (started) {
                _studioState.value = _studioState.value.copy(
                    recordingStartedAtMs = System.currentTimeMillis(),
                )
            }
        }
    }

    fun playUserRecording() {
        val sentence = currentSentence() ?: return
        if (recorderPlayer.isPlayingRecording.value) {
            recorderPlayer.stopPlayback()
            return
        }
        stopAllAudio()
        recorderPlayer.playRecording(sentence.lastRecordingPath)
    }

    fun compareWithOriginal() {
        val sentence = currentSentence() ?: return
        val recPath = sentence.lastRecordingPath
        if (recPath.isNullOrBlank()) {
            _studioState.value = _studioState.value.copy(
                snackbarMessage = "سجّل صوتك أولاً لتتمكن من مقارنته بالنطق الأصلي.",
            )
            return
        }
        stopAllAudio()
        _studioState.value = _studioState.value.copy(
            isComparing = true,
            comparePhaseAr = "1/2 • الاستماع للصوت الأصلي...",
        )
        ttsEngine.speakShadowing(
            text = sentence.englishText,
            settings = settings.value,
            repeatOverride = 1,
            onLoopFinished = {
                viewModelScope.launch {
                    if (!_studioState.value.isComparing) return@launch
                    _studioState.value = _studioState.value.copy(
                        comparePhaseAr = "فاصل قصير...",
                    )
                    delay(600)
                    if (!_studioState.value.isComparing) return@launch
                    _studioState.value = _studioState.value.copy(
                        comparePhaseAr = "2/2 • الاستماع لتسجيلك...",
                    )
                    recorderPlayer.playRecording(recPath) {
                        _studioState.value = _studioState.value.copy(
                            isComparing = false,
                            comparePhaseAr = "",
                        )
                    }
                }
            },
        )
    }

    fun startSpeechRecognition() {
        val sentence = currentSentence() ?: return
        val lesson = activeLesson.value
        if (speechEngine.isListening.value) {
            speechEngine.stopListening()
            return
        }
        stopAllAudio()
        val startedAt = System.currentTimeMillis()
        speechEngine.startListening(settings.value.accent.tag) { recognizedText ->
            val result = PronunciationAnalyzer.analyze(sentence.englishText, recognizedText)
            val dur = ((System.currentTimeMillis() - startedAt) / 1000L).toInt().coerceAtLeast(2)
            _studioState.value = _studioState.value.copy(
                latestResultsBySentence = _studioState.value.latestResultsBySentence +
                    (sentence.id to result),
            )
            viewModelScope.launch {
                repository.saveRecognitionResult(
                    sentenceId = sentence.id,
                    levelCode = lesson?.levelCode ?: "A1",
                    recognizedText = recognizedText,
                    accuracy = result.accuracyPercent,
                    durationSeconds = dur,
                )
            }
        }
    }

    fun toggleMastered(sentence: SentenceEntity) {
        viewModelScope.launch {
            repository.setMastered(sentence.id, !sentence.isMastered)
        }
    }

    fun toggleSavedSentence(sentence: SentenceEntity) {
        viewModelScope.launch {
            repository.setSaved(sentence.id, !sentence.isSaved)
            _studioState.value = _studioState.value.copy(
                snackbarMessage = if (!sentence.isSaved) "تم حفظ الجملة في المحفوظات" else "تمت إزالة الجملة من المحفوظات",
            )
        }
    }

    fun removeSavedSentenceById(sentenceId: String) {
        viewModelScope.launch {
            repository.setSaved(sentenceId, false)
        }
    }

    fun togglePronunciationGuide() {
        _studioState.value = _studioState.value.copy(
            showPronunciationGuide = !_studioState.value.showPronunciationGuide,
        )
    }

    fun lookupWord(rawWord: String, contextSentence: String) {
        val info = DictionarySeed.lookup(rawWord, contextSentence)
        if (info.normalizedWord.isBlank()) return
        _studioState.value = _studioState.value.copy(selectedWordInfo = info)
        speakWord(info.word)
    }

    fun dismissWordLookup() {
        _studioState.value = _studioState.value.copy(selectedWordInfo = null)
    }

    fun saveVocabularyWord(info: WordLookupInfo, customMeaningAr: String) {
        viewModelScope.launch {
            repository.saveVocabularyWord(info, customMeaningAr, _studioState.value.lessonId)
            _studioState.value = _studioState.value.copy(
                snackbarMessage = "تمت إضافة «${info.word}» إلى قائمة المفردات المحفوظة",
                selectedWordInfo = null,
            )
        }
    }

    fun removeVocabularyWord(normalizedWord: String) {
        viewModelScope.launch {
            repository.removeVocabularyWord(normalizedWord)
        }
    }

    fun setShowCreateCustomDialog(show: Boolean) {
        _showCreateCustomDialog.value = show
    }

    fun createCustomLesson(
        titleAr: String,
        levelCode: String,
        englishText: String,
        arabicLines: String,
    ) {
        viewModelScope.launch {
            val newId = repository.createCustomLesson(titleAr, levelCode, englishText, arabicLines)
            if (newId != null) {
                _showCreateCustomDialog.value = false
                openLesson(newId, 0)
            } else {
                _studioState.value = _studioState.value.copy(
                    snackbarMessage = "يرجى إدخال نص إنجليزي يحتوي على جملة واحدة على الأقل.",
                )
            }
        }
    }

    fun deleteCustomLesson(lessonId: String) {
        viewModelScope.launch {
            repository.deleteCustomLesson(lessonId)
        }
    }

    // Settings updates
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    fun setAccent(accent: AccentPreference) = viewModelScope.launch { settingsRepository.setAccent(accent) }
    fun setVoiceGender(gender: VoiceGenderPreference) = viewModelScope.launch {
        settingsRepository.setVoiceGender(gender)
    }
    fun setPreferredVoiceName(name: String) = viewModelScope.launch {
        settingsRepository.setPreferredVoiceName(name)
    }
    fun setSpeechRate(rate: Float) = viewModelScope.launch { settingsRepository.setSpeechRate(rate) }
    fun setRepeatCount(count: Int) = viewModelScope.launch { settingsRepository.setRepeatCount(count) }
    fun setPauseSeconds(seconds: Float) = viewModelScope.launch { settingsRepository.setPauseSeconds(seconds) }
    fun setDailyGoalMinutes(minutes: Int) = viewModelScope.launch {
        settingsRepository.setDailyGoalMinutes(minutes)
    }

    fun testVoicePreview() {
        val sample = "Welcome to Hamsa Shadowing. Listen carefully, breathe, and repeat after me."
        ttsEngine.speakShadowing(sample, settings.value, repeatOverride = 1)
    }

    fun clearMessages() {
        _studioState.value = _studioState.value.copy(snackbarMessage = null)
        ttsEngine.clearError()
        recorderPlayer.clearError()
        speechEngine.clearError()
    }

    fun currentSentence(): SentenceEntity? {
        val list = activeSentences.value
        val idx = _studioState.value.currentIndex
        return list.getOrNull(idx)
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine.release()
        recorderPlayer.release()
        speechEngine.release()
    }
}
