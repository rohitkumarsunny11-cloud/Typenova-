package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSettings
import com.example.model.TestDuration
import com.example.model.ThemeMode
import com.example.model.TypingFontSize
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.typeNovaDataStore: DataStore<Preferences> by preferencesDataStore(name = "typenova_prefs")

data class PythonUserMeta(
    val currentLessonId: String = "py_01_print_comments",
    val solvedChallengeIds: Set<String> = emptySet(),
    val completedProjectIds: Set<String> = emptySet(),
    val showHindiExplanation: Boolean = false
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SHOW_KEYBOARD = booleanPreferencesKey("show_virtual_keyboard")
        val SHOW_FINGER_ZONES = booleanPreferencesKey("show_finger_zones")
        val FONT_SIZE = stringPreferencesKey("typing_font_size")
        val DEFAULT_DURATION = intPreferencesKey("default_duration_sec")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")

        val USERNAME = stringPreferencesKey("username")
        val AVATAR_INDEX = intPreferencesKey("avatar_index")
        val XP = intPreferencesKey("xp")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_PRACTICE_DAY = longPreferencesKey("last_practice_day")
        val DAILY_CHALLENGE_DAY = longPreferencesKey("daily_challenge_day")

        val PYTHON_CURRENT_LESSON_ID = stringPreferencesKey("python_current_lesson_id")
        val PYTHON_SOLVED_CHALLENGES = stringSetPreferencesKey("python_solved_challenges")
        val PYTHON_COMPLETED_PROJECTS = stringSetPreferencesKey("python_completed_projects")
        val PYTHON_SHOW_HINDI = booleanPreferencesKey("python_show_hindi")
    }

    val settingsFlow: Flow<AppSettings> = context.typeNovaDataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.DARK,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            showVirtualKeyboard = prefs[Keys.SHOW_KEYBOARD] ?: true,
            showFingerZones = prefs[Keys.SHOW_FINGER_ZONES] ?: true,
            typingFontSize = prefs[Keys.FONT_SIZE]?.let { runCatching { TypingFontSize.valueOf(it) }.getOrNull() }
                ?: TypingFontSize.MEDIUM,
            defaultDuration = prefs[Keys.DEFAULT_DURATION]?.let { sec ->
                TestDuration.entries.firstOrNull { it.seconds == sec }
            } ?: TestDuration.SEC_30,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false
        )
    }

    val profileFlow: Flow<UserProfile> = context.typeNovaDataStore.data.map { prefs ->
        UserProfile(
            username = prefs[Keys.USERNAME] ?: "NovaPilot",
            avatarIndex = prefs[Keys.AVATAR_INDEX] ?: 0,
            xp = prefs[Keys.XP] ?: 0,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            lastPracticeEpochDay = prefs[Keys.LAST_PRACTICE_DAY] ?: -1L,
            dailyChallengeCompletedDay = prefs[Keys.DAILY_CHALLENGE_DAY] ?: -1L
        )
    }

    val pythonMetaFlow: Flow<PythonUserMeta> = context.typeNovaDataStore.data.map { prefs ->
        PythonUserMeta(
            currentLessonId = prefs[Keys.PYTHON_CURRENT_LESSON_ID] ?: "py_01_print_comments",
            solvedChallengeIds = prefs[Keys.PYTHON_SOLVED_CHALLENGES] ?: emptySet(),
            completedProjectIds = prefs[Keys.PYTHON_COMPLETED_PROJECTS] ?: emptySet(),
            showHindiExplanation = prefs[Keys.PYTHON_SHOW_HINDI] ?: false
        )
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.typeNovaDataStore.edit { prefs ->
            val current = AppSettings(
                themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.DARK,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                showVirtualKeyboard = prefs[Keys.SHOW_KEYBOARD] ?: true,
                showFingerZones = prefs[Keys.SHOW_FINGER_ZONES] ?: true,
                typingFontSize = prefs[Keys.FONT_SIZE]?.let { runCatching { TypingFontSize.valueOf(it) }.getOrNull() }
                    ?: TypingFontSize.MEDIUM,
                defaultDuration = prefs[Keys.DEFAULT_DURATION]?.let { sec ->
                    TestDuration.entries.firstOrNull { it.seconds == sec }
                } ?: TestDuration.SEC_30,
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false
            )
            val updated = transform(current)
            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.SHOW_KEYBOARD] = updated.showVirtualKeyboard
            prefs[Keys.SHOW_FINGER_ZONES] = updated.showFingerZones
            prefs[Keys.FONT_SIZE] = updated.typingFontSize.name
            prefs[Keys.DEFAULT_DURATION] = updated.defaultDuration.seconds
            prefs[Keys.REDUCED_MOTION] = updated.reducedMotion
        }
    }

    suspend fun updateProfile(transform: (UserProfile) -> UserProfile) {
        context.typeNovaDataStore.edit { prefs ->
            val current = UserProfile(
                username = prefs[Keys.USERNAME] ?: "NovaPilot",
                avatarIndex = prefs[Keys.AVATAR_INDEX] ?: 0,
                xp = prefs[Keys.XP] ?: 0,
                dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
                lastPracticeEpochDay = prefs[Keys.LAST_PRACTICE_DAY] ?: -1L,
                dailyChallengeCompletedDay = prefs[Keys.DAILY_CHALLENGE_DAY] ?: -1L
            )
            val updated = transform(current)
            prefs[Keys.USERNAME] = updated.username
            prefs[Keys.AVATAR_INDEX] = updated.avatarIndex
            prefs[Keys.XP] = updated.xp.coerceAtLeast(0)
            prefs[Keys.DAILY_STREAK] = updated.dailyStreak.coerceAtLeast(0)
            prefs[Keys.LAST_PRACTICE_DAY] = updated.lastPracticeEpochDay
            prefs[Keys.DAILY_CHALLENGE_DAY] = updated.dailyChallengeCompletedDay
        }
    }

    suspend fun setCurrentPythonLessonId(lessonId: String) {
        context.typeNovaDataStore.edit { prefs ->
            prefs[Keys.PYTHON_CURRENT_LESSON_ID] = lessonId
        }
    }

    suspend fun setShowHindiExplanation(enabled: Boolean) {
        context.typeNovaDataStore.edit { prefs ->
            prefs[Keys.PYTHON_SHOW_HINDI] = enabled
        }
    }

    suspend fun addSolvedPythonChallengeId(challengeId: String): Boolean {
        var added = false
        context.typeNovaDataStore.edit { prefs ->
            val current = prefs[Keys.PYTHON_SOLVED_CHALLENGES] ?: emptySet()
            if (challengeId !in current) {
                prefs[Keys.PYTHON_SOLVED_CHALLENGES] = current + challengeId
                added = true
            }
        }
        return added
    }

    suspend fun addCompletedPythonProjectId(projectId: String): Boolean {
        var added = false
        context.typeNovaDataStore.edit { prefs ->
            val current = prefs[Keys.PYTHON_COMPLETED_PROJECTS] ?: emptySet()
            if (projectId !in current) {
                prefs[Keys.PYTHON_COMPLETED_PROJECTS] = current + projectId
                added = true
            }
        }
        return added
    }

    suspend fun restorePythonMeta(
        currentLessonId: String?,
        solvedChallenges: Set<String>,
        completedProjects: Set<String>
    ) {
        context.typeNovaDataStore.edit { prefs ->
            prefs[Keys.PYTHON_CURRENT_LESSON_ID] = currentLessonId ?: "py_01_print_comments"
            prefs[Keys.PYTHON_SOLVED_CHALLENGES] = solvedChallenges
            prefs[Keys.PYTHON_COMPLETED_PROJECTS] = completedProjects
        }
    }

    suspend fun resetAll() {
        context.typeNovaDataStore.edit { it.clear() }
    }
}
