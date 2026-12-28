package io.github.jpsutton.tallyho.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MatchCodecTest {
    @Test
    fun roundTrip() {
        val m = Match(
            listOf(Player("Ana", 0), Player("Bo", 3), Player("Cy", 7)),
            listOf(Entry(0, 5), Entry(2, -3), Entry(1, 120)),
            target = 500,
            lowWins = false,
        )
        assertEquals(m, MatchCodec.decode(MatchCodec.encode(m)))
    }

    @Test
    fun roundTripWithoutTargetOrEntries() {
        val m = Match(listOf(Player("A", 1), Player("B", 2)), lowWins = true)
        assertEquals(m, MatchCodec.decode(MatchCodec.encode(m)))
    }

    @Test
    fun namesMayHoldSeparatorsAndAnyText() {
        val m = Match(listOf(Player("a|b,c:d%e", 0), Player("Zoë 🎲 ", 1), Player("", 2)))
        assertEquals(m, MatchCodec.decode(MatchCodec.encode(m)))
    }

    @Test
    fun invalidTextDecodesToNull() {
        listOf(
            "",
            "garbage",
            "2||0|A:0,B:1|",
            "1||0|A:0|",
            "1||2|A:0,B:1|",
            "1|x|0|A:0,B:1|",
            "1|0|0|A:0,B:1|",
            "1||0|A:0,B:1|5:1",
            "1||0|A:0,B:1|0",
            "1||0|A,B:1|",
        ).forEach { assertNull(it, MatchCodec.decode(it)) }
    }
}
