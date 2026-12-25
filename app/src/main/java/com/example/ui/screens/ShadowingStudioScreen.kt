package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.LessonEntity
import com.example.data.local.SentenceEntity
import com.example.data.model.UserSettings
import com.example.data.model.WordLookupInfo
import com.example.data.seed.DictionarySeed
import com.example.ui.StudioSessionState
import com.example.ui.components.EnglishText
import com.example.ui.components.LevelBadge
import com.example.ui.components.LiveWaveformBar
import com.example.ui.components.LtrBlock
import com.example.ui.theme.EnglishFontFamily
import com.example.ui.theme.LocalHamsaSemanticColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ShadowingStudioScreen(
    lesson: LessonEntity?,
    sentences: List<SentenceEntity>,
    studioState: StudioSessionState,
    settings: UserSettings,
    isSpeaking: Boolean,
    activeWordIndex: Int,
    currentRepeat: Int,
    totalRepeats: Int,
    pauseCountdownSeconds: Int,
    isRecording: Boolean,
    isPlayingRecording: Boolean,
    amplitudeLevel: Float,
    isListeningSpeech: Boolean,
    partialSpeechText: String,
    isSpeechRecognitionAvailable: Boolean,
    savedVocabularyWords: Set<String>,
    audioErrorMessage: String?,
    onBack: () -> Unit,
    onPlayShadow: (Boolean) -> Unit,
    onStopAll: () -> Unit,
    onToggleRecord: () -> Unit,
    onPlayRecording: () -> Unit,
    onCompare: () -> Unit,
    onStartRecognition: () -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onToggleMastered: (SentenceEntity) -> Unit,
    onToggleSaved: (SentenceEntity) -> Unit,
    onGoToSentence: (Int) -> Unit,
    onToggleGuide: () -> Unit,
    onTapWord: (String, String) -> Unit,
    onDismissWord: () -> Unit,
    onSpeakWord: (String) -> Unit,
    onSaveWord: (WordLookupInfo, String) -> Unit,
    onRemoveWord: (String) -> Unit,
    onClearError: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingMicAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingMicAction?.invoke()
        }
        pendingMicAction = null
    }

    fun runWithMicPermission(action: () -> Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            action()
        } else {
            pendingMicAction = action
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(studioState.snackbarMessage) {
        studioState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearError()
        }
    }

    LaunchedEffect(audioErrorMessage) {
        audioErrorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearError()
        }
    }

    val currentSentence = sentences.getOrNull(studioState.currentIndex)
    val semantic = LocalHamsaSemanticColors.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("studio_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = lesson?.titleAr ?: stringResource(R.string.studio_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                        if (sentences.isNotEmpty()) {
                            Text(
                                text = "الجملة ${studioState.currentIndex + 1} من ${sentences.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    if (currentSentence != null) {
                        IconButton(
                            onClick = { onToggleSaved(currentSentence) },
                            modifier = Modifier.testTag("studio_save_sentence_btn"),
                        ) {
                            Icon(
                                imageVector = if (currentSentence.isSaved) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = stringResource(R.string.studio_save_sentence),
                                tint = if (currentSentence.isSaved) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        IconButton(
                            onClick = { onToggleMastered(currentSentence) },
                            modifier = Modifier.testTag("studio_master_sentence_btn"),
                        ) {
                            Icon(
                                imageVector = if (currentSentence.isMastered) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = stringResource(R.string.studio_mark_mastered),
                                tint = if (currentSentence.isMastered) {
                                    semantic.matchText
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (sentences.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { onGoToSentence(studioState.currentIndex - 1) },
                            enabled = studioState.currentIndex > 0,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("studio_prev_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.studio_previous))
                        }
                        Button(
                            onClick = { onGoToSentence(studioState.currentIndex + 1) },
                            enabled = studioState.currentIndex < sentences.lastIndex,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("studio_next_button"),
                        ) {
                            Text(stringResource(R.string.studio_next))
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (currentSentence == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text("جاري تحميل جمل الدرس...")
            }
            return@Scaffold
        }

        val progress = (studioState.currentIndex + 1).toFloat() / sentences.size.coerceAtLeast(1)
        val latestResult = studioState.latestResultsBySentence[currentSentence.id]
        val words = remember(currentSentence.id) {
            currentSentence.englishText.split(Regex("\\s+")).filter { it.isNotBlank() }
        }
        val borderColor by animateColorAsState(
            targetValue = when {
                isRecording -> MaterialTheme.colorScheme.error
                isSpeaking || studioState.isComparing -> MaterialTheme.colorScheme.primary
                pauseCountdownSeconds > 0 -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            },
            label = "sentence_border",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Lesson progress bar & status row
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            lesson?.let { LevelBadge(levelCode = it.levelCode) }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (currentSentence.isMastered) {
                                    Surface(
                                        color = semantic.matchBg,
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            text = "متقنة ✓",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = semantic.matchText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                if (currentSentence.bestAccuracy >= 0) {
                                    Text(
                                        text = "أفضل تطابق: ${currentSentence.bestAccuracy}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Active Sentence Hero Card with tappable word-level highlighting
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, borderColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            // Live playback/pause/compare status banner
                            if (studioState.isComparing && studioState.comparePhaseAr.isNotEmpty()) {
                                StatusPillBanner(
                                    text = studioState.comparePhaseAr,
                                    bg = MaterialTheme.colorScheme.secondaryContainer,
                                    fg = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            } else if (pauseCountdownSeconds > 0) {
                                StatusPillBanner(
                                    text = "دورك للترديد بصوت عالٍ! ($pauseCountdownSeconds ث)",
                                    bg = MaterialTheme.colorScheme.tertiaryContainer,
                                    fg = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            } else if (totalRepeats > 1 && currentRepeat > 0) {
                                StatusPillBanner(
                                    text = "جاري التشغيل • التكرار $currentRepeat من $totalRepeats",
                                    bg = MaterialTheme.colorScheme.primaryContainer,
                                    fg = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }

                            // Clickable English Words in LTR with real-time highlight
                            LtrBlock {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    words.forEachIndexed { idx, word ->
                                        val isActive = idx == activeWordIndex && isSpeaking
                                        val wordBg by animateColorAsState(
                                            targetValue = if (isActive) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLow
                                            },
                                            label = "word_highlight_bg",
                                        )
                                        val wordFg by animateColorAsState(
                                            targetValue = if (isActive) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            label = "word_highlight_fg",
                                        )
                                        Surface(
                                            color = wordBg,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .clickable { onTapWord(word, currentSentence.englishText) }
                                                .testTag("studio_word_$idx"),
                                        ) {
                                            Text(
                                                text = word,
                                                color = wordFg,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontFamily = EnglishFontFamily,
                                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                                    fontSize = 21.sp,
                                                    lineHeight = 30.sp,
                                                ),
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "اضغط على أي كلمة لمعرفة معناها ونطقها الصوتي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            )

                            Text(
                                text = currentSentence.arabicTranslation,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Speed Control Strip
                item {
                    val speeds = listOf(0.6f, 0.75f, 0.9f, 1.0f, 1.15f, 1.3f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "السرعة:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        speeds.forEach { spd ->
                            val selected = kotlin.math.abs(settings.speechRate - spd) < 0.03f
                            FilterChip(
                                selected = selected,
                                onClick = { onChangeSpeed(spd) },
                                label = { Text("${spd}x") },
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "${settings.accent.shortLabel} • ${settings.repeatCount}×",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                // Primary Audio & Shadowing Control Deck
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Row 1: Shadow loop & Single listen
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = {
                                        if (isSpeaking || pauseCountdownSeconds > 0 || studioState.isComparing) {
                                            onStopAll()
                                        } else {
                                            onPlayShadow(false)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(50.dp)
                                        .testTag("studio_play_shadow_btn"),
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking || pauseCountdownSeconds > 0) {
                                            Icons.Rounded.Stop
                                        } else {
                                            Icons.AutoMirrored.Rounded.VolumeUp
                                        },
                                        contentDescription = null,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isSpeaking || pauseCountdownSeconds > 0) {
                                            "إيقاف"
                                        } else {
                                            "تظليل (${settings.repeatCount}×)"
                                        },
                                    )
                                }

                                FilledTonalButton(
                                    onClick = { onPlayShadow(true) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("studio_play_once_btn"),
                                ) {
                                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("مرة واحدة")
                                }
                            }

                            // Waveform while recording
                            if (isRecording) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.error),
                                        )
                                        Text(
                                            text = "جاري التسجيل...",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                        LiveWaveformBar(
                                            amplitude = amplitudeLevel,
                                            activeColor = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }

                            // Row 2: Record / Play Recording / Compare A-B
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        if (isRecording) onToggleRecord()
                                        else runWithMicPermission { onToggleRecord() }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isRecording) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.secondary
                                        },
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("studio_record_btn"),
                                ) {
                                    Icon(
                                        imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                        contentDescription = stringResource(R.string.cd_mic),
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isRecording) "إنهاء" else "تسجيل")
                                }

                                OutlinedButton(
                                    onClick = onPlayRecording,
                                    enabled = !currentSentence.lastRecordingPath.isNullOrBlank(),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("studio_play_recording_btn"),
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingRecording) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("تسجيلي")
                                }

                                OutlinedButton(
                                    onClick = onCompare,
                                    enabled = !currentSentence.lastRecordingPath.isNullOrBlank(),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("studio_compare_btn"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("مقارنة")
                                }
                            }

                            // Row 3: Speech Recognition Analysis button
                            FilledTonalButton(
                                onClick = {
                                    if (isListeningSpeech) onStartRecognition()
                                    else runWithMicPermission { onStartRecognition() }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("studio_recognize_btn"),
                            ) {
                                Icon(
                                    imageVector = if (isListeningSpeech) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        isListeningSpeech -> "جاري الاستماع... (اضغط للإيقاف)"
                                        isSpeechRecognitionAvailable -> "تحليل النطق بالتعرّف على الكلام"
                                        else -> "تحليل النطق (غير مدعوم على هذا الجهاز)"
                                    },
                                )
                            }

                            if (isListeningSpeech && partialSpeechText.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    EnglishText(
                                        text = partialSpeechText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Latest Speech Recognition Result & Disclaimer
                if (latestResult != null) {
                    item {
                        PronunciationResultCard(
                            result = latestResult,
                            onWordTap = { onTapWord(it, currentSentence.englishText) },
                        )
                    }
                }

                // 7-part Expandable Pronunciation Guide
                item {
                    PronunciationGuideCard(
                        sentence = currentSentence,
                        expanded = studioState.showPronunciationGuide,
                        onToggleExpand = onToggleGuide,
                    )
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }

    // Word Lookup Bottom Sheet
    studioState.selectedWordInfo?.let { wordInfo ->
        WordLookupSheet(
            info = wordInfo,
            isAlreadySaved = wordInfo.normalizedWord in savedVocabularyWords,
            onDismiss = onDismissWord,
            onSpeakWord = onSpeakWord,
            onSave = onSaveWord,
            onRemove = onRemoveWord,
        )
    }
}

@Composable
private fun StatusPillBanner(
    text: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}
