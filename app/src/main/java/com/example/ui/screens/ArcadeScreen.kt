package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.engine.ArcadeGameState
import com.example.engine.EnemyKind
import com.example.model.AppSettings
import com.example.model.ArcadeGameType
import com.example.model.ArcadeHighScore
import com.example.ui.components.KeyboardCaptureContainer
import com.example.ui.components.NovaCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SystemKeyboardFallbackButton
import com.example.ui.components.VirtualKeyboard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTypeNovaColors
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.viewmodel.TypeNovaViewModel
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ArcadeScreen(
    arcadeState: ArcadeGameState,
    arcadeScores: Map<String, ArcadeHighScore>,
    settings: AppSettings,
    lastPressedKey: Char?,
    viewModel: TypeNovaViewModel,
    modifier: Modifier = Modifier
) {
    if (!arcadeState.isRunning && !arcadeState.isGameOver) {
        ArcadeHubView(
            arcadeScores = arcadeScores,
            onStartMode = viewModel::startArcade,
            modifier = modifier
        )
    } else {
        ArcadeGameplayView(
            arcadeState = arcadeState,
            settings = settings,
            lastPressedKey = lastPressedKey,
            viewModel = viewModel,
            modifier = modifier
        )
    }
}

@Composable
private fun ArcadeHubView(
    arcadeScores: Map<String, ArcadeHighScore>,
    onStartMode: (ArcadeGameType) -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("arcade_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_arcade_nebula),
                        contentDescription = "TypeNova space arcade nebula",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color(0xA6050812))
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "TYPENOVA ARCADE",
                            style = MaterialTheme.typography.labelMedium,
                            color = nova.neonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "5 Playable Typing Missions",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Lock onto enemy words, chain combos, and defend the fleet with physical or touch keys.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Select Mission", subtitle = "All modes support hardware & on-screen typing")
        }

        items(ArcadeGameType.entries) { mode ->
            val best = arcadeScores[mode.id]
            NovaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arcade_mode_${mode.id}"),
                borderColor = if (mode == ArcadeGameType.TYPE_ATTACK) nova.neonCyan else nova.cardBorder,
                onClick = { onStartMode(mode) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = nova.electricPurple.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = mode.badge,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = nova.neonCyan
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mode.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = nova.textMuted
                        )
                        if (best != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Best: ${best.highScore} pts • Wave ${best.bestWave} • ${best.bestWpm} WPM",
                                style = MaterialTheme.typography.labelMedium,
                                color = nova.success
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onStartMode(mode) },
                        modifier = Modifier.testTag("launch_${mode.id}")
                    ) {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Play")
                    }
                }
            }
        }
    }
}

