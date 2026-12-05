package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.GraphicsQuality
import com.example.data.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app launches in landscape with Uzbek main menu and navigates through screens`() {
        composeTestRule.waitForIdle()

        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
            composeTestRule.activity.requestedOrientation
        )

        composeTestRule.onNodeWithText("QALQON STRIKE").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_play_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("match_setup_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("JANGNI SOZLASH (5v5)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("map_card_INDUSTRIAL_PLANT").performClick()
        composeTestRule.onNodeWithTag("setup_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("SOZLAMALAR").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quality_LOW").performClick()
        composeTestRule.onNodeWithTag("settings_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tutorial_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("O'YIN QO'LLANMASI").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tutorial_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("stats_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("ASKAR STATISTIKASI").assertIsDisplayed()
    }

    @Test
    fun `settings repository persists settings and stats locally`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = SettingsRepository(context)
        val initial = repo.settingsFlow.first()
        repo.updateSettings(initial.copy(graphicsQuality = GraphicsQuality.HIGH, touchSensitivity = 1.6f))
        val updated = repo.settingsFlow.first()
        assertEquals(GraphicsQuality.HIGH, updated.graphicsQuality)
        assertEquals(1.6f, updated.touchSensitivity, 0.01f)

        repo.recordMatchResult(won = true, kills = 14, deaths = 5, headshots = 6, planted = 2, defused = 1)
        val stats = repo.statsFlow.first()
        assertEquals(1, stats.matchesPlayed)
        assertEquals(1, stats.matchesWon)
        assertEquals(14, stats.totalKills)
    }
}
