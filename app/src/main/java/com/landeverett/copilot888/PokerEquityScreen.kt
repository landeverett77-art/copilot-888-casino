package com.landeverett.copilot888

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun PokerEquityScreen() {
    var heroText by remember { mutableStateOf("AS KH") }
    var boardText by remember { mutableStateOf("QS JS 2H") }
    var opponentsText by remember { mutableStateOf("1") }
    var rangeText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<PokerEquity?>(null) }
    var error by remember { mutableStateOf("") }
    var calculating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    SectionTitle("POKER EQUITY")
    Text("Estimate your share against random cards or an explicit opponent range.", color = Muted, fontSize = 12.sp)
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(value = heroText, onValueChange = { heroText = it.uppercase().take(16); result = null }, label = { Text("Your two cards") }, placeholder = { Text("AS KH") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = boardText, onValueChange = { boardText = it.uppercase().take(32); result = null }, label = { Text("Community cards (0–5)") }, placeholder = { Text("QS JS 2H") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = opponentsText, onValueChange = { opponentsText = it.filter(Char::isDigit).take(1); result = null }, label = { Text("Number of opponents") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = rangeText, onValueChange = { rangeText = it.uppercase().take(240); result = null }, label = { Text("Optional opponent combo range") }, placeholder = { Text("AS QD; KC KH@2") }, supportingText = { Text("Exact two-card combos separated by semicolons. Optional @weight; blank uses random cards.") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                if (calculating) return@Button
                val hero = PokerMath.parseCards(heroText)
                val board = PokerMath.parseCards(boardText)
                val opponents = opponentsText.toIntOrNull()
                val range = if (rangeText.isBlank()) null else PokerMath.parseOpponentRange(rangeText)
                when {
                    hero == null || hero.size != 2 -> { error = "Enter exactly two valid, distinct cards (e.g. AS KH)."; result = null }
                    board == null || board.size > 5 -> { error = "Enter zero to five valid community cards."; result = null }
                    (hero + board).distinct().size != hero.size + board.size -> { error = "A card cannot appear twice."; result = null }
                    opponents == null || opponents !in 1..9 -> { error = "Enter 1–9 opponents."; result = null }
                    rangeText.isNotBlank() && range == null -> { error = "Use exact two-card combos separated by semicolons, e.g. AS QD; KC KH@2."; result = null }
                    range != null && range.any { combo -> combo.cards.any { it in hero + board } } -> { error = "Opponent range contains a card already in your hand or on the board."; result = null }
                    else -> {
                        error = ""
                        calculating = true
                        scope.launch {
                            result = withContext(Dispatchers.Default) {
                                PokerMath.estimateEquity(hero, board, opponents, 20_000, opponentRange = range)
                            }
                            calculating = false
                        }
                    }
                }
            }, modifier = Modifier.fillMaxWidth(), enabled = !calculating) {
                Text(if (calculating) "CALCULATING…" else "CALCULATE EQUITY")
            }
            if (error.isNotBlank()) Text(error, color = Warning, fontSize = 12.sp)
            result?.let { equity ->
                Text("${equity.trials} MONTE CARLO SIMULATIONS", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                ResultRow("Win", "${pokerFmt(equity.winPercent)}%", Good)
                ResultRow("Tie", "${pokerFmt(equity.tiePercent)}%", Color.White)
                ResultRow("Lose", "${pokerFmt(equity.lossPercent)}%", Warning)
                ResultRow("Pot equity (ties split)", "${pokerFmt(equity.potEquityPercent)}%", Gold)
                Text(if (equity.rangeAware) "Range-weighted mode: listed combos are sampled by relative weight after excluding dealt cards. This is your assumed range, not observed opponent information." else "Opponent cards are assumed uniformly random. Real opponent ranges can materially change these estimates.", color = Muted, fontSize = 11.sp)
            }
        }
    }
    InfoCard("Equity is not a guarantee", "This is a Monte Carlo estimate, not a prediction. Range mode uses only the exact combos and relative weights you enter; neither mode models betting actions, rake, or side pots.")
}
private fun pokerFmt(value: Double): String = String.format(java.util.Locale.CANADA, "%.2f", value)
