package com.example.forgepath.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val user = viewModel.user
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathLargeTopAppBar(
                title = "Settings",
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
                    .padding(horizontal = 24.dp)
            ) {
                // Appearance Section
                SettingsSection("VISUAL MISSION CONTROL")
                SettingsToggleItem(
                    icon = Icons.Filled.DarkMode,
                    title = "Deep Space Dark Mode",
                    subtitle = "OLED optimized zinc theme",
                    isChecked = user.isDarkMode,
                    onToggle = { viewModel.toggleDarkMode(it) }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                SettingsToggleItem(
                    icon = Icons.Filled.Vibration,
                    title = "Tactile Feedback",
                    subtitle = "Realistic haptic responses",
                    isChecked = user.hapticFeedbackEnabled,
                    onToggle = { viewModel.toggleHaptics(it) }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Notifications
                SettingsSection("COMMUNICATIONS")
                SettingsToggleItem(
                    icon = Icons.Filled.Notifications,
                    title = "Flight Notifications",
                    subtitle = "Mission departure reminders",
                    isChecked = true, // Simplified for MVP
                    onToggle = { }
                )
                
                Spacer(modifier = Modifier.height(32.dp))

                // Exam preferences
                SettingsSection("TARGET PARAMETERS")
                val exams = listOf("JEE MAIN ONLY", "JEE ADVANCED ONLY", "BOTH (MAIN & ADVANCED)")
                val examValues = listOf("jee_main", "jee_advanced", "jee")
                
                exams.forEachIndexed { index, title ->
                    val isSelected = user.targetExam == examValues[index]
                    ClayPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .hapticClickable { viewModel.updateTargetExam(examValues[index]) },
                        shape = RoundedCornerShape(24.dp),
                        backgroundColor = if (isSelected) PrimaryBlue.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                        elevation = if (isSelected) 8.dp else 2.dp,
                        innerGlow = isSelected
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryBlue)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                title, 
                                style = MaterialTheme.typography.titleSmall, 
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant, 
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Data management
                SettingsSection("SYSTEM PURGE")
                SettingsActionItem(
                    icon = Icons.Filled.RestartAlt,
                    title = "Reset All Progress",
                    subtitle = "This cannot be undone",
                    color = WarningRed,
                    onClick = { viewModel.resetProgress() }
                )
                
                Spacer(modifier = Modifier.height(48.dp))

                // App info
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .glassPanel(RoundedCornerShape(18.dp), elevation = 4.dp, backgroundColor = SurfaceDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("JEEPath v1.2.4", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Black)
                    Text("ALPHA MISSION CONTROL", style = MaterialTheme.typography.labelSmall, color = TextMuted, letterSpacing = 2.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
    )
}

@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    ClayPanel(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        shape = RoundedCornerShape(14.dp),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(PrimaryBlue.copy(alpha = 0.08f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = PrimaryText, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MutedText)
            }
            Switch(
                checked = isChecked,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = PrimaryBlue,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}

@Composable
private fun SettingsActionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .hapticClickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.08f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MutedText, modifier = Modifier.size(20.dp))
        }
    }
}
