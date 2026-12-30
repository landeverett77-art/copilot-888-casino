package com.landeverett.copilot888

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SportsOddsMathTest {
    @Test
    fun removesTwoWayMarketOverround() {
        val result = SportsOddsMath.analyzeTwoWay(1.90, 1.90)!!
        assertEquals(105.2631579, result.overroundPercent, 0.00001)
        assertEquals(50.0, result.sideAFairPercent, 0.000001)
        assertEquals(2.0, result.sideAFairDecimalOdds, 0.000001)
    }

    @Test
    fun unequalPricesNormalizeToOneHundredPercent() {
        val result = SportsOddsMath.analyzeTwoWay(1.50, 2.80)!!
        assertEquals(100.0, result.sideAFairPercent + result.sideBFairPercent, 0.000001)
    }

    @Test
    fun expectedValueUsesUserProbabilityAndDecimalOdds() {
        assertEquals(0.10, SportsOddsMath.expectedValuePerUnit(2.0, 55.0)!!, 0.000001)
        assertEquals(-0.10, SportsOddsMath.expectedValuePerUnit(2.0, 45.0)!!, 0.000001)
    }

    @Test
    fun rejectsInvalidOddsAndProbabilities() {
        assertNull(SportsOddsMath.analyzeTwoWay(1.0, 2.0))
        assertNull(SportsOddsMath.expectedValuePerUnit(2.0, 101.0))
    }
}
