package com.example.engine

import com.example.data.content.VocabularyData
import com.example.model.ArcadeGameType
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

enum class EnemyKind(val speedFactor: Float, val points: Int, val radiusScale: Float) {
    SCOUT(1.0f, 30, 1.0f),
    INTERCEPTOR(1.38f, 45, 0.9f),
    CRUISER(0.75f, 70, 1.28f),
    BOSS(0.55f, 140, 1.55f),
    TIME_ORB(1.15f, 50, 0.95f)
}

data class ArcadeEnemy(
    val id: Long,
    val word: String,
    val typedCount: Int = 0,
    val xNorm: Float, // 0.10 .. 0.90
    val yNorm: Float, // 0.0 .. 1.0
    val vxNorm: Float = 0f,
    val speedNormPerSec: Float,
    val kind: EnemyKind
) {
    val remainingText: String get() = word.drop(typedCount)
    val matchedText: String get() = word.take(typedCount)
}

data class LaserBeamEffect(
    val id: Long,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.16f
)

data class ParticleBurst(
    val id: Long,
    val xNorm: Float,
    val yNorm: Float,
    val colorIndex: Int,
    val ageSec: Float = 0f,
    val durationSec: Float = 0.42f
)

data class ArcadeGameState(
    val mode: ArcadeGameType = ArcadeGameType.TYPE_ATTACK,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val score: Int = 0,
    val level: Int = 1,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val shield: Int = 100,
    val health: Int = 100,
    val enemiesDestroyed: Int = 0,
    val correctKeystrokes: Int = 0,
    val totalKeystrokes: Int = 0,
    val elapsedSec: Float = 0f,
    val timeRemainingSec: Float = 45f,
    val spawnCooldownSec: Float = 0.5f,
    val lockedEnemyId: Long? = null,
    val enemies: List<ArcadeEnemy> = emptyList(),
    val lasers: List<LaserBeamEffect> = emptyList(),
    val explosions: List<ParticleBurst> = emptyList(),
    val nextId: Long = 1L
) {
    val multiplier: Int get() = (1 + combo / 5).coerceAtMost(5)
    val accuracy: Double get() = TypingMetricsCalculator.computeAccuracy(correctKeystrokes, totalKeystrokes)
    val wpm: Int
        get() = TypingMetricsCalculator.computeGrossWpm(
            correctChars = correctKeystrokes,
            elapsedMillis = (elapsedSec * 1000f).toLong()
        )
    val expectedChar: Char?
        get() {
            val locked = enemies.firstOrNull { it.id == lockedEnemyId }
            return locked?.remainingText?.firstOrNull() ?: enemies.maxByOrNull { it.yNorm }?.word?.firstOrNull()
        }
}

object ArcadeEngineReducer {

    fun start(mode: ArcadeGameType): ArcadeGameState {
        val base = ArcadeGameState(
            mode = mode,
            isRunning = true,
            isPaused = false,
            isGameOver = false,
            timeRemainingSec = if (mode == ArcadeGameType.SPEED_CHALLENGE) 45f else 0f
        )
        return spawnEnemy(base)
    }

