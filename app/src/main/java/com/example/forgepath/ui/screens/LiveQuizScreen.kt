package com.example.forgepath.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveQuizScreen(onSyncSuccess: () -> Unit, onSyncFail: () -> Unit) {
    var code by remember { mutableStateOf("") }
    var syncStatus by remember { mutableStateOf("WAITING") }
    val coroutineScope = rememberCoroutineScope()

    val spinAnim = rememberInfiniteTransition(label = "sync_spin")
    val rotation by spinAnim.animateFloat(
        initialValue = 0f,
        targetValue = if (syncStatus == "SYNCING") 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing)
        ),
        label = "sync_spin"
    )

    val peers = listOf("Arjun", "Sana", "Vikram", "Riya", "Deepak (You)")

    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (syncStatus == "JOINED") Arrangement.Top else Arrangement.Center
        ) {
            if (syncStatus != "JOINED") {
                Text(
                    "LIVE QUIZ MISSION",
                    style = Typography.headlineMedium,
                    color = PrimaryViolet
                )
                Spacer(modifier = Modifier.height(32.dp))

                ClayPanel(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(300.dp),
                    shape = RoundedCornerShape(32.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(
                            text = "Enter Mission Code",
                            color = TextDark,
                            style = Typography.titleLarge,
                            textAlign = TextAlign.Center
                        )

                        // Custom Styled OTP-like Code Input
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            code.padEnd(6, '•').forEach { char ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp, 50.dp)
                                        .claymorphism(RoundedCornerShape(8.dp), backgroundColor = PaperBackground),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = char.toString(), style = Typography.headlineSmall, color = PrimaryViolet)
                                }
                            }
                        }

                        TextField(
                            value = code,
                            onValueChange = { if (it.length <= 6) code = it.filter { char -> char.isDigit() } },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(0.1f) // Hidden input field
                        )

                        if (syncStatus == "SYNCING") {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth().height(4.dp),
                                color = PrimaryViolet,
                                trackColor = PaperBackground
                            )
                        } else if (syncStatus == "ERROR") {
                            Text(text = "❌ Invalid Signal", color = WarningRed, style = Typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                PrimaryClayButton(
                    text = "JOIN MESH",
                    onClick = {
                        coroutineScope.launch {
                            syncStatus = "SYNCING"
                            delay(2000)
                            if (code == "782415") {
                                syncStatus = "JOINED"
                            } else {
                                syncStatus = "ERROR"
                                delay(1500)
                                syncStatus = "IDLE"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(0.8f)
                )
            } else {
                // Functional Lobby State
                Spacer(modifier = Modifier.height(48.dp))
                Text("WAITING FOR COMMAND", style = Typography.headlineSmall, color = PrimaryViolet)
                Text("Mission Code: 782415", color = TextMuted, style = Typography.bodyLarge)

                Spacer(modifier = Modifier.height(32.dp))

                ClayPanel(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(32.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp).fillMaxSize()) {
                        Text("Joined Peers", style = Typography.titleMedium, color = TextDark)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(peers) { peer ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .claymorphism(RoundedCornerShape(12.dp), backgroundColor = PaperBackground),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(peer, style = Typography.labelLarge, color = TextDark)
                                }
                            }
                        }
                        
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Sync Stable • Mesh Node #42",
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = SuccessGreen,
                            style = Typography.labelSmall
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                PrimaryClayButton(
                    text = "LEAVE MISSION",
                    onClick = { syncStatus = "IDLE"; code = "" },
                    color = WarningRed,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
