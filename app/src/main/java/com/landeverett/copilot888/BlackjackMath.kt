package com.landeverett.copilot888

data class BlackjackDealerDistribution(
    val bust: Double,
    val totals: Map<Int, Double>,
    val decks: Int,
    val hitsSoft17: Boolean
) {
    val totalProbability: Double get() = bust + totals.values.sum()
}

object BlackjackMath {
    private val labels = listOf("2","3","4","5","6","7","8","9","10","A")

    private data class State(val counts: List<Int>, val total: Int, val usableAce: Boolean)

    fun parseRanks(raw: String): List<String>? {
        val tokens = raw.uppercase().split(Regex("[\\s,;]+")).filter { it.isNotBlank() }
        val ranks = tokens.map {
            when (it) {
                "A", "ACE" -> "A"
                "T", "10", "J", "Q", "K" -> "10"
                else -> it.takeIf { value -> value in "2".."9" }
                    ?: return null
            }
        }
        return ranks
    }

    fun dealerDistribution(
        playerCards: List<String>,
        dealerUpcard: String,
        decks: Int = 6,
        hitsSoft17: Boolean = false
    ): BlackjackDealerDistribution? {
        if (decks !in 1..8 || playerCards.size !in 2..10) return null
        val up = parseRanks(dealerUpcard)?.singleOrNull() ?: return null
        val player = playerCards.map { parseRanks(it)?.singleOrNull() ?: return null }
        val counts = MutableList(10) { 4 * decks }
        counts[8] = 16 * decks // Ten-valued cards: 10, J, Q, K.
        val removed = (player + up).groupingBy { it }.eachCount()
        removed.forEach { (rank, amount) ->
            val index = labels.indexOf(rank)
            if (index < 0) return null
            counts[index] -= amount
            if (counts[index] < 0) return null
        }
        val memo = HashMap<State, Map<Int, Double>>()
        fun handValue(total: Int, usableAce: Boolean, rank: String): Pair<Int, Boolean> {
            var nextTotal = total + if (rank == "A" && usableAce) 1 else if (rank == "A") 11 else rank.toInt()
            var nextUsable = usableAce || rank == "A"
            if (nextTotal > 21 && nextUsable) {
                nextTotal -= 10
                nextUsable = false
            }
            return nextTotal to nextUsable
        }
        fun finish(total: Int): Map<Int, Double> = if (total > 21) mapOf(0 to 1.0) else mapOf(total to 1.0)
        fun draw(state: State): Map<Int, Double> {
            val cached = memo[state]
            if (cached != null) return cached
            val shouldHit = state.total < 17 || (state.total == 17 && state.usableAce && hitsSoft17)
            if (!shouldHit) return finish(state.total).also { memo[state] = it }
            val remaining = state.counts.sum()
            if (remaining <= 0) return finish(state.total)
            val result = HashMap<Int, Double>()
            state.counts.forEachIndexed { index, available ->
                if (available > 0) {
                    val rank = labels[index]
                    val (nextTotal, nextAce) = handValue(state.total, state.usableAce, rank)
                    val nextCounts = state.counts.toMutableList().also { it[index]-- }
                    val branch = draw(State(nextCounts, nextTotal, nextAce))
                    val probability = available.toDouble() / remaining
                    branch.forEach { (outcome, chance) ->
                        result[outcome] = (result[outcome] ?: 0.0) + probability * chance
                    }
                }
            }
            return result.also { memo[state] = it }
        }
        val remaining = counts.sum()
        if (remaining <= 0) return null
        val outcomes = HashMap<Int, Double>()
        counts.forEachIndexed { index, available ->
            if (available > 0) {
                val (total, ace) = handValue(0, false, labels[index])
                val nextCounts = counts.toMutableList().also { it[index]-- }
                val branch = draw(State(nextCounts, total, ace))
                val probability = available.toDouble() / remaining
                branch.forEach { (outcome, chance) ->
                    outcomes[outcome] = (outcomes[outcome] ?: 0.0) + probability * chance
                }
            }
        }
        val normalized = outcomes.mapValues { it.value * 100.0 }
        return BlackjackDealerDistribution(
            bust = normalized[0] ?: 0.0,
            totals = (17..21).associateWith { normalized[it] ?: 0.0 },
            decks = decks,
            hitsSoft17 = hitsSoft17
        )
    }
}