    fun step(state: ArcadeGameState, dtSec: Float): ArcadeGameState {
        if (!state.isRunning || state.isPaused || state.isGameOver) return state
        val clampedDt = dtSec.coerceIn(0f, 0.05f)

        var nextElapsed = state.elapsedSec + clampedDt
        var nextRemaining = state.timeRemainingSec
        if (state.mode == ArcadeGameType.SPEED_CHALLENGE) {
            nextRemaining = max(0f, state.timeRemainingSec - clampedDt)
            if (nextRemaining <= 0f) {
                return state.copy(
                    elapsedSec = nextElapsed,
                    timeRemainingSec = 0f,
                    isRunning = false,
                    isGameOver = true
                )
            }
        }

        val computedLevel = when (state.mode) {
            ArcadeGameType.SURVIVAL -> 1 + (nextElapsed / 14f).toInt()
            else -> 1 + (state.enemiesDestroyed / 6)
        }

        var shield = state.shield
        var health = state.health
        var combo = state.combo
        var lockedId = state.lockedEnemyId
        val surviving = mutableListOf<ArcadeEnemy>()
        val breachBursts = mutableListOf<ParticleBurst>()
        var nextId = state.nextId

        for (enemy in state.enemies) {
            val ny = enemy.yNorm + enemy.speedNormPerSec * clampedDt
            val nx = (enemy.xNorm + enemy.vxNorm * clampedDt).coerceIn(0.11f, 0.89f)
            val flippedVx = if (nx <= 0.12f || nx >= 0.88f) -enemy.vxNorm else enemy.vxNorm
            val breachThreshold = if (state.mode == ArcadeGameType.WORD_DEFENDER) 0.82f else 0.87f

            if (ny >= breachThreshold) {
                if (state.mode != ArcadeGameType.SPEED_CHALLENGE) {
                    val dmg = when (enemy.kind) {
                        EnemyKind.BOSS -> 35
                        EnemyKind.CRUISER -> 25
                        else -> 18
                    }
                    if (shield > 0) {
                        val absorb = min(shield, dmg)
                        shield -= absorb
                        val spill = dmg - absorb
                        health = max(0, health - spill)
                    } else {
                        health = max(0, health - dmg)
                    }
                }
                combo = 0
                if (lockedId == enemy.id) lockedId = null
                breachBursts += ParticleBurst(nextId++, nx, breachThreshold, colorIndex = 2)
            } else {
                surviving += enemy.copy(xNorm = nx, yNorm = ny, vxNorm = flippedVx)
            }
        }

        if (health <= 0) {
            return state.copy(
                shield = 0,
                health = 0,
                combo = 0,
                enemies = surviving,
                explosions = state.explosions + breachBursts,
                elapsedSec = nextElapsed,
                isRunning = false,
                isGameOver = true,
                nextId = nextId
            )
        }

        val activeLasers = state.lasers
            .map { it.copy(ageSec = it.ageSec + clampedDt) }
            .filter { it.ageSec < it.durationSec }

        val activeExplosions = (state.explosions + breachBursts)
            .map { it.copy(ageSec = it.ageSec + clampedDt) }
            .filter { it.ageSec < it.durationSec }

        val spawnInterval = when (state.mode) {
            ArcadeGameType.SPEED_CHALLENGE -> max(0.75f, 1.45f - computedLevel * 0.08f)
            ArcadeGameType.SURVIVAL -> max(0.65f, 2.0f - computedLevel * 0.13f)
            else -> max(0.85f, 2.3f - computedLevel * 0.12f)
        }

        var nextCooldown = state.spawnCooldownSec - clampedDt
        var updated = state.copy(
            level = computedLevel,
            shield = shield,
            health = health,
            combo = combo,
            lockedEnemyId = lockedId,
            enemies = surviving,
            lasers = activeLasers,
            explosions = activeExplosions,
            elapsedSec = nextElapsed,
            timeRemainingSec = nextRemaining,
            spawnCooldownSec = nextCooldown,
            nextId = nextId
        )

        val maxSimultaneous = when (state.mode) {
            ArcadeGameType.SPEED_CHALLENGE -> 6
            ArcadeGameType.SURVIVAL -> 7
            else -> 5 + (computedLevel / 3)
        }

        if (nextCooldown <= 0f && updated.enemies.size < maxSimultaneous) {
            updated = spawnEnemy(updated).copy(spawnCooldownSec = spawnInterval)
        } else if (updated.enemies.isEmpty()) {
            updated = spawnEnemy(updated).copy(spawnCooldownSec = spawnInterval)
        }

        return updated
    }

    data class KeyActionOutcome(
        val state: ArcadeGameState,
        val hit: Boolean,
        val destroyedEnemy: Boolean
    )

