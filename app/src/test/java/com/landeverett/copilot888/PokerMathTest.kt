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

    @Test
    fun parsesWeightedExactOpponentCombos() {
        val range = PokerMath.parseOpponentRange("AS QD; KC KH@2")
        assertNotNull(range)
        assertEquals(2, range!!.size)
        assertEquals(1.0, range[0].weight, 0.0)
        assertEquals(2.0, range[1].weight, 0.0)
        assertNull(PokerMath.parseOpponentRange("AS QD; AS QD"))
        assertNull(PokerMath.parseOpponentRange("AS QD@0"))
        assertNull(PokerMath.parseOpponentRange("AKs"))
    }

    @Test
    fun weightedRangeEquityIsReproducible() {
        val hero = cards("AS KH")
        val board = cards("QS JS 2H")
        val range = requireNotNull(PokerMath.parseOpponentRange("AC AD; KC KD@2; 9C 9D"))
        val first = PokerMath.estimateEquity(hero, board, 1, 800, 77, range)
        val second = PokerMath.estimateEquity(hero, board, 1, 800, 77, range)
        assertNotNull(first)
        assertEquals(first, second)
        assertTrue(first!!.rangeAware)
        assertTrue(first.potEquityPercent in 0.0..100.0)
        assertEquals(100.0, first.winPercent + first.tiePercent + first.lossPercent, 0.000001)
    }

    @Test
    fun rejectsRangesContainingKnownCardsAndImpossibleMultiwayRanges() {
        val hero = cards("AS KH")
        val board = cards("QS JS 2H")
        val known = requireNotNull(PokerMath.parseOpponentRange("AS QD"))
        assertNull(PokerMath.estimateEquity(hero, board, 1, 100, 1, known))
        val impossible = requireNotNull(PokerMath.parseOpponentRange("AC AD"))
        assertNull(PokerMath.estimateEquity(hero, board, 2, 100, 1, impossible))
    }
}
