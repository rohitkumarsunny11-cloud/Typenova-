package com.example.python.data

import android.content.Context
import com.example.python.model.PythonLessonDto
import com.example.python.model.PythonProjectDto
import com.example.python.model.PythonTrack
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class PythonCurriculumBundle(
    val lessons: List<PythonLessonDto>,
    val projects: List<PythonProjectDto>
) {
    fun lessonsForTrack(track: PythonTrack): List<PythonLessonDto> =
        lessons.filter { PythonTrack.fromId(it.track) == track }.sortedBy { it.order }

    fun lessonById(id: String): PythonLessonDto? = lessons.firstOrNull { it.id == id }

    fun nextLessonAfter(lessonId: String): PythonLessonDto? {
        val idx = lessons.indexOfFirst { it.id == lessonId }
        return if (idx in 0 until lessons.lastIndex) lessons[idx + 1] else null
    }
}

object PythonCurriculumLoader {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val lessonListType = Types.newParameterizedType(List::class.java, PythonLessonDto::class.java)
    private val projectListType = Types.newParameterizedType(List::class.java, PythonProjectDto::class.java)

    private val lessonListAdapter = moshi.adapter<List<PythonLessonDto>>(lessonListType)
    private val projectListAdapter = moshi.adapter<List<PythonProjectDto>>(projectListType)

    @Volatile
    private var cached: PythonCurriculumBundle? = null

    fun loadFromAssets(context: Context): PythonCurriculumBundle {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val beginnerJson = context.assets.open("python_lessons_beginner.json").bufferedReader().use { it.readText() }
            val intermediateJson = context.assets.open("python_lessons_intermediate.json").bufferedReader().use { it.readText() }
            val dataScienceJson = context.assets.open("python_lessons_datascience.json").bufferedReader().use { it.readText() }
            val projectsJson = context.assets.open("python_projects.json").bufferedReader().use { it.readText() }
            return parseAndValidate(
                lessonJsonPayloads = listOf(beginnerJson, intermediateJson, dataScienceJson),
                projectsJson = projectsJson
            ).also { cached = it }
        }
    }

    fun parseAndValidate(
        lessonJsonPayloads: List<String>,
        projectsJson: String
    ): PythonCurriculumBundle {
        val allLessons = lessonJsonPayloads.flatMap { raw ->
            lessonListAdapter.fromJson(raw)
                ?: throw IllegalStateException("Failed to parse Python lessons JSON payload.")
        }.sortedBy { it.order }

        val allProjects = (projectListAdapter.fromJson(projectsJson)
            ?: throw IllegalStateException("Failed to parse Python projects JSON payload."))
            .sortedBy { it.order }

        validateLessons(allLessons)
        validateProjects(allProjects)

        return PythonCurriculumBundle(lessons = allLessons, projects = allProjects)
    }

    fun validateLessons(lessons: List<PythonLessonDto>) {
        require(lessons.size == 33) { "Expected 33 Python Academy topics, found ${lessons.size}." }
        val seenIds = mutableSetOf<String>()
        lessons.forEachIndexed { idx, lesson ->
            require(lesson.id.isNotBlank()) { "Lesson at index $idx has blank id." }
            require(seenIds.add(lesson.id)) { "Duplicate lesson id: ${lesson.id}" }
            require(lesson.order == idx + 1) { "Expected order ${idx + 1} for ${lesson.id}, found ${lesson.order}." }
            require(lesson.title.isNotBlank()) { "Lesson ${lesson.id} missing title." }
            require(lesson.objectives.isNotEmpty()) { "Lesson ${lesson.id} missing objectives." }
            require(lesson.explanationEn.isNotBlank() && lesson.explanationHi.isNotBlank()) {
                "Lesson ${lesson.id} requires both English and Hindi explanations."
            }
            require(lesson.exampleCode.isNotBlank() && lesson.expectedOutput.isNotBlank()) {
                "Lesson ${lesson.id} requires exampleCode and expectedOutput."
            }
            require(lesson.exercises.size >= 3) {
                "Lesson ${lesson.id} must have Beginner, Intermediate, and Advanced exercises."
            }
            lesson.exercises.forEach { ex ->
                require(ex.code.isNotBlank() && ex.title.isNotBlank()) {
                    "Lesson ${lesson.id} has incomplete exercise."
                }
            }
            require(lesson.quizQuestions.size == 3) {
                "Lesson ${lesson.id} must contain 3 concept quiz questions."
            }
            val qIds = mutableSetOf<String>()
            lesson.quizQuestions.forEach { q ->
                require(q.id.isNotBlank() && qIds.add(q.id)) { "Invalid quiz question id in ${lesson.id}" }
                require(q.options.size >= 3) { "Quiz question ${q.id} needs at least 3 options." }
                require(q.correctIndex in q.options.indices) { "Quiz question ${q.id} has out-of-range correctIndex." }
            }
            require(lesson.codingChallenges.size == 2) {
                "Lesson ${lesson.id} must contain 2 coding challenges."
            }
            val cIds = mutableSetOf<String>()
            lesson.codingChallenges.forEach { c ->
                require(c.id.isNotBlank() && cIds.add(c.id)) { "Invalid challenge id in ${lesson.id}" }
                require(c.acceptedPatterns.isNotEmpty() && c.solutionCode.isNotBlank()) {
                    "Challenge ${c.id} requires solutionCode and acceptedPatterns."
                }
            }
        }
    }

    fun validateProjects(projects: List<PythonProjectDto>) {
        require(projects.size == 9) { "Expected 9 guided Python projects, found ${projects.size}." }
        val seenIds = mutableSetOf<String>()
        projects.forEachIndexed { idx, proj ->
            require(proj.id.isNotBlank() && seenIds.add(proj.id)) { "Invalid/duplicate project id: ${proj.id}" }
            require(proj.order == idx + 1) { "Expected project order ${idx + 1}, found ${proj.order}" }
            require(proj.requirements.isNotEmpty() && proj.typingCode.isNotBlank() && proj.expectedOutput.isNotBlank()) {
                "Project ${proj.id} has incomplete fields."
            }
        }
    }
}
