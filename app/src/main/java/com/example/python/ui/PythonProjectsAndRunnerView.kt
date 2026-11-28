package com.example.python.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.python.viewmodel.PythonAcademyController
import com.example.python.viewmodel.PythonAcademySection
import com.example.python.viewmodel.PythonAcademyUiState
import com.example.ui.components.KeyboardCaptureContainer
import com.example.ui.components.MetricPill
import com.example.ui.components.NovaCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SystemKeyboardFallbackButton
import com.example.ui.components.VirtualKeyboard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTypeNovaColors
import kotlin.math.roundToInt

@Composable
fun PythonProjectsView(
    uiState: PythonAcademyUiState,
    settings: AppSettings,
    lastPressedKey: Char?,
    inputManager: CentralInputManager,
    controller: PythonAcademyController,
    onToggleVirtualKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val activeProject = uiState.activeProject
    val session = uiState.projectTypingSession

    if (activeProject != null && session != null) {
        BackHandler { controller.closeProjectTyping() }

        KeyboardCaptureContainer(
            inputManager = inputManager,
            onInput = controller::handleProjectTypingInput,
            requestFocusKey = activeProject.id,
            modifier = modifier
                .fillMaxSize()
                .testTag("py_project_typing_view")
        ) { openSystemKeyboard, focusHardwareCapture ->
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = { controller.closeProjectTyping() },
                                modifier = Modifier.testTag("py_project_back_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to projects")
                            }
                            Column {
                                Text(
                                    text = "Project ${activeProject.order}: ${activeProject.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(activeProject.summary, style = MaterialTheme.typography.bodySmall, color = nova.textMuted)
                            }
                        }
                        Row {
                            IconButton(onClick = {
                                controller.restartProjectTyping()
                                focusHardwareCapture()
                            }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Restart project typing")
                            }
                            IconButton(onClick = onToggleVirtualKeyboard) {
                                Icon(
                                    Icons.Rounded.Keyboard,
                                    contentDescription = "Toggle virtual keyboard",
                                    tint = if (settings.showVirtualKeyboard) nova.neonCyan else nova.textMuted
                                )
                            }
                        }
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
                                showIndentGuides = true
                            ),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = (settings.typingFontSize.spValue - 2).coerceAtLeast(13).sp,
                            lineHeight = (settings.typingFontSize.spValue + 6).sp,
                            modifier = Modifier.testTag("py_project_code_display")
                        )
                    }

                    if (session.finished) {
                        NovaCard(modifier = Modifier.fillMaxWidth(), borderColor = nova.success) {
                            Text(
                                text = "Guided Project Complete!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = nova.success
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(activeProject.explanation, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Expected Output:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = activeProject.expectedOutput,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp,
                                color = nova.neonCyan
                            )
                        }
                    }
                }

                if (settings.showVirtualKeyboard) {
                    VirtualKeyboard(
                        expectedChar = if (session.finished) null else session.expectedChar,
                        lastPressedChar = lastPressedKey,
                        showFingerZones = false,
                        includeCodeKeys = true,
                        onInput = controller::handleProjectTypingInput
                    )
                } else {
                    SystemKeyboardFallbackButton(onClick = openSystemKeyboard)
                }
            }
        }
        return
    }

    BackHandler { controller.selectSection(PythonAcademySection.DASHBOARD) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("py_projects_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "9 Guided Python Projects",
                subtitle = "Type real mini-applications from CLI Calculator to Pandas Data Analysis"
            )
        }

        items(uiState.projects, key = { it.id }) { proj ->
            val completed = proj.id in uiState.completedProjectIds
            var showHints by remember(proj.id) { mutableStateOf(false) }

            NovaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("py_project_card_${proj.id}"),
                borderColor = if (completed) nova.success else nova.cardBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Project ${proj.order}: ${proj.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(proj.difficulty, style = MaterialTheme.typography.labelMedium, color = nova.neonCyan)
                    }
                    if (completed) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Completed", tint = nova.success)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(proj.summary, style = MaterialTheme.typography.bodyMedium, color = nova.textMuted)
                Spacer(modifier = Modifier.height(6.dp))
                proj.requirements.forEach { req ->
                    Text("• $req", style = MaterialTheme.typography.bodySmall)
                }
                if (showHints) {
                    Spacer(modifier = Modifier.height(6.dp))
                    proj.hints.forEach { h ->
                        Text("Hint: $h", style = MaterialTheme.typography.bodySmall, color = nova.warning)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { controller.openProjectForTyping(proj.id) },
                        modifier = Modifier.testTag("py_start_project_${proj.id}")
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Type Project")
                    }
                    OutlinedButton(onClick = { showHints = !showHints }) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showHints) "Hide Hints" else "Hints")
                    }
                    OutlinedButton(onClick = { controller.loadPredefinedIntoRunner(proj.typingCode) }) {
                        Text("Output")
                    }
                }
            }
        }
    }
}

@Composable
fun PythonRunnerView(
    uiState: PythonAcademyUiState,
    controller: PythonAcademyController,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val config = uiState.sandboxConfig
    val result = uiState.runnerResult

    BackHandler { controller.selectSection(PythonAcademySection.DASHBOARD) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("py_runner_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NovaCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = nova.warning
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, contentDescription = "Sandbox protection", tint = nova.warning)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (config.runnerEnabled) "Isolated Sandbox Active" else "Arbitrary Execution Disabled (Safe Offline Mode)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = nova.warning
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(config.disabledReason, style = MaterialTheme.typography.bodyMedium, color = nova.textMuted)
        }

        SectionHeader(
            title = "Predefined Program Simulator",
            subtitle = "Load a verified lesson example or guided project to inspect simulated output"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uiState.currentLesson?.let { lesson ->
                QuickActionChip(
                    label = "Lesson #${lesson.order} Example",
                    selected = uiState.runnerCodeInput.trim() == lesson.exampleCode.trim(),
                    accent = nova.neonCyan,
                    testTag = "py_runner_preset_lesson",
                    onClick = { controller.loadPredefinedIntoRunner(lesson.exampleCode) }
                )
            }
            uiState.projects.take(3).forEach { proj ->
                QuickActionChip(
                    label = proj.title,
                    selected = uiState.runnerCodeInput.trim() == proj.typingCode.trim(),
                    accent = nova.electricPurple,
                    testTag = "py_runner_preset_${proj.id}",
                    onClick = { controller.loadPredefinedIntoRunner(proj.typingCode) }
                )
            }
        }

        OutlinedTextField(
            value = uiState.runnerCodeInput,
            onValueChange = controller::updateRunnerCode,
            label = { Text("Python Program Inspector") },
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            minLines = 6,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("py_runner_code_input")
        )

        Button(
            onClick = { controller.runSandboxedSimulation() },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("py_runner_execute_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = nova.neonCyan, contentColor = Color(0xFF041019))
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Simulate Verified Output", fontWeight = FontWeight.Bold)
        }

        result?.let { sim ->
            NovaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("py_runner_output_card"),
                borderColor = if (sim.executed) nova.success else nova.warning
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = if (sim.executed) nova.success else nova.warning)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = sim.matchedLabel ?: "Execution Blocked by Offline Policy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (sim.executed) nova.success else nova.warning
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(sim.message, style = MaterialTheme.typography.bodySmall, color = nova.textMuted)
                if (sim.output.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = sim.output,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = nova.neonCyan,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
