package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.AcademyData
import com.example.engine.CharStatus
import com.example.model.AppSettings
import com.example.model.LessonProgress
import com.example.model.LessonTrack
import com.example.ui.components.KeyboardCaptureContainer
import com.example.ui.components.MetricPill
import com.example.ui.components.NovaCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.VirtualKeyboard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTypeNovaColors
import com.example.viewmodel.LearnUiState
import com.example.viewmodel.TypeNovaViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearnScreen(
    uiState: LearnUiState,
    lessonProgress: Map<String, LessonProgress>,
    settings: AppSettings,
    lastPressedKey: Char?,
    viewModel: TypeNovaViewModel,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    var selectedTrack by remember { mutableStateOf<LessonTrack?>(null) }
    val lessons = remember(selectedTrack) {
        if (selectedTrack == null) AcademyData.lessons
        else AcademyData.lessons.filter { it.track == selectedTrack }
    }
    val completedCount = AcademyData.lessons.count { lessonProgress[it.id]?.completed == true }
    val session = uiState.session

    KeyboardCaptureContainer(
        inputManager = viewModel.inputManager,
        onInput = viewModel::handleLearnInput,
        requestFocusKey = uiState.activeLesson.id,
        modifier = modifier
            .fillMaxSize()
            .testTag("learn_screen")
    ) { _, focusHardwareCapture ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Learning Academy",
                    subtitle = "$completedCount / ${AcademyData.lessons.size} lessons mastered",
                    trailing = {
                        IconButton(
                            onClick = {
                                viewModel.restartLesson()
                                focusHardwareCapture()
                            },
                            modifier = Modifier.testTag("learn_header_restart_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Restart lesson")
                        }
                    }
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickActionChip(
                        label = "All Tracks",
                        selected = selectedTrack == null,
                        accent = nova.neonCyan,
                        testTag = "track_all",
                        onClick = { selectedTrack = null }
                    )
                    LessonTrack.entries.forEach { track ->
                        QuickActionChip(
                            label = track.label,
                            selected = selectedTrack == track,
                            accent = nova.electricPurple,
                            testTag = "track_${track.name.lowercase()}",
                            onClick = { selectedTrack = track }
                        )
                    }
                }

                NovaCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = nova.neonCyan,
                    onClick = { focusHardwareCapture() }
                ) {
                    Text(
                        text = "${uiState.activeLesson.track.label.uppercase()} • ${uiState.activeLesson.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = nova.neonCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.activeLesson.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.activeLesson.instructions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = nova.textMuted
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MetricPill("WPM", "${session.netWpm}", nova.neonCyan, Modifier.weight(1f))
                        MetricPill("Acc", "${session.accuracy.roundToInt()}%", nova.success, Modifier.weight(1f))
                        MetricPill("Goal", "${uiState.activeLesson.targetAccuracy}%", nova.warning, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val annotatedDrill = buildAnnotatedString {
                        session.targetText.forEachIndexed { idx, ch ->
                            val status = session.statuses.getOrElse(idx) { CharStatus.UNTYPED }
                            val isCursor = idx == session.cursorIndex && !session.finished
                            val style = when {
                                isCursor -> SpanStyle(
                                    color = nova.neonCyan,
                                    background = nova.cursorBg,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                                status == CharStatus.CORRECT -> SpanStyle(color = nova.success)
                                status == CharStatus.INCORRECT -> SpanStyle(
                                    color = nova.danger,
                                    background = nova.danger.copy(alpha = 0.24f)
                                )
                                else -> SpanStyle(color = nova.untypedChar)
                            }
                            withStyle(style) { append(ch) }
                        }
                    }
                    Text(
                        text = annotatedDrill,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = settings.typingFontSize.spValue.sp,
                        lineHeight = (settings.typingFontSize.spValue + 8).sp,
                        modifier = Modifier.testTag("learn_drill_text")
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val resultMsg = when (uiState.lastLessonPassed) {
                            true -> "Lesson Passed! Progress saved."
                            false -> "Completed — aim for ${uiState.activeLesson.targetAccuracy}%+ accuracy."
                            null -> "Type the drill below to complete"
                        }
                        Text(
                            text = resultMsg,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.lastLessonPassed == true) nova.success else nova.textMuted,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                viewModel.restartLesson()
                                focusHardwareCapture()
                            },
                            modifier = Modifier.testTag("learn_restart_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Restart lesson")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Retry")
                        }
                    }
                }

                SectionHeader(title = "Curriculum", subtitle = "Tap any lesson to practice")
                lessons.forEach { lesson ->
                    val prog = lessonProgress[lesson.id]
                    val isSelected = lesson.id == uiState.activeLesson.id
                    val done = prog?.completed == true
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                viewModel.selectLesson(lesson)
                                focusHardwareCapture()
                            }
                            .testTag("lesson_item_${lesson.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) nova.cardElevated else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isSelected -> nova.neonCyan
                                done -> nova.success.copy(alpha = 0.5f)
                                else -> nova.cardBorder
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (done) "Completed" else "Pending",
                                    tint = if (done) nova.success else nova.textMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = lesson.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${lesson.track.label} • Target ${lesson.targetWpm} WPM / ${lesson.targetAccuracy}% acc",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = nova.textMuted
                                    )
                                }
                            }
                            if (prog != null && prog.attempts > 0) {
                                Text(
                                    text = "${prog.bestWpm} WPM\n${prog.bestAccuracy.roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = nova.neonCyan
                                )
                            } else if (isSelected) {
                                Button(onClick = {
                                    viewModel.restartLesson()
                                    focusHardwareCapture()
                                }) {
                                    Text("Active")
                                }
                            }
                        }
                    }
                }
            }

            VirtualKeyboard(
                expectedChar = if (session.finished) null else session.expectedChar,
                lastPressedChar = lastPressedKey,
                showFingerZones = settings.showFingerZones,
                onInput = viewModel::handleLearnInput
            )
        }
    }
}
