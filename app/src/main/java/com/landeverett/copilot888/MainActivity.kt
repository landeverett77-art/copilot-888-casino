package com.landeverett.copilot888

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Copilot888App() }
    }
}

@Composable
private fun Copilot888App() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF10131D),
            contentColor = Color(0xFFF3F4F8)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("COPILOT 888", color = Color(0xFFFFC86B), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Casino companion • Android foundation", color = Color(0xFFB8BECF), fontSize = 13.sp)
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202638))) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Project status", fontWeight = FontWeight.Bold, color = Color(0xFFFFD58A))
                        Text("Android shell and build pipeline are being established.")
                        Text("Provider connection: not configured")
                        Text("Game catalogue: not connected")
                        Text("Account and wallet functions: not implemented")
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202638))) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Copilot workspace", fontWeight = FontWeight.Bold, color = Color(0xFFFFD58A))
                        Text("This screen is a neutral integration shell. Quantization/readout workflows and the intended operator or provider role still need to be defined before feature wiring.")
                    }
                }
                Text(
                    "No API credentials, private signing keys, payment details, or real-money transaction logic are stored in this Android client.",
                    color = Color(0xFF9AA4B8),
                    fontSize = 11.sp
                )
            }
        }
    }
}
