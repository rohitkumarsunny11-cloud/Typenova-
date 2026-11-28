package com.example.model

enum class NavDestination(
    val route: String,
    val label: String
) {
    HOME("home", "Home"),
    GAME("game", "Arcade"),
    WORD_TEST("word_test", "Word Test"),
    SPEED_TEST("speed_test", "Speed Test"),
    CODE_TYPING("code_typing", "Code Typing"),
    PYTHON_ACADEMY("python_academy", "PYTHON ACADEMY"),
    LEARN("learn", "Learn"),
    CERTIFICATES("certificates", "Certificates"),
    LEADERBOARD("leaderboard", "Leaderboard"),
    PROFILE("profile", "Profile"),
    SETTINGS("settings", "Settings")
}

enum class TestDuration(val seconds: Int, val label: String) {
    SEC_15(15, "15s"),
    SEC_30(30, "30s"),
    SEC_60(60, "60s"),
    SEC_120(120, "120s")
}

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

enum class WordCategory(val label: String, val subtitle: String) {
    EASY("Easy Common", "High-frequency everyday words"),
    MEDIUM("Medium Everyday", "Standard conversational vocabulary"),
    ADVANCED("Advanced", "Rich multi-syllable precision words"),
    ACADEMIC("Academic", "Scholarly & technical terminology")
}

enum class ArcadeGameType(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String
) {
    TYPE_ATTACK("type_attack", "Type Attack", "Destroy incoming alien squadrons with laser bursts", "FLAGSHIP"),
    WORD_DEFENDER("word_defender", "Word Defender", "Guard the plasma barrier from advancing drones", "DEFENSE"),
    METEOR_TYPING("meteor_typing", "Meteor Typing", "Shatter flaming meteors before planetary impact", "ACTION"),
    SPEED_CHALLENGE("speed_challenge", "Speed Challenge", "45s blitz with fever multipliers & time orbs", "BLITZ"),
    SURVIVAL("survival", "Survival", "Endless escalating waves — last as long as you can", "ENDLESS")
}

enum class LessonTrack(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class CodeLanguage(val label: String, val extension: String) {
    PYTHON("Python", ".py"),
    JAVASCRIPT("JavaScript", ".js"),
    HTML("HTML", ".html"),
    CSS("CSS", ".css"),
    JAVA("Java", ".java")
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class TypingFontSize(val label: String, val spValue: Int) {
    SMALL("Small", 16),
    MEDIUM("Medium", 20),
    LARGE("Large", 24)
}

enum class LeaderboardPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    ALL_TIME("All-Time")
}

data class LessonItem(
    val id: String,
    val title: String,
    val category: String,
    val track: LessonTrack,
    val instructions: String,
    val drillText: String,
    val targetWpm: Int,
    val targetAccuracy: Int
)

data class CodeSnippet(
    val id: String,
    val title: String,
    val language: CodeLanguage,
    val level: Difficulty,
    val code: String
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val isUnlocked: Boolean = false
)

data class LeaderboardEntry(
    val id: String,
    val rank: Int,
    val username: String,
    val avatarIndex: Int,
    val wpm: Int,
    val accuracy: Int,
    val modeLabel: String,
    val isDemo: Boolean = true,
    val isCurrentUser: Boolean = false
)

data class UserProfile(
    val username: String = "NovaPilot",
    val avatarIndex: Int = 0,
    val xp: Int = 0,
    val dailyStreak: Int = 0,
    val lastPracticeEpochDay: Long = -1L,
    val dailyChallengeCompletedDay: Long = -1L
) {
    val level: Int get() = 1 + (xp / 250)
    val xpInCurrentLevel: Int get() = xp % 250
    val xpForNextLevel: Int get() = 250
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val soundEnabled: Boolean = true,
    val showVirtualKeyboard: Boolean = true,
    val showFingerZones: Boolean = true,
    val typingFontSize: TypingFontSize = TypingFontSize.MEDIUM,
    val defaultDuration: TestDuration = TestDuration.SEC_30,
    val reducedMotion: Boolean = false,
    val languageCode: String = "en-US"
)

data class TypingStats(
    val bestWpm: Int = 0,
    val averageWpm: Int = 0,
    val bestAccuracy: Double = 0.0,
    val averageAccuracy: Double = 0.0,
    val totalWordsTyped: Int = 0,
    val totalPracticeSeconds: Int = 0,
    val testsCompleted: Int = 0
)

data class TestRecord(
    val id: Long = 0,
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

data class ArcadeHighScore(
    val gameId: String,
    val highScore: Int,
    val bestWave: Int,
    val bestWpm: Int,
    val gamesPlayed: Int
)

data class LessonProgress(
    val lessonId: String,
    val completed: Boolean,
    val bestWpm: Int,
    val bestAccuracy: Double,
    val attempts: Int
)

data class DailyChallengeInfo(
    val title: String,
    val description: String,
    val targetWpm: Int,
    val targetAccuracy: Int,
    val rewardXp: Int,
    val completedToday: Boolean
)
