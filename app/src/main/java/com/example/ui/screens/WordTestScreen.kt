package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSettings
import com.example.model.TestDuration
import com.example.model.WordCategory
import com.example.ui.components.KeyboardCaptureContainer
import com.example.ui.components.MetricPill
import com.example.ui.components.NovaCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SystemKeyboardFallbackButton
import com.example.ui.components.VirtualKeyboard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTypeNovaColors
import com.example.viewmodel.TypeNovaViewModel
import com.example.viewmodel.WordTestUiState
import kotlin.math.ceil
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordTestScreen(
    uiState: WordTestUiState,
    settings: AppSettings,
    lastPressedKey: Char?,
    viewModel: TypeNovaViewModel,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val session = uiState.session
    val remainingSec = ceil(session.remainingMillis / 1000.0).toInt()

    KeyboardCaptureContainer(
        inputManager = viewModel.inputManager,
        onInput = viewModel::handleWordInput,
        requestFocusKey = uiState.category to uiState.duration,
        modifier = modifier
            .fillMaxSize()
            .testTag("word_test_screen")
    ) { openSystemKeyboard, focusHardwareCapture ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SectionHeader(
                title = "Word-Only Test",
                subtitle = "${remainingSec}s • ${session.netWpm} WPM • ${session.accuracy.roundToInt()}%",
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (session.started && !session.finished) {
                            IconButton(
                                onClick = {
                                    viewModel.toggleWordPause()
                                    focusHardwareCapture()
                                },
                                modifier = Modifier.testTag("word_pause_btn")
                            ) {
                                Icon(
                                    if (session.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = if (session.paused) "Resume" else "Pause",
                                    tint = nova.warning
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                viewModel.restartWordTest()
                                focusHardwareCapture()
                            },
                            modifier = Modifier.testTag("word_restart_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Restart")
                        }
                        IconButton(
                            onClick = { viewModel.toggleVirtualKeyboard() },
                            modifier = Modifier.testTag("word_toggle_vk")
                        ) {
                            Icon(
                                Icons.Rounded.Keyboard,
                                contentDescription = "Toggle virtual keyboard",
                                tint = if (settings.showVirtualKeyboard) nova.neonCyan else nova.textMuted
                            )
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NovaCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (session.finished) nova.success else nova.neonCyan.copy(alpha = 0.7f),
                    onClick = {
                        focusHardwareCapture()
                        if (!settings.showVirtualKeyboard) openSystemKeyboard()
                    }
                ) {
                    val activeWord = session.activeWord
                    val typed = session.currentInput
                    val annotatedActive = buildAnnotatedString {
                        activeWord.forEachIndexed { idx, ch ->
                            val style = when {
                                idx < typed.length && typed[idx] == ch -> SpanStyle(color = nova.success, fontWeight = FontWeight.Bold)
                                idx < typed.length -> SpanStyle(color = nova.danger, background = nova.danger.copy(alpha = 0.24f), fontWeight = FontWeight.Bold)
                                idx == typed.length -> SpanStyle(color = nova.neonCyan, background = nova.cursorBg, fontWeight = FontWeight.Bold)
                                else -> SpanStyle(color = MaterialTheme.colorScheme.onSurface)
                            }
                            withStyle(style) { append(ch) }
                        }
                        if (typed.length > activeWord.length) {
                            withStyle(SpanStyle(color = nova.danger, background = nova.danger.copy(alpha = 0.25f))) {
                                append(typed.drop(activeWord.length))
                            }
                        }
                    }

                    Text(
                        text = annotatedActive,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = (settings.typingFontSize.spValue + 8).sp,
                        modifier = Modifier.testTag("word_active_display")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val upcoming = session.wordQueue.drop(session.currentWordIndex + 1).take(5)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        upcoming.forEach { w ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = nova.cardElevated,
                                border = BorderStroke(1.dp, nova.cardBorder)
                            ) {
                                Text(
                                    text = w,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = nova.textMuted
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TestDuration.entries.forEach { dur ->
                        QuickActionChip(
                            label = dur.label,
                            selected = uiState.duration == dur,
                            accent = nova.neonCyan,
                            testTag = "word_dur_${dur.seconds}",
                            onClick = {
                                viewModel.setWordConfig(duration = dur)
                                focusHardwareCapture()
                            }
                        )
                    }
                    WordCategory.entries.forEach { cat ->
                        QuickActionChip(
                            label = cat.label,
                            selected = uiState.category == cat,
                            accent = nova.electricPurple,
                            testTag = "word_cat_${cat.name.lowercase()}",
                            onClick = {
                                viewModel.setWordConfig(category = cat)
                                focusHardwareCapture()
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetricPill("Time", "${remainingSec}s", nova.warning, Modifier.weight(1f))
                    MetricPill("WPM", "${session.netWpm}", nova.neonCyan, Modifier.weight(1f))
                    MetricPill("Correct", "${session.correctWordsCount}", nova.success, Modifier.weight(1f))
                    MetricPill("Wrong", "${session.incorrectWordsCount}", nova.danger, Modifier.weight(1f))
                }

                if (session.finished) {
                    NovaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("word_results_card"),
                        borderColor = nova.success
                    ) {
                        Text(
                            text = "Word Test Complete",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = nova.success
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Net WPM: ${session.netWpm} • Gross WPM: ${session.grossWpm} • Accuracy: ${session.accuracy.roundToInt()}%\nCorrect Words: ${session.correctWordsCount} • Incorrect Words: ${session.incorrectWordsCount}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                viewModel.restartWordTest()
                                focusHardwareCapture()
                            },
                            modifier = Modifier.testTag("word_again_btn")
                        ) {
                            Text("Run Another Set")
                        }
                    }
                }
            }

            if (settings.showVirtualKeyboard) {
                VirtualKeyboard(
                    expectedChar = if (session.finished) null else session.expectedChar,
                    lastPressedChar = lastPressedKey,
                    showFingerZones = settings.showFingerZones,
                    onInput = viewModel::handleWordInput
                )
            } else {
                SystemKeyboardFallbackButton(onClick = openSystemKeyboard)
            }
        }
    }
}
