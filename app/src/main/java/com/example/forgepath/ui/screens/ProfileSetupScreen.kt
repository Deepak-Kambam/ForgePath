package com.example.forgepath.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(onComplete: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var selectedStandard by remember { mutableIntStateOf(0) } // 0 = Class 11, 1 = Class 12
    var goal by remember { mutableIntStateOf(1) } // 0 = JEE Main, 1 = JEE Advanced, 2 = Both
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val standards = listOf("Class 11", "Class 12")
    val goals = listOf("JEE Mains", "JEE Advanced", "Both (Main & Advanced)")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathLargeTopAppBar(
                title = "Profile Protocol",
                subtitle = "Initialize Identity",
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
                Spacer(modifier = Modifier.height(32.dp))
                // Profile Section
                Text(
                    "Customize JEEPath to match your educational goals.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SecondaryText,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                // Input Fields
                SetupLabel("NAME")
                JEEPathTextField(value = name, onValueChange = { name = it }, placeholder = "Deepak Kambam", icon = Icons.Filled.Person)
                
                Spacer(modifier = Modifier.height(24.dp))

                SetupLabel("STANDARD")
                standards.forEachIndexed { index, std ->
                    val isSelected = selectedStandard == index
                    SelectionChip(std, isSelected) { selectedStandard = index }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                SetupLabel("DAILY GOAL")
                goals.forEachIndexed { index, g ->
                    val isSelected = goal == index
                    SelectionChip(g, isSelected) { goal = index }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            // CTA Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
            ) {
                PrimaryClayButton(
                    text = "CONTINUE TO JEEPath",
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    color = PrimaryBlue,
                    enabled = name.isNotBlank()
                )
            }
        }
    }
}

@Composable
private fun SetupLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MutedText,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
    )
}

@Composable
private fun JEEPathTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .glassPanel(RoundedCornerShape(16.dp), elevation = 4.dp, backgroundColor = CardSurface)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, color = MutedText, style = MaterialTheme.typography.bodyMedium) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = PrimaryBlue,
                    focusedTextColor = PrimaryText,
                    unfocusedTextColor = PrimaryText
                ),
                textStyle = MaterialTheme.typography.bodyMedium,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SelectionChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .hapticClickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else CardSurface,
        elevation = if (isSelected) 6.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text,
                color = if (isSelected) PrimaryBlue else PrimaryText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
            if (isSelected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            } else {
                Box(modifier = Modifier.size(20.dp).background(MutedText.copy(alpha = 0.2f), CircleShape))
            }
        }
    }
}
