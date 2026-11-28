package com.example.data.local

import com.example.data.content.AcademyData
import com.example.model.Achievement
import com.example.model.AppSettings
import com.example.model.ArcadeHighScore
import com.example.model.DailyChallengeInfo
import com.example.model.ExportArcadeScoreDto
import com.example.model.ExportLessonProgressDto
import com.example.model.ExportPayload
import com.example.model.ExportProfileDto
import com.example.model.ExportPythonProgressDto
import com.example.model.ExportSettingsDto
import com.example.model.ExportTestRecordDto
import com.example.model.LessonProgress
import com.example.model.TestDuration
import com.example.model.TestRecord
import com.example.model.ThemeMode
import com.example.model.TypingFontSize
import com.example.model.TypingStats
import com.example.model.UserProfile
import com.example.python.data.PythonProgressCalculator
import com.example.python.model.PythonLessonDto
import com.example.python.model.PythonLessonProgress
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class TypeNovaRepository(
    private val database: TypeNovaDatabase,
    private val dataStore: SettingsDataStore
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val exportAdapter = moshi.adapter(ExportPayload::class.java).indent("  ")

    val settingsFlow: Flow<AppSettings> = dataStore.settingsFlow
    val profileFlow: Flow<UserProfile> = dataStore.profileFlow
    val pythonMetaFlow: Flow<PythonUserMeta> = dataStore.pythonMetaFlow

    val testRecordsFlow: Flow<List<TestRecord>> = database.testRecordDao().observeAll().map { list ->
        list.map {
            TestRecord(
                id = it.id,
                mode = it.mode,
                subMode = it.subMode,
                grossWpm = it.grossWpm,
                netWpm = it.netWpm,
                accuracy = it.accuracy,
                errors = it.errors,
                wordsTyped = it.wordsTyped,
                durationSeconds = it.durationSeconds,
                timestampMillis = it.timestampMillis
            )
        }
    }

    val lessonProgressFlow: Flow<Map<String, LessonProgress>> =
        database.lessonProgressDao().observeAll().map { list ->
            list.associate {
                it.lessonId to LessonProgress(
                    lessonId = it.lessonId,
                    completed = it.completed,
                    bestWpm = it.bestWpm,
                    bestAccuracy = it.bestAccuracy,
                    attempts = it.attempts
                )
            }
        }

    val arcadeScoresFlow: Flow<Map<String, ArcadeHighScore>> =
        database.arcadeScoreDao().observeAll().map { list ->
            list.associate {
                it.gameId to ArcadeHighScore(
                    gameId = it.gameId,
                    highScore = it.highScore,
                    bestWave = it.bestWave,
                    bestWpm = it.bestWpm,
                    gamesPlayed = it.gamesPlayed
                )
            }
        }

    val pythonProgressFlow: Flow<Map<String, PythonLessonProgress>> =
        database.pythonLessonProgressDao().observeAll().map { list ->
            list.associate {
                it.lessonId to PythonLessonProgress(
                    lessonId = it.lessonId,
                    completed = it.completed,
                    typingCompleted = it.typingCompleted,
                    bestWpm = it.bestWpm,
                    bestAccuracy = it.bestAccuracy,
                    bestQuizScore = it.bestQuizScore,
                    quizPassed = it.quizPassed,
                    challengesSolved = it.challengesSolved,
                    practiceSeconds = it.practiceSeconds,
                    attempts = it.attempts,
                    lastUpdatedMillis = it.lastUpdatedMillis
                )
            }
        }

    fun computeStats(records: List<TestRecord>): TypingStats {
        if (records.isEmpty()) return TypingStats()
        val bestWpm = records.maxOf { it.netWpm }
        val avgWpm = records.map { it.netWpm }.average().roundToInt()
        val bestAcc = records.maxOf { it.accuracy }
        val avgAcc = records.map { it.accuracy }.average()
        val totalWords = records.sumOf { it.wordsTyped }
        val totalSecs = records.sumOf { it.durationSeconds }
        return TypingStats(
            bestWpm = bestWpm,
            averageWpm = avgWpm,
            bestAccuracy = bestAcc,
            averageAccuracy = avgAcc,
            totalWordsTyped = totalWords,
            totalPracticeSeconds = totalSecs,
            testsCompleted = records.size
        )
    }

    fun computeAchievements(
        records: List<TestRecord>,
        lessons: Map<String, LessonProgress>,
        arcadeScores: Map<String, ArcadeHighScore>,
        profile: UserProfile,
        pythonLessons: List<PythonLessonDto> = emptyList(),
        pythonProgress: Map<String, PythonLessonProgress> = emptyMap()
    ): List<Achievement> {
        val bestWpm = records.maxOfOrNull { it.netWpm } ?: 0
        val bestAcc = records.maxOfOrNull { it.accuracy } ?: 0.0
        val completedLessons = lessons.values.count { it.completed }
        val totalArcadeGames = arcadeScores.values.sumOf { it.gamesPlayed }
        val hasCodeTest = records.any { it.mode == "Code Typing" }

        val coreAchievements = listOf(
            Achievement("first_flight", "First Ignition", "Complete your first typing test", 50, records.isNotEmpty()),
            Achievement("speed_40", "Mach 40", "Reach 40+ Net WPM in any test", 80, bestWpm >= 40),
            Achievement("speed_70", "Hyperdrive 70", "Reach 70+ Net WPM in any test", 140, bestWpm >= 70),
            Achievement("precision_95", "Laser Precision", "Score 95%+ accuracy on a test", 90, bestAcc >= 95.0),
            Achievement("academy_grad", "Academy Cadet", "Complete 3 Academy lessons", 100, completedLessons >= 3),
            Achievement("code_smith", "Syntax Pilot", "Finish a Code Typing challenge", 75, hasCodeTest),
            Achievement("arcade_ace", "Arcade Defender", "Play 3 Arcade missions", 80, totalArcadeGames >= 3),
            Achievement("streak_3", "Consistent Orbit", "Reach a 3-day practice streak", 120, profile.dailyStreak >= 3)
        )
        return coreAchievements + PythonProgressCalculator.computePythonAchievements(pythonLessons, pythonProgress)
    }

    fun currentDailyChallenge(profile: UserProfile): DailyChallengeInfo {
        val today = currentEpochDay()
        val index = (today % 3L).toInt()
        val (title, desc, targetWpm, targetAcc) = when (index) {
            0 -> Quad("Solar Precision Run", "Finish any Speed or Word test at 92%+ accuracy and 35+ WPM.", 35, 92)
            1 -> Quad("Orbital Cadence", "Complete a 30s+ test at 45+ WPM with 90%+ accuracy.", 45, 90)
            else -> Quad("Clean Signal Sprint", "Achieve 94%+ accuracy on any test today.", 30, 94)
        }
        return DailyChallengeInfo(
            title = title,
            description = desc,
            targetWpm = targetWpm,
            targetAccuracy = targetAcc,
            rewardXp = 100,
            completedToday = profile.dailyChallengeCompletedDay == today
        )
    }

    suspend fun recordCompletedTest(
        mode: String,
        subMode: String,
        grossWpm: Int,
        netWpm: Int,
        accuracy: Double,
        errors: Int,
        wordsTyped: Int,
        durationSeconds: Int
    ) {
        val now = System.currentTimeMillis()
        database.testRecordDao().insert(
            TestRecordEntity(
                mode = mode,
                subMode = subMode,
                grossWpm = grossWpm,
                netWpm = netWpm,
                accuracy = accuracy,
                errors = errors,
                wordsTyped = wordsTyped,
                durationSeconds = durationSeconds,
                timestampMillis = now
            )
        )

        val today = currentEpochDay()
        dataStore.updateProfile { profile ->
            val updatedStreak = when {
                profile.lastPracticeEpochDay == today -> profile.dailyStreak.coerceAtLeast(1)
                profile.lastPracticeEpochDay == today - 1L -> profile.dailyStreak + 1
                else -> 1
            }
            val challenge = currentDailyChallenge(profile)
            val hitDaily = !challenge.completedToday &&
                netWpm >= challenge.targetWpm &&
                accuracy >= challenge.targetAccuracy
            val baseXp = (20 + (wordsTyped / 2) + (netWpm / 2)).coerceIn(20, 140)
            val bonusXp = if (hitDaily) challenge.rewardXp else 0

            profile.copy(
                xp = profile.xp + baseXp + bonusXp,
                dailyStreak = updatedStreak,
                lastPracticeEpochDay = today,
                dailyChallengeCompletedDay = if (hitDaily) today else profile.dailyChallengeCompletedDay
            )
        }
    }

    suspend fun recordLessonAttempt(
        lessonId: String,
        wpm: Int,
        accuracy: Double,
        passed: Boolean
    ) {
        val existing = database.lessonProgressDao().getById(lessonId)
        val nowCompleted = (existing?.completed == true) || passed
        database.lessonProgressDao().upsert(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = nowCompleted,
                bestWpm = maxOf(existing?.bestWpm ?: 0, wpm),
                bestAccuracy = maxOf(existing?.bestAccuracy ?: 0.0, accuracy),
                attempts = (existing?.attempts ?: 0) + 1
            )
        )
        val today = currentEpochDay()
        dataStore.updateProfile { profile ->
            val updatedStreak = when {
                profile.lastPracticeEpochDay == today -> profile.dailyStreak.coerceAtLeast(1)
                profile.lastPracticeEpochDay == today - 1L -> profile.dailyStreak + 1
                else -> 1
            }
            profile.copy(
                xp = profile.xp + if (passed) 45 else 15,
                dailyStreak = updatedStreak,
                lastPracticeEpochDay = today
            )
        }
    }

    suspend fun recordArcadeResult(
        gameId: String,
        score: Int,
        wave: Int,
        wpm: Int
    ) {
        val existing = database.arcadeScoreDao().getById(gameId)
        database.arcadeScoreDao().upsert(
            ArcadeScoreEntity(
                gameId = gameId,
                highScore = maxOf(existing?.highScore ?: 0, score),
                bestWave = maxOf(existing?.bestWave ?: 1, wave),
                bestWpm = maxOf(existing?.bestWpm ?: 0, wpm),
                gamesPlayed = (existing?.gamesPlayed ?: 0) + 1
            )
        )
        val today = currentEpochDay()
        dataStore.updateProfile { profile ->
            val updatedStreak = when {
                profile.lastPracticeEpochDay == today -> profile.dailyStreak.coerceAtLeast(1)
                profile.lastPracticeEpochDay == today - 1L -> profile.dailyStreak + 1
                else -> 1
            }
            profile.copy(
                xp = profile.xp + (15 + (score / 40)).coerceIn(15, 160),
                dailyStreak = updatedStreak,
                lastPracticeEpochDay = today
            )
        }
    }

    // -------- PYTHON ACADEMY PERSISTENCE --------

    suspend fun setCurrentPythonLesson(lessonId: String) {
        dataStore.setCurrentPythonLessonId(lessonId)
    }

    suspend fun setShowHindiExplanation(enabled: Boolean) {
        dataStore.setShowHindiExplanation(enabled)
    }

    suspend fun recordPythonTypingResult(
        lessonId: String,
        lessonTitle: String,
        exerciseLevel: String,
        grossWpm: Int,
        netWpm: Int,
        accuracy: Double,
        errors: Int,
        wordsTyped: Int,
        durationSeconds: Int
    ) {
        val dao = database.pythonLessonProgressDao()
        val existing = dao.getById(lessonId)
        val firstTypingClear = existing?.typingCompleted != true
        val now = System.currentTimeMillis()
        dao.upsert(
            PythonLessonProgressEntity(
                lessonId = lessonId,
                completed = existing?.completed ?: false,
                typingCompleted = true,
                bestWpm = maxOf(existing?.bestWpm ?: 0, netWpm),
                bestAccuracy = maxOf(existing?.bestAccuracy ?: 0.0, accuracy),
                bestQuizScore = existing?.bestQuizScore ?: 0,
                quizPassed = existing?.quizPassed ?: false,
                challengesSolved = existing?.challengesSolved ?: 0,
                practiceSeconds = (existing?.practiceSeconds ?: 0) + durationSeconds.coerceAtLeast(1),
                attempts = (existing?.attempts ?: 0) + 1,
                lastUpdatedMillis = now
            )
        )

        database.testRecordDao().insert(
            TestRecordEntity(
                mode = "Python Academy",
                subMode = "$lessonTitle ($exerciseLevel)",
                grossWpm = grossWpm,
                netWpm = netWpm,
                accuracy = accuracy,
                errors = errors,
                wordsTyped = wordsTyped.coerceAtLeast(1),
                durationSeconds = durationSeconds.coerceAtLeast(1),
                timestampMillis = now
            )
        )

        val xpGain = when {
            firstTypingClear && accuracy >= 85.0 -> 40
            accuracy >= 85.0 -> 20
            else -> 10
        }
        awardPythonPracticeXp(xpGain)
    }

    suspend fun recordPythonQuizResult(lessonId: String, score: Int, total: Int) {
        val dao = database.pythonLessonProgressDao()
        val existing = dao.getById(lessonId)
        val passed = score >= 2 && total >= 3
        val firstQuizPass = passed && (existing?.quizPassed != true)
        dao.upsert(
            PythonLessonProgressEntity(
                lessonId = lessonId,
                completed = existing?.completed ?: false,
                typingCompleted = existing?.typingCompleted ?: false,
                bestWpm = existing?.bestWpm ?: 0,
                bestAccuracy = existing?.bestAccuracy ?: 0.0,
                bestQuizScore = maxOf(existing?.bestQuizScore ?: 0, score),
                quizPassed = (existing?.quizPassed == true) || passed,
                challengesSolved = existing?.challengesSolved ?: 0,
                practiceSeconds = existing?.practiceSeconds ?: 0,
                attempts = (existing?.attempts ?: 0) + 1,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
        val xpGain = if (firstQuizPass) 35 else if (passed) 10 else 5
        awardPythonPracticeXp(xpGain)
    }

    suspend fun recordPythonChallengeSolved(lessonId: String, challengeId: String): Boolean {
        val newlySolved = dataStore.addSolvedPythonChallengeId(challengeId)
        val dao = database.pythonLessonProgressDao()
        val existing = dao.getById(lessonId)
        val newCount = if (newlySolved) {
            (existing?.challengesSolved ?: 0) + 1
        } else {
            (existing?.challengesSolved ?: 1).coerceAtLeast(1)
        }
        dao.upsert(
            PythonLessonProgressEntity(
                lessonId = lessonId,
                completed = existing?.completed ?: false,
                typingCompleted = existing?.typingCompleted ?: false,
                bestWpm = existing?.bestWpm ?: 0,
                bestAccuracy = existing?.bestAccuracy ?: 0.0,
                bestQuizScore = existing?.bestQuizScore ?: 0,
                quizPassed = existing?.quizPassed ?: false,
                challengesSolved = newCount.coerceAtMost(2),
                practiceSeconds = existing?.practiceSeconds ?: 0,
                attempts = existing?.attempts ?: 0,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
        if (newlySolved) {
            awardPythonPracticeXp(30)
        }
        return newlySolved
    }

    suspend fun markPythonLessonCompleted(lessonId: String): Result<Int> {
        val dao = database.pythonLessonProgressDao()
        val existing = dao.getById(lessonId)
        val domain = existing?.let {
            PythonLessonProgress(
                lessonId = it.lessonId,
                completed = it.completed,
                typingCompleted = it.typingCompleted,
                bestWpm = it.bestWpm,
                bestAccuracy = it.bestAccuracy,
                bestQuizScore = it.bestQuizScore,
                quizPassed = it.quizPassed,
                challengesSolved = it.challengesSolved,
                practiceSeconds = it.practiceSeconds,
                attempts = it.attempts,
                lastUpdatedMillis = it.lastUpdatedMillis
            )
        }
        if (!PythonProgressCalculator.isEligibleForCompletion(domain)) {
            return Result.failure(
                IllegalStateException(
                    "Finish the Python typing exercise with 85%+ accuracy and pass the quiz (2/3) or solve a challenge first."
                )
            )
        }
        val alreadyDone = existing?.completed == true
        dao.upsert(existing!!.copy(completed = true, lastUpdatedMillis = System.currentTimeMillis()))
        val xp = if (alreadyDone) 0 else 60
        if (xp > 0) awardPythonPracticeXp(xp)
        return Result.success(xp)
    }

    suspend fun recordPythonProjectCompleted(
        projectId: String,
        projectTitle: String,
        grossWpm: Int,
        netWpm: Int,
        accuracy: Double,
        errors: Int,
        wordsTyped: Int,
        durationSeconds: Int
    ): Boolean {
        val firstClear = dataStore.addCompletedPythonProjectId(projectId)
        database.testRecordDao().insert(
            TestRecordEntity(
                mode = "Python Project",
                subMode = projectTitle,
                grossWpm = grossWpm,
                netWpm = netWpm,
                accuracy = accuracy,
                errors = errors,
                wordsTyped = wordsTyped.coerceAtLeast(1),
                durationSeconds = durationSeconds.coerceAtLeast(1),
                timestampMillis = System.currentTimeMillis()
            )
        )
        awardPythonPracticeXp(if (firstClear) 75 else 20)
        return firstClear
    }

    private suspend fun awardPythonPracticeXp(xpAmount: Int) {
        if (xpAmount <= 0) return
        val today = currentEpochDay()
        dataStore.updateProfile { profile ->
            val updatedStreak = when {
                profile.lastPracticeEpochDay == today -> profile.dailyStreak.coerceAtLeast(1)
                profile.lastPracticeEpochDay == today - 1L -> profile.dailyStreak + 1
                else -> 1
            }
            profile.copy(
                xp = profile.xp + xpAmount,
                dailyStreak = updatedStreak,
                lastPracticeEpochDay = today
            )
        }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) = dataStore.updateSettings(transform)

    suspend fun updateUsernameAndAvatar(username: String, avatarIndex: Int) {
        val clean = username.trim().take(20).ifEmpty { "NovaPilot" }
        dataStore.updateProfile {
            it.copy(username = clean, avatarIndex = avatarIndex.coerceIn(0, 5))
        }
    }

    suspend fun exportJson(): String {
        val profile = profileFlow.first()
        val settings = settingsFlow.first()
        val records = testRecordsFlow.first()
        val lessons = lessonProgressFlow.first().values.toList()
        val arcade = arcadeScoresFlow.first().values.toList()
        val pyProgress = pythonProgressFlow.first().values.toList()
        val pyMeta = pythonMetaFlow.first()

        val payload = ExportPayload(
            schemaVersion = 1,
            exportedAtMillis = System.currentTimeMillis(),
            profile = ExportProfileDto(
                username = profile.username,
                avatarIndex = profile.avatarIndex,
                xp = profile.xp,
                dailyStreak = profile.dailyStreak,
                lastPracticeEpochDay = profile.lastPracticeEpochDay,
                dailyChallengeCompletedDay = profile.dailyChallengeCompletedDay
            ),
            settings = ExportSettingsDto(
                themeMode = settings.themeMode.name,
                soundEnabled = settings.soundEnabled,
                showVirtualKeyboard = settings.showVirtualKeyboard,
                showFingerZones = settings.showFingerZones,
                typingFontSize = settings.typingFontSize.name,
                defaultDurationSeconds = settings.defaultDuration.seconds,
                reducedMotion = settings.reducedMotion
            ),
            testRecords = records.map {
                ExportTestRecordDto(
                    mode = it.mode,
                    subMode = it.subMode,
                    grossWpm = it.grossWpm,
                    netWpm = it.netWpm,
                    accuracy = it.accuracy,
                    errors = it.errors,
                    wordsTyped = it.wordsTyped,
                    durationSeconds = it.durationSeconds,
                    timestampMillis = it.timestampMillis
                )
            },
            lessonProgress = lessons.map {
                ExportLessonProgressDto(
                    lessonId = it.lessonId,
                    completed = it.completed,
                    bestWpm = it.bestWpm,
                    bestAccuracy = it.bestAccuracy,
                    attempts = it.attempts
                )
            },
            arcadeScores = arcade.map {
                ExportArcadeScoreDto(
                    gameId = it.gameId,
                    highScore = it.highScore,
                    bestWave = it.bestWave,
                    bestWpm = it.bestWpm,
                    gamesPlayed = it.gamesPlayed
                )
            },
            pythonProgress = pyProgress.map {
                ExportPythonProgressDto(
                    lessonId = it.lessonId,
                    completed = it.completed,
                    typingCompleted = it.typingCompleted,
                    bestWpm = it.bestWpm,
                    bestAccuracy = it.bestAccuracy,
                    bestQuizScore = it.bestQuizScore,
                    quizPassed = it.quizPassed,
                    challengesSolved = it.challengesSolved,
                    practiceSeconds = it.practiceSeconds,
                    attempts = it.attempts,
                    lastUpdatedMillis = it.lastUpdatedMillis
                )
            },
            solvedPythonChallengeIds = pyMeta.solvedChallengeIds.toList(),
            completedPythonProjectIds = pyMeta.completedProjectIds.toList(),
            currentPythonLessonId = pyMeta.currentLessonId
        )
        return exportAdapter.toJson(payload)
    }

    suspend fun importJson(rawJson: String): Result<String> {
        return runCatching {
            val payload = exportAdapter.fromJson(rawJson)
                ?: throw IllegalArgumentException("Invalid JSON backup format.")
            require(payload.appName == "TypeNova") { "Backup file does not belong to TypeNova." }
            require(payload.schemaVersion in 1..1) { "Unsupported backup schema version: ${payload.schemaVersion}." }

            val validLessonIds = AcademyData.lessons.map { it.id }.toSet()

            database.testRecordDao().clearAll()
            database.lessonProgressDao().clearAll()
            database.arcadeScoreDao().clearAll()
            database.pythonLessonProgressDao().clearAll()

            database.testRecordDao().insertAll(
                payload.testRecords.map {
                    TestRecordEntity(
                        mode = it.mode.take(40),
                        subMode = it.subMode.take(40),
                        grossWpm = it.grossWpm.coerceIn(0, 400),
                        netWpm = it.netWpm.coerceIn(0, 400),
                        accuracy = it.accuracy.coerceIn(0.0, 100.0),
                        errors = it.errors.coerceAtLeast(0),
                        wordsTyped = it.wordsTyped.coerceAtLeast(0),
                        durationSeconds = it.durationSeconds.coerceAtLeast(1),
                        timestampMillis = it.timestampMillis
                    )
                }
            )
            database.lessonProgressDao().upsertAll(
                payload.lessonProgress
                    .filter { it.lessonId in validLessonIds }
                    .map {
                        LessonProgressEntity(
                            lessonId = it.lessonId,
                            completed = it.completed,
                            bestWpm = it.bestWpm.coerceIn(0, 400),
                            bestAccuracy = it.bestAccuracy.coerceIn(0.0, 100.0),
                            attempts = it.attempts.coerceAtLeast(0)
                        )
                    }
            )
            database.arcadeScoreDao().upsertAll(
                payload.arcadeScores.map {
                    ArcadeScoreEntity(
                        gameId = it.gameId.take(40),
                        highScore = it.highScore.coerceAtLeast(0),
                        bestWave = it.bestWave.coerceAtLeast(1),
                        bestWpm = it.bestWpm.coerceIn(0, 400),
                        gamesPlayed = it.gamesPlayed.coerceAtLeast(0)
                    )
                }
            )
            database.pythonLessonProgressDao().upsertAll(
                payload.pythonProgress.map {
                    PythonLessonProgressEntity(
                        lessonId = it.lessonId.take(64),
                        completed = it.completed,
                        typingCompleted = it.typingCompleted,
                        bestWpm = it.bestWpm.coerceIn(0, 400),
                        bestAccuracy = it.bestAccuracy.coerceIn(0.0, 100.0),
                        bestQuizScore = it.bestQuizScore.coerceIn(0, 3),
                        quizPassed = it.quizPassed,
                        challengesSolved = it.challengesSolved.coerceIn(0, 2),
                        practiceSeconds = it.practiceSeconds.coerceAtLeast(0),
                        attempts = it.attempts.coerceAtLeast(0),
                        lastUpdatedMillis = it.lastUpdatedMillis
                    )
                }
            )

            dataStore.restorePythonMeta(
                currentLessonId = payload.currentPythonLessonId,
                solvedChallenges = payload.solvedPythonChallengeIds.toSet(),
                completedProjects = payload.completedPythonProjectIds.toSet()
            )

            dataStore.updateProfile {
                UserProfile(
                    username = payload.profile.username.trim().take(20).ifEmpty { "NovaPilot" },
                    avatarIndex = payload.profile.avatarIndex.coerceIn(0, 5),
                    xp = payload.profile.xp.coerceAtLeast(0),
                    dailyStreak = payload.profile.dailyStreak.coerceAtLeast(0),
                    lastPracticeEpochDay = payload.profile.lastPracticeEpochDay,
                    dailyChallengeCompletedDay = payload.profile.dailyChallengeCompletedDay
                )
            }

            dataStore.updateSettings {
                AppSettings(
                    themeMode = runCatching { ThemeMode.valueOf(payload.settings.themeMode) }.getOrDefault(ThemeMode.DARK),
                    soundEnabled = payload.settings.soundEnabled,
                    showVirtualKeyboard = payload.settings.showVirtualKeyboard,
                    showFingerZones = payload.settings.showFingerZones,
                    typingFontSize = runCatching { TypingFontSize.valueOf(payload.settings.typingFontSize) }.getOrDefault(TypingFontSize.MEDIUM),
                    defaultDuration = TestDuration.entries.firstOrNull { d -> d.seconds == payload.settings.defaultDurationSeconds }
                        ?: TestDuration.SEC_30,
                    reducedMotion = payload.settings.reducedMotion
                )
            }

            "Imported ${payload.testRecords.size} tests and ${payload.lessonProgress.size + payload.pythonProgress.size} lessons."
        }
    }

    suspend fun resetAllProgress() {
        database.testRecordDao().clearAll()
        database.lessonProgressDao().clearAll()
        database.arcadeScoreDao().clearAll()
        database.pythonLessonProgressDao().clearAll()
        dataStore.resetAll()
    }

    private fun currentEpochDay(): Long =
        TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
