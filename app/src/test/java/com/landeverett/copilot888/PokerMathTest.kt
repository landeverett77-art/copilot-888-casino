package com.landeverett.copilot888

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PokerMathTest {
    private fun cards(value: String) = requireNotNull(PokerMath.parseCards(value))

    @Test
    fun straightFlushBeatsFourOfAKind() {
        val straightFlush = PokerMath.evaluate(cards("9H TH JH QH KH AS 2C"))
        val quads = PokerMath.evaluate(cards("AC AD AH AS KD QH 2C"))
        assertNotNull(straightFlush)
        assertNotNull(quads)
        assertTrue(straightFlush!! > quads!!)
    }

    @Test
    fun wheelStraightIsRecognizedBelowSixHigh() {
        val wheel = PokerMath.evaluate(cards("AS 2D 3H 4C 5S"))
        val sixHigh = PokerMath.evaluate(cards("2S 3D 4H 5C 6S"))
        assertNotNull(wheel)
        assertTrue(sixHigh!! > wheel!!)
    }

    @Test
    fun rejectsDuplicateCardsAndInvalidCardText() {
        assertNull(PokerMath.parseCards("AS AS"))
        assertNull(PokerMath.parseCards("1Z"))
    }

    @Test
    fun equityIsReproducibleAndPercentagesSumToOneHundred() {
        val hero = cards("AS KH")
        val board = cards("QS JS 2H")
        val first = PokerMath.estimateEquity(hero, board, opponents = 1, trials = 500, seed = 1234)
        val second = PokerMath.estimateEquity(hero, board, opponents = 1, trials = 500, seed = 1234)
        assertNotNull(first)
        assertEquals(first, second)
        assertEquals(100.0, first!!.winPercent + first.tiePercent + first.lossPercent, 0.000001)
        assertTrue(first.potEquityPercent in 0.0..100.0)
    }
}
