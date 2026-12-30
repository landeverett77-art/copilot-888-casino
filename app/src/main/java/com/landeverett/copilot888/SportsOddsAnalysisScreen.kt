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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SportsOddsAnalysisScreen() {
    var sideA by remember { mutableStateOf("1.90") }
    var sideB by remember { mutableStateOf("1.90") }
    var ownProbability by remember { mutableStateOf("55") }
    var result by remember { mutableStateOf<TwoWayMarket?>(null) }
    var ev by remember { mutableStateOf<Double?>(null) }
    var error by remember { mutableStateOf("") }
    SectionTitle("SPORTS ODDS VALUE")
    Text("Compare a two-outcome market, remove its margin, then test your own probability estimate.", color = Muted, fontSize = 12.sp)
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(value = sideA, onValueChange = { sideA = it; result = null; ev = null }, label = { Text("Side A decimal odds") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = sideB, onValueChange = { sideB = it; result = null; ev = null }, label = { Text("Side B decimal odds") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = ownProbability, onValueChange = { ownProbability = it; ev = null }, label = { Text("Your estimated probability for Side A (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                val a = sideA.toDoubleOrNull()
                val b = sideB.toDoubleOrNull()
                val p = ownProbability.toDoubleOrNull()
                val market = if (a != null && b != null) SportsOddsMath.analyzeTwoWay(a, b) else null
                val value = if (a != null && p != null) SportsOddsMath.expectedValuePerUnit(a, p) else null
                if (market == null || value == null) {
                    error = "Enter valid decimal odds greater than 1.00 and a probability from 0 to 100."
                    result = null; ev = null
                } else {
                    error = ""; result = market; ev = value
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("ANALYZE MARKET") }
            if (error.isNotBlank()) Text(error, color = Warning, fontSize = 12.sp)
            result?.let { market ->
                Text("MARKET MARGIN & FAIR PROBABILITY", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                ResultRow("Raw implied Side A", "${sportsFmt(market.sideAImpliedPercent)}%")
                ResultRow("Raw implied Side B", "${sportsFmt(market.sideBImpliedPercent)}%")
                ResultRow("Bookmaker overround", "${sportsFmt(market.overroundPercent)}%", Warning)
                ResultRow("No-vig Side A estimate", "${sportsFmt(market.sideAFairPercent)}%", Good)
                ResultRow("No-vig Side B estimate", "${sportsFmt(market.sideBFairPercent)}%")
                ResultRow("Fair Side A decimal odds", sportsFmt(market.sideAFairDecimalOdds))
                ResultRow("Fair Side B decimal odds", sportsFmt(market.sideBFairDecimalOdds))
                ev?.let { ResultRow("Your Side A expected net / unit", sportsEvFmt(it), if (it > 0.0) Good else Warning) }
            }
        }
    }
    InfoCard("Important", "No-vig probabilities are normalized from the two prices; they are a market baseline, not an independent prediction. Expected value is only as reliable as your own probability estimate and the information behind it.")
}
private fun sportsFmt(value: Double): String = String.format(java.util.Locale.CANADA, "%.2f", value)
private fun sportsEvFmt(value: Double): String = String.format(java.util.Locale.CANADA, "%+.4f", value)
