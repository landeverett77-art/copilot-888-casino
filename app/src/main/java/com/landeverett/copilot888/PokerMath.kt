package com.landeverett.copilot888

import kotlin.random.Random

data class PokerEquity(
    val wins: Int,
    val ties: Int,
    val losses: Int,
    val trials: Int,
    val potSharePercent: Double,
    val rangeAware: Boolean = false
) {
    val winPercent get() = wins.toDouble() * 100.0 / trials
    val tiePercent get() = ties.toDouble() * 100.0 / trials
    val lossPercent get() = losses.toDouble() * 100.0 / trials
    val potEquityPercent get() = potSharePercent
}

data class PokerCard(val rank: Int, val suit: Char) {
    override fun toString(): String = "23456789TJQKA"[rank - 2].toString() + suit
    companion object {
        fun parse(raw: String): PokerCard? {
            val token = raw.trim().uppercase()
            if (token.length !in 2..3) return null
            val rankText = if (token.length == 3 && token.startsWith("10")) "T" else token.substring(0, 1)
            val suit = token.last()
            val rank = when (rankText) {
                "2" -> 2; "3" -> 3; "4" -> 4; "5" -> 5; "6" -> 6; "7" -> 7
                "8" -> 8; "9" -> 9; "T" -> 10; "J" -> 11; "Q" -> 12; "K" -> 13; "A" -> 14
                else -> return null
            }
            if (suit !in "CDHS") return null
            return PokerCard(rank, suit)
        }
    }
}

data class WeightedPokerCombo(val first: PokerCard, val second: PokerCard, val weight: Double) { val cards get() = listOf(first, second) }

internal data class HandValue(val category: Int, val kickers: List<Int>) : Comparable<HandValue> {
    override fun compareTo(other: HandValue): Int {
        if (category != other.category) return category.compareTo(other.category)
        for (i in 0 until maxOf(kickers.size, other.kickers.size)) {
            val a = kickers.getOrElse(i) { 0 }
            val b = other.kickers.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return 0
    }
}

object PokerMath {
    fun parseCards(input: String): List<PokerCard>? {
        val tokens = input.trim().split(Regex("[\\s,;]+")).filter { it.isNotBlank() }
        val cards = tokens.map { PokerCard.parse(it) ?: return null }
        return if (cards.distinct().size == cards.size) cards else null
    }

    fun parseOpponentRange(input: String): List<WeightedPokerCombo>? {
        if (input.isBlank()) return null
        val entries = input.split(';').map { it.trim() }.filter { it.isNotEmpty() }
        val combos = entries.map { entry ->
            val parts = entry.split('@')
            if (parts.size !in 1..2) return null
            val cards = parseCards(parts[0]) ?: return null
            if (cards.size != 2) return null
            val weight = if (parts.size == 2) parts[1].trim().toDoubleOrNull() ?: return null else 1.0
            if (!weight.isFinite() || weight <= 0.0) return null
            WeightedPokerCombo(cards[0], cards[1], weight)
        }
        if (combos.isEmpty() || combos.map { it.cards.toSet() }.distinct().size != combos.size) return null
        return combos
    }

    internal fun evaluate(cards: List<PokerCard>): HandValue? {
        if (cards.size !in 5..7 || cards.distinct().size != cards.size) return null
        var best: HandValue? = null
        for (a in 0 until cards.size - 4)
            for (b in a + 1 until cards.size - 3)
                for (c in b + 1 until cards.size - 2)
                    for (d in c + 1 until cards.size - 1)
                        for (e in d + 1 until cards.size) {
                            val value = evaluateFive(listOf(cards[a], cards[b], cards[c], cards[d], cards[e]))
                            if (best == null || value > best) best = value
                        }
        return best
    }

