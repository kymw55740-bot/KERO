package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedSentenceItem
import com.example.data.local.VocabularyEntity
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.EnglishText
import com.example.ui.components.LevelBadge
import com.example.ui.theme.LocalHamsaSemanticColors

@Composable
fun SavedScreen(
    savedSentences: List<SavedSentenceItem>,
    vocabulary: List<VocabularyEntity>,
    onOpenSentence: (lessonId: String, orderIndex: Int) -> Unit,
    onRemoveSavedSentence: (String) -> Unit,
    onRemoveVocabulary: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredSentences = remember(savedSentences, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) savedSentences else savedSentences.filter {
            it.englishText.lowercase().contains(q) ||
                it.arabicTranslation.lowercase().contains(q) ||
                it.lessonTitleAr.lowercase().contains(q)
        }
    }

    val filteredVocab = remember(vocabulary, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) vocabulary else vocabulary.filter {
            it.word.lowercase().contains(q) ||
                it.meaningAr.lowercase().contains(q) ||
                it.exampleEn.lowercase().contains(q)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.saved_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.saved_search_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("saved_search_input"),
                )
            }

            PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("${stringResource(R.string.saved_tab_sentences)} (${savedSentences.size})") },
                    modifier = Modifier.testTag("saved_tab_sentences"),
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("${stringResource(R.string.saved_tab_words)} (${vocabulary.size})") },
                    modifier = Modifier.testTag("saved_tab_words"),
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (selectedTabIndex == 0) {
                    if (filteredSentences.isEmpty()) {
                        item {
                            CalmEmptyState(
                                title = "لا توجد جمل محفوظة بعد",
                                subtitle = "أثناء التدريب في الاستوديو، اضغط على أيقونة الحفظ لإضافة الجمل الصعبة ومراجعتها لاحقاً.",
                            )
                        }
                    } else {
                        items(filteredSentences, key = { it.id }) { item ->
                            SavedSentenceCard(
                                item = item,
                                onOpen = { onOpenSentence(item.lessonId, item.orderIndex) },
                                onSpeak = { onSpeakText(item.englishText) },
                                onRemove = { onRemoveSavedSentence(item.id) },
                            )
                        }
                    }
                } else {
                    if (filteredVocab.isEmpty()) {
                        item {
                            CalmEmptyState(
                                title = "قائمة المفردات فارغة",
                                subtitle = "اضغط على أي كلمة إنجليزية داخل الجملة لمعرفة معناها وحفظها هنا مع مثالها ونطقها.",
                            )
                        }
                    } else {
                        items(filteredVocab, key = { it.normalizedWord }) { word ->
                            SavedVocabularyCard(
                                vocab = word,
                                onSpeak = { onSpeakText(word.word) },
                                onRemove = { onRemoveVocabulary(word.normalizedWord) },
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun SavedSentenceCard(
    item: SavedSentenceItem,
    onOpen: () -> Unit,
    onSpeak: () -> Unit,
    onRemove: () -> Unit,
) {
    val semantic = LocalHamsaSemanticColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LevelBadge(levelCode = item.levelCode)
                    Text(
                        text = item.lessonTitleAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    IconButton(onClick = onSpeak) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_play_word),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            EnglishText(
                text = item.englishText,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                text = item.arabicTranslation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (item.isMastered || item.bestAccuracy >= 0) {
                Text(
                    text = buildString {
                        if (item.isMastered) append("متقنة ✓")
                        if (item.isMastered && item.bestAccuracy >= 0) append(" • ")
                        if (item.bestAccuracy >= 0) append("أفضل تطابق: ${item.bestAccuracy}%")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.matchText,
                )
            }
        }
    }
}

@Composable
private fun SavedVocabularyCard(
    vocab: VocabularyEntity,
    onSpeak: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    EnglishText(
                        text = vocab.word,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    EnglishText(
                        text = vocab.ipa,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    IconButton(onClick = onSpeak) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_play_word),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(
                text = vocab.meaningAr,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (vocab.exampleEn.isNotBlank()) {
                EnglishText(
                    text = vocab.exampleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (vocab.exampleAr.isNotBlank()) {
                Text(
                    text = vocab.exampleAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
