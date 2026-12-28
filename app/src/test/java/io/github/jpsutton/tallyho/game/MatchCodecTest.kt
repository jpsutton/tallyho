package io.github.jpsutton.tallyho.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MatchCodecTest {
    @Test
    fun roundTrip() {
        val m = Match(
            listOf(Player("Ana", 0), Player("Bo", 3), Player("Cy", 7)),
            rounds = listOf(listOf(5, -3, 120), listOf(0, 0, 0), listOf(-999_999, 999_999, 1)),
            current = listOf(0, 2, -1),
            target = 500,
            roundLimit = 7,
            lowWins = false,
        )
        assertEquals(m, MatchCodec.decode(MatchCodec.encode(m)))
    }

    @Test
    fun roundTripWithoutTargetLimitOrRounds() {
        val m = Match(listOf(Player("A", 1), Player("B", 2)), lowWins = true)
        assertEquals(m, MatchCodec.decode(MatchCodec.encode(m)))
    }

    @Test
    fun namesMayHoldSeparatorsAndAnyText() {
        val m = Match(listOf(Player("a|b,c:d%e;f", 0), Player("Zoë 🎲 ", 1), Player("", 2)))
        assertEquals(m, MatchCodec.decode(MatchCodec.encode(m)))
    }

    @Test
    fun version1PointsGoIntoTheRoundInProgress() {
        val m = MatchCodec.decode("1|500|1|Ana:0,Bo:1|0:5,1:3,0:-2")
        assertEquals(
            Match(listOf(Player("Ana", 0), Player("Bo", 1)), current = listOf(3, 3), target = 500, lowWins = true),
            m,
        )
        assertEquals(Match(listOf(Player("A", 0), Player("B", 1))), MatchCodec.decode("1||0|A:0,B:1|"))
    }

    @Test
    fun invalidTextDecodesToNull() {
        listOf(
            "",
            "garbage",
            "3||||A:0,B:1||0,0",
            "2|||0|A:0|||0",
            "2|||2|A:0,B:1||0,0",
            "2|x||0|A:0,B:1||0,0",
            "2|0||0|A:0,B:1||0,0",
            "2||0|0|A:0,B:1||0,0",
            "2|||0|A:0,B:1|1,2,3|0,0",
            "2|||0|A:0,B:1||0",
            "2|||0|A,B:1||0,0",
            "2|||0|A:0,B:1||0,0|extra",
            "1||0|A:0,B:1|5:1",
        ).forEach { assertNull(it, MatchCodec.decode(it)) }
    }
}
