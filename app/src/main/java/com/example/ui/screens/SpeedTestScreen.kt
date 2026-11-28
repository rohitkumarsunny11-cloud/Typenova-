package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.engine.CertificateGenerator
import com.example.engine.CharStatus
import com.example.engine.TypingMetricsCalculator
import com.example.model.AppSettings
import com.example.model.Difficulty
import com.example.model.TestDuration
import com.example.ui.components.KeyboardCaptureContainer
import com.example.ui.components.MetricPill
import com.example.ui.components.NovaCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SystemKeyboardFallbackButton
import com.example.ui.components.VirtualKeyboard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTypeNovaColors
import com.example.viewmodel.SpeedTestUiState
import com.example.viewmodel.TypeNovaViewModel
import kotlin.math.ceil
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeedTestScreen(
    uiState: SpeedTestUiState,
    settings: AppSettings,
    lastPressedKey: Char?,
    viewModel: TypeNovaViewModel,
    onOpenCertificates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val session = uiState.session
    var showFormulaDialog by remember { mutableStateOf(false) }

    if (showFormulaDialog) {
        AlertDialog(
            onDismissRequest = { showFormulaDialog = false },
            title = { Text("Speed Test Calculation Rules") },
            text = { Text(TypingMetricsCalculator.FORMULA_SUMMARY) },
            confirmButton = {
                TextButton(onClick = { showFormulaDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }

    KeyboardCaptureContainer(
        inputManager = viewModel.inputManager,
        onInput = viewModel::handleSpeedInput,
        requestFocusKey = session.targetText,
        modifier = modifier
            .fillMaxSize()
            .testTag("speed_test_screen")
    ) { openSystemKeyboard, focusHardwareCapture ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SectionHeader(
                title = "Speed Test",
                subtitle = when {
                    session.finished -> "Complete • Gross ${session.grossWpm} WPM"
                    session.paused -> "Paused"
                    session.started -> "Gross ${session.grossWpm} WPM"
                    else -> "Starts on first typed character"
                },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (session.started && !session.finished) {
                            IconButton(
                                onClick = {
                                    viewModel.toggleSpeedPause()
                                    focusHardwareCapture()
                                },
                                modifier = Modifier.testTag("speed_pause_btn")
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
                                viewModel.restartSpeedTest()
                                focusHardwareCapture()
                            },
                            modifier = Modifier.testTag("speed_restart_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Restart")
                        }
                        IconButton(
                            onClick = { showFormulaDialog = true },
                            modifier = Modifier.testTag("speed_formula_btn")
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = "WPM formula rules")
                        }
                        IconButton(
                            onClick = { viewModel.toggleVirtualKeyboard() },
                            modifier = Modifier.testTag("speed_toggle_vk")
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
                            testTag = "speed_dur_${dur.seconds}",
                            onClick = {
                                viewModel.setSpeedConfig(duration = dur)
                                focusHardwareCapture()
                            }
                        )
                    }
                    Difficulty.entries.forEach { diff ->
                        QuickActionChip(
                            label = diff.label,
                            selected = uiState.difficulty == diff,
                            accent = nova.electricPurple,
                            testTag = "speed_diff_${diff.name.lowercase()}",
                            onClick = {
                                viewModel.setSpeedConfig(difficulty = diff)
                                focusHardwareCapture()
                            }
                        )
                    }
                }

                val remainingSec = ceil(session.remainingMillis / 1000.0).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetricPill("Time", "${remainingSec}s", nova.warning, Modifier.weight(1f))
                    MetricPill("Net WPM", "${session.netWpm}", nova.neonCyan, Modifier.weight(1f))
                    MetricPill("Acc", "${session.accuracy.roundToInt()}%", nova.success, Modifier.weight(1f))
                    MetricPill("Errors", "${session.errorCount}", nova.danger, Modifier.weight(1f))
                }

                NovaCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = when {
                        session.finished -> nova.success
                        session.paused -> nova.warning
                        session.started -> nova.neonCyan
                        else -> nova.cardBorder
                    },
                    onClick = {
                        focusHardwareCapture()
                        if (!settings.showVirtualKeyboard) openSystemKeyboard()
                    }
                ) {
                    val annotated = buildAnnotatedString {
                        session.targetText.forEachIndexed { idx, ch ->
                            val status = session.statuses.getOrElse(idx) { CharStatus.UNTYPED }
                            val isCursor = idx == session.cursorIndex && !session.finished
                            val style = when {
                                isCursor -> SpanStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    background = nova.cursorBg,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                                status == CharStatus.CORRECT -> SpanStyle(color = nova.success)
                                status == CharStatus.INCORRECT -> SpanStyle(
                                    color = nova.danger,
                                    background = nova.danger.copy(alpha = 0.22f),
                                    textDecoration = TextDecoration.Underline
                                )
                                else -> SpanStyle(color = nova.untypedChar)
                            }
                            withStyle(style) { append(ch) }
                        }
                    }

                    Text(
                        text = annotated,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = settings.typingFontSize.spValue.sp,
                        lineHeight = (settings.typingFontSize.spValue + 8).sp,
                        modifier = Modifier.testTag("speed_passage_text")
                    )
                }

                if (session.finished) {
                    val certEligible = session.accuracy >= CertificateGenerator.MIN_ACCURACY_PERCENT
                    NovaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("speed_results_card"),
                        borderColor = nova.neonCyan
                    ) {
                        Text(
                            text = "Session Results",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = nova.neonCyan
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Net WPM: ${session.netWpm}  •  Gross WPM: ${session.grossWpm}  •  Accuracy: ${session.accuracy.roundToInt()}%  •  Errors: ${session.errorCount}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    viewModel.restartSpeedTest()
                                    focusHardwareCapture()
                                },
                                modifier = Modifier.testTag("speed_try_again_btn")
                            ) {
                                Text("New Passage")
                            }
                            if (certEligible) {
                                OutlinedButton(
                                    onClick = onOpenCertificates,
                                    modifier = Modifier.testTag("speed_view_cert_btn")
                                ) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Certificate Ready")
                                }
                            }
                        }
                    }
                }
            }

            if (settings.showVirtualKeyboard) {
                VirtualKeyboard(
                    expectedChar = if (session.finished) null else session.expectedChar,
                    lastPressedChar = lastPressedKey,
                    showFingerZones = settings.showFingerZones,
                    onInput = viewModel::handleSpeedInput
                )
            } else {
                SystemKeyboardFallbackButton(onClick = openSystemKeyboard)
            }
        }
    }
}
