package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.DailyStatEntity
import com.example.data.local.LessonWithCounts
import com.example.data.model.CefrLevel
import com.example.data.model.DashboardStats
import com.example.data.model.LevelProgressSummary
import com.example.data.model.UserSettings
import com.example.data.repository.HamsaRepository
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.LevelBadge
import com.example.ui.theme.HamsaTheme
import com.example.ui.theme.LocalHamsaSemanticColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    stats: DashboardStats,
    dailyStats: List<DailyStatEntity>,
    settings: UserSettings,
    lessons: List<LessonWithCounts>,
    onContinueLesson: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenLevelInLibrary: (String) -> Unit,
    onOpenCreateCustom: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalHamsaSemanticColors.current.isDark
    val semantic = LocalHamsaSemanticColors.current
    val continueLesson = remember(lessons, settings.lastLessonId) {
        lessons.firstOrNull { it.id == settings.lastLessonId } ?: lessons.firstOrNull()
    }

    val greetingText = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "صباح الهمّة والطلاقة"
            in 12..16 -> "طاب يومك بالتعلّم"
            else -> "مساء هادئ للتدريب"
        }
    }

    val todayLabel = remember {
        SimpleDateFormat("EEEE، d MMMM", Locale("ar")).format(Calendar.getInstance().time)
    }

    val todayMinutes = stats.todayPracticeSeconds / 60f
    val rawGoalProgress = (todayMinutes / settings.dailyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedGoalProgress by animateFloatAsState(
        targetValue = rawGoalProgress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "goal_progress",
    )
    val goalPercent = (rawGoalProgress * 100).toInt()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background,
                        )
                    } else {
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background,
                        )
                    },
                )
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Brand Header & Theme Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 2.dp,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "$greetingText • $todayLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape,
                        tonalElevation = 1.dp,
                    ) {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("home_theme_toggle"),
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "تبديل الوضع الليلي والنهاري",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Editorial Hero Continue Banner
            item {
                HeroContinueCard(
                    lesson = continueLesson,
                    isDark = isDark,
                    onStart = {
                        if (continueLesson != null) onContinueLesson(continueLesson.id)
                        else onOpenLibrary()
                    },
                )
            }

            // Daily Goal Ring + Streak Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        CircularProgressRing(
                            progress = animatedGoalProgress,
                            ringSize = 108.dp,
                            strokeWidth = 10.dp,
                            progressColor = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$goalPercent%",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "${stats.todayPracticeSeconds / 60}/${settings.dailyGoalMinutes} د",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.home_daily_goal),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = when {
                                    rawGoalProgress >= 1f -> "إنجاز رائع اليوم! حافظ على هذا الإيقاع الهادئ."
                                    stats.todayPracticeSeconds > 0 -> {
                                        val remain = (settings.dailyGoalMinutes - stats.todayPracticeSeconds / 60)
                                            .coerceAtLeast(1)
                                        "بداية ممتازة — تبقى $remain دقائق فقط لإكمال هدفك."
                                    }
                                    else -> "ابدأ بجلسة قصيرة مدتها ${settings.dailyGoalMinutes} دقيقة لتعزيز طلاقتك."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.9f),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "سلسلة ${stats.streakDays} يوم",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        )
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(
                                        text = "${settings.accent.shortLabel} • ${settings.speechRate}x",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section Title + 2x2 Progress Metrics Grid with Icon Badges
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "لوحة إحصائيات التقدم",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DashboardMetricCard(
                            icon = Icons.Rounded.RecordVoiceOver,
                            label = "جمل مُدرَّبة",
                            value = "${stats.practicedSentences}",
                            subtitle = "من أصل ${stats.totalSentences}",
                            accent = MaterialTheme.colorScheme.primary,
                            accentBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.weight(1f),
                        )
                        DashboardMetricCard(
                            icon = Icons.Rounded.CheckCircle,
                            label = "جمل متقنة",
                            value = "${stats.masteredSentences}",
                            subtitle = if (stats.totalSentences > 0) {
                                "${(stats.masteredSentences * 100) / stats.totalSentences}% من المنهج"
                            } else "0%",
                            accent = semantic.matchText,
                            accentBg = semantic.matchBg,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DashboardMetricCard(
                            icon = Icons.Rounded.Repeat,
                            label = "إجمالي التكرارات",
                            value = "${stats.totalRepeats}",
                            subtitle = "ترديد صوتي",
                            accent = MaterialTheme.colorScheme.secondary,
                            accentBg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.weight(1f),
                        )
                        DashboardMetricCard(
                            icon = Icons.Rounded.TrackChanges,
                            label = "متوسط المطابقة",
                            value = if (stats.averageAccuracy > 0) "${stats.averageAccuracy}%" else "—",
                            subtitle = if (stats.averageAccuracy > 0) "مؤشر تقريبي" else "ابدأ التحليل",
                            accent = MaterialTheme.colorScheme.tertiary,
                            accentBg = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Quick Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = onOpenLibrary,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("home_browse_lessons_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("مكتبة الدروس")
                    }
                    Button(
                        onClick = onOpenCreateCustom,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("home_create_custom_card"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("درس من نصك")
                    }
                }
            }

            // Weekly Activity Chart
            item {
                WeeklyActivityCard(dailyStats = dailyStats)
            }

            // Interactive CEFR Level Progress Breakdown (A1 - C1)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.home_level_progress),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = "اضغط على أي مستوى لاستعراض دروسه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = "A1 → C1",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        stats.levelSummaries.forEach { summary ->
                            val frac = if (summary.totalSentences == 0) 0f else {
                                summary.masteredSentences.toFloat() / summary.totalSentences.toFloat()
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenLevelInLibrary(summary.level.code) }
                                    .testTag("home_level_row_${summary.level.code}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        LevelBadge(levelCode = summary.level.code)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = buildString {
                                                    append("${summary.masteredSentences}/${summary.totalSentences} متقنة")
                                                    if (summary.averageAccuracy > 0) append(" • ${summary.averageAccuracy}%")
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { frac },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = summary.level.badgeColor,
                                        trackColor = summary.level.badgeColor.copy(alpha = 0.14f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun HeroContinueCard(
    lesson: LessonWithCounts?,
    isDark: Boolean,
    onStart: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_home_hero)
    } else null
    val lessonProgress = if (lesson != null && lesson.totalSentences > 0) {
        lesson.masteredSentences.toFloat() / lesson.totalSentences.toFloat()
    } else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_home_hero,
                contentDescription = stringResource(R.string.cd_hero_art),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xC80F2424),
                                    Color(0xF00C1414),
                                )
                            } else {
                                listOf(
                                    Color(0xA6FFFFFF),
                                    Color(0xF0FFFFFF),
                                )
                            },
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (lesson != null) {
                        LevelBadge(levelCode = lesson.levelCode)
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "${lesson.estimatedMinutes} دقائق",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = lesson?.titleAr ?: stringResource(R.string.home_greeting),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                    )
                    Text(
                        text = lesson?.let {
                            "${it.masteredSentences} من ${it.totalSentences} جمل متقنة في هذا الدرس"
                        } ?: "ابدأ رحلتك اليومية في المحاكاة الصوتية وتطوير الطلاقة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (lesson != null) {
                        LinearProgressIndicator(
                            progress = { lessonProgress },
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        )
                    }
                }

                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("home_continue_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.home_continue_lesson),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    accentBg: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WeeklyActivityCard(dailyStats: List<DailyStatEntity>) {
    val mapByDate = dailyStats.associateBy { it.dateKey }
    val dayFmt = SimpleDateFormat("EEE", Locale("ar"))
    val days = (6 downTo 0).map { offset ->
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -offset)
        val key = HamsaRepository.currentDateKey(cal.time)
        val minutes = (mapByDate[key]?.practiceSeconds ?: 0) / 60f
        Triple(dayFmt.format(cal.time), minutes, offset == 0)
    }
    val totalWeekMinutes = days.sumOf { it.second.toDouble() }.toInt()
    val maxMinutes = maxOf(10f, days.maxOfOrNull { it.second } ?: 10f)
    val barActiveColor = MaterialTheme.colorScheme.primary
    val barPastColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    val barTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "نشاط آخر 7 أيام",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "المجموع الأسبوعي: $totalWeekMinutes دقيقة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "بالدقائق",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp),
            ) {
                val count = days.size
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.46f).coerceAtMost(26.dp.toPx())
                days.forEachIndexed { idx, (_, mins, isToday) ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val left = centerX - barWidth / 2f
                    drawRoundRect(
                        color = barTrackColor,
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                    )
                    val ratio = (mins / maxMinutes).coerceIn(0f, 1f)
                    if (ratio > 0f) {
                        val h = (size.height * ratio).coerceAtLeast(10.dp.toPx())
                        drawRoundRect(
                            color = if (isToday) barActiveColor else barPastColor,
                            topLeft = Offset(left, size.height - h),
                            size = Size(barWidth, h),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                days.forEach { (label, _, isToday) ->
                    Text(
                        text = label.take(6),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        ),
                        color = if (isToday) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeScreenLightPreview() {
    HamsaTheme(darkTheme = false) {
        HomeScreen(
            stats = DashboardStats(
                practicedSentences = 18,
                masteredSentences = 11,
                totalSentences = 50,
                totalRepeats = 42,
                todayPracticeSeconds = 540,
                streakDays = 5,
                averageAccuracy = 84,
                levelSummaries = CefrLevel.entries.mapIndexed { idx, lvl ->
                    LevelProgressSummary(
                        level = lvl,
                        totalSentences = 10,
                        practicedSentences = (8 - idx * 2).coerceAtLeast(0),
                        masteredSentences = (6 - idx * 2).coerceAtLeast(0),
                        averageAccuracy = if (idx < 3) 86 - idx * 5 else 0,
                    )
                },
            ),
            dailyStats = emptyList(),
            settings = UserSettings(),
            lessons = listOf(
                LessonWithCounts(
                    id = "a1_greetings_1",
                    titleAr = "التعارف والترحيب الأولي",
                    titleEn = "First Meetings & Greetings",
                    descriptionAr = "جمل أساسية للتعريف بنفسك.",
                    levelCode = "A1",
                    topicKey = "greetings",
                    unitOrder = 1,
                    lessonOrder = 1,
                    isCustom = false,
                    estimatedMinutes = 5,
                    totalSentences = 5,
                    masteredSentences = 2,
                    practicedSentences = 4,
                )
            ),
            onContinueLesson = {},
            onOpenLibrary = {},
            onOpenLevelInLibrary = {},
            onOpenCreateCustom = {},
            onToggleTheme = {},
        )
    }
}