    fun onCharTyped(state: ArcadeGameState, rawChar: Char): KeyActionOutcome {
        if (!state.isRunning || state.isPaused || state.isGameOver) {
            return KeyActionOutcome(state, hit = false, destroyedEnemy = false)
        }
        val ch = rawChar.lowercaseChar()
        if (!ch.isLetter()) {
            return KeyActionOutcome(state, hit = false, destroyedEnemy = false)
        }

        val currentLocked = state.enemies.firstOrNull { it.id == state.lockedEnemyId }
        val target = currentLocked ?: state.enemies
            .filter { enemy ->
                enemy.remainingText.firstOrNull()?.lowercaseChar() == ch &&
                    state.enemies.none { other -> other.id != enemy.id && other.word.first() == ch && other.yNorm > enemy.yNorm }
            }
            .firstOrNull()
            ?: state.enemies
                .filter { it.remainingText.firstOrNull()?.lowercaseChar() == ch }
                .maxByOrNull { it.yNorm }

        if (target == null || target.remainingText.firstOrNull()?.lowercaseChar() != ch) {
            return KeyActionOutcome(
                state = state.copy(
                    combo = 0,
                    totalKeystrokes = state.totalKeystrokes + 1
                ),
                hit = false,
                destroyedEnemy = false
            )
        }

        val newTypedCount = target.typedCount + 1
        var nextId = state.nextId
        val laser = LaserBeamEffect(
            id = nextId++,
            startX = 0.5f,
            startY = 0.89f,
            endX = target.xNorm,
            endY = target.yNorm
        )

        return if (newTypedCount >= target.word.length) {
            val newCombo = state.combo + 1
            val mult = (1 + newCombo / 5).coerceAtMost(5)
            val points = (target.kind.points + target.word.length * 4) * mult
            val bonusTime = if (state.mode == ArcadeGameType.SPEED_CHALLENGE && target.kind == EnemyKind.TIME_ORB) 3f else 0f
            val shieldRestore = if (target.kind == EnemyKind.BOSS) 15 else if (newCombo % 10 == 0) 6 else 0

            val updated = state.copy(
                score = state.score + points,
                combo = newCombo,
                maxCombo = max(state.maxCombo, newCombo),
                shield = min(100, state.shield + shieldRestore),
                enemiesDestroyed = state.enemiesDestroyed + 1,
                correctKeystrokes = state.correctKeystrokes + 1,
                totalKeystrokes = state.totalKeystrokes + 1,
                timeRemainingSec = state.timeRemainingSec + bonusTime,
                lockedEnemyId = null,
                enemies = state.enemies.filterNot { it.id == target.id },
                lasers = state.lasers + laser,
                explosions = state.explosions + ParticleBurst(
                    id = nextId++,
                    xNorm = target.xNorm,
                    yNorm = target.yNorm,
                    colorIndex = if (target.kind == EnemyKind.TIME_ORB) 1 else 0
                ),
                nextId = nextId
            )
            KeyActionOutcome(updated, hit = true, destroyedEnemy = true)
        } else {
            val updatedEnemies = state.enemies.map {
                if (it.id == target.id) it.copy(typedCount = newTypedCount) else it
            }
            val updated = state.copy(
                lockedEnemyId = target.id,
                enemies = updatedEnemies,
                lasers = state.lasers + laser,
                correctKeystrokes = state.correctKeystrokes + 1,
                totalKeystrokes = state.totalKeystrokes + 1,
                nextId = nextId
            )
            KeyActionOutcome(updated, hit = true, destroyedEnemy = false)
        }
    }

    private fun spawnEnemy(state: ArcadeGameState): ArcadeGameState {
        val usedFirstLetters = state.enemies.mapNotNull { it.word.firstOrNull() }.toSet()
        var word = VocabularyData.randomArcadeWord(state.level)
        var tries = 0
        while (word.firstOrNull() in usedFirstLetters && tries < 10) {
            word = VocabularyData.randomArcadeWord(state.level)
            tries++
        }

        val roll = Random.nextFloat()
        val kind = when {
            state.mode == ArcadeGameType.SPEED_CHALLENGE && roll < 0.22f -> EnemyKind.TIME_ORB
            state.level >= 4 && state.enemiesDestroyed > 0 && state.enemiesDestroyed % 12 == 0 -> EnemyKind.BOSS
            roll < 0.25f -> EnemyKind.INTERCEPTOR
            roll < 0.45f -> EnemyKind.CRUISER
            else -> EnemyKind.SCOUT
        }

        val baseSpeed = when (state.mode) {
            ArcadeGameType.METEOR_TYPING -> 0.085f + state.level * 0.011f
            ArcadeGameType.SPEED_CHALLENGE -> 0.075f + state.level * 0.009f
            ArcadeGameType.SURVIVAL -> 0.068f + state.level * 0.013f
            ArcadeGameType.WORD_DEFENDER -> 0.062f + state.level * 0.010f
            ArcadeGameType.TYPE_ATTACK -> 0.064f + state.level * 0.011f
        }

        val vx = when (state.mode) {
            ArcadeGameType.METEOR_TYPING -> (Random.nextFloat() - 0.5f) * 0.14f
            ArcadeGameType.TYPE_ATTACK -> if (kind == EnemyKind.INTERCEPTOR) (Random.nextFloat() - 0.5f) * 0.08f else 0f
            else -> 0f
        }

        val enemy = ArcadeEnemy(
            id = state.nextId,
            word = word,
            xNorm = 0.16f + Random.nextFloat() * 0.68f,
            yNorm = 0.05f,
            vxNorm = vx,
            speedNormPerSec = (baseSpeed * kind.speedFactor).coerceAtMost(0.24f),
            kind = kind
        )
        return state.copy(
            enemies = state.enemies + enemy,
            nextId = state.nextId + 1
        )
    }
}
