package com.landeverett.copilot888

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun BlackjackAnalysisScreen() {
    var playerText by remember { mutableStateOf("A, 7") }
    var upcardText by remember { mutableStateOf("6") }
    var decksText by remember { mutableStateOf("6") }
    var hitsSoft17 by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<BlackjackDealerDistribution?>(null) }
    var actionResult by remember { mutableStateOf<BlackjackActionAnalysis?>(null) }
    var splitResult by remember { mutableStateOf<BlackjackSplitStandAnalysis?>(null) }
    var allowSurrender by remember { mutableStateOf(false) }
    var splitTenValueCards by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var calculating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    SectionTitle("BLACKJACK DEALER ODDS")
    Text("Calculate the dealer's final-hand distribution after accounting for your visible cards.", color = Muted, fontSize = 12.sp)
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(value = playerText, onValueChange = { playerText = it.uppercase().take(40); result = null; actionResult = null; splitResult = null }, label = { Text("Your cards") }, enabled = !calculating, placeholder = { Text("A, 7") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = upcardText, onValueChange = { upcardText = it.uppercase().take(3); result = null; actionResult = null; splitResult = null }, label = { Text("Dealer upcard") }, enabled = !calculating, placeholder = { Text("6") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = decksText, onValueChange = { decksText = it.filter(Char::isDigit).take(1); result = null; actionResult = null; splitResult = null }, label = { Text("Decks (1–8)") }, enabled = !calculating, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilterChip(selected = !hitsSoft17, onClick = { hitsSoft17 = false; result = null; actionResult = null; splitResult = null }, enabled = !calculating, label = { Text("Dealer stands soft 17") })
                androidx.compose.material3.FilterChip(selected = hitsSoft17, onClick = { hitsSoft17 = true; result = null; actionResult = null; splitResult = null }, enabled = !calculating, label = { Text("Dealer hits soft 17") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilterChip(selected = !allowSurrender, onClick = { allowSurrender = false; actionResult = null }, enabled = !calculating, label = { Text("No surrender") })
                androidx.compose.material3.FilterChip(selected = allowSurrender, onClick = { allowSurrender = true; actionResult = null }, enabled = !calculating, label = { Text("Surrender allowed") })
            }
            Text("SPLIT PAIR RULE (ELIGIBILITY ONLY)", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilterChip(
                    selected = !splitTenValueCards,
                    onClick = { splitTenValueCards = false; splitResult = null },
                    enabled = !calculating,
                    label = { Text("Exact rank") }
                )
                androidx.compose.material3.FilterChip(
                    selected = splitTenValueCards,
                    onClick = { splitTenValueCards = true; splitResult = null },
                    enabled = !calculating,
                    label = { Text("Any 10-value pair") }
                )
            }
            val exactInputRanks = BlackjackMath.parseExactRanks(playerText)
            val splitEligibility = exactInputRanks?.let {
                BlackjackMath.splitEligibility(
                    it,
                    BlackjackSplitRules(splitTenValueCards = splitTenValueCards)
                )
            }
            Text(
                when {
                    exactInputRanks == null -> "Enter valid card ranks to check pair eligibility."
                    splitEligibility == null -> "Pair eligibility appears when exactly two starting cards are entered."
                    splitEligibility.eligible -> "PAIR ELIGIBLE (${splitEligibility.pairRank}). Split EV is not yet calculated."
                    else -> splitEligibility.explanation
                },
                color = if (splitEligibility?.eligible == true) Good else Muted,
                fontSize = 11.sp
            )
            Button(
                onClick = {
                    if (calculating) return@Button
                    val pair = BlackjackMath.parseExactRanks(playerText)
                    val up = BlackjackMath.parseRanks(upcardText)?.singleOrNull()
                    val decks = decksText.toIntOrNull()
                    when {
                        pair == null || pair.size != 2 -> {
                            error = "Enter exactly two valid starting cards for split analysis."
                            splitResult = null
                        }
                        up == null -> {
                            error = "Enter one valid dealer upcard."
                            splitResult = null
                        }
                        decks == null || decks !in 1..8 -> {
                            error = "Choose 1–8 decks."
                            splitResult = null
                        }
                        else -> {
                            error = ""
                            calculating = true
                            scope.launch {
                                splitResult = withContext(Dispatchers.Default) {
                                    BlackjackMath.analyzeSplitStandOnly(
                                        pair, up, decks, hitsSoft17,
                                        BlackjackSplitRules(splitTenValueCards = splitTenValueCards)
                                    )
                                }
                                if (splitResult == null) {
                                    error = "The selected cards cannot be evaluated as a split pair."
                                }
                                calculating = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !calculating
            ) { Text("CALCULATE SPLIT EV (STAND ONLY)") }
            splitResult?.let { split ->
                Text("TWO-HAND SPLIT MODEL", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                ResultRow("Hand 1 stand EV", "${blackjackFmt(split.handOneEv * 100)}%")
                ResultRow("Hand 2 stand EV", "${blackjackFmt(split.handTwoEv * 100)}%")
                ResultRow("Combined split EV", "${blackjackFmt(split.expectedNetReturn * 100)}%")
                Text(
                    "Combined net return across two one-unit wagers. Both mandatory replacement cards are drawn sequentially without replacement. This limited model assumes both hands stand; it does not include resplits, hits, doubles, split-ace special handling, or dealer-peek conditioning.",
                    color = Muted,
                    fontSize = 10.sp
                )
            }
            Button(onClick = {
                if (calculating) return@Button
                val player = BlackjackMath.parseRanks(playerText)
                val up = BlackjackMath.parseRanks(upcardText)
                val decks = decksText.toIntOrNull()
                when {
                    player == null || player.size !in 2..10 -> { error = "Enter 2–10 valid player card ranks."; actionResult = null }
                    up == null || up.size != 1 -> { error = "Enter one valid dealer upcard."; actionResult = null }
                    decks == null || decks !in 1..8 -> { error = "Choose 1–8 decks."; actionResult = null }
                    else -> {
                        error = ""
                        calculating = true
                        scope.launch {
                            actionResult = withContext(Dispatchers.Default) { BlackjackMath.analyzeActions(player, up.single(), decks, hitsSoft17, allowDouble = true, allowSurrender = allowSurrender) }
                            if (actionResult == null) error = "Unable to evaluate this hand with the selected shoe composition."
                            calculating = false
                        }
                    }
                }
            }, modifier = Modifier.fillMaxWidth(), enabled = !calculating) { Text(if (calculating) "ANALYZING…" else "ANALYZE PLAYER ACTIONS") }
            actionResult?.let { analysis ->
                Text("BEST MODELLED ACTION: ${analysis.bestAction}", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                ResultRow("Stand EV", "${blackjackFmt(analysis.standEv * 100)}%")
                ResultRow("Hit EV", "${blackjackFmt(analysis.hitEv * 100)}%")
                analysis.doubleEv?.let { ResultRow("Double EV", "${blackjackFmt(it * 100)}%") }
                analysis.surrenderEv?.let { ResultRow("Surrender EV", "${blackjackFmt(it * 100)}%") }
                Text("EV is net return per original unit wager. Double EV includes the doubled stake.", color = Muted, fontSize = 10.sp)
            }
            Button(onClick = {
                if (calculating) return@Button
                val player = BlackjackMath.parseRanks(playerText)
                val up = BlackjackMath.parseRanks(upcardText)
                val decks = decksText.toIntOrNull()
                when {
                    player == null || player.size !in 2..10 -> { error = "Enter 2–10 valid player card ranks."; result = null }
                    up == null || up.size != 1 -> { error = "Enter one valid dealer upcard."; result = null }
                    decks == null || decks !in 1..8 -> { error = "Choose 1–8 decks."; result = null }
                    else -> {
                        error = ""
                        calculating = true
                        scope.launch {
                            result = withContext(Dispatchers.Default) {
                                BlackjackMath.dealerDistribution(player, up.single(), decks, hitsSoft17)
                            }
                            if (result == null) error = "The entered cards exceed the available deck composition."
                            calculating = false
                        }
                    }
                }
            }, modifier = Modifier.fillMaxWidth(), enabled = !calculating) {
                Text(if (calculating) "CALCULATING…" else "CALCULATE DEALER ODDS")
            }
            if (error.isNotBlank()) Text(error, color = Warning, fontSize = 12.sp)
            result?.let { odds ->
                Text("FINITE-SHOE PROBABILITY MODEL", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                ResultRow("Dealer bust", "${blackjackFmt(odds.bust)}%", Good)
                odds.totals.forEach { (total, percent) -> ResultRow("Dealer $total", "${blackjackFmt(percent)}%") }
                Text("Total probability: ${blackjackFmt(odds.totalProbability)}%", color = Muted, fontSize = 10.sp)
            }
        }
    }
    InfoCard("What this means", "Dealer output is a final-hand distribution. Action analysis compares stand, hit, double, and optional surrender using finite-shoe EV. Split analysis currently evaluates exactly two eligible split hands, drawing each mandatory replacement card sequentially without replacement and standing both hands. It does not yet model post-split hits, doubles, resplits, split-ace restrictions, dealer-peek conditioning, insurance, or natural-blackjack payout distinctions. Treat the split result as a limited scenario, not a complete casino-rules strategy.")
}
private fun blackjackFmt(value: Double): String = String.format(java.util.Locale.CANADA, "%.2f", value)
