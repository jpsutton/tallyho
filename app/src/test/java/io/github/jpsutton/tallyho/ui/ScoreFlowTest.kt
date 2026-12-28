package io.github.jpsutton.tallyho.ui

import android.content.Context
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import io.github.jpsutton.tallyho.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Sets up two-player tables and scores them through the UI: quick taps, the keypad, whole rounds, the sheet, undo. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScoreFlowTest {
    /** A fresh start: no saved match or table from an earlier test, cleared around each test. */
    @get:Rule(order = 0)
    val clean = object : ExternalResource() {
        override fun before() = clear()

        // Again after the activity is gone: its last writes are applied in the background.
        override fun after() = clear()

        private fun clear() {
            ApplicationProvider.getApplicationContext<Context>()
                .getSharedPreferences("tallyho", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    /** Tap "Let's play", at the end of the setup list. */
    private fun start() {
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Let's play"))
        rule.onNodeWithText("Let's play").performClick()
    }

    @Test
    fun scoreATwoPlayerGame() {
        start()

        repeat(3) { rule.onNodeWithContentDescription("Plus one for Player 1").performClick() }
        rule.onNodeWithContentDescription("Minus one for Player 1").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("total-Player 1", useUnmergedTree = true).assertTextEquals("2")

        rule.onNodeWithContentDescription("Player 2: 0. Tap to enter points.").performClick()
        rule.onNodeWithText("1").performClick()
        rule.onNodeWithText("5").performClick()
        rule.onNodeWithTag("keypad-amount").assertTextEquals("15")
        rule.onNodeWithText("+ Add").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("total-Player 2", useUnmergedTree = true).assertTextEquals("15")

        rule.onNodeWithText("Undo").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("total-Player 2", useUnmergedTree = true).assertTextEquals("0")
    }

    @Test
    fun scoreShanghaiRummyRounds() {
        rule.onNodeWithText("Shanghai rummy").performClick()
        start()
        rule.onNodeWithText("Round 1 of 7 · lowest wins").assertExists()

        rule.onNodeWithText("Score round 1").performClick()
        rule.onNodeWithTag("round-points-0").performTextInput("125")
        rule.onNodeWithContentDescription("Change sign for Player 2").performClick()
        rule.onNodeWithTag("round-points-1").performTextInput("10")
        rule.onNodeWithTag("round-after-1", useUnmergedTree = true).assertTextEquals("→ -10")
        rule.onNodeWithText("Finish round").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("total-Player 1", useUnmergedTree = true).assertTextEquals("125")
        rule.onNodeWithTag("total-Player 2", useUnmergedTree = true).assertTextEquals("-10")
        rule.onNodeWithText("Round 2 of 7 · lowest wins").assertExists()

        // Fix round 1 on the score sheet.
        rule.onNodeWithText("Sheet").performClick()
        rule.onNodeWithTag("sheet-round-0").performClick()
        rule.onNodeWithTag("round-points-0").performTextClearance()
        rule.onNodeWithTag("round-points-0").performTextInput("30")
        rule.onNodeWithText("Save").performClick()
        rule.onNodeWithText("Done").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("total-Player 1", useUnmergedTree = true).assertTextEquals("30")

        rule.onNodeWithText("Undo").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("total-Player 1", useUnmergedTree = true).assertTextEquals("125")
    }
}
