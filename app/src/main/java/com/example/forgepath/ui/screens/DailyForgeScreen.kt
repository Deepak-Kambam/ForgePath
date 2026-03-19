package com.example.forgepath.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

data class Challenge(val title: String, val difficulty: String, val points: Int, val isCompleted: Boolean)

@Composable
fun DailyForgeScreen(onBack: () -> Unit) {
    val challenges = listOf(
        Challenge("Quantum Quick-fire", "Hard", 500, true),
        Challenge("Force & Motion Blitz", "Medium", 250, false),
        Challenge("Optics Marathon", "Easy", 100, false)
    )

    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ForgeTopBar(title = "", onBackClick = onBack)
            
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "DAILY FORGE",
                    style = Typography.headlineLarge,
                    color = DeepBlack,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 24.dp, start = 8.dp),
                    letterSpacing = (-1.5).sp
                )

            // Progress Overview
            ClayPanel(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                shape = RoundedCornerShape(32.dp)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp).fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Day's Completion", style = Typography.labelSmall, color = TextMuted)
                        Text("33% Mastered", style = Typography.headlineMedium, color = DeepBlack, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("2/3 Challenges Left", color = SecondaryCoral, style = Typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { 0.33f },
                            modifier = Modifier.size(80.dp),
                            color = PrimaryViolet,
                            strokeWidth = 8.dp,
                            trackColor = PaperBackground
                        )
                        Icon(Icons.Filled.FlashOn, contentDescription = null, tint = PrimaryViolet)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "Missions for Today",
                style = Typography.titleLarge,
                color = DeepBlack,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 16.dp)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(challenges) { challenge ->
                    ChallengeItem(challenge)
                }
            }
          }
        }
    }
}

@Composable
fun ChallengeItem(challenge: Challenge) {
    ClayPanel(
        modifier = Modifier.fillMaxWidth().height(110.dp),
        shape = RoundedCornerShape(24.dp),
        backgroundColor = if (challenge.isCompleted) SuccessGreen.copy(alpha = 0.05f) else SurfaceWhite
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(challenge.title, style = Typography.titleMedium, color = DeepBlack, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.background(if (challenge.difficulty == "Hard") WarningRedTint else PrimaryVioletTint, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                        Text(challenge.difficulty, color = if (challenge.difficulty == "Hard") WarningRed else PrimaryViolet, style = Typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("•", color = TextMuted)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${challenge.points} XP", color = SecondaryCoral, style = Typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }

            if (challenge.isCompleted) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
            } else {
                PrimaryClayButton(
                    text = "START",
                    onClick = { /* TODO */ },
                    modifier = Modifier.wrapContentSize(),
                    color = PrimaryViolet
                )
            }
        }
    }
}
