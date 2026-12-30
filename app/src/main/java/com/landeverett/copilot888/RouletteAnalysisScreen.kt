package com.landeverett.copilot888

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun RouletteAnalysisScreen() {
    var american by remember { mutableStateOf(false) }
    var bet by remember { mutableStateOf("RED") }
    var stakeText by remember { mutableStateOf("1.00") }
    var result by remember { mutableStateOf<RouletteBetResult?>(null) }
    var error by remember { mutableStateOf("") }
    SectionTitle("ROULETTE ODDS")
    Text("Exact pocket probability and expected value for a selected bet.", color = Muted, fontSize = 12.sp)
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !american, onClick = { american = false; result = null }, label = { Text("European · 0") })
                FilterChip(selected = american, onClick = { american = true; result = null }, label = { Text("American · 00") })
            }
            OutlinedTextField(value = bet, onValueChange = { bet = it.uppercase().take(20); result = null }, label = { Text("Bet") }, placeholder = { Text("RED, ODD, 1ST DOZEN, 17…") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = stakeText, onValueChange = { stakeText = it; result = null }, label = { Text("Stake") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                val stake = stakeText.toDoubleOrNull()
                val calculated = stake?.let { RouletteMath.calculate(if (american) RouletteWheel.AMERICAN else RouletteWheel.EUROPEAN, bet, it) }
                if (calculated == null) {
                    error = "Check the bet and stake. Try RED, BLACK, ODD, EVEN, LOW, HIGH, 1ST DOZEN, COLUMN 2, or 0–36."
                    result = null
                } else {
                    error = ""
                    result = calculated
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("CALCULATE ROULETTE ODDS") }
            if (error.isNotBlank()) Text(error, color = Warning, fontSize = 12.sp)
            result?.let { odds ->
                Text("EXACT WHEEL PROBABILITY", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                ResultRow("Winning pockets", "${odds.winningPockets} / ${odds.totalPockets}")
                ResultRow("Chance to win", "${rouletteFmt(odds.winProbabilityPercent)}%", Good)
                ResultRow("Net payout", "${odds.netPayoutToOne}:1")
                ResultRow("Expected net", rouletteMoney(odds.expectedNetPerUnit), if (odds.expectedNetPerUnit >= 0.0) Good else Warning)
                Text("Expected net is a long-run mathematical average, not a prediction of the next spin.", color = Muted, fontSize = 11.sp)
            }
        }
    }
    InfoCard("European vs American", "The American double-zero wheel has 38 pockets and generally a higher house edge than the 37-pocket European single-zero wheel for equivalent bets.")
}
private fun rouletteFmt(value: Double): String = String.format(java.util.Locale.CANADA, "%.2f", value)
private fun rouletteMoney(value: Double): String = String.format(java.util.Locale.CANADA, "%+.4f per stake unit", value)
