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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF10131D)
private val Panel = Color(0xFF202638)
private val Gold = Color(0xFFFFC86B)
private val Muted = Color(0xFFB8BECF)
private val Soft = Color(0xFF9AA4B8)

private enum class PlayerTab(val label: String) {
    HOME("Home"), GAMES("Games"), REWARDS("Rewards"), ACCOUNT("Account")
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
    var notice by remember { mutableStateOf("Demo experience • provider connection not configured") }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Night, contentColor = Color(0xFFF3F4F8)) {
            Scaffold(
                containerColor = Night,
                bottomBar = {
                    NavigationBar(containerColor = Panel, contentColor = Gold) {
                        PlayerTab.values().forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Text(listOf("⌂", "◇", "✧", "●")[index], fontSize = 18.sp) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("COPILOT 888", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Black)
                            Text("Your player companion", color = Muted, fontSize = 12.sp)
                        }
                        Text("DEMO", color = Night, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                            modifier = Modifier.background(Gold, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                    when (PlayerTab.values()[selectedTab]) {
                        PlayerTab.HOME -> HomeScreen(
                            notice = notice,
                            onGames = { selectedTab = PlayerTab.GAMES.ordinal },
                            onSignIn = { notice = "Secure player sign-in will be enabled after an authorized operator backend is connected." }
                        )
                        PlayerTab.GAMES -> GamesScreen()
                        PlayerTab.REWARDS -> RewardsScreen()
                        PlayerTab.ACCOUNT -> AccountScreen(
                            notice = notice,
                            onSignIn = { notice = "Secure player sign-in will be enabled after an authorized operator backend is connected." },
                            onResponsiblePlay = { notice = "Responsible-play tools must be connected to the licensed operator account before they can be changed." }
                        )
                    }
                    Text(
                        notice,
                        color = Soft,
                        fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    )
                    Text(
                        "Independent prototype. No real-money play, deposits, withdrawals, or live account data are enabled.",
                        color = Soft,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(notice: String, onGames: () -> Unit, onSignIn: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("WELCOME BACK", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Your games. Your account. Your pace.", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("Explore the player experience and find your way around the lobby.", color = Muted, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onGames, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night)) {
                    Text("Explore games")
                }
                Button(onClick = onSignIn, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF354057))) {
                    Text("Sign in")
                }
            }
        }
    }
    SectionTitle("PLAYER SHORTCUTS")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ShortcutCard("Game lobby", "Browse catalogue", Modifier.weight(1f), onGames)
        ShortcutCard("My account", "Sign-in required", Modifier.weight(1f), onSignIn)
    }
    ResponsiblePlayCard()
}

@Composable
private fun GamesScreen() {
    var category by remember { mutableStateOf("All games") }
    val categories = listOf("All games", "Slots", "Live casino", "Table games", "Other")
    SectionTitle("GAME LOBBY")
    Text("Choose a category", color = Muted, fontSize = 13.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        categories.take(3).forEach { item ->
            FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item) })
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        categories.drop(3).forEach { item ->
            FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item) })
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("◇", color = Gold, fontSize = 32.sp)
            Text("Your game catalogue will appear here", fontWeight = FontWeight.Bold)
            Text("No provider catalogue is connected. Game titles, availability, and launch links will only be displayed from an approved operator/provider feed.", color = Muted, fontSize = 12.sp)
            Text("Selected category: $category", color = Gold, fontSize = 11.sp)
        }
    }
    Text("No sample titles or fake availability are shown in this prototype.", color = Soft, fontSize = 11.sp)
}

@Composable
private fun RewardsScreen() {
    SectionTitle("REWARDS")
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Your offers, in one place", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Promotions and reward eligibility will be loaded from the connected operator. Terms, wagering requirements, expiry dates, and opt-in status must be shown before a player accepts an offer.", color = Muted, fontSize = 12.sp)
            Text("No active offers available in demo mode.", color = Soft, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AccountScreen(notice: String, onSignIn: () -> Unit, onResponsiblePlay: () -> Unit) {
    SectionTitle("PLAYER ACCOUNT")
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Not signed in", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Sign-in, identity verification, balance, and transaction history require a secure connection to the authorized operator.", color = Muted, fontSize = 12.sp)
            Button(onClick = onSignIn, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night)) {
                Text("Continue to secure sign-in")
            }
        }
    }
    ResponsiblePlayCard(onManage = onResponsiblePlay)
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Privacy & security", color = Gold, fontWeight = FontWeight.Bold)
            Text("The Android client will not store provider private keys or directly process wallet transactions. Account data must be retrieved through authenticated, server-side APIs.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ResponsiblePlayCard(onManage: (() -> Unit)? = null) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF263044))) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PLAY YOUR WAY — STAY IN CONTROL", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("Time limits • Spend limits • Take a break • Self-exclusion", color = Color(0xFFE5E9F2), fontSize = 13.sp)
            Text("These protections must be enforced by the licensed operator, not just displayed by this app.", color = Muted, fontSize = 11.sp)
            if (onManage != null) {
                Button(onClick = onManage, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF354057))) {
                    Text("Manage responsible-play tools")
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun ShortcutCard(title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Panel),
        onClick = onClick
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}
