package com.landeverett.copilot888

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RouletteMathTest {
    @Test
    fun europeanAndAmericanRedProbabilitiesAreExact() {
        val european = RouletteMath.calculate(RouletteWheel.EUROPEAN, "RED")!!
        val american = RouletteMath.calculate(RouletteWheel.AMERICAN, "RED")!!
        assertEquals(18.0 / 37.0 * 100.0, european.winProbabilityPercent, 0.000001)
        assertEquals(18.0 / 38.0 * 100.0, american.winProbabilityPercent, 0.000001)
        assertTrue(european.expectedNetPerUnit > american.expectedNetPerUnit)
    }

    @Test
    fun straightUpNumberHasThirtyFiveToOneNetPayout() {
        val result = RouletteMath.calculate(RouletteWheel.EUROPEAN, "17", 2.0)!!
        assertEquals(1, result.winningPockets)
        assertEquals(35, result.netPayoutToOne)
        assertEquals(-2.0 / 37.0, result.expectedNetPerUnit, 0.000001)
    }

    @Test
    fun americanDoubleZeroIsNotValidOnEuropeanWheel() {
        assertNull(RouletteMath.calculate(RouletteWheel.EUROPEAN, "00"))
        val result = RouletteMath.calculate(RouletteWheel.AMERICAN, "00")
        assertEquals(1, result!!.winningPockets)
    }

    @Test
    fun dozenHasTwelveWinningPocketsAndTwoToOnePayout() {
        val result = RouletteMath.calculate(RouletteWheel.EUROPEAN, "2nd dozen")!!
        assertEquals(12, result.winningPockets)
        assertEquals(2, result.netPayoutToOne)
    }
}