@Composable
private fun ArcadeGameplayView(
    arcadeState: ArcadeGameState,
    settings: AppSettings,
    lastPressedKey: Char?,
    viewModel: TypeNovaViewModel,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val textMeasurer = rememberTextMeasurer()
    val lifecycleOwner = LocalLifecycleOwner.current

    BackHandler {
        viewModel.stopArcade()
    }

    // Auto-pause on app background or tab navigation away
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.pauseArcade(paused = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.pauseArcade(paused = true)
        }
    }

    // Single stable elapsed-time game loop
    val lastFrameNanos = remember { mutableLongStateOf(0L) }
    LaunchedEffect(arcadeState.isRunning, arcadeState.isPaused, arcadeState.isGameOver) {
        lastFrameNanos.longValue = 0L
        while (arcadeState.isRunning && !arcadeState.isPaused && !arcadeState.isGameOver) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos.longValue != 0L) {
                    val dt = (frameNanos - lastFrameNanos.longValue) / 1_000_000_000f
                    viewModel.stepArcade(dt)
                }
                lastFrameNanos.longValue = frameNanos
            }
        }
    }

    KeyboardCaptureContainer(
        inputManager = viewModel.inputManager,
        onInput = viewModel::handleArcadeInput,
        requestFocusKey = arcadeState.mode,
        modifier = modifier
            .fillMaxSize()
            .testTag("arcade_gameplay_screen")
    ) { openSystemKeyboard, focusHardwareCapture ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Arcade HUD
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, nova.cardBorder)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = arcadeState.mode.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = nova.neonCyan
                            )
                            Text(
                                text = "Score ${arcadeState.score} • Lvl ${arcadeState.level} • x${arcadeState.multiplier} Combo (${arcadeState.combo})",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = SpaceGroteskFontFamily
                            )
                        }
                        Row {
                            IconButton(onClick = { viewModel.toggleSound() }) {
                                Icon(
                                    if (settings.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                    contentDescription = "Toggle Sound"
                                )
                            }
                            if (!arcadeState.isGameOver) {
                                IconButton(
                                    onClick = { viewModel.pauseArcade() },
                                    modifier = Modifier.testTag("arcade_pause_btn")
                                ) {
                                    Icon(
                                        if (arcadeState.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = if (arcadeState.isPaused) "Resume" else "Pause"
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    viewModel.startArcade(arcadeState.mode)
                                    focusHardwareCapture()
                                },
                                modifier = Modifier.testTag("arcade_restart_btn")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Restart")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (arcadeState.mode == ArcadeGameType.SPEED_CHALLENGE) {
                            Text(
                                text = "TIME ${arcadeState.timeRemainingSec.roundToInt()}s",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = nova.warning
                            )
                        } else {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SHIELD ${arcadeState.shield}%", style = MaterialTheme.typography.labelSmall, color = nova.neonCyan)
                                LinearProgressIndicator(
                                    progress = { arcadeState.shield / 100f },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                    color = nova.neonCyan
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("HULL ${arcadeState.health}%", style = MaterialTheme.typography.labelSmall, color = nova.success)
                                LinearProgressIndicator(
                                    progress = { arcadeState.health / 100f },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                    color = if (arcadeState.health > 35) nova.success else nova.danger
                                )
                            }
                        }
                        Text(
                            text = "${arcadeState.wpm} WPM",
                            style = MaterialTheme.typography.labelMedium,
                            color = nova.electricPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Canvas Arena
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF050812))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_arcade_nebula),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.45f
                )

                ArcadeArenaCanvas(
                    state = arcadeState,
                    textMeasurer = textMeasurer,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { focusHardwareCapture() }
                )

                // Pause / Game Over Overlay
                if (arcadeState.isPaused || arcadeState.isGameOver) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xCC040711)),
                        contentAlignment = Alignment.Center
                    ) {
                        NovaCard(
                            modifier = Modifier
                                .padding(20.dp)
                                .fillMaxWidth(0.88f)
                                .testTag(if (arcadeState.isGameOver) "arcade_gameover_card" else "arcade_pause_card"),
                            borderColor = if (arcadeState.isGameOver) nova.danger else nova.neonCyan
                        ) {
                            Text(
                                text = if (arcadeState.isGameOver) "MISSION ENDED" else "MISSION PAUSED",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (arcadeState.isGameOver) nova.danger else nova.neonCyan
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Score: ${arcadeState.score} • Level: ${arcadeState.level}\nWPM: ${arcadeState.wpm} • Accuracy: ${arcadeState.accuracy.roundToInt()}% • Max Combo: ${arcadeState.maxCombo}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (arcadeState.isPaused && !arcadeState.isGameOver) {
                                    Button(
                                        onClick = {
                                            viewModel.pauseArcade(false)
                                            focusHardwareCapture()
                                        },
                                        modifier = Modifier.testTag("arcade_resume_btn")
                                    ) {
                                        Text("Resume")
                                    }
                                }
                                Button(
                                    onClick = {
                                        viewModel.startArcade(arcadeState.mode)
                                        focusHardwareCapture()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = nova.neonCyan, contentColor = Color(0xFF041019)),
                                    modifier = Modifier.testTag("arcade_play_again_btn")
                                ) {
                                    Text("Restart", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.stopArcade() },
                                    modifier = Modifier.testTag("arcade_exit_btn")
                                ) {
                                    Text("Hub")
                                }
                            }
                        }
                    }
                }
            }

            // Virtual Keyboard or system fallback for mobile arcade play
            if (settings.showVirtualKeyboard) {
                VirtualKeyboard(
                    expectedChar = arcadeState.expectedChar,
                    lastPressedChar = lastPressedKey,
                    showFingerZones = false,
                    onInput = viewModel::handleArcadeInput
                )
            } else {
                SystemKeyboardFallbackButton(onClick = openSystemKeyboard)
            }
        }
    }
}

