package com.example.forgepath.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeployQuizScreen() {
    var quizName by remember { mutableStateOf("") }
    var deployStatus by remember { mutableStateOf("IDLE") } // IDLE, DEPLOYING, ACTIVE
    val coroutineScope = rememberCoroutineScope()
    
    val liveCode = "782415"

    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            Text("DEPLOY MISSION (QUIZ)", style = Typography.headlineMedium, color = PrimaryViolet)
            Spacer(modifier = Modifier.height(32.dp))

            if (deployStatus == "IDLE") {
                ClayPanel(
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("New Quiz Details", style = Typography.titleLarge, color = TextDark)
                        TextField(
                            value = quizName,
                            onValueChange = { quizName = it },
                            label = { Text("Quiz Subject", color = TextMuted) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceWhite,
                                unfocusedContainerColor = SurfaceWhite,
                                focusedIndicatorColor = PrimaryViolet,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))

                        PrimaryClayButton(
                            text = "Generate Mission Code",
                            onClick = {
                                coroutineScope.launch {
                                    deployStatus = "DEPLOYING"
                                    delay(1500)
                                    deployStatus = "ACTIVE"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else if (deployStatus == "DEPLOYING") {
                ClayPanel(
                    modifier = Modifier.size(200.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryViolet)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Syncing Offline Mesh...", color = TextMuted)
                    }
                }
            } else { // ACTIVE
                ClayPanel(
                    modifier = Modifier.fillMaxWidth().height(400.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("MISSION CODE", style = Typography.labelLarge, color = TextMuted)
                            Text(liveCode, style = Typography.displayLarge, color = PrimaryViolet, textAlign = TextAlign.Center)
                            Text("Share this 6-digit code with your class", style = Typography.bodyMedium, color = TextMuted)
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("45", style = Typography.headlineLarge, color = SuccessGreen)
                                Text("Joined", style = Typography.labelMedium, color = TextMuted)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Offline First", style = Typography.headlineSmall, color = SecondaryCoral)
                                Text("Mesh Active", style = Typography.labelMedium, color = TextMuted)
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        PrimaryClayButton(
                            text = "START QUIZ NOW",
                            onClick = { /* TODO Dashboard Navigation */ },
                            color = WarningRed,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
