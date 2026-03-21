package com.example.forgepath.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MockTestConfigScreen(onBack: () -> Unit) {
    var selectedType by remember { mutableIntStateOf(0) }
    var selectedDuration by remember { mutableIntStateOf(1) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val mockTypes = listOf("Subject-wise", "Mixed PCM", "JEE Main Style", "JEE Advanced Style")
    val durations = listOf("15 min", "30 min", "45 min", "90 min")
    val durationMinutes = listOf(15, 30, 45, 90)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathLargeTopAppBar(
                title = "Mock Simulator",
                onBackClick = onBack,
                scrollBehavior = scrollBehavior
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        TactileBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
            ) {
                // Main content
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                // Simulation Parameters
                Spacer(modifier = Modifier.height(32.dp))

                // Mock test type
                Text("TEST TYPE", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), modifier = Modifier.padding(start = 8.dp, bottom = 12.dp))

                mockTypes.forEachIndexed { index, type ->
                    val isSelected = selectedType == index
                    val typeColor = when (index) {
                        0 -> PrimaryBlue
                        1 -> AccentIndigo
                        2 -> SecondaryCyan
                        else -> SuccessGreen
                    }

                    ClayPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .hapticClickable { selectedType = index },
                        shape = RoundedCornerShape(32.dp),
                        backgroundColor = if (isSelected) typeColor.copy(alpha = 0.1f) else null,
                        elevation = if (isSelected) 12.dp else 4.dp,
                        innerGlow = isSelected
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(typeColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    when (index) {
                                        0 -> Icons.AutoMirrored.Filled.MenuBook
                                        1 -> Icons.Filled.Shuffle
                                        else -> Icons.Default.Stars
                                    },
                                    contentDescription = null,
                                    tint = typeColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(type, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Black)
                                Text(
                                    when (index) {
                                        0 -> "Physics, Chemistry, or Mathematics"
                                        1 -> "All subjects combined"
                                        2 -> "JEE Main pattern with negative marking"
                                        else -> "JEE Advanced multi-correct & numerical pattern"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Duration
                Text("DURATION", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), modifier = Modifier.padding(start = 8.dp, bottom = 12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                ) {
                    durations.forEachIndexed { index, duration ->
                        SubjectChip(
                            text = duration,
                            isSelected = selectedDuration == index,
                            onClick = { selectedDuration = index },
                            accentColor = AccentIndigo
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Mock test preview card
                ClayPanel(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    backgroundColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    elevation = 8.dp,
                    innerGlow = true
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Test Configuration Preview", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Type", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(mockTypes[selectedType], style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Duration", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(durations[selectedDuration], style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Questions", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text("~${durationMinutes[selectedDuration] / 2}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Penalties", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(if (selectedType >= 2) "NEGATIVE" else "NONE", style = MaterialTheme.typography.bodyMedium, color = if (selectedType >= 2) WarningRed else SuccessGreen, fontWeight = FontWeight.Black)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            // Start button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp)
            ) {
                PrimaryClayButton(
                    text = "INITIATE SIMULATION",
                    onClick = { /* TODO: Navigate to exam screen */ },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    color = AccentIndigo,
                    icon = Icons.Default.RocketLaunch
                )
            }
            }
        }
    }
}