@Composable
private fun ArcadeArenaCanvas(
    state: ArcadeGameState,
    textMeasurer: TextMeasurer,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        // Subtle scrolling stars
        val starOffset = (state.elapsedSec * 40f) % h
        for (i in 0 until 28) {
            val sx = ((i * 97) % 100) / 100f * w
            val sy = (((i * 53) % 100) / 100f * h + starOffset) % h
            drawCircle(
                color = Color.White.copy(alpha = if (i % 3 == 0) 0.45f else 0.2f),
                radius = if (i % 4 == 0) 2.2f else 1.3f,
                center = Offset(sx, sy)
            )
        }

        // Defense barrier for Word Defender / Meteor Typing
        if (state.mode == ArcadeGameType.WORD_DEFENDER || state.mode == ArcadeGameType.METEOR_TYPING) {
            val barrierY = h * 0.82f
            drawLine(
                color = Color(0xFF00F0FF).copy(alpha = 0.65f),
                start = Offset(0f, barrierY),
                end = Offset(w, barrierY),
                strokeWidth = 3.5f
            )
        }

        // Lasers
        state.lasers.forEach { laser ->
            val alpha = (1f - (laser.ageSec / laser.durationSec)).coerceIn(0f, 1f)
            drawLine(
                color = Color(0xFF00F0FF).copy(alpha = alpha),
                start = Offset(laser.startX * w, laser.startY * h),
                end = Offset(laser.endX * w, laser.endY * h),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }

        // Particle bursts
        state.explosions.forEach { burst ->
            val p = (burst.ageSec / burst.durationSec).coerceIn(0f, 1f)
            val cx = burst.xNorm * w
            val cy = burst.yNorm * h
            val ringColor = when (burst.colorIndex) {
                1 -> Color(0xFF10B981)
                2 -> Color(0xFFEF4444)
                else -> Color(0xFF00F0FF)
            }
            drawCircle(
                color = ringColor.copy(alpha = 1f - p),
                radius = 12f + p * 44f,
                center = Offset(cx, cy),
                style = Stroke(width = 3f)
            )
            for (k in 0 until 8) {
                val angle = (k / 8.0) * Math.PI * 2.0
                val dist = p * 38f
                drawCircle(
                    color = ringColor.copy(alpha = 1f - p),
                    radius = 3.5f,
                    center = Offset(cx + (cos(angle) * dist).toFloat(), cy + (sin(angle) * dist).toFloat())
                )
            }
        }

        // Player Spaceship at bottom center
        val shipX = w * 0.5f
        val shipY = h * 0.90f
        val shipPath = Path().apply {
            moveTo(shipX, shipY - 20f)
            lineTo(shipX + 18f, shipY + 14f)
            lineTo(shipX, shipY + 6f)
            lineTo(shipX - 18f, shipY + 14f)
            close()
        }
        drawPath(shipPath, color = Color(0xFF00F0FF))
        drawPath(shipPath, color = Color.White, style = Stroke(width = 2f))

        // Enemies + Word Badges
        state.enemies.forEach { enemy ->
            val ex = enemy.xNorm * w
            val ey = enemy.yNorm * h
            val isLocked = enemy.id == state.lockedEnemyId

            val enemyColor = when (enemy.kind) {
                EnemyKind.BOSS -> Color(0xFFEF4444)
                EnemyKind.CRUISER -> Color(0xFFA855F7)
                EnemyKind.INTERCEPTOR -> Color(0xFFF59E0B)
                EnemyKind.TIME_ORB -> Color(0xFF10B981)
                EnemyKind.SCOUT -> Color(0xFF3B82F6)
            }

            val r = 13f * enemy.kind.radiusScale
            if (state.mode == ArcadeGameType.METEOR_TYPING) {
                drawCircle(color = enemyColor.copy(alpha = 0.85f), radius = r, center = Offset(ex, ey))
                drawCircle(color = Color(0xFFFDE68A), radius = r * 0.55f, center = Offset(ex, ey))
            } else {
                val hull = Path().apply {
                    moveTo(ex, ey + r)
                    lineTo(ex + r, ey - r * 0.5f)
                    lineTo(ex, ey - r)
                    lineTo(ex - r, ey - r * 0.5f)
                    close()
                }
                drawPath(hull, color = enemyColor)
            }

            if (isLocked) {
                drawCircle(
                    color = Color(0xFF00F0FF),
                    radius = r + 7f,
                    center = Offset(ex, ey),
                    style = Stroke(width = 2.5f)
                )
            }

            // Word pill
            val measured = textMeasurer.measure(
                text = enemy.word,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            val padX = 8f
            val padY = 4f
            val boxW = measured.size.width + padX * 2
            val boxH = measured.size.height + padY * 2
            val maxLeft = (w - boxW - 6f).coerceAtLeast(6f)
            val left = (ex - boxW / 2f).coerceIn(6f, maxLeft)
            val top = (ey - r - boxH - 6f).coerceAtLeast(6f)

            drawRoundRect(
                color = if (isLocked) Color(0xEE0F2942) else Color(0xDD0B1124),
                topLeft = Offset(left, top),
                size = Size(boxW, boxH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = if (isLocked) Color(0xFF00F0FF) else enemyColor,
                topLeft = Offset(left, top),
                size = Size(boxW, boxH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                style = Stroke(width = if (isLocked) 2f else 1.2f)
            )

            // Draw remaining text in bright white / matched prefix in cyan
            val matchedW = if (enemy.typedCount > 0) {
                val mLayout = textMeasurer.measure(
                    enemy.matchedText,
                    style = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
                drawText(
                    textMeasurer = textMeasurer,
                    text = enemy.matchedText,
                    topLeft = Offset(left + padX, top + padY),
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00F0FF)
                    )
                )
                mLayout.size.width.toFloat()
            } else 0f

            if (enemy.remainingText.isNotEmpty()) {
                drawText(
                    textMeasurer = textMeasurer,
                    text = enemy.remainingText,
                    topLeft = Offset(left + padX + matchedW, top + padY),
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }
    }
}
