package com.example.forgepath.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.LinearProgressIndicator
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

data class Lesson(val title: String, val progress: Float, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun AILearnScreen(onBack: () -> Unit) {
    val lessons = listOf(
        Lesson("Quantum Entanglement", 0.8f, Icons.Filled.Hub),
        Lesson("Stellar Evolution", 0.45f, Icons.Filled.WbSunny),
        Lesson("Neural Networks", 0.2f, Icons.Filled.Psychology)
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
                    "AI LEARN",
                    style = Typography.headlineLarge,
                    color = DeepBlack,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 24.dp, start = 8.dp),
                    letterSpacing = (-1.5).sp
                )

            ClayPanel(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp).fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(60.dp).claymorphism(RoundedCornerShape(16.dp), backgroundColor = PrimaryOrangeTint),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = PrimaryOrange)
                    }
                    Spacer(modifier = Modifier.width(24.dp))
                    Column {
                        Text("Current Quest", style = Typography.labelSmall, color = TextMuted)
                        Text("Advanced Astrophysics", style = Typography.titleLarge, color = DeepBlack, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { 0.65f },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = PrimaryOrange,
                            trackColor = PaperBackground
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text("Upcoming Forges", style = Typography.titleLarge, color = DeepBlack, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.Start).padding(bottom = 16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(lessons) { lesson ->
                    ClayPanel(
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.Icon(lesson.icon, contentDescription = null, tint = SecondaryAmber)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(lesson.title, style = Typography.titleMedium, color = DeepBlack, fontWeight = FontWeight.Bold)
                            }
                            Text("${(lesson.progress * 100).toInt()}%", style = Typography.labelLarge, color = TextMuted)
                        }
                    }
                }
            }
          }
        }
    }
}
