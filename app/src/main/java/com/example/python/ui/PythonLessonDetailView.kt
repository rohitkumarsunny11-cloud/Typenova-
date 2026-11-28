package com.example.python.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CentralInputManager
import com.example.model.AppSettings
import com.example.python.engine.PythonSyntaxHighlighter
import com.example.python.model.PythonLessonDto
import com.example.python.viewmodel.PythonAcademyController
import com.example.python.viewmodel.PythonAcademySection
import com.example.python.viewmodel.PythonAcademyUiState
import com.example.python.viewmodel.PythonExerciseLevel
import com.example.python.viewmodel.PythonLessonTab
import com.example.ui.components.KeyboardCaptureContainer
import com.example.ui.components.MetricPill
import com.example.ui.components.NovaCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SystemKeyboardFallbackButton
import com.example.ui.components.VirtualKeyboard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTypeNovaColors
import kotlin.math.roundToInt

@Composable
fun PythonLessonDetailView(
    uiState: PythonAcademyUiState,
    settings: AppSettings,
    lastPressedKey: Char?,
    inputManager: CentralInputManager,
    controller: PythonAcademyController,
    onToggleVirtualKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val lesson = uiState.currentLesson ?: return

    BackHandler {
        controller.selectSection(PythonAcademySection.DASHBOARD)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("py_lesson_detail_view")
    ) {
        // Lesson Header & Tab Selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = { controller.selectSection(PythonAcademySection.DASHBOARD) },
                        modifier = Modifier.testTag("py_back_to_path_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Python Path")
                    }
                    Column {
                        Text(
                            text = "#${lesson.order} ${lesson.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${lesson.track.replace('_', ' ').uppercase()} • ${lesson.difficulty}",
                            style = MaterialTheme.typography.labelMedium,
                            color = nova.neonCyan
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    QuickActionChip(
                        label = if (uiState.showHindi) "हिं ON" else "EN / हिं",
                        selected = uiState.showHindi,
                        accent = nova.electricPurple,
                        testTag = "py_hindi_toggle_btn",
                        onClick = { controller.toggleHindiExplanation(uiState.showHindi) }
                    )
                    IconButton(
                        onClick = { controller.goToNextLesson() },
                        modifier = Modifier.testTag("py_header_next_lesson_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next Python lesson")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PythonLessonTab.entries.forEach { tab ->
                    QuickActionChip(
                        label = tab.label,
                        selected = uiState.lessonTab == tab,
                        accent = nova.neonCyan,
                        testTag = "py_lesson_tab_${tab.name.lowercase()}",
                        onClick = { controller.selectLessonTab(tab) }
                    )
                }
            }
        }

        when (uiState.lessonTab) {
            PythonLessonTab.LEARN -> PythonLearnTabContent(
                lesson = lesson,
                showHindi = uiState.showHindi,
                controller = controller,
                modifier = Modifier.weight(1f)
            )
            PythonLessonTab.TYPE -> PythonTypeTabContent(
                uiState = uiState,
                lesson = lesson,
                settings = settings,
                lastPressedKey = lastPressedKey,
                inputManager = inputManager,
                controller = controller,
                onToggleVirtualKeyboard = onToggleVirtualKeyboard,
                modifier = Modifier.weight(1f)
            )
            PythonLessonTab.QUIZ -> PythonQuizTabContent(
                uiState = uiState,
                lesson = lesson,
                controller = controller,
                modifier = Modifier.weight(1f)
            )
            PythonLessonTab.CHALLENGE -> PythonChallengeTabContent(
                uiState = uiState,
                lesson = lesson,
                controller = controller,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PythonLearnTabContent(
    lesson: PythonLessonDto,
    showHindi: Boolean,
    controller: PythonAcademyController,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("py_learn_tab_content"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NovaCard(modifier = Modifier.fillMaxWidth(), borderColor = nova.neonCyan.copy(alpha = 0.5f)) {
            Text("Learning Objectives", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = nova.neonCyan)
            Spacer(modifier = Modifier.height(4.dp))
            lesson.objectives.forEach { obj ->
                Text("• $obj", style = MaterialTheme.typography.bodyMedium)
            }
        }

        NovaCard(modifier = Modifier.fillMaxWidth()) {
            Text("What It Means", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(lesson.whatItMeans, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Why It Is Used", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(lesson.whyUsed, style = MaterialTheme.typography.bodyMedium, color = nova.textMuted)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Simple Explanation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(lesson.explanationEn, style = MaterialTheme.typography.bodyMedium)
            if (showHindi) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = nova.electricPurple.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = nova.electricPurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(lesson.explanationHi, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        NovaCard(modifier = Modifier.fillMaxWidth(), borderColor = nova.electricBlue.copy(alpha = 0.5f)) {
            Text("Syntax & Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = nova.electricBlue)
            Spacer(modifier = Modifier.height(4.dp))
            lesson.syntaxRules.forEach { rule ->
                Text("• $rule", style = MaterialTheme.typography.bodyMedium)
            }
        }

        NovaCard(modifier = Modifier.fillMaxWidth(), borderColor = nova.electricPurple.copy(alpha = 0.6f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Python Example", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = { controller.loadPredefinedIntoRunner(lesson.exampleCode) },
                    modifier = Modifier.testTag("py_example_simulate_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Simulate Output")
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = PythonSyntaxHighlighter.highlightCode(lesson.exampleCode, nova),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Expected Output", style = MaterialTheme.typography.labelLarge, color = nova.success, fontWeight = FontWeight.Bold)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = nova.success.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = lesson.expectedOutput,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    color = nova.success,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Line-by-Line Breakdown", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            lesson.lineByLine.forEach { line ->
                Text("• $line", style = MaterialTheme.typography.bodySmall, color = nova.textMuted)
            }
        }

        NovaCard(modifier = Modifier.fillMaxWidth(), borderColor = nova.warning.copy(alpha = 0.6f)) {
            Text("Common Mistakes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = nova.warning)
            Spacer(modifier = Modifier.height(4.dp))
            lesson.commonMistakes.forEach { mistake ->
                Text("• $mistake", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Button(
            onClick = { controller.selectLessonTab(PythonLessonTab.TYPE) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("py_start_typing_cta"),
            colors = ButtonDefaults.buttonColors(containerColor = nova.neonCyan, contentColor = Color(0xFF041019))
        ) {
            Text("Start Code Typing Exercise", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PythonTypeTabContent(
    uiState: PythonAcademyUiState,
    lesson: PythonLessonDto,
    settings: AppSettings,
    lastPressedKey: Char?,
    inputManager: CentralInputManager,
    controller: PythonAcademyController,
    onToggleVirtualKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val session = uiState.typingSession
    val exercise = uiState.activeExercise
    var showIndentGuides by remember { mutableStateOf(true) }

    KeyboardCaptureContainer(
        inputManager = inputManager,
        onInput = controller::handlePythonTypingInput,
        requestFocusKey = "${lesson.id}_${uiState.selectedExerciseLevel}",
        modifier = modifier
            .fillMaxSize()
            .testTag("py_type_tab_content")
    ) { openSystemKeyboard, focusHardwareCapture ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PythonExerciseLevel.entries.forEach { lvl ->
                        QuickActionChip(
                            label = lvl.label,
                            selected = uiState.selectedExerciseLevel == lvl,
                            accent = nova.electricPurple,
                            testTag = "py_ex_lvl_${lvl.name.lowercase()}",
                            onClick = {
                                controller.selectExerciseLevel(lvl)
                                focusHardwareCapture()
                            }
                        )
                    }
                    QuickActionChip(
                        label = if (showIndentGuides) "Indent · ON" else "Indent · OFF",
                        selected = showIndentGuides,
                        accent = nova.electricBlue,
                        testTag = "py_indent_guide_toggle",
                        onClick = { showIndentGuides = !showIndentGuides }
                    )
                    IconButton(
                        onClick = {
                            controller.restartPythonTyping()
                            focusHardwareCapture()
                        },
                        modifier = Modifier.testTag("py_typing_restart_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Restart typing exercise")
                    }
                    IconButton(onClick = onToggleVirtualKeyboard) {
                        Icon(
                            Icons.Rounded.Keyboard,
                            contentDescription = "Toggle virtual keyboard",
                            tint = if (settings.showVirtualKeyboard) nova.neonCyan else nova.textMuted
                        )
                    }
                }

                if (exercise != null) {
                    Text(
                        text = "${exercise.title}: ${exercise.prompt}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = nova.textMuted
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetricPill("Net WPM", "${session.netWpm}", nova.neonCyan, Modifier.weight(1f))
                    MetricPill("Accuracy", "${session.accuracy.roundToInt()}%", nova.success, Modifier.weight(1f))
                    MetricPill("Errors", "${session.errorCount}", nova.danger, Modifier.weight(1f))
                }

                NovaCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (session.finished) nova.success else nova.electricBlue,
                    onClick = {
                        focusHardwareCapture()
                        if (!settings.showVirtualKeyboard) openSystemKeyboard()
                    }
                ) {
                    Text(
                        text = PythonSyntaxHighlighter.highlightTypingOverlay(
                            session = session,
                            nova = nova,
                            showIndentGuides = showIndentGuides
                        ),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = (settings.typingFontSize.spValue - 2).coerceAtLeast(13).sp,
                        lineHeight = (settings.typingFontSize.spValue + 6).sp,
                        modifier = Modifier.testTag("py_typing_code_display")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Indent Helper: TAB inserts indent • ENTER inserts ↵ • Copy-paste disabled",
                        style = MaterialTheme.typography.labelSmall,
                        color = nova.textMuted
                    )
                }

                if (session.finished) {
                    NovaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("py_typing_recap_card"),
                        borderColor = nova.success
                    ) {
                        Text(
                            text = "Code Typed! ${session.netWpm} WPM • ${session.accuracy.roundToInt()}% Accuracy",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = nova.success
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("What this code does: ${lesson.whatItMeans}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Expected Output:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = exercise?.expectedOutput ?: lesson.expectedOutput,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = nova.neonCyan
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Watch Out For: ${lesson.commonMistakes.firstOrNull().orEmpty()}", style = MaterialTheme.typography.bodySmall, color = nova.warning)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                controller.restartPythonTyping()
                                focusHardwareCapture()
                            }) {
                                Text("Retry")
                            }
                            Button(
                                onClick = { controller.selectLessonTab(PythonLessonTab.QUIZ) },
                                modifier = Modifier.testTag("py_goto_quiz_btn")
                            ) {
                                Text("Concept Quiz (3 Qs)")
                            }
                        }
                    }
                }
            }

            if (settings.showVirtualKeyboard) {
                VirtualKeyboard(
                    expectedChar = if (session.finished) null else session.expectedChar,
                    lastPressedChar = lastPressedKey,
                    showFingerZones = false,
                    includeCodeKeys = true,
                    onInput = controller::handlePythonTypingInput
                )
            } else {
                SystemKeyboardFallbackButton(onClick = openSystemKeyboard)
            }
        }
    }
}

@Composable
private fun PythonQuizTabContent(
    uiState: PythonAcademyUiState,
    lesson: PythonLessonDto,
    controller: PythonAcademyController,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("py_quiz_tab_content"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        lesson.quizQuestions.forEachIndexed { qIdx, q ->
            val selected = uiState.selectedQuizAnswers[q.id]
            val isCorrect = uiState.quizSubmitted && selected == q.correctIndex
            val cardBorder = when {
                !uiState.quizSubmitted -> nova.cardBorder
                isCorrect -> nova.success
                else -> nova.danger
            }

            NovaCard(modifier = Modifier.fillMaxWidth(), borderColor = cardBorder) {
                Text(
                    text = "Q${qIdx + 1} (${q.type.replace('_', ' ').uppercase()})",
                    style = MaterialTheme.typography.labelMedium,
                    color = nova.neonCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                if (q.codeSnippet.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = PythonSyntaxHighlighter.highlightCode(q.codeSnippet, nova),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                q.options.forEachIndexed { oIdx, option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("py_quiz_${q.id}_opt_$oIdx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected == oIdx,
                            onClick = { controller.selectQuizOption(q.id, oIdx) }
                        )
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (uiState.quizSubmitted && oIdx == q.correctIndex) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                uiState.quizSubmitted && oIdx == q.correctIndex -> nova.success
                                uiState.quizSubmitted && selected == oIdx && oIdx != q.correctIndex -> nova.danger
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }

                if (uiState.quizSubmitted) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = q.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCorrect) nova.success else nova.warning
                    )
                }
            }
        }

        if (!uiState.quizSubmitted) {
            Button(
                onClick = { controller.submitQuiz() },
                enabled = uiState.selectedQuizAnswers.size == lesson.quizQuestions.size,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("py_submit_quiz_btn")
            ) {
                Text("Submit Quiz (${uiState.selectedQuizAnswers.size}/${lesson.quizQuestions.size})")
            }
        } else {
            NovaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("py_quiz_result_card"),
                borderColor = if (uiState.quizScore >= 2) nova.success else nova.warning
            ) {
                Text(
                    text = "Quiz Score: ${uiState.quizScore} / ${lesson.quizQuestions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState.quizScore >= 2) nova.success else nova.warning
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { controller.resetQuiz() }) {
                        Text("Retry Quiz")
                    }
                    Button(
                        onClick = { controller.selectLessonTab(PythonLessonTab.CHALLENGE) },
                        modifier = Modifier.testTag("py_goto_challenges_btn")
                    ) {
                        Text("Coding Challenges")
                    }
                }
            }
        }
    }
}

@Composable
private fun PythonChallengeTabContent(
    uiState: PythonAcademyUiState,
    lesson: PythonLessonDto,
    controller: PythonAcademyController,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val progress = uiState.currentLessonProgress

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("py_challenge_tab_content"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        lesson.codingChallenges.forEachIndexed { idx, ch ->
            val solved = ch.id in uiState.solvedChallengeIds
            val feedback = uiState.challengeFeedbacks[ch.id]
            val showHint = ch.id in uiState.revealedHints
            val value = uiState.challengeInputs[ch.id] ?: ch.starterCode

            NovaCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (solved) nova.success else nova.cardBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Challenge ${idx + 1}: ${ch.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (solved) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Solved", tint = nova.success)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(ch.prompt, style = MaterialTheme.typography.bodyMedium, color = nova.textMuted)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = value,
                    onValueChange = { controller.updateChallengeInput(ch.id, it) },
                    label = { Text("Your Python Solution") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("py_challenge_input_${ch.id}")
                )

                if (showHint) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Hint: ${ch.hint}", style = MaterialTheme.typography.bodySmall, color = nova.warning)
                }

                feedback?.let { res ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = res.feedback,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (res.passed) nova.success else nova.danger
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { controller.toggleChallengeHint(ch.id) }) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showHint) "Hide Hint" else "Show Hint")
                    }
                    Button(
                        onClick = { controller.checkChallenge(ch.id) },
                        modifier = Modifier.testTag("py_challenge_check_${ch.id}")
                    ) {
                        Text("Check Solution")
                    }
                }
            }
        }

        // Gated Lesson Completion Card
        NovaCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = if (uiState.canMarkCurrentLessonComplete || progress?.completed == true) nova.success else nova.electricPurple
        ) {
            Text(
                text = if (progress?.completed == true) "Lesson Completed" else "Complete Module & Advance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            val typingReady = progress?.typingCompleted == true && progress.bestAccuracy >= 85.0
            val masteryReady = (progress?.quizPassed == true) || ((progress?.challengesSolved ?: 0) >= 1)
            Text(
                text = "1. Code Typing >= 85% accuracy: ${if (typingReady) "READY" else "Pending"}\n" +
                    "2. Quiz Passed (2/3) OR 1+ Challenge Solved: ${if (masteryReady) "READY" else "Pending"}",
                style = MaterialTheme.typography.bodySmall,
                color = nova.textMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { controller.completeCurrentLesson(advanceToNext = true) },
                    enabled = uiState.canMarkCurrentLessonComplete || progress?.completed == true,
                    modifier = Modifier.testTag("py_complete_lesson_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = nova.success, contentColor = Color.White)
                ) {
                    Text(if (progress?.completed == true) "Next Lesson" else "Complete & Next (+60 XP)")
                }
                OutlinedButton(
                    onClick = { controller.goToNextLesson() },
                    modifier = Modifier.testTag("py_skip_next_btn")
                ) {
                    Text("Browse Next")
                }
            }
        }
    }
}
