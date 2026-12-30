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
    var error by remember { mutableStateOf("") }
    var calculating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    SectionTitle("BLACKJACK DEALER ODDS")
    Text("Calculate the dealer's final-hand distribution after accounting for your visible cards.", color = Muted, fontSize = 12.sp)
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(value = playerText, onValueChange = { playerText = it.uppercase().take(40); result = null }, label = { Text("Your cards") }, placeholder = { Text("A, 7") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = upcardText, onValueChange = { upcardText = it.uppercase().take(3); result = null }, label = { Text("Dealer upcard") }, placeholder = { Text("6") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = decksText, onValueChange = { decksText = it.filter(Char::isDigit).take(1); result = null }, label = { Text("Decks (1–8)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilterChip(selected = !hitsSoft17, onClick = { hitsSoft17 = false; result = null }, label = { Text("Dealer stands soft 17") })
                androidx.compose.material3.FilterChip(selected = hitsSoft17, onClick = { hitsSoft17 = true; result = null }, label = { Text("Dealer hits soft 17") })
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
    InfoCard("What this means", "These are dealer final-hand probabilities, not a complete hit/stand/double/split recommendation. The model removes your visible cards and the dealer upcard from the selected finite shoe. It does not yet model insurance, surrender, or table-specific payout rules.")
}
private fun blackjackFmt(value: Double): String = String.format(java.util.Locale.CANADA, "%.2f", value)
