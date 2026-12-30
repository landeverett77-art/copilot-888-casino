package com.landeverett.copilot888

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class SlotRowState(
    val label: String,
    var probabilityText: String,
    var multiplierText: String
)

@Composable
internal fun SlotAnalysisScreen() {
    var stakeText by remember { mutableStateOf("1.00") }
    val rows = remember {
        mutableStateListOf(
            SlotRowState("No return", "", "0"),
            SlotRowState("Small prize", "", "0.5"),
            SlotRowState("Main prize", "", "5"),
            SlotRowState("Jackpot / bonus", "", "50")
        )
    }
    val stake = stakeText.toDoubleOrNull()
    val outcomes = rows.map {
        SlotOutcome(it.label, it.probabilityText.toDoubleOrNull(), it.multiplierText.toDoubleOrNull() ?: Double.NaN)
    }
    val result = SlotMath.analyze(outcomes, stake ?: 0.0)

    SectionTitle("SLOT PAYTABLE ANALYZER")
    Text("Enter the paytable first. Add outcome probabilities only when you have reliable game math or verified documentation.", color = Muted, fontSize = 12.sp)
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            SlotNumberField("Cost per spin", stakeText, { stakeText = it }, "1.00")
            Text("OUTCOME / PAYTABLE", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("Probability is the chance of this exact outcome. Total return multiplier includes the stake returned. For example, 5.0 means 5× total return.", color = Soft, fontSize = 10.sp)
            rows.forEachIndexed { index, row ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(row.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = row.probabilityText,
                            onValueChange = { rows[index] = row.copy(probabilityText = it.filter { c -> c.isDigit() || c == '.' }.take(10)) },
                            label = { Text("Chance %") }, placeholder = { Text("Unknown") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = row.multiplierText,
                            onValueChange = { rows[index] = row.copy(multiplierText = it.filter { c -> c.isDigit() || c == '.' }.take(10)) },
                            label = { Text("Total return ×") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Button(onClick = {
                rows.add(SlotRowState("Additional outcome ${rows.size + 1}", "", "0"))
            }, modifier = Modifier.fillMaxWidth()) {
                Text("ADD PAYTABLE OUTCOME")
            }
        }
    }
    when (result) {
        is SlotAnalysisResult.Calculated -> {
            val a = result.analysis
            Card(colors = CardDefaults.cardColors(containerColor = PanelRaised), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("CALCULATED FROM ENTERED OUTCOME MODEL", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    ResultRow("Theoretical RTP", "${slotFmt(a.theoreticalRtpPercent)}%")
                    ResultRow("Any-return hit frequency", "${slotFmt(a.anyReturnHitFrequencyPercent)}%")
                    ResultRow("Profit-making hit frequency", "${slotFmt(a.profitHitFrequencyPercent)}%")
                    ResultRow("Expected net per spin", slotMoney(a.expectedNetPerSpin), if (a.expectedNetPerSpin >= 0) Good else Warning)
                    Text("These figures are only as reliable as the probabilities entered. They are not observed machine performance or a prediction of the next spin.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        is SlotAnalysisResult.Incomplete -> InfoCard("Probability not established", result.reason)
    }
    InfoCard("Paytable-only mode", "When a cabinet shows symbol payouts but not reel weights, outcome frequencies, or complete bonus math, Copilot can record and compare the payouts but cannot honestly calculate exact RTP or hit frequency.")
    InfoCard("What counts as a hit?", "Any-return frequency includes every spin that returns something, even less than the wager. Profit-making frequency counts only outcomes returning more than the wager. Neither is the same as RTP.")
}

@Composable
private fun SlotNumberField(label: String, value: String, onValue: (String) -> Unit, hint: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValue(it.filter { c -> c.isDigit() || c == '.' }.take(12)) },
        label = { Text(label) }, placeholder = { Text(hint) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}
private fun slotFmt(value: Double): String = String.format(java.util.Locale.CANADA, "%.2f", value)
private fun slotMoney(value: Double): String = String.format(java.util.Locale.CANADA, "%.2f", value)
