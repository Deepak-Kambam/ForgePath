package com.example.forgepath.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

@Composable
fun ResultsScreen(
    score: Int = 0,
    total: Int = 10,
    history: String = "",
    onNavigateToCertificate: () -> Unit,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val scaleAnim = remember { Animatable(0f) }

    LaunchedEffect(key1 = true) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
    }

    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ForgeTopBar(title = "", onBackClick = onBack)
            
            Column(modifier = Modifier.padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "MISSION COMPLETE",
                    style = Typography.headlineLarge,
                    color = DeepBlack,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 24.dp, start = 8.dp),
                    letterSpacing = (-1.5).sp
                )

            // Score section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.scale(scaleAnim.value)
            ) {
                Text(
                    text = "$score/$total",
                    style = Typography.displayLarge.copy(fontSize = 72.sp),
                    color = Color(0xFFFFB300), // Pure Gold/Amber
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-4).sp
                )
                Text("⭐⭐⭐⭐🚀", fontSize = 32.sp)
                Text("Great Mission, Forger!", style = Typography.titleMedium, color = Color(0xFFFF8A00), fontWeight = FontWeight.ExtraBold)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Scrollable Answers list
            val historyList = remember(history) { history.split(",").filter { it.isNotEmpty() } }
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(historyList.size) { index ->
                    val isCorrect = historyList[index] == "1"
                    ResultCard(
                        isCorrect = isCorrect,
                        question = "MISSION TASK ${index + 1}",
                        details = if (isCorrect) "Perfect synchronization!" else "Calculations deviated. Re-sync suggested.",
                        accentColor = if (isCorrect) PrimaryOrange else WarningRed
                    )
                }
            }

            // CTAs with Safe Area Padding
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 32.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PrimaryClayButton(
                        text = "RE-SYNC",
                        onClick = { },
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFFF6B6B).copy(alpha = 0.8f) // Soft Coral
                    )
                    PrimaryClayButton(
                        text = "DAILY FORGE",
                        onClick = { },
                        modifier = Modifier.weight(1f),
                        color = PrimaryOrange
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                PrimaryClayButton(
                    text = "CLAIM MISSION PATCH (CERT)",
                    onClick = onNavigateToCertificate,
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    color = SecondaryAmber
                )
            }
            }
        }
    }
}

@Composable
fun ResultCard(isCorrect: Boolean, question: String, details: String, accentColor: Color) {
    ClayPanel(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        shape = RoundedCornerShape(28.dp),
        backgroundColor = if (isCorrect) SuccessGreenTint.copy(alpha = 0.05f) else WarningRedTint.copy(alpha = 0.05f),
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(52.dp).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isCorrect) {
                     Text("✅", fontSize = 24.sp)
                } else {
                     Text("❌", fontSize = 24.sp)
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(question, color = DeepBlack, style = Typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(details, color = TextMuted, style = Typography.bodyMedium)
            }
            if (!isCorrect) {
                 Icon(
                     imageVector = Icons.Filled.PlayArrow,
                     contentDescription = null,
                     tint = WarningRed.copy(alpha = 0.8f),
                     modifier = Modifier.size(28.dp)
                 )
            }
        }
    }
}