    private fun evaluateFive(hand: List<PokerCard>): HandValue {
        val counts = hand.groupingBy { it.rank }.eachCount()
        val groups = counts.entries.sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenByDescending { it.key })
        val flush = hand.all { it.suit == hand[0].suit }
        val distinct = counts.keys.sortedDescending()
        val straightHigh = when {
            distinct.size == 5 && distinct.first() - distinct.last() == 4 -> distinct.first()
            distinct == listOf(14, 5, 4, 3, 2) -> 5
            else -> 0
        }
        if (flush && straightHigh > 0) return HandValue(8, listOf(straightHigh))
        if (groups[0].value == 4) return HandValue(7, listOf(groups[0].key, groups[1].key))
        if (groups[0].value == 3 && groups[1].value == 2) return HandValue(6, listOf(groups[0].key, groups[1].key))
        val descending = hand.map { it.rank }.sortedDescending()
        if (flush) return HandValue(5, descending)
        if (straightHigh > 0) return HandValue(4, listOf(straightHigh))
        if (groups[0].value == 3) return HandValue(3, listOf(groups[0].key) + groups.drop(1).map { it.key }.sortedDescending())
        if (groups[0].value == 2 && groups[1].value == 2) {
            val pairs = groups.filter { it.value == 2 }.map { it.key }.sortedDescending()
            return HandValue(2, pairs + groups.first { it.value == 1 }.key)
        }
        if (groups[0].value == 2) return HandValue(1, listOf(groups[0].key) + groups.filter { it.value == 1 }.map { it.key }.sortedDescending())
        return HandValue(0, descending)
    }

    /** Monte Carlo against uniformly random opponent hole cards; not range-aware. */
    fun estimateEquity(hero: List<PokerCard>, board: List<PokerCard>, opponents: Int = 1, trials: Int = 20_000, seed: Int = 888, opponentRange: List<WeightedPokerCombo>? = null): PokerEquity? {
        if (hero.size != 2 || board.size !in 0..5 || opponents !in 1..9 || trials !in 1..200_000) return null
        val known = hero + board
        if (known.distinct().size != known.size) return null
        if (opponentRange != null && (opponentRange.isEmpty() || opponentRange.any { it.cards.distinct().size != 2 || !it.weight.isFinite() || it.weight <= 0.0 || it.cards.any { card -> card in known } })) return null
        val missingBoard = 5 - board.size
        if (2 * opponents + missingBoard > 52 - known.size) return null
        val deck = (2..14).flatMap { rank -> "CDHS".map { suit -> PokerCard(rank, suit) } }.filterNot { it in known }.toMutableList()
        val random = Random(seed)
        var wins = 0
        var ties = 0
        var losses = 0
        var potShareTotal = 0.0
        repeat(trials) {
            deck.shuffle(random)
            val completedBoard = board + deck.take(missingBoard)
            val heroValue = evaluate(hero + completedBoard) ?: return null
            val opponentValues = ArrayList<HandValue>(opponents)
            if (opponentRange == null) {
                var cursor = missingBoard
                repeat(opponents) {
                    val opponent = deck.subList(cursor, cursor + 2)
                    cursor += 2
                    opponentValues += evaluate(opponent + completedBoard) ?: return null
                }
            } else {
                val used = (known + completedBoard).toMutableSet()
                repeat(opponents) {
                    val legal = opponentRange.filter { combo -> combo.cards.none { it in used } }
                    if (legal.isEmpty()) return null
                    var ticket = random.nextDouble() * legal.sumOf { it.weight }
                    var selected = legal.last()
                    for (combo in legal) {
                        ticket -= combo.weight
                        if (ticket < 0.0) { selected = combo; break }
                    }
                    used.addAll(selected.cards)
                    opponentValues += evaluate(selected.cards + completedBoard) ?: return null
                }
            }
            val allValues = opponentValues + heroValue
            val best = allValues.maxOrNull() ?: return null
            val winnerCount = allValues.count { it == best }
            if (heroValue == best) {
                potShareTotal += 1.0 / winnerCount
                if (winnerCount == 1) wins++ else ties++
            } else {
                losses++
            }
        }
        return PokerEquity(wins, ties, losses, trials, potShareTotal * 100.0 / trials, opponentRange != null)
    }
}
