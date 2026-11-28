package com.example.python.model

import com.squareup.moshi.JsonClass

enum class PythonTrack(val id: String, val label: String) {
    BEGINNER("beginner", "Beginner"),
    INTERMEDIATE("intermediate", "Intermediate"),
    DATA_SCIENCE("data_science", "Data Science");

    companion object {
        fun fromId(raw: String): PythonTrack =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: BEGINNER
    }
}

@JsonClass(generateAdapter = true)
data class PythonExerciseDto(
    val level: String,
    val title: String,
    val prompt: String,
    val code: String,
    val expectedOutput: String
)

@JsonClass(generateAdapter = true)
data class PythonQuizQuestionDto(
    val id: String,
    val type: String, // "output", "find_error", "concept"
    val question: String,
    val codeSnippet: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

@JsonClass(generateAdapter = true)
data class PythonCodingChallengeDto(
    val id: String,
    val type: String, // "fill_blank" or "logic"
    val title: String,
    val prompt: String,
    val starterCode: String,
    val solutionCode: String,
    val acceptedPatterns: List<String>,
    val hint: String,
    val expectedOutput: String
)

@JsonClass(generateAdapter = true)
data class PythonLessonDto(
    val id: String,
    val order: Int,
    val title: String,
    val track: String,
    val difficulty: String,
    val objectives: List<String>,
    val whatItMeans: String,
    val whyUsed: String,
    val explanationEn: String,
    val explanationHi: String,
    val syntaxRules: List<String>,
    val exampleCode: String,
    val expectedOutput: String,
    val lineByLine: List<String>,
    val commonMistakes: List<String>,
    val exercises: List<PythonExerciseDto>,
    val quizQuestions: List<PythonQuizQuestionDto>,
    val codingChallenges: List<PythonCodingChallengeDto>
)

@JsonClass(generateAdapter = true)
data class PythonProjectDto(
    val id: String,
    val order: Int,
    val title: String,
    val difficulty: String,
    val summary: String,
    val requirements: List<String>,
    val hints: List<String>,
    val starterCode: String,
    val typingCode: String,
    val expectedOutput: String,
    val explanation: String
)

data class PythonLessonProgress(
    val lessonId: String,
    val completed: Boolean = false,
    val typingCompleted: Boolean = false,
    val bestWpm: Int = 0,
    val bestAccuracy: Double = 0.0,
    val bestQuizScore: Int = 0,
    val quizPassed: Boolean = false,
    val challengesSolved: Int = 0,
    val practiceSeconds: Int = 0,
    val attempts: Int = 0,
    val lastUpdatedMillis: Long = 0L
)

data class PythonDashboardStats(
    val completedTopics: Int = 0,
    val totalTopics: Int = 33,
    val currentLevelLabel: String = "Beginner",
    val averageWpm: Int = 0,
    val bestWpm: Int = 0,
    val averageAccuracy: Double = 0.0,
    val averageQuizPercent: Int = 0,
    val totalChallengesSolved: Int = 0,
    val totalProjectsCompleted: Int = 0,
    val totalPracticeSeconds: Int = 0,
    val weakTopics: List<PythonLessonDto> = emptyList(),
    val recommendedNextLesson: PythonLessonDto? = null
)
