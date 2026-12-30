package com.landeverett.copilot888

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProvablyFairMathTest {
    @Test
    fun matchesPublishedAlgorithmExample() {
        val result = ProvablyFairMath.calculate("random hash", "player string", 1)!!
        assertEquals(22.34, result.roll, 0.000001)
        assertEquals("b535a", result.acceptedChunk)
        assertEquals("87a797a48cba94ee585ee2c0d7d6f4cce4dd12f77192a4d0bc562938d6fb62b1", result.serverSeedSha256)
    }

    @Test
    fun validatesPublishedSeedCommitment() {
        assertTrue(ProvablyFairMath.verifyCommitment(
            "random hash",
            "87a797a48cba94ee585ee2c0d7d6f4cce4dd12f77192a4d0bc562938d6fb62b1"
        ))
        assertFalse(ProvablyFairMath.verifyCommitment("different seed", "87a797a48cba94ee585ee2c0d7d6f4cce4dd12f77192a4d0bc562938d6fb62b1"))
    }

    @Test
    fun rejectsMissingSeedsAndNegativeNonce() {
        assertNull(ProvablyFairMath.calculate("", "client", 1))
        assertNull(ProvablyFairMath.calculate("server", "", 1))
        assertNull(ProvablyFairMath.calculate("server", "client", -1))
    }
}
