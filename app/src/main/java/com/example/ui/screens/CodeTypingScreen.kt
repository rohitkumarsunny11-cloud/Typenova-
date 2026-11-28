package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CharStatus
import com.example.model.AppSettings
import com.example.model.CodeLanguage
import com.example.model.Difficulty
import com.example.ui.components.KeyboardCaptureContainer
import com.example.ui.components.MetricPill
import com.example.ui.components.NovaCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SystemKeyboardFallbackButton
import com.example.ui.components.VirtualKeyboard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTypeNovaColors
import com.example.viewmodel.CodeTypingUiState
import com.example.viewmodel.TypeNovaViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CodeTypingScreen(
    uiState: CodeTypingUiState,
    settings: AppSettings,
    lastPressedKey: Char?,
    viewModel: TypeNovaViewModel,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val session = uiState.session

    KeyboardCaptureContainer(
        inputManager = viewModel.inputManager,
        onInput = viewModel::handleCodeInput,
        requestFocusKey = uiState.snippet.id,
        modifier = modifier
            .fillMaxSize()
            .testTag("code_typing_screen")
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Code Typing Lab",
                    subtitle = "${uiState.snippet.title} (${uiState.language.extension})",
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    viewModel.restartCodeTyping()
                                    focusHardwareCapture()
                                },
                                modifier = Modifier.testTag("code_restart_btn")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset snippet")
                            }
                            IconButton(onClick = { viewModel.toggleVirtualKeyboard() }) {
                                Icon(
                                    Icons.Rounded.Keyboard,
                                    contentDescription = "Toggle virtual keyboard",
                                    tint = if (settings.showVirtualKeyboard) nova.neonCyan else nova.textMuted
                                )
                            }
                        }
                    }
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CodeLanguage.entries.forEach { lang ->
                        QuickActionChip(
                            label = lang.label,
                            selected = uiState.language == lang,
                            accent = nova.neonCyan,
                            testTag = "code_lang_${lang.name.lowercase()}",
                            onClick = {
                                viewModel.setCodeConfig(language = lang)
                                focusHardwareCapture()
                            }
                        )
                    }
                    listOf(Difficulty.EASY, Difficulty.HARD).forEach { lvl ->
                        QuickActionChip(
                            label = if (lvl == Difficulty.EASY) "Beginner" else "Advanced",
                            selected = uiState.level == lvl,
                            accent = nova.electricPurple,
                            testTag = "code_lvl_${lvl.name.lowercase()}",
                            onClick = {
                                viewModel.setCodeConfig(level = lvl)
                                focusHardwareCapture()
                            }
                        )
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
                    val annotatedCode = buildAnnotatedString {
                        session.targetText.forEachIndexed { idx, ch ->
                            val status = session.statuses.getOrElse(idx) { CharStatus.UNTYPED }
                            val isCursor = idx == session.cursorIndex && !session.finished
                            val displayChar = if (ch == '\n') "↵\n" else ch.toString()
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
                                    background = nova.danger.copy(alpha = 0.25f)
                                )
                                else -> SpanStyle(color = nova.untypedChar)
                            }
                            withStyle(style) { append(displayChar) }
                        }
                    }

                    Text(
                        text = annotatedCode,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = (settings.typingFontSize.spValue - 2).coerceAtLeast(13).sp,
                        lineHeight = (settings.typingFontSize.spValue + 6).sp,
                        modifier = Modifier.testTag("code_snippet_display")
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Use ENTER for ↵ and TAB for indentation",
                        style = MaterialTheme.typography.labelMedium,
                        color = nova.textMuted
                    )
                }

                if (session.finished) {
                    NovaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("code_complete_card"),
                        borderColor = nova.success
                    ) {
                        Text(
                            text = "Snippet Compiled Cleanly!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = nova.success
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Net WPM: ${session.netWpm} • Accuracy: ${session.accuracy.roundToInt()}% • Errors: ${session.errorCount}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = {
                            viewModel.restartCodeTyping()
                            focusHardwareCapture()
                        }) {
                            Text("Practice Again")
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
                    onInput = viewModel::handleCodeInput
                )
            } else {
                SystemKeyboardFallbackButton(onClick = openSystemKeyboard)
            }
        }
    }
}
