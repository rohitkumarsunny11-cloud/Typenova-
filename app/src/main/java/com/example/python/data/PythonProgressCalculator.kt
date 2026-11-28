package com.example.python.data

import com.example.model.Achievement
import com.example.python.model.PythonDashboardStats
import com.example.python.model.PythonLessonDto
import com.example.python.model.PythonLessonProgress
import com.example.python.model.PythonTrack
import kotlin.math.roundToInt

object PythonProgressCalculator {

    fun isEligibleForCompletion(progress: PythonLessonProgress?): Boolean {
        if (progress == null) return false
        return progress.typingCompleted &&
            progress.bestAccuracy >= 85.0 &&
            (progress.quizPassed || progress.challengesSolved >= 1)
    }

    fun computeDashboardStats(
        lessons: List<PythonLessonDto>,
        progressMap: Map<String, PythonLessonProgress>,
        completedProjectsCount: Int
    ): PythonDashboardStats {
        val completedCount = lessons.count { progressMap[it.id]?.completed == true }
        val practiced = progressMap.values.filter { it.attempts > 0 || it.typingCompleted || it.bestWpm > 0 }
        val wpmList = practiced.filter { it.bestWpm > 0 }.map { it.bestWpm }
        val accList = practiced.filter { it.bestAccuracy > 0.0 }.map { it.bestAccuracy }
        val quizPracticed = progressMap.values.filter { it.bestQuizScore > 0 || it.quizPassed }

        val beginnerLessons = lessons.filter { PythonTrack.fromId(it.track) == PythonTrack.BEGINNER }
        val intermediateLessons = lessons.filter { PythonTrack.fromId(it.track) == PythonTrack.INTERMEDIATE }
        val dataScienceLessons = lessons.filter { PythonTrack.fromId(it.track) == PythonTrack.DATA_SCIENCE }

        val beginnerDone = beginnerLessons.isNotEmpty() &&
            beginnerLessons.all { progressMap[it.id]?.completed == true }
        val intermediateDone = intermediateLessons.isNotEmpty() &&
            intermediateLessons.all { progressMap[it.id]?.completed == true }
        val dsDone = dataScienceLessons.isNotEmpty() &&
            dataScienceLessons.all { progressMap[it.id]?.completed == true }

        val levelLabel = when {
            dsDone && intermediateDone && beginnerDone -> "Python Academy Graduate"
            intermediateDone -> "Data Science Track"
            beginnerDone -> "Intermediate"
            else -> "Beginner"
        }

        val weakTopics = lessons.filter { lesson ->
            val p = progressMap[lesson.id] ?: return@filter false
            val attempted = p.attempts > 0 || p.typingCompleted
            attempted && (p.bestAccuracy < 88.0 || (!p.quizPassed && p.attempts > 0 && p.bestQuizScore < 2))
        }.take(5)

        val recommendedNext = weakTopics.firstOrNull()
            ?: lessons.sortedBy { it.order }.firstOrNull { progressMap[it.id]?.completed != true }
            ?: lessons.firstOrNull()

        return PythonDashboardStats(
            completedTopics = completedCount,
            totalTopics = lessons.size.coerceAtLeast(33),
            currentLevelLabel = levelLabel,
            averageWpm = if (wpmList.isEmpty()) 0 else wpmList.average().roundToInt(),
            bestWpm = wpmList.maxOrNull() ?: 0,
            averageAccuracy = if (accList.isEmpty()) 0.0 else accList.average(),
            averageQuizPercent = if (quizPracticed.isEmpty()) 0
            else ((quizPracticed.map { it.bestQuizScore }.average() / 3.0) * 100.0).roundToInt(),
            totalChallengesSolved = progressMap.values.sumOf { it.challengesSolved },
            totalProjectsCompleted = completedProjectsCount,
            totalPracticeSeconds = progressMap.values.sumOf { it.practiceSeconds },
            weakTopics = weakTopics,
            recommendedNextLesson = recommendedNext
        )
    }

    fun computePythonAchievements(
        lessons: List<PythonLessonDto>,
        progressMap: Map<String, PythonLessonProgress>
    ): List<Achievement> {
        fun isDone(id: String): Boolean = progressMap[id]?.completed == true

        val anyTypingDone = progressMap.values.any { it.typingCompleted || it.completed }
        val varsDone = isDone("py_02_variables")
        val loopsDone = isDone("py_09_for_loops") && isDone("py_10_while_loops")
        val funcsDone = isDone("py_17_functions_parameters") && isDone("py_18_return_scope")
        val dsStructsDone = listOf("py_13_lists", "py_14_tuples", "py_15_sets", "py_16_dictionaries").all(::isDone)
        val intermediateLessons = lessons.filter { PythonTrack.fromId(it.track) == PythonTrack.INTERMEDIATE }
        val intermediateDone = intermediateLessons.isNotEmpty() && intermediateLessons.all { isDone(it.id) }
        val allTopicsDone = lessons.size >= 33 && lessons.all { isDone(it.id) }

        return listOf(
            Achievement("py_first_code", "First Python Code", "Complete your first Python Academy typing exercise", 60, anyTypingDone),
            Achievement("py_vars_master", "Variables Master", "Complete the Variables Python lesson", 70, varsDone),
            Achievement("py_loop_explorer", "Loop Explorer", "Complete both for loops and while loops", 90, loopsDone),
            Achievement("py_func_builder", "Function Builder", "Complete Functions & Return/Scope lessons", 110, funcsDone),
            Achievement("py_data_structures", "Data Structure Master", "Master Lists, Tuples, Sets, and Dictionaries", 130, dsStructsDone),
            Achievement("py_intermediate", "Python Intermediate", "Complete all 12 Intermediate Python topics", 180, intermediateDone),
            Achievement("py_graduate", "Python Academy Graduate", "Complete all 33 Python Academy topics", 300, allTopicsDone)
        )
    }
}
