package com.example.forgepath.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

data class Skill(val name: String, val level: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val color: Color)

@Composable
fun ProgressPathScreen(onBack: () -> Unit) {
    val skills = listOf(
        Skill("Logic", "Level 14", Icons.Filled.Calculate, PrimaryViolet),
        Skill("Memory", "Level 8", Icons.Filled.SdStorage, SecondaryCoral),
        Skill("Speed", "Level 12", Icons.Filled.Speed, SuccessGreen),
        Skill("Focus", "Level 25", Icons.Filled.FilterTiltShift, Color(0xFFFFA000)),
        Skill("Ethics", "Level 5", Icons.Filled.Balance, Color(0xFF7B1FA2)),
        Skill("Creativity", "Level 3", Icons.Filled.Brush, Color(0xFFC2185B))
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
                    "MASTERY PROGRESS",
                    style = Typography.headlineLarge,
                    color = DeepBlack,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 24.dp, start = 8.dp),
                    letterSpacing = (-1.5).sp
                )

            ClayPanel(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                shape = RoundedCornerShape(32.dp),
                backgroundColor = SurfaceWhite
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Current Academic Rank", style = Typography.labelSmall, color = TextMuted)
                    Text("ELITE FORGER", style = Typography.headlineLarge, color = DeepBlack, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.background(SuccessGreenTint, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("Top 2% of your class", style = Typography.labelLarge, color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(skills) { skill ->
                    BentoItem(
                        text = "${skill.name}\n${skill.level}",
                        icon = skill.icon,
                        onClick = { /* Detail view */ },
                        accentColor = skill.color,
                        tint = skill.color.copy(alpha = 0.08f),
                        modifier = Modifier.height(140.dp)
                    )
                }
            }
          }
        }
    }
}
