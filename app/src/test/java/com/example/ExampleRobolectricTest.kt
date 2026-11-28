package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches TypeNova`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("TypeNova", appName)
    }

    @Test
    fun `all 10 screens navigate and core interactive controls work`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_screen").assertIsDisplayed()

        // Speed Test: switch duration, type via virtual keys, pause & restart
        composeRule.onNodeWithTag("bottom_nav_speed_test").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("speed_test_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("speed_dur_15").performClick()
        composeRule.onNodeWithTag("vk_shift").performClick()
        composeRule.onNodeWithTag("vk_key_T").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("speed_pause_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("speed_restart_btn").performClick()

        // Word Test: verify active word visible, switch category, type a letter, pause & restart
        composeRule.onNodeWithTag("bottom_nav_word_test").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("word_test_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("word_active_display", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("word_cat_medium").performScrollTo().performClick()
        composeRule.onNodeWithTag("vk_key_a").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("word_pause_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("word_restart_btn").performClick()

        // Arcade: launch Type Attack, pause, resume, exit to hub
        composeRule.onNodeWithTag("bottom_nav_game").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("arcade_hub_screen").assertIsDisplayed()
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("launch_type_attack").performClick()
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onNodeWithTag("arcade_gameplay_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("arcade_pause_btn").performClick()
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onNodeWithTag("arcade_pause_card").assertIsDisplayed()
        composeRule.onNodeWithTag("arcade_resume_btn").performClick()
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onNodeWithTag("arcade_pause_btn").performClick()
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onNodeWithTag("arcade_exit_btn").performClick()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("arcade_hub_screen").assertIsDisplayed()

        // Learn: verify screen, virtual key typing, and restart control
        composeRule.onNodeWithTag("bottom_nav_learn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learn_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("learn_drill_text", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("vk_key_a").performClick()
        composeRule.onNodeWithTag("learn_header_restart_btn").performClick()

        // Code Typing: open via drawer, verify code keys (Tab/Enter) and restart
        composeRule.onNodeWithTag("open_drawer_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_drawer_code_typing").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("code_typing_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("code_snippet_display", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("vk_key_0").performClick()
        composeRule.onNodeWithTag("vk_key_|").performClick()
        composeRule.onNodeWithTag("vk_tab").performClick()
        composeRule.onNodeWithTag("vk_enter").performClick()
        composeRule.onNodeWithTag("code_restart_btn").performClick()

        // PYTHON ACADEMY: open via drawer, verify dashboard, lesson studio, projects, and sandbox runner
        composeRule.onNodeWithTag("open_drawer_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_drawer_python_academy").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("python_academy_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("py_continue_recommended_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("py_lesson_detail_view").assertIsDisplayed()
        composeRule.onNodeWithTag("py_lesson_tab_type").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("py_typing_code_display", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("py_lesson_tab_quiz").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("py_quiz_tab_content").assertIsDisplayed()
        composeRule.onNodeWithTag("py_lesson_tab_challenge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("py_challenge_tab_content").assertIsDisplayed()
        composeRule.onNodeWithTag("py_section_projects").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("py_projects_list").assertIsDisplayed()
        composeRule.onNodeWithTag("py_section_runner").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("py_runner_view").assertIsDisplayed()

        // Certificates
        composeRule.onNodeWithTag("open_drawer_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_drawer_certificates").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("certificates_screen").assertIsDisplayed()

        // Leaderboard (explicit DEMO DATA notice)
        composeRule.onNodeWithTag("open_drawer_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_drawer_leaderboard").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("leaderboard_screen").assertIsDisplayed()
        composeRule.onNodeWithText("DEMO DATA (Offline Mode)").assertIsDisplayed()

        // Profile: update username and save locally
        composeRule.onNodeWithTag("topbar_profile_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_username_input").performTextReplacement("NovaPilot")
        composeRule.onNodeWithTag("profile_save_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("NovaPilot • Level 1").assertIsDisplayed()

        // Settings: toggle theme and sound switch
        composeRule.onNodeWithTag("topbar_settings_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_light").performClick()
        composeRule.onNodeWithTag("theme_dark").performClick()
        composeRule.onNodeWithTag("setting_sound_switch").performClick()
    }
}
