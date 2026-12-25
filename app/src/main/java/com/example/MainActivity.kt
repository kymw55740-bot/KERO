package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ThemeMode
import com.example.ui.AppTab
import com.example.ui.HamsaViewModel
import com.example.ui.screens.CustomLessonDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShadowingStudioScreen
import com.example.ui.theme.HamsaTheme

class MainActivity : ComponentActivity() {
    private val viewModel: HamsaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            HamsaTheme(darkTheme = darkTheme) {
                HamsaAppRoot(viewModel = viewModel, isDarkEffective = darkTheme)
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navDestinations = listOf(
    NavDestination(AppTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(AppTab.LIBRARY, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    NavDestination(AppTab.SAVED, Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
    NavDestination(AppTab.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings),
)

@Composable
private fun HamsaAppRoot(
    viewModel: HamsaViewModel,
    isDarkEffective: Boolean,
) {
    val isDbReady by viewModel.isDbReady.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val libraryLevelFilter by viewModel.libraryLevelFilter.collectAsStateWithLifecycle()
    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val showCreateCustom by viewModel.showCreateCustomDialog.collectAsStateWithLifecycle()

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val lessons by viewModel.lessons.collectAsStateWithLifecycle()
    val savedSentences by viewModel.savedSentences.collectAsStateWithLifecycle()
    val vocabulary by viewModel.vocabulary.collectAsStateWithLifecycle()
    val dailyStats by viewModel.dailyStats.collectAsStateWithLifecycle()
    val dashboardStats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val activeLesson by viewModel.activeLesson.collectAsStateWithLifecycle()
    val activeSentences by viewModel.activeSentences.collectAsStateWithLifecycle()
    val availableVoices by viewModel.availableVoices.collectAsStateWithLifecycle()

    val isSpeaking by viewModel.ttsEngine.isSpeaking.collectAsStateWithLifecycle()
    val activeWordIndex by viewModel.ttsEngine.activeWordIndex.collectAsStateWithLifecycle()
    val currentRepeat by viewModel.ttsEngine.currentRepeat.collectAsStateWithLifecycle()
    val totalRepeats by viewModel.ttsEngine.totalRepeats.collectAsStateWithLifecycle()
    val pauseCountdown by viewModel.ttsEngine.pauseCountdownSeconds.collectAsStateWithLifecycle()
    val ttsError by viewModel.ttsEngine.errorMessage.collectAsStateWithLifecycle()

    val isRecording by viewModel.recorderPlayer.isRecording.collectAsStateWithLifecycle()
    val isPlayingRecording by viewModel.recorderPlayer.isPlayingRecording.collectAsStateWithLifecycle()
    val amplitudeLevel by viewModel.recorderPlayer.amplitudeLevel.collectAsStateWithLifecycle()
    val recError by viewModel.recorderPlayer.errorMessage.collectAsStateWithLifecycle()

    val isListeningSpeech by viewModel.speechEngine.isListening.collectAsStateWithLifecycle()
    val partialSpeech by viewModel.speechEngine.partialText.collectAsStateWithLifecycle()
    val srError by viewModel.speechEngine.errorMessage.collectAsStateWithLifecycle()

    if (!isDbReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val combinedAudioError = ttsError ?: recError ?: srError
    val savedWordSet = vocabulary.map { it.normalizedWord }.toSet()

    if (studioState.lessonId != null) {
        ShadowingStudioScreen(
            lesson = activeLesson,
            sentences = activeSentences,
            studioState = studioState,
            settings = settings,
            isSpeaking = isSpeaking,
            activeWordIndex = activeWordIndex,
            currentRepeat = currentRepeat,
            totalRepeats = totalRepeats,
            pauseCountdownSeconds = pauseCountdown,
            isRecording = isRecording,
            isPlayingRecording = isPlayingRecording,
            amplitudeLevel = amplitudeLevel,
            isListeningSpeech = isListeningSpeech,
            partialSpeechText = partialSpeech,
            isSpeechRecognitionAvailable = viewModel.speechEngine.isAvailable,
            savedVocabularyWords = savedWordSet,
            audioErrorMessage = combinedAudioError,
            onBack = viewModel::closeStudio,
            onPlayShadow = viewModel::playCurrentSentence,
            onStopAll = viewModel::stopAllAudio,
            onToggleRecord = viewModel::toggleRecording,
            onPlayRecording = viewModel::playUserRecording,
            onCompare = viewModel::compareWithOriginal,
            onStartRecognition = viewModel::startSpeechRecognition,
            onChangeSpeed = viewModel::setSpeechRate,
            onToggleMastered = viewModel::toggleMastered,
            onToggleSaved = viewModel::toggleSavedSentence,
            onGoToSentence = viewModel::goToSentence,
            onToggleGuide = viewModel::togglePronunciationGuide,
            onTapWord = viewModel::lookupWord,
            onDismissWord = viewModel::dismissWordLookup,
            onSpeakWord = viewModel::speakWord,
            onSaveWord = viewModel::saveVocabularyWord,
            onRemoveWord = viewModel::removeVocabularyWord,
            onClearError = viewModel::clearMessages,
        )
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            if (useRail) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            Spacer(Modifier.weight(1f))
                            navDestinations.forEach { dest ->
                                val selected = selectedTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.tab.labelAr,
                                        )
                                    },
                                    label = { Text(dest.tab.labelAr) },
                                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }

                        MainTabContent(
                            selectedTab = selectedTab,
                            libraryLevelFilter = libraryLevelFilter,
                            viewModel = viewModel,
                            isDarkEffective = isDarkEffective,
                            settings = settings,
                            lessons = lessons,
                            savedSentences = savedSentences,
                            vocabulary = vocabulary,
                            dailyStats = dailyStats,
                            dashboardStats = dashboardStats,
                            availableVoices = availableVoices,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = selectedTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.tab.labelAr,
                                        )
                                    },
                                    label = { Text(dest.tab.labelAr) },
                                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    MainTabContent(
                        selectedTab = selectedTab,
                        libraryLevelFilter = libraryLevelFilter,
                        viewModel = viewModel,
                        isDarkEffective = isDarkEffective,
                        settings = settings,
                        lessons = lessons,
                        savedSentences = savedSentences,
                        vocabulary = vocabulary,
                        dailyStats = dailyStats,
                        dashboardStats = dashboardStats,
                        availableVoices = availableVoices,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    )
                }
            }
        }
    }

