package io.github.jpsutton.tallyho.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchTest {
    private fun table(n: Int, target: Int? = null, lowWins: Boolean = false) =
        Match((0 until n).map { Player("P$it", it) }, target = target, lowWins = lowWins)

    @Test
    fun totalsSumEachPlayersEntries() {
        val m = table(3).add(0, 5).add(1, 3).add(0, -2).add(2, 10)
        assertEquals(listOf(3, 3, 10), m.totals)
    }

    @Test
    fun zeroPointsAddNothing() {
        assertEquals(emptyList<Entry>(), table(2).add(0, 0).entries)
    }

    @Test
    fun mergeJoinsTheLastEntryOfTheSamePlayer() {
        val m = table(2).add(0, 1).add(0, 1, merge = true).add(0, 1, merge = true)
        assertEquals(listOf(Entry(0, 3)), m.entries)
    }

    @Test
    fun mergeStartsANewEntryForAnotherPlayer() {
        val m = table(2).add(0, 1).add(1, 1, merge = true)
        assertEquals(listOf(Entry(0, 1), Entry(1, 1)), m.entries)
    }

    @Test
    fun mergeToZeroDropsTheEntry() {
        val m = table(2).add(1, 4).add(0, 1).add(0, -1, merge = true)
        assertEquals(listOf(Entry(1, 4)), m.entries)
    }

    @Test
    fun undoAndRemove() {
        val m = table(2).add(0, 1).add(1, 2).add(0, 3)
        assertEquals(listOf(1, 2), m.undo().totals)
        assertEquals(listOf(4, 0), m.remove(1).totals)
        assertEquals(table(2), table(2).undo())
    }

    @Test
    fun placesShareTiesAndSkip() {
        val m = table(4).add(0, 5).add(1, 9).add(2, 5)
        assertEquals(listOf(2, 1, 2, 4), m.places)
    }

    @Test
    fun lowWinsRanksTheLowestFirst() {
        val m = table(3, lowWins = true).add(0, 5).add(1, 9).add(2, 2)
        assertEquals(listOf(2, 3, 1), m.places)
    }

    @Test
    fun noTargetNeverEnds() {
        val m = table(2).add(0, 1_000_000)
        assertFalse(m.isOver)
        assertEquals(emptyList<Int>(), m.winners)
    }

    @Test
    fun highScoreWinsAtTheTarget() {
        val m = table(3, target = 10).add(0, 9).add(1, 4)
        assertFalse(m.isOver)
        val over = m.add(1, 7)
        assertTrue(over.isOver)
        assertEquals(listOf(1), over.winners)
    }

    @Test
    fun lowWinsEndsAtTheTargetWithTheLowestWinning() {
        val m = table(3, target = 100, lowWins = true).add(0, 40).add(1, 60).add(2, 100)
        assertTrue(m.isOver)
        assertEquals(listOf(0), m.winners)
    }

    @Test
    fun tiedLeadersBothWin() {
        val m = table(3, target = 10).add(0, 12).add(1, 12).add(2, 3)
        assertEquals(listOf(0, 1), m.winners)
    }

    @Test
    fun rematchKeepsTheTable() {
        val m = table(3, target = 50, lowWins = true).add(0, 20)
        val r = m.rematch()
        assertEquals(m.players, r.players)
        assertEquals(50, r.target)
        assertTrue(r.lowWins)
        assertEquals(listOf(0, 0, 0), r.totals)
    }

    @Test(expected = IllegalArgumentException::class)
    fun oneIsNotATable() {
        table(1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun tooManyPlayers() {
        table(Match.MAX_PLAYERS + 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun entryForAMissingPlayer() {
        table(2).add(2, 1)
    }
}
