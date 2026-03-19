package com.example.forgepath.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

data class ActiveClass(val name: String, val avgScore: Int, val activeStudents: Int)

@Composable
fun FacultyHomeScreen(onNavigateToDeployQuiz: () -> Unit) {
    val activeClasses = listOf(
        ActiveClass("Sem 3 - Physics II", 78, 45),
        ActiveClass("Sem 4 - Thermodynamics", 62, 38),
        ActiveClass("Sem 1 - Basic Electronics", 85, 120)
    )

    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            Text("FACULTY DASHBOARD", style = Typography.headlineMedium, color = PrimaryViolet)
            Spacer(modifier = Modifier.height(32.dp))

            // Quick Actions (Bento Grid)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BentoItem(
                    text = "Deploy Quiz",
                    icon = Icons.AutoMirrored.Filled.Send,
                    onClick = onNavigateToDeployQuiz,
                    accentColor = PrimaryViolet,
                    tint = PrimaryViolet.copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f).height(120.dp)
                )
                BentoItem(
                    text = "Reports",
                    icon = Icons.Filled.BarChart,
                    onClick = { /* TODO */ },
                    accentColor = SecondaryCoral,
                    tint = SecondaryCoral.copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f).height(120.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "Active Classes",
                style = Typography.titleLarge,
                color = DeepBlack,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 16.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(activeClasses) { cls ->
                    ClayPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(cls.name, style = Typography.titleMedium, color = DeepBlack, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("${cls.activeStudents} Students Active", style = Typography.bodyMedium, color = TextMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val color = if (cls.avgScore > 75) SuccessGreen else if (cls.avgScore > 60) SecondaryCoral else WarningRed
                                Text("${cls.avgScore}%", style = Typography.headlineMedium, color = color)
                                Text("Avg Score", style = Typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