    if (showCreateCustom) {
        CustomLessonDialog(
            onDismiss = { viewModel.setShowCreateCustomDialog(false) },
            onCreate = viewModel::createCustomLesson,
        )
    }
}

@Composable
private fun MainTabContent(
    selectedTab: AppTab,
    libraryLevelFilter: String?,
    viewModel: HamsaViewModel,
    isDarkEffective: Boolean,
    settings: com.example.data.model.UserSettings,
    lessons: List<com.example.data.local.LessonWithCounts>,
    savedSentences: List<com.example.data.local.SavedSentenceItem>,
    vocabulary: List<com.example.data.local.VocabularyEntity>,
    dailyStats: List<com.example.data.local.DailyStatEntity>,
    dashboardStats: com.example.data.model.DashboardStats,
    availableVoices: List<com.example.audio.TtsVoiceOption>,
    modifier: Modifier = Modifier,
) {
    Crossfade(targetState = selectedTab, modifier = modifier, label = "main_tabs") { tab ->
        when (tab) {
            AppTab.HOME -> HomeScreen(
                stats = dashboardStats,
                dailyStats = dailyStats,
                settings = settings,
                lessons = lessons,
                onContinueLesson = { viewModel.openLesson(it, 0) },
                onOpenLibrary = { viewModel.selectTab(AppTab.LIBRARY) },
                onOpenLevelInLibrary = viewModel::openLibraryForLevel,
                onOpenCreateCustom = { viewModel.setShowCreateCustomDialog(true) },
                onToggleTheme = {
                    val next = if (isDarkEffective) ThemeMode.LIGHT else ThemeMode.DARK
                    viewModel.setThemeMode(next)
                },
            )

            AppTab.LIBRARY -> LibraryScreen(
                lessons = lessons,
                selectedLevel = libraryLevelFilter,
                onSelectLevel = viewModel::setLibraryLevelFilter,
                onSelectLesson = { viewModel.openLesson(it, 0) },
                onDeleteCustomLesson = viewModel::deleteCustomLesson,
                onOpenCreateCustom = { viewModel.setShowCreateCustomDialog(true) },
            )

            AppTab.SAVED -> SavedScreen(
                savedSentences = savedSentences,
                vocabulary = vocabulary,
                onOpenSentence = { lessonId, idx -> viewModel.openLesson(lessonId, idx) },
                onRemoveSavedSentence = viewModel::removeSavedSentenceById,
                onRemoveVocabulary = viewModel::removeVocabularyWord,
                onSpeakText = viewModel::speakWord,
            )

            AppTab.SETTINGS -> SettingsScreen(
                settings = settings,
                availableVoices = availableVoices,
                onThemeModeChange = viewModel::setThemeMode,
                onAccentChange = viewModel::setAccent,
                onVoiceGenderChange = viewModel::setVoiceGender,
                onPreferredVoiceChange = viewModel::setPreferredVoiceName,
                onSpeechRateChange = viewModel::setSpeechRate,
                onRepeatCountChange = viewModel::setRepeatCount,
                onPauseSecondsChange = viewModel::setPauseSeconds,
                onDailyGoalChange = viewModel::setDailyGoalMinutes,
                onTestVoice = viewModel::testVoicePreview,
            )
        }
    }
}
