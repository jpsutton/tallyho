package io.github.jpsutton.tallyho.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class PointsTextTest {
    @Test
    fun keepsDigitsAndALeadingMinus() {
        assertEquals("125", pointsText("125"))
        assertEquals("-40", pointsText("-40"))
        assertEquals("-40", pointsText("−40"))
        assertEquals("15", pointsText("1,5"))
        assertEquals("7", pointsText("007"))
        assertEquals("-", pointsText("-"))
        assertEquals("-10", pointsText("10-"))
        assertEquals("", pointsText("abc"))
        assertEquals("999999", pointsText("99999999"))
    }

    @Test
    fun blankAndLoneMinusAreZero() {
        assertEquals(0, pointsOf(""))
        assertEquals(0, pointsOf("-"))
        assertEquals(-40, pointsOf("-40"))
        assertEquals(125, pointsOf("125"))
    }

    @Test
    fun signedUsesARealMinus() {
        assertEquals("+5", signed(5))
        assertEquals("−3", signed(-3))
        assertEquals("0", signed(0))
        assertEquals("−2147483648", signed(Int.MIN_VALUE))
    }
}
