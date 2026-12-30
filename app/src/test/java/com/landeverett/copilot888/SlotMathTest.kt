package com.landeverett.copilot888

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotMathTest {
    @Test
    fun calculatesRtpAndHitFrequenciesFromCompleteOutcomeModel() {
        val result = SlotMath.analyze(
            listOf(
                SlotOutcome("Lose", 80.0, 0.0),
                SlotOutcome("Small", 15.0, 1.0),
                SlotOutcome("Large", 5.0, 10.0)
            ),
            stake = 2.0
        )
        assertTrue(result is SlotAnalysisResult.Calculated)
        val analysis = (result as SlotAnalysisResult.Calculated).analysis
        assertEquals(65.0, analysis.theoreticalRtpPercent, 0.000001)
        assertEquals(20.0, analysis.anyReturnHitFrequencyPercent, 0.000001)
        assertEquals(5.0, analysis.profitHitFrequencyPercent, 0.000001)
        assertEquals(-0.70, analysis.expectedNetPerSpin, 0.000001)
    }

    @Test
    fun refusesToInventRtpWhenOnlyPaytableIsKnown() {
        val result = SlotMath.analyze(
            listOf(SlotOutcome("Jackpot", null, 100.0)),
            stake = 1.0
        )
        assertTrue(result is SlotAnalysisResult.Incomplete)
    }

    @Test
    fun enumeratesAllUniformReelStopCombinationsExactly() {
        val result = ReelStripMath.analyzeSinglePayline(
            reels = listOf(
                listOf("A", "B"),
                listOf("A", "B"),
                listOf("A", "B")
            ),
            payRules = listOf(
                ReelPayRule(listOf("A", "A", "A"), 5.0),
                ReelPayRule(listOf("B", "B", "B"), 2.0)
            ),
            stake = 1.0
        )
        assertTrue(result is ReelModelResult.Calculated)
        val summary = (result as ReelModelResult.Calculated).summary
        assertEquals(8L, summary.stopCombinations)
        assertEquals(87.5, summary.analysis.theoreticalRtpPercent, 0.000001)
        assertEquals(25.0, summary.analysis.anyReturnHitFrequencyPercent, 0.000001)
        assertEquals(25.0, summary.analysis.profitHitFrequencyPercent, 0.000001)
    }

    @Test
    fun rejectsIncompleteProbabilityDistribution() {
        val result = SlotMath.analyze(
            listOf(
                SlotOutcome("Lose", 70.0, 0.0),
                SlotOutcome("Win", 20.0, 2.0)
            ),
            stake = 1.0
        )
        assertTrue(result is SlotAnalysisResult.Incomplete)
    }
}
