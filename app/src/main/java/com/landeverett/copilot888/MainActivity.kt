package com.landeverett.copilot888

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Night = Color(0xFF10131D)
private val Panel = Color(0xFF202638)
private val PanelRaised = Color(0xFF293247)
private val Gold = Color(0xFFFFC86B)
private val Muted = Color(0xFFB8BECF)
private val Soft = Color(0xFF9AA4B8)
private val Good = Color(0xFF6BE0B2)
private val Warning = Color(0xFFFFA56B)

private enum class ToolTab(val label: String) {
    DASHBOARD("Home"), ANALYZE("Analyze"), STRATEGY("Strategy"), TRACKER("Tracker"), LEARN("Learn")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Copilot888App() }
    }
}

@Composable
private fun Copilot888App() {
    var selectedTab by remember { mutableIntStateOf(0) }
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Night, contentColor = Color(0xFFF3F4F8)) {
            Scaffold(
                containerColor = Night,
                bottomBar = {
                    NavigationBar(containerColor = Panel, contentColor = Gold) {
                        ToolTab.values().forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Text(listOf("⌂", "⌁", "◇", "◷", "ⓘ")[index], fontSize = 18.sp) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("COPILOT 888", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Black)
                            Text("Gambling math • decision support", color = Muted, fontSize = 12.sp)
                        }
                        Text("DECISION DESK", color = Night, fontWeight = FontWeight.Bold, fontSize = 9.sp,
                            modifier = Modifier.background(Gold, RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                    when (ToolTab.values()[selectedTab]) {
                        ToolTab.DASHBOARD -> DashboardScreen(
                            onAnalyze = { selectedTab = 1 },
                            onStrategy = { selectedTab = 2 },
                            onTracker = { selectedTab = 3 },
                            onLearn = { selectedTab = 4 }
                        )
                        ToolTab.ANALYZE -> AnalyzeScreen()
                        ToolTab.STRATEGY -> StrategyScreen()
                        ToolTab.TRACKER -> TrackerScreen()
                        ToolTab.LEARN -> LearnScreen()
                    }
                    Text("Analysis only. No outcome prediction, guaranteed win, or automatic betting. Use only money you can afford to lose.", color = Soft, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    onAnalyze: () -> Unit,
    onStrategy: () -> Unit,
    onTracker: () -> Unit,
    onLearn: () -> Unit
) {
    SectionTitle("YOUR DECISION DASHBOARD")
    Text("A clear view of the numbers before you make a decision.", color = Muted, fontSize = 13.sp)

    Card(colors = CardDefaults.cardColors(containerColor = PanelRaised), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("COPILOT OVERVIEW", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Think in probabilities.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Text("888", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Black)
            }
            Text("Compare the price, check your estimate, and understand the risk. Copilot supports the decision — it does not predict the result.", color = Muted, fontSize = 12.sp)
            Button(
                onClick = onAnalyze,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) { Text("OPEN ODDS ANALYZER", fontWeight = FontWeight.Bold) }
        }
    }

    SectionTitle("AT A GLANCE")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        DashboardMetric("SESSION", "Not started", "No active session", Modifier.weight(1f))
        DashboardMetric("RECORDS", "0", "No bets logged", Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        DashboardMetric("VALUE CHECK", "Ready", "Enter odds to begin", Modifier.weight(1f))
        DashboardMetric("LIMITS", "Set first", "Choose a stop point", Modifier.weight(1f))
    }

    SectionTitle("TOOLS")
    DashboardAction("01", "Odds & expected value", "Check break-even probability and expected return.", "OPEN ANALYZER", onAnalyze)
    DashboardAction("02", "Strategy workspace", "Rule-specific decision support for blackjack, poker and sports odds.", "VIEW STRATEGY", onStrategy)
    DashboardAction("03", "Session tracker", "Keep time, spend and stop limits visible.", "OPEN TRACKER", onTracker)
    DashboardAction("04", "Learn the numbers", "Understand house edge, probability and independent outcomes.", "LEARN", onLearn)

    SectionTitle("QUICK INSIGHT")
    InfoCard("A better decision starts with a fair comparison", "At decimal odds of 2.00, the break-even win probability is 50% before considering other costs. Your own probability estimate must be realistic and evidence-based.")
}

@Composable
private fun DashboardMetric(label: String, value: String, detail: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(15.dp)) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, color = Soft, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun DashboardAction(number: String, title: String, description: String, action: String, onClick: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(15.dp)) {
        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(number, color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Black)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(description, color = Muted, fontSize = 10.sp)
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF39445B), contentColor = Gold),
                shape = RoundedCornerShape(10.dp)
            ) { Text(action, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun AnalyzeScreen() {
    var stakeText by remember { mutableStateOf("10") }
    var oddsText by remember { mutableStateOf("2.00") }
    var probabilityText by remember { mutableStateOf("55") }
    val stake = stakeText.toDoubleOrNull()?.takeIf { it > 0.0 }
    val odds = oddsText.toDoubleOrNull()?.takeIf { it > 1.0 }
    val probability = probabilityText.toDoubleOrNull()?.takeIf { it in 0.0..100.0 }
    val valid = stake != null && odds != null && probability != null
    val p = (probability ?: 0.0) / 100.0
    val breakEven = odds?.let { 100.0 / it }
    val expected = if (valid) stake!! * (p * (odds!! - 1.0) - (1.0 - p)) else null
    val returnPct = if (valid) expected!! / stake!! * 100.0 else null
    val netWin = if (valid) stake!! * (odds!! - 1.0) else null

    SectionTitle("BET VALUE ANALYZER")
    Text("Compare your estimated chance of winning with the odds being offered.", color = Muted, fontSize = 13.sp)
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NumberField("Stake", stakeText, { stakeText = it }, "Amount")
            NumberField("Decimal odds", oddsText, { oddsText = it }, "e.g. 2.00")
            NumberField("Your estimated win probability (%)", probabilityText, { probabilityText = it }, "0–100")
            Text("Enter decimal odds (total return ÷ stake). Your probability estimate is an input, not a prediction generated by Copilot.", color = Soft, fontSize = 11.sp)
        }
    }
    if (valid) {
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF263044))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("MATHEMATICAL READOUT", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                ResultRow("Break-even probability", "${fmt(breakEven!!)}%")
                ResultRow("Your estimate", "${fmt(probability!!)}%")
                ResultRow("Potential net win", fmtMoney(netWin!!))
                ResultRow("Expected value per bet", fmtMoney(expected!!), if (expected!! >= 0) Good else Warning)
                ResultRow("Expected return on stake", "${fmt(returnPct!!)}%", if (returnPct!! >= 0) Good else Warning)
                val edge = probability!! - breakEven!!
                Text(
                    if (edge > 0.0) "Your estimate is ${fmt(edge)} percentage points above break-even. This is only a potential mathematical edge if your estimate is accurate."
                    else "Your estimate is ${fmt(kotlin.math.abs(edge))} percentage points below break-even. The offered price does not reach break-even using your estimate.",
                    color = if (edge > 0.0) Good else Warning, fontSize = 12.sp, fontWeight = FontWeight.Medium
                )
            }
        }
    } else {
        InfoCard("Check your inputs", "Stake must be positive, decimal odds must be greater than 1.00, and probability must be between 0 and 100.")
    }
    InfoCard("What this can and cannot do", "Copilot can compare supplied odds and probability estimates. It cannot predict random casino outcomes or make a negative-expectation game profitable.")

    SlotAnalysisScreen()
}

