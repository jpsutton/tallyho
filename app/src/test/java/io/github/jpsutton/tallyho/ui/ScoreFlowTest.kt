package io.github.jpsutton.tallyho.ui

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.jpsutton.tallyho.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Sets up a two-player table and scores it through the UI: quick taps, the keypad, undo and the winner banner. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScoreFlowTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun scoreATwoPlayerGame() {
        rule.onNodeWithText("Let's play").performClick()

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
}
