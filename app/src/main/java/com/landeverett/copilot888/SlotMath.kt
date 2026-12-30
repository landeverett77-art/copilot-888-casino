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


/** Exact one-line reel model; each listed stop is assumed equally likely. */
data class ReelPayRule(
    val symbolsLeftToRight: List<String>,
    val totalReturnMultiplier: Double
)

data class ReelModelSummary(
    val stopCombinations: Long,
    val analysis: SlotAnalysis
)

sealed interface ReelModelResult {
    data class Calculated(val summary: ReelModelSummary) : ReelModelResult
    data class Incomplete(val reason: String) : ReelModelResult
}

object ReelStripMath {
    /**
     * Enumerates every stop combination for independent, uniformly selected reel stops.
     * This models one payline only; bonus rounds, wild substitutions, scatters,
     * reel weighting, and feature-state transitions must be modelled separately.
     */
    fun analyzeSinglePayline(
        reels: List<List<String>>,
        payRules: List<ReelPayRule>,
        stake: Double
    ): ReelModelResult {
        if (reels.size < 3) return ReelModelResult.Incomplete("Provide at least three reel strips.")
        if (reels.any { it.isEmpty() || it.any(String::isBlank) }) {
            return ReelModelResult.Incomplete("Every reel strip must contain valid symbols.")
        }
        if (payRules.any { it.symbolsLeftToRight.size != reels.size }) {
            return ReelModelResult.Incomplete("Every pay rule must specify one symbol for each reel.")
        }
        if (payRules.any { !it.totalReturnMultiplier.isFinite() || it.totalReturnMultiplier < 0.0 }) {
            return ReelModelResult.Incomplete("Pay rule multipliers must be zero or greater.")
        }
        if (payRules.map { it.symbolsLeftToRight }.distinct().size != payRules.size) {
            return ReelModelResult.Incomplete("Duplicate symbol combinations need to be resolved in the paytable.")
        }

        var combinations = 1L
        for (reel in reels) {
            if (combinations > 5_000_000L / reel.size) {
                return ReelModelResult.Incomplete("This reel model exceeds the five-million-stop-combination calculation limit.")
            }
            combinations *= reel.size.toLong()
        }
        val ruleMap = payRules.associate { it.symbolsLeftToRight to it.totalReturnMultiplier }
        val countsByMultiplier = mutableMapOf<Double, Long>()
        val current = MutableList(reels.size) { "" }

        fun visit(reelIndex: Int) {
            if (reelIndex == reels.size) {
                val multiplier = ruleMap[current.toList()] ?: 0.0
                countsByMultiplier[multiplier] = (countsByMultiplier[multiplier] ?: 0L) + 1L
                return
            }
            for (symbol in reels[reelIndex]) {
                current[reelIndex] = symbol
                visit(reelIndex + 1)
            }
        }
        visit(0)

        val outcomes = countsByMultiplier.map { (multiplier, count) ->
            SlotOutcome(
                label = "Return x$multiplier",
                probability = count.toDouble() / combinations.toDouble() * 100.0,
                totalReturnMultiplier = multiplier
            )
        }
        return when (val result = SlotMath.analyze(outcomes, stake)) {
            is SlotAnalysisResult.Calculated -> ReelModelResult.Calculated(
                ReelModelSummary(combinations, result.analysis)
            )
            is SlotAnalysisResult.Incomplete -> ReelModelResult.Incomplete(result.reason)
        }
    }
}
