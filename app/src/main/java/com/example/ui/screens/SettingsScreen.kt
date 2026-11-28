package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppSettings
import com.example.model.TestDuration
import com.example.model.ThemeMode
import com.example.model.TypingFontSize
import com.example.ui.components.NovaCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalTypeNovaColors
import com.example.viewmodel.TypeNovaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    viewModel: TypeNovaViewModel,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.buildExportJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                viewModel.notifyBanner("Backup exported successfully.")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (raw != null) viewModel.importBackupJson(raw)
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset All Local Progress?") },
            text = { Text("This clears all test history, arcade high scores, academy progress, XP, and settings on this device. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        viewModel.resetAllProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = nova.danger),
                    modifier = Modifier.testTag("confirm_reset_btn")
                ) {
                    Text("Reset Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Settings",
                subtitle = "Preferences persist automatically on device"
            )
        }

        // Theme
        item {
            NovaCard(modifier = Modifier.fillMaxWidth()) {
                Text("Appearance Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        QuickActionChip(
                            label = mode.label,
                            selected = settings.themeMode == mode,
                            accent = nova.neonCyan,
                            testTag = "theme_${mode.name.lowercase()}",
                            onClick = { viewModel.updateThemeMode(mode) }
                        )
                    }
                }
            }
        }

        // Toggles
        item {
            NovaCard(modifier = Modifier.fillMaxWidth()) {
                SettingToggleRow(
                    title = "Sound Effects",
                    subtitle = "Synthesized key clicks, laser shots, and completion chimes",
                    checked = settings.soundEnabled,
                    testTag = "setting_sound_switch",
                    onToggle = { viewModel.toggleSound() }
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingToggleRow(
                    title = "On-Screen Virtual Keyboard",
                    subtitle = "Show touch QWERTY keyboard inside typing modes",
                    checked = settings.showVirtualKeyboard,
                    testTag = "setting_vk_switch",
                    onToggle = { viewModel.toggleVirtualKeyboard() }
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingToggleRow(
                    title = "Finger-Zone Learning Colors",
                    subtitle = "Color-coded key accents to guide touch-typing posture",
                    checked = settings.showFingerZones,
                    testTag = "setting_zones_switch",
                    onToggle = { viewModel.toggleFingerZones() }
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingToggleRow(
                    title = "Reduced Motion",
                    subtitle = "Minimize visual transition effects",
                    checked = settings.reducedMotion,
                    testTag = "setting_motion_switch",
                    onToggle = { viewModel.toggleReducedMotion() }
                )
            }
        }

        // Font Size & Default Duration
        item {
            NovaCard(modifier = Modifier.fillMaxWidth()) {
                Text("Typing Font Size", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TypingFontSize.entries.forEach { sz ->
                        QuickActionChip(
                            label = sz.label,
                            selected = settings.typingFontSize == sz,
                            accent = nova.electricPurple,
                            testTag = "font_size_${sz.name.lowercase()}",
                            onClick = { viewModel.updateFontSize(sz) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text("Default Test Duration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TestDuration.entries.forEach { dur ->
                        QuickActionChip(
                            label = dur.label,
                            selected = settings.defaultDuration == dur,
                            accent = nova.neonCyan,
                            testTag = "default_dur_${dur.seconds}",
                            onClick = { viewModel.updateDefaultDuration(dur) }
                        )
                    }
                }
            }
        }

        // Supported Language Disclosure
        item {
            NovaCard(modifier = Modifier.fillMaxWidth()) {
                Text("Content Language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "English (en-US) — active across all passages, vocabulary banks, Academy lessons, and Arcade missions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = nova.textMuted
                )
            }
        }

        // Export / Import / Reset
        item {
            NovaCard(modifier = Modifier.fillMaxWidth(), borderColor = nova.danger.copy(alpha = 0.45f)) {
                Text("Data Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { exportLauncher.launch("typenova_backup.json") },
                        modifier = Modifier.testTag("settings_export_btn")
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export JSON")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier.testTag("settings_import_btn")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import JSON")
                    }
                    Button(
                        onClick = { showResetConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = nova.danger),
                        modifier = Modifier.testTag("settings_reset_btn")
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Progress")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit
) {
    val nova = LocalTypeNovaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = nova.textMuted)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag(testTag)
        )
    }
}
