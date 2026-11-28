package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.OfflineLeaderboardService
import com.example.model.LeaderboardPeriod
import com.example.model.TypingStats
import com.example.model.UserProfile
import com.example.ui.components.NovaAvatarBadge
import com.example.ui.components.NovaCard
import com.example.ui.components.QuickActionChip
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalTypeNovaColors
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.roundToInt

@Composable
fun LeaderboardScreen(
    profile: UserProfile,
    stats: TypingStats,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    var period by remember { mutableStateOf(LeaderboardPeriod.DAILY) }
    val demoEntries = remember(period) { OfflineLeaderboardService.getDemoEntries(period) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("leaderboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Leaderboard",
                subtitle = "Local personal best & offline demo benchmark"
            )
        }

        // Explicit DEMO DATA disclosure
        item {
            NovaCard(borderColor = nova.warning) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, contentDescription = "Demo data notice", tint = nova.warning)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "DEMO DATA (Offline Mode)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = nova.warning
                        )
                        Text(
                            text = "Entries marked DEMO DATA are offline sample benchmarks, not live global rankings. Firebase cloud sync is disabled by default.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = nova.textMuted
                        )
                    }
                }
            }
        }

        // Personal Best Card
        item {
            NovaCard(
                borderColor = nova.neonCyan,
                modifier = Modifier.testTag("leaderboard_personal_best")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NovaAvatarBadge(avatarIndex = profile.avatarIndex, sizeDp = 42)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${profile.username} (YOUR LOCAL BEST)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = nova.neonCyan
                            )
                            Text(
                                text = "${stats.testsCompleted} tests • Avg ${stats.averageWpm} WPM",
                                style = MaterialTheme.typography.bodyMedium,
                                color = nova.textMuted
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${stats.bestWpm} WPM",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = nova.neonCyan
                        )
                        Text(
                            text = if (stats.testsCompleted == 0) "No runs yet" else "${stats.bestAccuracy.roundToInt()}% best acc",
                            style = MaterialTheme.typography.labelMedium,
                            color = nova.success
                        )
                    }
                }
            }
        }

        // Period Filter
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LeaderboardPeriod.entries.forEach { p ->
                    QuickActionChip(
                        label = p.label,
                        selected = period == p,
                        accent = nova.electricPurple,
                        testTag = "lb_period_${p.name.lowercase()}",
                        onClick = { period = p }
                    )
                }
            }
        }

        items(demoEntries, key = { it.id }) { entry ->
            NovaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${entry.rank}",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (entry.rank <= 3) nova.warning else nova.textMuted,
                            modifier = Modifier.width(34.dp)
                        )
                        NovaAvatarBadge(avatarIndex = entry.avatarIndex, sizeDp = 36)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = entry.username,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = nova.warning.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "DEMO DATA",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = nova.warning,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = entry.modeLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = nova.textMuted
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${entry.wpm} WPM",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = nova.neonCyan
                        )
                        Text(
                            text = "${entry.accuracy}% acc",
                            style = MaterialTheme.typography.labelMedium,
                            color = nova.success
                        )
                    }
                }
            }
        }
    }
}
