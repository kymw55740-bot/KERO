package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LessonWithCounts
import com.example.data.model.CefrLevel
import com.example.data.model.LessonTopic
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.EnglishText
import com.example.ui.components.LevelBadge
import com.example.ui.theme.LocalHamsaSemanticColors

@Composable
fun LibraryScreen(
    lessons: List<LessonWithCounts>,
    selectedLevel: String?,
    onSelectLevel: (String?) -> Unit,
    onSelectLesson: (String) -> Unit,
    onDeleteCustomLesson: (String) -> Unit,
    onOpenCreateCustom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf<String?>(null) }

    val filtered = remember(lessons, searchQuery, selectedLevel, selectedTopic) {
        val q = searchQuery.trim().lowercase()
        lessons.filter { lesson ->
            val matchLevel = selectedLevel == null || lesson.levelCode.equals(selectedLevel, true)
            val matchTopic = selectedTopic == null || lesson.topicKey == selectedTopic
            val matchQuery = q.isEmpty() ||
                lesson.titleAr.lowercase().contains(q) ||
                lesson.titleEn.lowercase().contains(q) ||
                lesson.descriptionAr.lowercase().contains(q) ||
                LessonTopic.fromKey(lesson.topicKey).labelAr.lowercase().contains(q)
            matchLevel && matchTopic && matchQuery
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenCreateCustom,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("درس مخصص") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("library_add_custom_fab"),
            )
        },
    ) { innerPadding ->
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.library_title),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "اختر مستواك أو الموضوع وابدأ الترديد الصوتي خطوة بخطوة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Search bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(stringResource(R.string.library_search_hint)) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input"),
                    )
                }

                // CEFR Level Filter Chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { onSelectLevel(null) },
                            label = { Text(stringResource(R.string.library_all_levels)) },
                        )
                        CefrLevel.entries.forEach { level ->
                            FilterChip(
                                selected = selectedLevel == level.code,
                                onClick = {
                                    onSelectLevel(if (selectedLevel == level.code) null else level.code)
                                },
                                label = { Text("${level.code} ${level.titleAr}") },
                            )
                        }
                    }
                }

                // Topic Filter Chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = selectedTopic == null,
                            onClick = { selectedTopic = null },
                            label = { Text(stringResource(R.string.library_all_topics)) },
                        )
                        LessonTopic.entries.forEach { topic ->
                            FilterChip(
                                selected = selectedTopic == topic.key,
                                onClick = {
                                    selectedTopic = if (selectedTopic == topic.key) null else topic.key
                                },
                                label = { Text(topic.labelAr) },
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        CalmEmptyState(
                            title = "لا توجد دروس مطابقة للبحث",
                            subtitle = "جرّب إزالة بعض الفلاتر أو أنشئ درساً مخصصاً من نصك الخاص.",
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { lesson ->
                        LessonCard(
                            lesson = lesson,
                            onClick = { onSelectLesson(lesson.id) },
                            onDelete = if (lesson.isCustom) {
                                { onDeleteCustomLesson(lesson.id) }
                            } else null,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: LessonWithCounts,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val topicLabel = LessonTopic.fromKey(lesson.topicKey).labelAr
    val progress = if (lesson.totalSentences == 0) 0f else {
        lesson.masteredSentences.toFloat() / lesson.totalSentences.toFloat()
    }
    val completed = lesson.totalSentences > 0 && lesson.masteredSentences >= lesson.totalSentences
    val semantic = LocalHamsaSemanticColors.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                    LevelBadge(levelCode = lesson.levelCode)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = topicLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                } else if (completed) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "مكتمل",
                        tint = semantic.matchText,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lesson.titleAr,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                EnglishText(
                    text = lesson.titleEn,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Text(
                text = lesson.descriptionAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${lesson.estimatedMinutes} دقائق • ${lesson.totalSentences} جمل",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "${lesson.masteredSentences}/${lesson.totalSentences} متقنة",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (completed) semantic.matchText else MaterialTheme.colorScheme.primary,
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (completed) semantic.matchText else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                )
            }
        }
    }
}
