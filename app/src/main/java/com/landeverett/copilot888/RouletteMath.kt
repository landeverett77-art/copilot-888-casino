package com.landeverett.copilot888

enum class RouletteWheel(val pockets: Int) { EUROPEAN(37), AMERICAN(38) }

data class RouletteBetResult(
    val wheel: RouletteWheel,
    val bet: String,
    val winningPockets: Int,
    val totalPockets: Int,
    val netPayoutToOne: Int,
    val winProbabilityPercent: Double,
    val expectedNetPerUnit: Double
)

object RouletteMath {
    private val red = setOf(1,3,5,7,9,12,14,16,18,19,21,23,25,27,30,32,34,36)

    fun calculate(wheel: RouletteWheel, rawBet: String, stake: Double = 1.0): RouletteBetResult? {
        if (!stake.isFinite() || stake <= 0.0) return null
        val bet = rawBet.trim().uppercase().replace(Regex("\\s+"), " ")
        val winning = when (bet) {
            "RED", "BLACK" -> if (bet == "RED") red.size else 18
            "ODD", "EVEN", "LOW", "HIGH" -> 18
            "1ST DOZEN", "2ND DOZEN", "3RD DOZEN", "COLUMN 1", "COLUMN 2", "COLUMN 3" -> 12
            else -> {
                val number = when (bet) {
                    "00" -> if (wheel == RouletteWheel.AMERICAN) 37 else return null
                    else -> bet.toIntOrNull()?.takeIf { it in 0..36 } ?: return null
                }
                if (number == 0 || number == 37) 1 else 1
            }
        }
        val valid = when (bet) {
            "RED", "BLACK", "ODD", "EVEN", "LOW", "HIGH",
            "1ST DOZEN", "2ND DOZEN", "3RD DOZEN", "COLUMN 1", "COLUMN 2", "COLUMN 3" -> true
            else -> {
                val number = if (bet == "00") 37 else bet.toIntOrNull()
                number != null && (number == 37 && wheel == RouletteWheel.AMERICAN || number in 0..36)
            }
        }
        if (!valid) return null
        val netPayout = when (bet) {
            "RED", "BLACK", "ODD", "EVEN", "LOW", "HIGH" -> 1
            "1ST DOZEN", "2ND DOZEN", "3RD DOZEN", "COLUMN 1", "COLUMN 2", "COLUMN 3" -> 2
            else -> 35
        }
        val probability = winning.toDouble() / wheel.pockets
        return RouletteBetResult(
            wheel = wheel,
            bet = bet,
            winningPockets = winning,
            totalPockets = wheel.pockets,
            netPayoutToOne = netPayout,
            winProbabilityPercent = probability * 100.0,
            expectedNetPerUnit = probability * netPayout * stake - (1.0 - probability) * stake
        )
    }
}
