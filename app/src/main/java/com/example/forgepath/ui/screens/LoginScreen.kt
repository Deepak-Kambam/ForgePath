package com.example.forgepath.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

// Shake modifier helper
fun Modifier.shake(offset: Float, count: Int = 3): Modifier = this.offset(x = (offset * count).dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    var shakeOffset by remember { mutableStateOf(0f) }
    var shakeCount by remember { mutableStateOf(0) }
    var loginAttempts by remember { mutableStateOf(0) }
    var isBlocked by remember { mutableStateOf(false) }
    var collegeId by remember { mutableStateOf("") }
    
    val shakeAnim = remember { Animatable(0f) }
    
    suspend fun triggerShake() {
        shakeCount++
        loginAttempts++
        if (loginAttempts >= 3) {
            isBlocked = true
        } else {
            shakeAnim.animateTo(10f, animationSpec = tween(50))
            shakeAnim.animateTo(-10f, animationSpec = tween(50))
            shakeAnim.animateTo(10f, animationSpec = tween(50))
            shakeAnim.animateTo(-10f, animationSpec = tween(50))
            shakeAnim.animateTo(0f, animationSpec = tween(50))
        }
    }

    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ClayPanel(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.8f)
                    .offset(x = shakeAnim.value.dp),
                shape = RoundedCornerShape(32.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = "FORGE LOGIN",
                        style = Typography.displaySmall ?: Typography.headlineMedium,
                        color = DeepBlack,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TextField(
                            value = collegeId,
                            onValueChange = { collegeId = it },
                            label = { Text("College ID", color = TextMuted) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceWhite,
                                unfocusedContainerColor = SurfaceWhite,
                                focusedIndicatorColor = PrimaryViolet,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = PrimaryViolet,
                                focusedTextColor = DeepBlack,
                                unfocusedTextColor = DeepBlack
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color.White, RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (isBlocked) {
                            Box(modifier = Modifier.fillMaxWidth().background(WarningRedTint, RoundedCornerShape(8.dp)).padding(8.dp)) {
                                Text(
                                    "Forge locked. 15mins remaining",
                                    color = WarningRed,
                                    style = Typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        } else if (loginAttempts > 0) {
                            Text(
                                "Error: Login Decay. ${3 - loginAttempts} attempts left",
                                color = WarningRed,
                                style = Typography.labelLarge
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PrimaryClayButton(
                            text = "Strike the Anvil (Login)",
                            onClick = {
                                if (!isBlocked) {
                                    if (collegeId == "1234") {
                                        onLoginSuccess()
                                    } else {
                                        coroutineScope.launch {
                                            triggerShake()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            color = if (isBlocked) WarningRed else PrimaryViolet
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "[Google Sign-In Forge]",
                            color = PrimaryViolet,
                            style = Typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onLoginSuccess() }
                        )
                    }
                }
            }
        }
    }
}
