package com.landeverett.copilot888

/** Slot RTP math requires a complete probability distribution for all outcomes. */
data class SlotOutcome(
    val label: String,
    val probability: Double?,
    /** Total credits returned per unit wager, including the original stake. */
    val totalReturnMultiplier: Double
)

data class SlotAnalysis(
    val theoreticalRtpPercent: Double,
    val anyReturnHitFrequencyPercent: Double,
    val profitHitFrequencyPercent: Double,
    val expectedNetPerSpin: Double
)

sealed interface SlotAnalysisResult {
    data class Calculated(val analysis: SlotAnalysis) : SlotAnalysisResult
    data class Incomplete(val reason: String) : SlotAnalysisResult
}

object SlotMath {
    fun analyze(outcomes: List<SlotOutcome>, stake: Double): SlotAnalysisResult {
        if (!stake.isFinite() || stake <= 0.0) return SlotAnalysisResult.Incomplete("Enter a stake greater than zero.")
        if (outcomes.isEmpty()) return SlotAnalysisResult.Incomplete("Add at least one paytable outcome.")
        if (outcomes.any { !it.totalReturnMultiplier.isFinite() || it.totalReturnMultiplier < 0.0 }) {
            return SlotAnalysisResult.Incomplete("Payout multipliers must be zero or greater.")
        }
        if (outcomes.any { it.probability == null }) {
            return SlotAnalysisResult.Incomplete("The paytable is present, but one or more outcome probabilities are unknown. RTP and hit frequency cannot be derived from payouts alone.")
        }
        val probabilities = outcomes.map { it.probability!! }
        if (probabilities.any { !it.isFinite() || it < 0.0 || it > 100.0 }) {
            return SlotAnalysisResult.Incomplete("Each outcome probability must be between 0% and 100%.")
        }
        val probabilityTotal = probabilities.sum()
        if (kotlin.math.abs(probabilityTotal - 100.0) > 0.01) {
            return SlotAnalysisResult.Incomplete("Outcome probabilities must cover every possible result and total 100%. Current total: " + String.format(java.util.Locale.CANADA, "%.2f", probabilityTotal) + "%.")
        }
        val rtp = outcomes.sumOf { (it.probability!! / 100.0) * it.totalReturnMultiplier } * 100.0
        val anyReturn = outcomes.filter { it.totalReturnMultiplier > 0.0 }.sumOf { it.probability!! }
        val profitHit = outcomes.filter { it.totalReturnMultiplier > 1.0 }.sumOf { it.probability!! }
        return SlotAnalysisResult.Calculated(
            SlotAnalysis(rtp, anyReturn, profitHit, stake * (rtp / 100.0 - 1.0))
        )
    }
}
