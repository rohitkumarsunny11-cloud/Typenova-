package com.example.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ExportPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val appName: String = "TypeNova",
    val profile: ExportProfileDto,
    val settings: ExportSettingsDto,
    val testRecords: List<ExportTestRecordDto>,
    val lessonProgress: List<ExportLessonProgressDto>,
    val arcadeScores: List<ExportArcadeScoreDto>,
    val pythonProgress: List<ExportPythonProgressDto> = emptyList(),
    val solvedPythonChallengeIds: List<String> = emptyList(),
    val completedPythonProjectIds: List<String> = emptyList(),
    val currentPythonLessonId: String? = null
)

@JsonClass(generateAdapter = true)
data class ExportProfileDto(
    val username: String,
    val avatarIndex: Int,
    val xp: Int,
    val dailyStreak: Int,
    val lastPracticeEpochDay: Long,
    val dailyChallengeCompletedDay: Long
)

@JsonClass(generateAdapter = true)
data class ExportSettingsDto(
    val themeMode: String,
    val soundEnabled: Boolean,
    val showVirtualKeyboard: Boolean,
    val showFingerZones: Boolean,
    val typingFontSize: String,
    val defaultDurationSeconds: Int,
    val reducedMotion: Boolean
)

@JsonClass(generateAdapter = true)
data class ExportTestRecordDto(
    val mode: String,
    val subMode: String,
    val grossWpm: Int,
    val netWpm: Int,
    val accuracy: Double,
    val errors: Int,
    val wordsTyped: Int,
    val durationSeconds: Int,
    val timestampMillis: Long
)

@JsonClass(generateAdapter = true)
data class ExportLessonProgressDto(
    val lessonId: String,
    val completed: Boolean,
    val bestWpm: Int,
    val bestAccuracy: Double,
    val attempts: Int
)

@JsonClass(generateAdapter = true)
data class ExportArcadeScoreDto(
    val gameId: String,
    val highScore: Int,
    val bestWave: Int,
    val bestWpm: Int,
    val gamesPlayed: Int
)

@JsonClass(generateAdapter = true)
data class ExportPythonProgressDto(
    val lessonId: String,
    val completed: Boolean,
    val typingCompleted: Boolean,
    val bestWpm: Int,
    val bestAccuracy: Double,
    val bestQuizScore: Int,
    val quizPassed: Boolean,
    val challengesSolved: Int,
    val practiceSeconds: Int,
    val attempts: Int,
    val lastUpdatedMillis: Long
)
