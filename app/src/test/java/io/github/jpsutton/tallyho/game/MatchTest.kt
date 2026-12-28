package io.github.jpsutton.tallyho.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchTest {
    private fun table(n: Int, target: Int? = null, roundLimit: Int? = null, lowWins: Boolean = false) =
        Match((0 until n).map { Player("P$it", it) }, target = target, roundLimit = roundLimit, lowWins = lowWins)

    @Test
    fun totalsSumRoundsAndTheRoundInProgress() {
        val m = table(3).finishRound(listOf(5, 3, 10)).finishRound(listOf(-2, 0, 40)).add(0, 1).add(0, 1)
        assertEquals(listOf(5, 3, 50), m.totals)
        assertEquals(3, m.roundNumber)
        assertTrue(m.currentStarted)
    }

    @Test
    fun aRoundTakesAnyPoints() {
        val m = table(2).finishRound(listOf(-125, 999_999))
        assertEquals(listOf(-125, 999_999), m.totals)
    }

    @Test
    fun finishingTheRoundInProgressKeepsItsPoints() {
        val m = table(2).add(1, 7).add(0, -2).finishRound()
        assertEquals(listOf(listOf(-2, 7)), m.rounds)
        assertEquals(listOf(0, 0), m.current)
        assertFalse(m.currentStarted)
        assertEquals(2, m.roundNumber)
    }

    @Test
    fun finishingWithPointsReplacesTheRoundInProgress() {
        val m = table(2).add(0, 3).finishRound(listOf(10, 20))
        assertEquals(listOf(10, 20), m.totals)
    }

    @Test
    fun editAndRemoveRounds() {
        val m = table(2).finishRound(listOf(1, 2)).finishRound(listOf(3, 4)).finishRound(listOf(5, 6))
        assertEquals(listOf(9, 30), m.editRound(1, listOf(3, 22)).totals)
        val removed = m.removeRound(0)
        assertEquals(listOf(listOf(3, 4), listOf(5, 6)), removed.rounds)
        assertEquals(3, removed.roundNumber)
    }

    @Test
    fun placesShareTiesAndSkip() {
        val m = table(4).finishRound(listOf(5, 9, 5, 0))
        assertEquals(listOf(2, 1, 2, 4), m.places)
    }

    @Test
    fun lowWinsRanksTheLowestFirst() {
        val m = table(3, lowWins = true).finishRound(listOf(5, 9, 2))
        assertEquals(listOf(2, 3, 1), m.places)
    }

    @Test
    fun noTargetOrLimitNeverEnds() {
        var m = table(2)
        repeat(50) { m = m.finishRound(listOf(1_000, 0)) }
        assertFalse(m.isOver)
        assertEquals(emptyList<Int>(), m.winners)
    }

    @Test
    fun highScoreWinsAtTheTarget() {
        val m = table(3, target = 10).finishRound(listOf(9, 4, 0))
        assertFalse(m.isOver)
        val over = m.add(1, 7)
        assertTrue(over.isOver)
        assertEquals(listOf(1), over.winners)
    }

    @Test
    fun shanghaiRummyEndsAfterSevenRoundsWithTheLowestWinning() {
        var m = table(4, roundLimit = 7, lowWins = true)
        repeat(6) { m = m.finishRound(listOf(0, 25, 60, 15)) }
        assertFalse(m.isOver)
        m = m.add(3, 5)
        assertFalse("a round in progress does not count", m.isOver)
        m = m.finishRound(listOf(80, 0, 35, 10))
        assertTrue(m.isOver)
        assertEquals(listOf(80, 150, 395, 100), m.totals)
        assertEquals(listOf(0), m.winners)
    }

    @Test
    fun lowWinsEndsAtTheTargetWithTheLowestWinning() {
        val m = table(3, target = 100, lowWins = true).finishRound(listOf(40, 60, 100))
        assertTrue(m.isOver)
        assertEquals(listOf(0), m.winners)
    }

    @Test
    fun tiedLeadersBothWin() {
        val m = table(3, target = 10).finishRound(listOf(12, 12, 3))
        assertEquals(listOf(0, 1), m.winners)
    }

    @Test
    fun rematchKeepsTheTable() {
        val m = table(3, target = 50, roundLimit = 7, lowWins = true).finishRound(listOf(20, 0, 5)).add(1, 3)
        val r = m.rematch()
        assertEquals(m.players, r.players)
        assertEquals(50, r.target)
        assertEquals(7, r.roundLimit)
        assertTrue(r.lowWins)
        assertEquals(listOf(0, 0, 0), r.totals)
        assertEquals(1, r.roundNumber)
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
    fun aRoundNeedsEveryPlayer() {
        table(3).finishRound(listOf(1, 2))
    }

    @Test(expected = IllegalArgumentException::class)
    fun pointsForAMissingPlayer() {
        table(2).add(2, 1)
    }
}
