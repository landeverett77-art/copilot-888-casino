package com.landeverett.copilot888

data class TwoWayMarket(
    val sideAImpliedPercent: Double,
    val sideBImpliedPercent: Double,
    val overroundPercent: Double,
    val sideAFairPercent: Double,
    val sideBFairPercent: Double,
    val sideAFairDecimalOdds: Double,
    val sideBFairDecimalOdds: Double
)

object SportsOddsMath {
    fun analyzeTwoWay(sideADecimal: Double, sideBDecimal: Double): TwoWayMarket? {
        if (!sideADecimal.isFinite() || !sideBDecimal.isFinite() ||
            sideADecimal <= 1.0 || sideBDecimal <= 1.0) return null
        val a = 1.0 / sideADecimal
        val b = 1.0 / sideBDecimal
        val total = a + b
        if (total <= 0.0) return null
        val fairA = a / total
        val fairB = b / total
        return TwoWayMarket(
            sideAImpliedPercent = a * 100.0,
            sideBImpliedPercent = b * 100.0,
            overroundPercent = (total - 1.0) * 100.0,
            sideAFairPercent = fairA * 100.0,
            sideBFairPercent = fairB * 100.0,
            sideAFairDecimalOdds = 1.0 / fairA,
            sideBFairDecimalOdds = 1.0 / fairB
        )
    }

    fun expectedValuePerUnit(decimalOdds: Double, estimatedProbabilityPercent: Double): Double? {
        if (!decimalOdds.isFinite() || decimalOdds <= 1.0 ||
            !estimatedProbabilityPercent.isFinite() || estimatedProbabilityPercent !in 0.0..100.0) return null
        val p = estimatedProbabilityPercent / 100.0
        return p * (decimalOdds - 1.0) - (1.0 - p)
    }
}
