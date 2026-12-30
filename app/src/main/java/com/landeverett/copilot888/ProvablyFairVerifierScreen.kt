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
internal fun ProvablyFairVerifierScreen() {
    var serverSeed by remember { mutableStateOf("") }
    var clientSeed by remember { mutableStateOf("") }
    var nonce by remember { mutableStateOf("1") }
    var publishedHash by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ProvablyFairResult?>(null) }
    var error by remember { mutableStateOf("") }
    var commitmentMatches by remember { mutableStateOf<Boolean?>(null) }
    SectionTitle("PROVABLY FAIR DICE VERIFIER")
    Text("Recalculate a disclosed 0.00–99.99 dice result from its server seed, client seed and nonce.", color = Muted, fontSize = 12.sp)
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlinedTextField(value = serverSeed, onValueChange = { serverSeed = it; result = null; commitmentMatches = null }, label = { Text("Revealed server seed") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = clientSeed, onValueChange = { clientSeed = it; result = null }, label = { Text("Client seed") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nonce, onValueChange = { nonce = it.filter(Char::isDigit).take(18); result = null }, label = { Text("Nonce") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = publishedHash, onValueChange = { publishedHash = it; commitmentMatches = null }, label = { Text("Published server-seed SHA-256 (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                val n = nonce.toLongOrNull()
                val calculated = if (n != null) ProvablyFairMath.calculate(serverSeed, clientSeed, n) else null
                if (calculated == null) {
                    error = "Enter a non-empty server seed, client seed and valid non-negative nonce."
                    result = null
                    commitmentMatches = null
                } else {
                    result = calculated
                    error = ""
                    commitmentMatches = if (publishedHash.isBlank()) null
                        else ProvablyFairMath.verifyCommitment(serverSeed, publishedHash)
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("VERIFY DICE RESULT") }
            if (error.isNotBlank()) Text(error, color = Warning, fontSize = 12.sp)
            result?.let { value ->
                Text("RECALCULATED RESULT", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(String.format(java.util.Locale.CANADA, "%.2f", value.roll), color = Good, fontSize = 30.sp, fontWeight = FontWeight.Black)
                ResultRow("Accepted hash chunk", value.acceptedChunk)
                ResultRow("Server seed SHA-256", value.serverSeedSha256)
                commitmentMatches?.let { matches ->
                    ResultRow("Published commitment", if (matches) "MATCH" else "MISMATCH", if (matches) Good else Warning)
                }
                Text("Compare the recalculated number with the casino's disclosed round result. A commitment match only shows that the revealed seed matches the supplied hash; it does not independently certify the operator, game implementation, or payout.", color = Muted, fontSize = 11.sp)
            }
        }
    }
    InfoCard("Important limitation", "This verifier implements the documented HMAC-SHA512 dice algorithm from Gambling Tech. Use it only when the site explicitly documents this exact algorithm, message format, seed encoding and nonce convention. Other provably-fair systems may use different rules.")
}
