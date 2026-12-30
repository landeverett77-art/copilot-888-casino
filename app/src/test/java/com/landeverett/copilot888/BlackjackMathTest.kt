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

    @Test
    fun actionAnalysisProvidesFiniteExpectedValues() {
        val hand = requireNotNull(BlackjackMath.parseRanks("10, 6"))
        val result = BlackjackMath.analyzeActions(hand, "10", decks = 6, hitsSoft17 = false)
        assertNotNull(result)
        assertTrue(result!!.bestAction in setOf("HIT", "STAND", "DOUBLE"))
        assertTrue(result.standEv in -1.0..1.0)
        assertTrue(result.hitEv in -1.0..1.0)
        assertNotNull(result.doubleEv)
    }

    @Test
    fun surrenderIsOptionalAndUsesHalfUnitLoss() {
        val hand = requireNotNull(BlackjackMath.parseRanks("10, 6"))
        val without = BlackjackMath.analyzeActions(hand, "6", allowSurrender = false)
        val with = BlackjackMath.analyzeActions(hand, "6", allowSurrender = true)
        assertNotNull(without)
        assertNotNull(with)
        assertNull(without!!.surrenderEv)
        assertEquals(-0.5, with!!.surrenderEv!!, 0.0)
    }

    @Test
    fun lateSurrenderAccountsForDealerBlackjackPeek() {
        val hand = requireNotNull(BlackjackMath.parseRanks("10, 6"))
        val result = BlackjackMath.analyzeActions(
            hand, "10", decks = 1, allowSurrender = true,
            dealerChecksForBlackjack = true
        )
        assertNotNull(result)
        // Four aces remain among 49 unseen cards; blackjack loses the full unit.
        assertEquals(-0.5 - 0.5 * (4.0 / 49.0), result!!.surrenderEv!!, 0.000001)
    }

    @Test
    fun earlySurrenderCanBeModelledWithoutDealerPeek() {
        val hand = requireNotNull(BlackjackMath.parseRanks("10, 6"))
        val result = BlackjackMath.analyzeActions(
            hand, "10", decks = 1, allowSurrender = true,
            dealerChecksForBlackjack = false
        )
        assertNotNull(result)
        assertEquals(-0.5, result!!.surrenderEv!!, 0.0)
    }

    @Test
    fun splitEligibilityPreservesExactTenValueRanks() {
        val exactRules = BlackjackSplitRules()
        val valueRules = BlackjackSplitRules(splitTenValueCards = true)
        assertTrue(BlackjackMath.isSplittablePair(listOf("K", "K"), exactRules))
        assertTrue(!BlackjackMath.isSplittablePair(listOf("K", "Q"), exactRules))
        assertTrue(BlackjackMath.isSplittablePair(listOf("K", "Q"), valueRules))
        assertTrue(BlackjackMath.isSplittablePair(listOf("10", "10"), exactRules))
    }

    @Test
    fun splitStandOnlyEvUsesBothHandsAndFiniteShoe() {
        val result = BlackjackMath.analyzeSplitStandOnly(
            listOf("8", "8"), "6", decks = 1
        )
        assertNotNull(result)
        assertTrue(result!!.expectedNetReturn in -2.0..2.0)
        assertEquals(
            result.handOneEv + result.handTwoEv,
            result.expectedNetReturn,
            0.000001
        )
        assertEquals("8", result.pairRank)
    }

    @Test
    fun splitStandOnlyTreatsIdenticalSplitHandsSymmetrically() {
        val result = BlackjackMath.analyzeSplitStandOnly(
            listOf("8", "8"), "6", decks = 1
        )
        assertNotNull(result)
        assertEquals(result!!.handOneEv, result.handTwoEv, 0.000001)
    }

    @Test
    fun splitStandOnlyRejectsNonPairsAndInvalidDeckCounts() {
        assertNull(BlackjackMath.analyzeSplitStandOnly(listOf("K", "Q"), "6", decks = 1))
        assertNull(BlackjackMath.analyzeSplitStandOnly(listOf("8", "8"), "6", decks = 0))
    }

    @Test
    fun splitStandOnlyHonoursAnyTenValuePairRule() {
        val exact = BlackjackMath.analyzeSplitStandOnly(listOf("K", "Q"), "6", decks = 1)
        val value = BlackjackMath.analyzeSplitStandOnly(
            listOf("K", "Q"), "6", decks = 1,
            rules = BlackjackSplitRules(splitTenValueCards = true)
        )
        assertNull(exact)
        assertNotNull(value)
        assertEquals("K", value!!.pairRank)
    }

    @Test
    fun splitEligibilityExplainsExactAndValuePairRules() {
        val exact = BlackjackMath.splitEligibility(listOf("K", "Q"))
        val value = BlackjackMath.splitEligibility(
            listOf("K", "Q"),
            BlackjackSplitRules(splitTenValueCards = true)
        )
        val invalid = BlackjackMath.splitEligibility(listOf("K", "X"))
        assertTrue(!exact.eligible)
        assertTrue(exact.explanation.contains("exact rank"))
        assertTrue(value.eligible)
        assertEquals("10-value", value.pairRank)
        assertTrue(!invalid.eligible)
        assertTrue(invalid.explanation.contains("invalid"))
    }

    @Test
    fun splitEligibilityRequiresExactlyTwoCards() {
        val result = BlackjackMath.splitEligibility(listOf("8", "8", "2"))
        assertTrue(!result.eligible)
        assertTrue(result.explanation.contains("two"))
    }

    @Test
    fun splitRulesRespectHandCapAndAceRestrictions() {
        val rules = BlackjackSplitRules(maxHands = 3, allowResplitAces = false)
        assertTrue(BlackjackMath.canResplit(listOf("8", "8"), 1, rules))
        assertTrue(BlackjackMath.canResplit(listOf("8", "8"), 2, rules))
        assertTrue(!BlackjackMath.canResplit(listOf("8", "8"), 3, rules))
        assertTrue(!BlackjackMath.canResplit(listOf("A", "A"), 1, rules, isSplitAceHand = true))
        assertTrue(BlackjackMath.canResplit(
            listOf("A", "A"), 1,
            rules.copy(allowResplitAces = true), isSplitAceHand = true
        ))
    }

    @Test
    fun splitAceDrawPermissionFollowsConfiguredRule() {
        val oneCardRules = BlackjackSplitRules(hitSplitAces = false)
        val hitRules = BlackjackSplitRules(hitSplitAces = true)
        assertTrue(!BlackjackMath.splitAceMayReceiveAnotherCard(true, oneCardRules))
        assertTrue(BlackjackMath.splitAceMayReceiveAnotherCard(true, hitRules))
        assertTrue(BlackjackMath.splitAceMayReceiveAnotherCard(false, oneCardRules))
    }

    @Test
    fun exactRankParserRetainsFaceCardIdentity() {
        assertEquals(listOf("K", "Q", "10", "A"), BlackjackMath.parseExactRanks("K Q T ACE"))
        assertNull(BlackjackMath.parseExactRanks("K X"))
    }

    @Test
    fun splitStandOnlyTreatsTenValueRanksEquivalentlyWhenRuleAllowsThem() {
        val rules = BlackjackSplitRules(splitTenValueCards = true)
        val sameRank = BlackjackMath.analyzeSplitStandOnly(
            listOf("K", "K"), "6", decks = 1, rules = rules
        )
        val mixedRanks = BlackjackMath.analyzeSplitStandOnly(
            listOf("K", "Q"), "6", decks = 1, rules = rules
        )
        assertNotNull(sameRank)
        assertNotNull(mixedRanks)
        assertEquals(sameRank!!.expectedNetReturn, mixedRanks!!.expectedNetReturn, 0.000001)
        assertEquals(sameRank.handOneEv, mixedRanks.handOneEv, 0.000001)
        assertEquals(sameRank.handTwoEv, mixedRanks.handTwoEv, 0.000001)
    }
}
