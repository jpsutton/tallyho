package io.github.jpsutton.tallyho.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * The "Chalkboard" palette: a dark slate board, chalk-white text and one bright chalk colour per player. The board
 * is the same in light and dark system themes.
 */
object Board {
    /** The board: screen background. */
    val Slate = Color(0xFF1B2430)

    /** Raised panels: player cards, dialogs. */
    val Panel = Color(0xFF243142)

    /** Buttons on a panel. */
    val Raised = Color(0xFF314257)

    val Chalk = Color(0xFFF2F0E9)

    /** Labels and secondary text; 7:1 on [Slate]. */
    val Muted = Color(0xFFA7B4C4)

    /** The lead, the winner and the main buttons. */
    val Gold = Color(0xFFFFC94D)
    val GoldInk = Color(0xFF2A1E00)

    val Line = Color(0x1AFFFFFF)

    /** One colour per player, picked in order and tapped through on the setup screen. */
    val Players = listOf(
        Color(0xFFFF7A6B), // coral
        Color(0xFF6BD4FF), // sky
        Color(0xFFB6E36B), // lime
        Color(0xFFD79BFF), // violet
        Color(0xFFFFB35C), // orange
        Color(0xFF5FE3C0), // mint
        Color(0xFFFF8FC7), // pink
        Color(0xFFE8D9A8), // sand
    )

    fun player(color: Int): Color = Players[Math.floorMod(color, Players.size)]
}

private val Scheme = darkColorScheme(
    primary = Board.Gold,
    onPrimary = Board.GoldInk,
    secondary = Board.Raised,
    onSecondary = Board.Chalk,
    secondaryContainer = Board.Raised,
    onSecondaryContainer = Board.Chalk,
    background = Board.Slate,
    onBackground = Board.Chalk,
    surface = Board.Slate,
    onSurface = Board.Chalk,
    onSurfaceVariant = Board.Muted,
    surfaceContainer = Board.Panel,
    surfaceContainerLow = Board.Panel,
    surfaceContainerHigh = Board.Panel,
    surfaceContainerHighest = Board.Panel,
    outline = Board.Muted,
    outlineVariant = Board.Line,
)

@Composable
fun TallyhoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