@Composable
private fun StrategyScreen() {
    SectionTitle("STRATEGY WORKSPACE")
    InfoCard("Blackjack", "Add rule-specific basic strategy charts and hand analysis. Recommendations depend on deck count, dealer soft-17 rule, doubling, splitting, and surrender rules.")
    InfoCard("Poker", "Add hand-equity calculations using known cards and opponent ranges. Equity is a probability estimate, not a guarantee of winning a hand.")
    InfoCard("Sports & event odds", "Compare decimal, fractional, and American odds; remove bookmaker margin; compare prices across sources when reliable odds feeds are connected.")
    InfoCard("Slots & roulette", "These are chance-based games. A history of spins or results does not reveal a predictable next outcome.")
}

@Composable
private fun TrackerScreen() {
    SectionTitle("SESSION TRACKER")
    InfoCard("Session records", "Add a private, on-device log of session time, amount wagered, net result, and preset stop limits. It should not encourage chasing losses or automatically increase stakes.")
    InfoCard("Budget boundary", "A stop limit is a safety boundary, not a strategy for recovering losses. Never raise it to chase a result.")
}

@Composable
private fun LearnScreen() {
    SectionTitle("HOW TO READ THE NUMBERS")
    InfoCard("Implied probability", "For decimal odds, break-even probability = 1 ÷ decimal odds. At 2.00 odds, the break-even probability is 50%.")
    InfoCard("Expected value", "EV = p × net win − (1 − p) × stake. It is an average over many comparable bets, not a promise about the next result.")
    InfoCard("House edge", "The house edge is the operator's long-run mathematical advantage. Compare game rules and payouts before play; don't assume a recent losing streak means a win is due.")
    InfoCard("Independent outcomes", "Slots and roulette spins are independent random events. Previous outcomes do not make a particular next outcome more likely.")
}

@Composable
private fun NumberField(label: String, value: String, onValue: (String) -> Unit, hint: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValue(input.filter { it.isDigit() || it == '.' }.take(12)) },
        label = { Text(label) }, placeholder = { Text(hint) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color = Color.White) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(body, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

private fun fmt(value: Double): String = String.format(Locale.CANADA, "%.2f", value)
private fun fmtMoney(value: Double): String = String.format(Locale.CANADA, "%.2f", value)
