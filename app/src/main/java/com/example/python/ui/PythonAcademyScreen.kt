package com.example.python.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.CentralInputManager
import com.example.model.AppSettings
import com.example.python.model.PythonLessonDto
import com.example.python.model.PythonLessonProgress
import com.example.python.model.PythonTrack
import com.example.python.viewmodel.PythonAcademyController
import com.example.python.viewmodel.PythonAcademySection
import com.example.python.viewmodel.PythonAcademyUiState
import com.example.python.viewmodel.PythonLessonTab
import com.example.ui.components.MetricPill
import com.example.ui.components.NovaCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalTypeNovaColors
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.roundToInt

@Composable
fun PythonAcademyScreen(
    uiState: PythonAcademyUiState,
    settings: AppSettings,
    lastPressedKey: Char?,
    inputManager: CentralInputManager,
    controller: PythonAcademyController,
    onToggleVirtualKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("python_academy_screen")
    ) {
        // Section Navigation Strip
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PythonAcademySection.entries.forEach { section ->
                    val label = when (section) {
                        PythonAcademySection.DASHBOARD -> "Path (${uiState.dashboardStats.completedTopics}/33)"
                        PythonAcademySection.LESSON -> "Lesson Studio"
                        PythonAcademySection.PROJECTS -> "Projects (${uiState.projects.size})"
                        PythonAcademySection.RUNNER -> "Run Code"
                    }
                    QuickActionChip(
                        label = label,
                        selected = uiState.activeSection == section,
                        accent = when (section) {
                            PythonAcademySection.DASHBOARD -> nova.neonCyan
                            PythonAcademySection.LESSON -> nova.electricPurple
                            PythonAcademySection.PROJECTS -> nova.electricBlue
                            PythonAcademySection.RUNNER -> nova.success
                        },
                        testTag = "py_section_${section.name.lowercase()}",
                        onClick = { controller.selectSection(section) }
                    )
                }
            }
        }

        when (uiState.activeSection) {
            PythonAcademySection.DASHBOARD -> PythonDashboardView(
                uiState = uiState,
                controller = controller,
                modifier = Modifier.weight(1f)
            )
            PythonAcademySection.LESSON -> PythonLessonDetailView(
                uiState = uiState,
                settings = settings,
                lastPressedKey = lastPressedKey,
                inputManager = inputManager,
                controller = controller,
                onToggleVirtualKeyboard = onToggleVirtualKeyboard,
                modifier = Modifier.weight(1f)
            )
            PythonAcademySection.PROJECTS -> PythonProjectsView(
                uiState = uiState,
                settings = settings,
                lastPressedKey = lastPressedKey,
                inputManager = inputManager,
                controller = controller,
                onToggleVirtualKeyboard = onToggleVirtualKeyboard,
                modifier = Modifier.weight(1f)
            )
            PythonAcademySection.RUNNER -> PythonRunnerView(
                uiState = uiState,
                controller = controller,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PythonDashboardView(
    uiState: PythonAcademyUiState,
    controller: PythonAcademyController,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val stats = uiState.dashboardStats
    val trackLessons = uiState.lessons
        .filter { PythonTrack.fromId(it.track) == uiState.activeTrack }
        .sortedBy { it.order }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("py_dashboard_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Dashboard Card
        item {
            NovaCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = nova.neonCyan.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PYTHON CODING ACADEMY",
                            style = MaterialTheme.typography.labelLarge,
                            color = nova.neonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Track Rank: ${stats.currentLevelLabel}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Learn concepts, type real Python, pass quizzes & solve coding challenges.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = nova.textMuted
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = nova.electricPurple.copy(alpha = 0.2f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${stats.completedTopics}/${stats.totalTopics}",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = nova.electricPurple
                            )
                            Text(
                                text = "Topics",
                                style = MaterialTheme.typography.labelMedium,
                                color = nova.textMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val pct = (stats.completedTopics.toFloat() / stats.totalTopics.coerceAtLeast(1).toFloat())
                    .coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = nova.neonCyan,
                    trackColor = nova.cardBorder
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPill("Py WPM", "${stats.averageWpm}", nova.neonCyan, Modifier.weight(1f))
                    MetricPill(
                        "Accuracy",
                        if (stats.averageAccuracy <= 0.0) "—" else "${stats.averageAccuracy.roundToInt()}%",
                        nova.success,
                        Modifier.weight(1f)
                    )
                    MetricPill("Quiz Avg", "${stats.averageQuizPercent}%", nova.electricPurple, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPill("Challenges", "${stats.totalChallengesSolved}", nova.warning, Modifier.weight(1f))
                    MetricPill("Projects", "${stats.totalProjectsCompleted}/9", nova.electricBlue, Modifier.weight(1f))
                    MetricPill("Time", formatPyDuration(stats.totalPracticeSeconds), nova.neonCyan, Modifier.weight(1f))
                }

                stats.recommendedNextLesson?.let { nextLesson ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { controller.openLesson(nextLesson.id, PythonLessonTab.LEARN) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("py_continue_recommended_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = nova.neonCyan,
                            contentColor = Color(0xFF041019)
                        )
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Recommended: #${nextLesson.order} ${nextLesson.title}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Weak Topics Alert (when applicable)
        if (stats.weakTopics.isNotEmpty()) {
            item {
                NovaCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = nova.warning.copy(alpha = 0.65f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = nova.warning)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Weak Topics to Review",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = nova.warning
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stats.weakTopics.forEach { weak ->
                            QuickActionChip(
                                label = "#${weak.order} ${weak.title}",
                                selected = false,
                                accent = nova.warning,
                                testTag = "py_weak_${weak.id}",
                                onClick = { controller.openLesson(weak.id, PythonLessonTab.TYPE) }
                            )
                        }
                    }
                }
            }
        }

        // Python Academy Badges Strip
        item {
            SectionHeader(
                title = "Python Mastery Badges",
                subtitle = "${uiState.pythonAchievements.count { it.isUnlocked }}/${uiState.pythonAchievements.size} unlocked"
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.pythonAchievements.forEach { ach ->
                    NovaCard(
                        modifier = Modifier.width(196.dp),
                        borderColor = if (ach.isUnlocked) nova.success else nova.cardBorder
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (ach.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.AutoAwesome,
                                contentDescription = ach.title,
                                tint = if (ach.isUnlocked) nova.success else nova.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = ach.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (ach.isUnlocked) nova.success else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ach.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = nova.textMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (ach.isUnlocked) "UNLOCKED +${ach.xpReward} XP" else "+${ach.xpReward} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (ach.isUnlocked) nova.success else nova.neonCyan
                        )
                    }
                }
            }
        }

        // Learning Track Selector (33 Structured Modules)
        item {
            SectionHeader(
                title = "Python Learning Path",
                subtitle = "33 interactive modules across 3 structured tracks"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PythonTrack.entries.forEach { track ->
                    val inTrack = uiState.lessons.filter { PythonTrack.fromId(it.track) == track }
                    val doneCount = inTrack.count { uiState.progressMap[it.id]?.completed == true }
                    QuickActionChip(
                        label = "${track.label} ($doneCount/${inTrack.size})",
                        selected = uiState.activeTrack == track,
                        accent = when (track) {
                            PythonTrack.BEGINNER -> nova.neonCyan
                            PythonTrack.INTERMEDIATE -> nova.electricPurple
                            PythonTrack.DATA_SCIENCE -> nova.success
                        },
                        testTag = "py_track_${track.id}",
                        onClick = { controller.selectTrack(track) }
                    )
                }
            }
        }

        // Topic Cards
        items(trackLessons, key = { it.id }) { lesson ->
            PythonTopicRowCard(
                lesson = lesson,
                progress = uiState.progressMap[lesson.id],
                isSelected = lesson.id == uiState.currentLessonId,
                onOpen = { controller.openLesson(lesson.id, PythonLessonTab.LEARN) }
            )
        }
    }
}

@Composable
private fun PythonTopicRowCard(
    lesson: PythonLessonDto,
    progress: PythonLessonProgress?,
    isSelected: Boolean,
    onOpen: () -> Unit
) {
    val nova = LocalTypeNovaColors.current
    val completed = progress?.completed == true
    val isWeak = progress != null && progress.attempts > 0 &&
        (progress.bestAccuracy < 88.0 || (!progress.quizPassed && progress.bestQuizScore < 2))

    NovaCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("py_topic_${lesson.id}"),
        borderColor = when {
            completed -> nova.success
            isSelected -> nova.neonCyan
            isWeak -> nova.warning.copy(alpha = 0.7f)
            else -> nova.cardBorder
        },
        onClick = onOpen
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = (if (completed) nova.success else nova.neonCyan).copy(alpha = 0.16f)
                ) {
                    Text(
                        text = lesson.order.toString().padStart(2, '0'),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (completed) nova.success else nova.neonCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    val metaText = if (progress != null && (progress.typingCompleted || progress.attempts > 0)) {
                        "Best ${progress.bestWpm} WPM • ${progress.bestAccuracy.roundToInt()}% • Quiz ${progress.bestQuizScore}/3 • Ch ${progress.challengesSolved}/2"
                    } else {
                        "${lesson.difficulty} • ${lesson.objectives.firstOrNull().orEmpty()}"
                    }
                    Text(
                        text = metaText,
                        style = MaterialTheme.typography.bodySmall,
                        color = nova.textMuted
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = if (completed) "Completed" else "Open lesson",
                tint = if (completed) nova.success else nova.neonCyan
            )
        }
    }
}

private fun formatPyDuration(totalSeconds: Int): String {
    if (totalSeconds < 60) return "${totalSeconds}s"
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return if (mins < 60) "${mins}m ${secs}s" else "${mins / 60}h ${mins % 60}m"
}
