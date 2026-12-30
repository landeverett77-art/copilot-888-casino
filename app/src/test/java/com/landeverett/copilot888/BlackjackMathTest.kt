package com.landeverett.copilot888

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BlackjackMathTest {
    @Test
    fun dealerDistributionSumsToOneHundredPercent() {
        val player = requireNotNull(BlackjackMath.parseRanks("A, 7"))
        val result = BlackjackMath.dealerDistribution(player, "6", decks = 6, hitsSoft17 = false)
        assertNotNull(result)
        assertEquals(100.0, result!!.totalProbability, 0.000001)
        assertTrue(result.bust in 0.0..100.0)
    }

    @Test
    fun hitSoftSeventeenChangesDealerDistribution() {
        val player = requireNotNull(BlackjackMath.parseRanks("10, 8"))
        val stand = BlackjackMath.dealerDistribution(player, "A", decks = 6, hitsSoft17 = false)
        val hit = BlackjackMath.dealerDistribution(player, "A", decks = 6, hitsSoft17 = true)
        assertNotNull(stand)
        assertNotNull(hit)
        assertTrue(kotlin.math.abs(stand!!.bust - hit!!.bust) > 0.000001)
    }

    @Test
    fun rankParserSupportsFaceCardsAndRejectsInvalidValues() {
        assertEquals(listOf("10", "10", "A", "7"), BlackjackMath.parseRanks("K Q A 7"))
        assertNull(BlackjackMath.parseRanks("X 4"))
    }

    @Test
    fun rejectsImpossibleShoeComposition() {
        val tooManyAces = requireNotNull(BlackjackMath.parseRanks("A A A A A A"))
        assertNull(BlackjackMath.dealerDistribution(tooManyAces, "A", decks = 1))
    }
\n    @Test\n    fun actionAnalysisProvidesFiniteExpectedValues() {\n        val hand = requireNotNull(BlackjackMath.parseRanks("10, 6"))\n        val result = BlackjackMath.analyzeActions(hand, "10", decks = 6, hitsSoft17 = false)\n        assertNotNull(result)\n        assertTrue(result!!.bestAction in setOf("HIT", "STAND", "DOUBLE"))\n        assertTrue(result.standEv in -1.0..1.0)\n        assertTrue(result.hitEv in -1.0..1.0)\n        assertNotNull(result.doubleEv)\n    }\n\n    @Test\n    fun surrenderIsOptionalAndUsesHalfUnitLoss() {\n        val hand = requireNotNull(BlackjackMath.parseRanks("10, 6"))\n        val without = BlackjackMath.analyzeActions(hand, "10", allowSurrender = false)\n        val with = BlackjackMath.analyzeActions(hand, "10", allowSurrender = true)\n        assertNotNull(without)\n        assertNotNull(with)\n        assertNull(without!!.surrenderEv)\n        assertEquals(-0.5, with!!.surrenderEv!!, 0.0)\n    }\n}
