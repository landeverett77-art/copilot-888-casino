package com.landeverett.copilot888

data class BlackjackDealerDistribution(
    val bust: Double,
    val totals: Map<Int, Double>,
    val decks: Int,
    val hitsSoft17: Boolean
) {
    val totalProbability: Double get() = bust + totals.values.sum()


}


data class BlackjackActionAnalysis(
    val bestAction: String,
    val standEv: Double,
    val hitEv: Double,
    val doubleEv: Double?,
    val surrenderEv: Double?,
    val playerTotal: Int,
    val soft: Boolean,
    val decks: Int,
    val hitsSoft17: Boolean
)

data class BlackjackSplitRules(
    val maxHands: Int = 4,
    val allowResplitAces: Boolean = false,
    val hitSplitAces: Boolean = false,
    val allowDoubleAfterSplit: Boolean = true,
    val splitTenValueCards: Boolean = false
) {
    init { require(maxHands in 2..4) }
}

data class BlackjackSplitEligibility(
    val eligible: Boolean,
    val pairRank: String? = null,
    val explanation: String
)

data class BlackjackSplitStandAnalysis(
    val expectedNetReturn: Double,
    val handOneEv: Double,
    val handTwoEv: Double,
    val pairRank: String,
    val decks: Int,
    val hitsSoft17: Boolean
)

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

    /**
     * Keeps face-card identity for split-rule decisions. parseRanks remains
     * value-normalized for the existing dealer and action calculations.
     */
    fun parseExactRanks(raw: String): List<String>? {
        val tokens = raw.uppercase().split(Regex("[\\s,;]+")).filter { it.isNotBlank() }
        return tokens.map { token ->
            when (token) {
                "ACE" -> "A"
                "T" -> "10"
                "J", "Q", "K", "A" -> token
                "10" -> "10"
                else -> token.takeIf { it in "2".."9" } ?: return null
            }
        }
    }

    fun cardValue(rank: String): Int? = when (rank.uppercase()) {
        "A", "ACE" -> 11
        "J", "Q", "K", "T", "10" -> 10
        else -> rank.toIntOrNull()?.takeIf { it in 2..9 }
    }

    /** Explains whether the starting two cards satisfy the configured casino pair rule. */
    fun splitEligibility(
        cards: List<String>,
        rules: BlackjackSplitRules = BlackjackSplitRules()
    ): BlackjackSplitEligibility {
        if (cards.size != 2) {
            return BlackjackSplitEligibility(false, explanation = "Exactly two starting cards are required.")
        }
        val ranks = parseExactRanks(cards.joinToString(" "))
            ?: return BlackjackSplitEligibility(false, explanation = "One or more card ranks are invalid.")
        val sameExactRank = ranks[0] == ranks[1]
        val sameValue = cardValue(ranks[0]) != null && cardValue(ranks[0]) == cardValue(ranks[1])
        val eligible = if (rules.splitTenValueCards) sameValue else sameExactRank
        if (!eligible) {
            val rule = if (rules.splitTenValueCards) "same card value" else "same exact rank"
            return BlackjackSplitEligibility(false, explanation = "The cards do not match the $rule rule.")
        }
        val label = if (sameExactRank) ranks[0] else "10-value"
        return BlackjackSplitEligibility(true, label, "Eligible to split under the selected pair rule.")
    }

    /** True only when the first two cards satisfy the selected pair rule. */
    fun isSplittablePair(cards: List<String>, rules: BlackjackSplitRules = BlackjackSplitRules()): Boolean =
        splitEligibility(cards, rules).eligible

    /**
     * Exact finite-shoe EV for one split into exactly two hands, with each
     * hand standing after its mandatory replacement card. Both replacement
     * cards are drawn sequentially without replacement before the dealer acts.
     * Resplits, player hits/doubles, split-ace special rules and blackjack
     * peek conditioning are deliberately outside this limited model.
     * Return is total net units across the two one-unit split wagers.
     */
    fun analyzeSplitStandOnly(
        pairCards: List<String>,
        dealerUpcard: String,
        decks: Int = 6,
        hitsSoft17: Boolean = false,
        rules: BlackjackSplitRules = BlackjackSplitRules()
    ): BlackjackSplitStandAnalysis? {
        if (decks !in 1..8 || !isSplittablePair(pairCards, rules)) return null
        val exact = parseExactRanks(pairCards.joinToString(" ")) ?: return null
        val pairRank = exact[0]
        val up = parseRanks(dealerUpcard)?.singleOrNull() ?: return null
        val initial = listOf(pairRank, pairRank, up).map { rank ->
            val value = cardValue(rank) ?: return null
            if (value == 11) "A" else if (value == 10) "10" else value.toString()
        }
        val counts = MutableList(10) { 4 * decks }
        counts[8] = 16 * decks
        initial.forEach { rank ->
            val index = labels.indexOf(rank)
            if (index < 0) return null
            counts[index]--
            if (counts[index] < 0) return null
        }
        val firstRemaining = counts.sum()
        if (firstRemaining < 2) return null
        var combined = 0.0
        var firstHandEv = 0.0
        var secondHandEv = 0.0
        counts.forEachIndexed { firstIndex, firstCount ->
            if (firstCount > 0) {
                val afterFirst = counts.toMutableList().also { it[firstIndex]-- }
                val secondRemaining = afterFirst.sum()
                afterFirst.forEachIndexed { secondIndex, secondCount ->
                    if (secondCount > 0) {
                        val handOne = listOf(initial[0], labels[firstIndex])
                        val handTwo = listOf(initial[1], labels[secondIndex])
                        val dealer = dealerDistribution(
                            handOne + handTwo, up, decks, hitsSoft17
                        ) ?: return null
                        val probability = firstCount.toDouble() / firstRemaining *
                            secondCount.toDouble() / secondRemaining
                        fun handEv(hand: List<String>): Double {
                            val value = playerValue(hand)
                            if (value.bust) return -1.0
                            var ev = dealer.bust / 100.0
                            dealer.totals.forEach { (dealerTotal, percent) ->
                                ev += percent / 100.0 * when {
                                    value.total > dealerTotal -> 1.0
                                    value.total < dealerTotal -> -1.0
                                    else -> 0.0
                                }
                            }
                            return ev
                        }
                        val evOne = handEv(handOne)
                        val evTwo = handEv(handTwo)
                        firstHandEv += probability * evOne
                        secondHandEv += probability * evTwo
                        combined += probability * (evOne + evTwo)
                    }
                }
            }
        }
        return BlackjackSplitStandAnalysis(
            expectedNetReturn = combined,
            handOneEv = firstHandEv,
            handTwoEv = secondHandEv,
            pairRank = pairRank,
            decks = decks,
            hitsSoft17 = hitsSoft17
        )
    }

    /** Whether a newly drawn matching card can create another split hand. */
    fun canResplit(
        cards: List<String>,
        handsAlreadyCreated: Int,
        rules: BlackjackSplitRules = BlackjackSplitRules(),
        isSplitAceHand: Boolean = false
    ): Boolean {
        if (handsAlreadyCreated !in 1 until rules.maxHands || !isSplittablePair(cards, rules)) return false
        if (isSplitAceHand && !rules.allowResplitAces) return false
        return true
    }

    fun splitAceMayReceiveAnotherCard(isSplitAceHand: Boolean, rules: BlackjackSplitRules): Boolean =
        !isSplitAceHand || rules.hitSplitAces

    fun dealerDistribution(
        playerCards: List<String>,
        dealerUpcard: String,
        decks: Int = 6,
        hitsSoft17: Boolean = false
    ): BlackjackDealerDistribution? {
        if (decks !in 1..8 || playerCards.size !in 2..12) return null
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

    private data class PlayerHandValue(val total: Int, val soft: Boolean, val bust: Boolean)

    private fun playerValue(cards: List<String>): PlayerHandValue {
        var total = 0
        var aces = 0
        cards.forEach { rank ->
            if (rank == "A") { total += 11; aces++ } else total += rank.toInt()
        }
        while (total > 21 && aces > 0) { total -= 10; aces-- }
        return PlayerHandValue(total, aces > 0, total > 21)
    }

    /**
     * Expected net return per original one-unit wager. Dealer blackjack is not
     * separately distinguished from other 21s; this is a basic-strategy
     * comparison model, not a payout-complete casino rules engine.
     */
    fun analyzeActions(
        playerCards: List<String>,
        dealerUpcard: String,
        decks: Int = 6,
        hitsSoft17: Boolean = false,
        allowDouble: Boolean = true,
        allowSurrender: Boolean = false,
        dealerChecksForBlackjack: Boolean = true
    ): BlackjackActionAnalysis? {
        val player = playerCards.map { parseRanks(it)?.singleOrNull() ?: return null }
        val up = parseRanks(dealerUpcard)?.singleOrNull() ?: return null
        if (decks !in 1..8 || player.size !in 2..10) return null
        val dealerMemo = HashMap<String, Double>()
        fun dealerEv(hand: List<String>): Double {
            val value = playerValue(hand)
            if (value.bust) return -1.0
            val key = hand.sorted().joinToString(",")
            dealerMemo[key]?.let { return it }
            val distribution = dealerDistribution(hand, up, decks, hitsSoft17) ?: return Double.NaN
            var ev = distribution.bust / 100.0
            distribution.totals.forEach { (dealerTotal, chancePercent) ->
                val chance = chancePercent / 100.0
                ev += chance * when {
                    value.total > dealerTotal -> 1.0
                    value.total < dealerTotal -> -1.0
                    else -> 0.0
                }
            }
            dealerMemo[key] = ev
            return ev
        }
        fun remainingCounts(hand: List<String>): MutableList<Int>? {
            val counts = MutableList(10) { 4 * decks }
            counts[8] = 16 * decks
            (hand + up).forEach { rank ->
                val index = labels.indexOf(rank)
                if (index < 0) return null
                counts[index]--
                if (counts[index] < 0) return null
            }
            return counts
        }

        val memo = HashMap<String, Double>()
        fun hitEv(hand: List<String>): Double {
            val value = playerValue(hand)
            if (value.bust) return -1.0
            if (value.total == 21) return dealerEv(hand)
            val key = hand.sorted().joinToString(",")
            memo[key]?.let { return it }
            val counts = remainingCounts(hand) ?: return Double.NaN
            val totalCards = counts.sum()
            if (totalCards <= 0) return dealerEv(hand)
            var ev = 0.0
            counts.forEachIndexed { index, count ->
                if (count > 0) {
                    val next = hand + labels[index]
                    val nextValue = playerValue(next)
                    val branch = if (nextValue.bust) -1.0 else maxOf(dealerEv(next), hitEv(next))
                    ev += count.toDouble() / totalCards * branch
                }
            }
            memo[key] = ev
            return ev
        }

        val startValue = playerValue(player)
        if (startValue.bust) return null
        val stand = dealerEv(player)
        val hit = if (startValue.total == 21) stand else hitEv(player)
        val double = if (allowDouble && player.size == 2 && startValue.total < 21) {
            val counts = remainingCounts(player) ?: return null
            val remaining = counts.sum()
            if (remaining <= 0) null else {
                var ev = 0.0
                counts.forEachIndexed { index, count ->
                    if (count > 0) {
                        val next = player + labels[index]
                        val value = playerValue(next)
                        ev += count.toDouble() / remaining * (if (value.bust) -2.0 else 2.0 * dealerEv(next))
                    }
                }
                ev
            }
        } else null
        val surrender = if (allowSurrender && player.size == 2) {
            if (dealerChecksForBlackjack && (up == "A" || up == "10")) {
                val counts = remainingCounts(player) ?: return null
                val remaining = counts.sum()
                val blackjackCards = if (up == "A") counts[8] else counts[9]
                if (remaining <= 0) null else {
                    val blackjackChance = blackjackCards.toDouble() / remaining
                    -1.0 * blackjackChance - 0.5 * (1.0 - blackjackChance)
                }
            } else -0.5
        } else null
        val options = listOfNotNull("STAND" to stand, "HIT" to hit, double?.let { "DOUBLE" to it }, surrender?.let { "SURRENDER" to it })
        val best = options.maxByOrNull { it.second } ?: return null
        return BlackjackActionAnalysis(best.first, stand, hit, double, surrender, startValue.total, startValue.soft, decks, hitsSoft17)
    }


}
