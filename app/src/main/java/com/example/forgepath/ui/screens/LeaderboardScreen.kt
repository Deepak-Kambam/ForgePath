package com.example.forgepath.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

@Composable
fun LeaderboardScreen(onBack: () -> Unit) {
    val ranking = listOf(
        "Arjun Mehra" to 12400,
        "Deepak Kambam" to 11850,
        "Sana Iyer" to 11200,
        "Vikram Seth" to 9800,
        "Riya Kapoor" to 8500,
        "Karthik Raja" to 8200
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
                    "FORGE LEADERS",
                    style = Typography.headlineLarge,
                    color = DeepBlack,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 24.dp, start = 8.dp),
                    letterSpacing = (-1.5).sp
                )

            // Top 3 Visual Podiums (Conceptual)
            Row(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                Podium(name = "Deepak", rank = 2, points = 11850, height = 100.dp)
                Podium(name = "Arjun", rank = 1, points = 12400, height = 130.dp, color = PrimaryViolet)
                Podium(name = "Sana", rank = 3, points = 11200, height = 80.dp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(ranking) { index, player ->
                    ClayPanel(
                        modifier = Modifier.fillMaxWidth().height(70.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("#${index + 1}", style = Typography.titleMedium, color = if (index < 3) PrimaryViolet else TextMuted, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(player.first, style = Typography.bodyLarge, color = DeepBlack, fontWeight = FontWeight.Medium)
                            }
                            Text("${player.second} FP", style = Typography.labelLarge, color = SecondaryCoral, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
          }
        }
    }
}

@Composable
fun Podium(name: String, rank: Int, points: Int, height: androidx.compose.ui.unit.Dp, color: Color = SecondaryCoral) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, style = Typography.labelSmall, color = DeepBlack, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        ClayPanel(
            modifier = Modifier.width(80.dp).height(height),
            backgroundColor = color.copy(alpha = 0.08f),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Text("$rank", style = Typography.headlineMedium, color = color, fontWeight = FontWeight.Black)
        }
    }
}
