package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NavDestination
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricPill
import com.example.ui.components.NovaCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalTypeNovaColors
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TypeNovaLogo
import com.example.viewmodel.AppDashboardState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: AppDashboardState,
    onNavigate: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val stats = state.stats
    val profile = state.profile
    val challenge = state.dailyChallenge

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "TypeNova futuristic cybernetic horizon",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xBB070B18),
                                        Color(0xE6070B18)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TypeNovaLogo(
                                showTagline = true,
                                compact = false,
                                onDarkSurface = true,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = nova.warning.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = "Daily streak",
                                        tint = nova.warning,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${profile.dailyStreak}d",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = nova.warning
                                    )
                                }
                            }
                        }

                        // Level & XP
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${profile.username} • Level ${profile.level}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${profile.xpInCurrentLevel} / ${profile.xpForNextLevel} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = nova.neonCyan
                                )
                            }
                            LinearProgressIndicator(
                                progress = {
                                    (profile.xpInCurrentLevel.toFloat() / profile.xpForNextLevel.toFloat())
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = nova.neonCyan,
                                trackColor = Color.White.copy(alpha = 0.16f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigate(NavDestination.SPEED_TEST) },
                                modifier = Modifier.testTag("home_quick_speed"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = nova.neonCyan,
                                    contentColor = Color(0xFF041019)
                                )
                            ) {
                                Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Speed Test", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onNavigate(NavDestination.GAME) },
                                modifier = Modifier.testTag("home_quick_arcade"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = nova.electricPurple,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Type Attack", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Core Stats Grid
        item {
            SectionHeader(
                title = "Performance Telemetry",
                subtitle = "Your live typing metrics stored locally"
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricPill("Best WPM", "${stats.bestWpm}", nova.neonCyan, Modifier.weight(1f))
                    MetricPill("Avg WPM", "${stats.averageWpm}", nova.electricBlue, Modifier.weight(1f))
                    MetricPill(
                        "Best Acc",
                        if (stats.testsCompleted == 0) "—" else "${stats.bestAccuracy.roundToInt()}%",
                        nova.success,
                        Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricPill("Words Typed", "${stats.totalWordsTyped}", nova.electricPurple, Modifier.weight(1f))
                    MetricPill(
                        "Practice",
                        formatDuration(stats.totalPracticeSeconds),
                        nova.warning,
                        Modifier.weight(1f)
                    )
                    MetricPill("Tests Done", "${stats.testsCompleted}", nova.neonCyan, Modifier.weight(1f))
                }
            }
        }

        // Daily Challenge
        item {
            NovaCard(
                borderColor = if (challenge.completedToday) nova.success else nova.electricPurple,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Daily Challenge",
                            tint = if (challenge.completedToday) nova.success else nova.warning,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Daily Challenge: ${challenge.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = challenge.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = nova.textMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (challenge.completedToday) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = nova.success.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "DONE +${challenge.rewardXp} XP",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = nova.success
                            )
                        }
                    } else {
                        Button(
                            onClick = { onNavigate(NavDestination.SPEED_TEST) },
                            modifier = Modifier.testTag("daily_challenge_go")
                        ) {
                            Text("+${challenge.rewardXp} XP")
                        }
                    }
                }
            }
        }

        // Quick-Start Mode Cards
        item {
            SectionHeader(
                title = "Training & Arcade Modes",
                subtitle = "Jump straight into any discipline"
            )
        }
        item {
            val cards = listOf(
                QuickModeCardData("Speed Test", "15s–120s graded passages", Icons.Rounded.Speed, nova.neonCyan, NavDestination.SPEED_TEST),
                QuickModeCardData("Word Test", "Space-submitted word queue", Icons.Rounded.SpaceBar, nova.electricBlue, NavDestination.WORD_TEST),
                QuickModeCardData("Arcade Arena", "5 playable space & defense games", Icons.Rounded.RocketLaunch, nova.electricPurple, NavDestination.GAME),
                QuickModeCardData("Code Typing", "Python, JS, HTML, CSS, Java", Icons.Rounded.Code, nova.success, NavDestination.CODE_TYPING),
                QuickModeCardData("PYTHON ACADEMY", "33 Python & Data Science lessons", Icons.Rounded.Terminal, nova.neonCyan, NavDestination.PYTHON_ACADEMY),
                QuickModeCardData("Academy", "Structured finger-zone lessons", Icons.Rounded.School, nova.warning, NavDestination.LEARN),
                QuickModeCardData("Certificates", "PDF practice certificates (90%+)", Icons.Rounded.Verified, nova.neonCyan, NavDestination.CERTIFICATES),
                QuickModeCardData("Leaderboard", "Local best & demo rankings", Icons.Rounded.EmojiEvents, nova.electricPurple, NavDestination.LEADERBOARD)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cards.chunked(2).forEach { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowCards.forEach { card ->
                            QuickModeCard(
                                data = card,
                                onClick = { onNavigate(card.destination) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowCards.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Recent Activity
        item {
            SectionHeader(
                title = "Recent Activity",
                subtitle = if (state.records.isEmpty()) "No sessions recorded yet" else "Latest completed runs"
            )
        }
        if (state.records.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Speed,
                    title = "Ready for First Ignition",
                    message = "Complete a 15-second Speed Test or launch Type Attack to begin tracking your WPM, accuracy, XP, and achievements.",
                    action = {
                        Button(
                            onClick = { onNavigate(NavDestination.SPEED_TEST) },
                            modifier = Modifier.testTag("empty_start_test_btn")
                        ) {
                            Text("Start First Test")
                        }
                    }
                )
            }
        } else {
            items(state.records.take(6), key = { it.id }) { rec ->
                NovaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${rec.mode} • ${rec.subMode}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            val dateStr = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
                                .format(Date(rec.timestampMillis))
                            Text(
                                text = "$dateStr • ${rec.wordsTyped} words • ${rec.errors} errors",
                                style = MaterialTheme.typography.bodyMedium,
                                color = nova.textMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${rec.netWpm} WPM",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = nova.neonCyan
                            )
                            Text(
                                text = "${rec.accuracy.roundToInt()}% acc",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (rec.accuracy >= 90.0) nova.success else nova.warning
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuickModeCardData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val destination: NavDestination
)

@Composable
private fun QuickModeCard(
    data: QuickModeCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    NovaCard(
        modifier = modifier.testTag("quick_card_${data.destination.route}"),
        borderColor = data.accent.copy(alpha = 0.35f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = data.icon,
                contentDescription = data.title,
                tint = data.accent,
                modifier = Modifier.size(24.dp)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = nova.textMuted,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = data.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = data.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = nova.textMuted
        )
    }
}

private fun formatDuration(totalSeconds: Int): String {
    if (totalSeconds < 60) return "${totalSeconds}s"
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return if (mins < 60) "${mins}m ${secs}s" else "${mins / 60}h ${mins % 60}m"
}
