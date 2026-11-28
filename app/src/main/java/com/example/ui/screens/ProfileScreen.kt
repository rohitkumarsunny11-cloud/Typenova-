package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.MetricPill
import com.example.ui.components.NovaAvatarBadge
import com.example.ui.components.NovaCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalTypeNovaColors
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.viewmodel.AppDashboardState
import com.example.viewmodel.TypeNovaViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    state: AppDashboardState,
    viewModel: TypeNovaViewModel,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var usernameDraft by remember(state.profile.username) { mutableStateOf(state.profile.username) }
    var selectedAvatar by remember(state.profile.avatarIndex) { mutableIntStateOf(state.profile.avatarIndex) }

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
                if (raw != null) {
                    viewModel.importBackupJson(raw)
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Local Pilot Profile",
                subtitle = "Stored offline on your device — no personal data required"
            )
        }

        // Identity Editor
        item {
            NovaCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NovaAvatarBadge(avatarIndex = selectedAvatar, sizeDp = 54)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${state.profile.username} • Level ${state.profile.level}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${state.profile.xp} Total XP • ${state.profile.dailyStreak}-day streak",
                            style = MaterialTheme.typography.bodyMedium,
                            color = nova.neonCyan
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = usernameDraft,
                    onValueChange = { if (it.length <= 20) usernameDraft = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_username_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Select Avatar", style = MaterialTheme.typography.labelMedium, color = nova.textMuted)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (0..5).forEach { idx ->
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedAvatar = idx }
                                .testTag("avatar_option_$idx"),
                            shape = CircleShape,
                            border = if (selectedAvatar == idx) BorderStroke(2.dp, nova.neonCyan) else null
                        ) {
                            Box(modifier = Modifier.padding(3.dp)) {
                                NovaAvatarBadge(avatarIndex = idx, sizeDp = 38)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.updateProfile(usernameDraft, selectedAvatar) },
                    modifier = Modifier.testTag("profile_save_btn")
                ) {
                    Text("Save Profile")
                }
            }
        }

        // Stats Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricPill("Tests", "${state.stats.testsCompleted}", nova.neonCyan, Modifier.weight(1f))
                MetricPill("Best WPM", "${state.stats.bestWpm}", nova.electricPurple, Modifier.weight(1f))
                MetricPill("Avg Acc", "${state.stats.averageAccuracy.roundToInt()}%", nova.success, Modifier.weight(1f))
                MetricPill("Words", "${state.stats.totalWordsTyped}", nova.warning, Modifier.weight(1f))
            }
        }

        // Backup Export / Import
        item {
            NovaCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Backup & Restore (JSON)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Export your profile, test history, lessons, and arcade high scores as a validated JSON file.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = nova.textMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { exportLauncher.launch("typenova_backup.json") },
                        modifier = Modifier.testTag("profile_export_btn")
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export JSON")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier.testTag("profile_import_btn")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import JSON")
                    }
                }
            }
        }

        // Achievements
        item {
            val unlocked = state.achievements.count { it.isUnlocked }
            SectionHeader(
                title = "Achievements ($unlocked / ${state.achievements.size})",
                subtitle = "Earned through speed, accuracy, academy & arcade milestones"
            )
        }
        items(state.achievements, key = { it.id }) { ach ->
            NovaCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (ach.isUnlocked) nova.success else nova.cardBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (ach.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                            contentDescription = if (ach.isUnlocked) "Unlocked" else "Locked",
                            tint = if (ach.isUnlocked) nova.warning else nova.textMuted,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = ach.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = ach.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = nova.textMuted
                            )
                        }
                    }
                    Text(
                        text = if (ach.isUnlocked) "UNLOCKED" else "+${ach.xpReward} XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (ach.isUnlocked) nova.success else nova.textMuted
                    )
                }
            }
        }

        // Full History
        if (state.records.isNotEmpty()) {
            item {
                SectionHeader(title = "Test History", subtitle = "${state.records.size} saved runs")
            }
            items(state.records.take(15), key = { it.id }) { rec ->
                NovaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("${rec.mode} • ${rec.subMode}", fontWeight = FontWeight.SemiBold)
                            Text(
                                SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US).format(Date(rec.timestampMillis)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = nova.textMuted
                            )
                        }
                        Text(
                            text = "${rec.netWpm} WPM • ${rec.accuracy.roundToInt()}%",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = nova.neonCyan
                        )
                    }
                }
            }
        }
    }
}
