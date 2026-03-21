package com.example.forgepath.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.OnboardingViewModel

/**
 * JEEPath Onboarding Screen.
 * Three-step flow: 
 * 1. Profile (Name)
 * 2. JEE Target (Main / Advanced / Both)
 * 3. Study Habits (Daily Goal + Class)
 */
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onComplete: () -> Unit
) {
    val currentStep = viewModel.currentStep

    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Step Indicator Row
            OnboardingStepIndicator(currentStep)

            Spacer(modifier = Modifier.height(48.dp))

            // Step Content with Crossfade animation
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally { it } + fadeIn() togetherWith
                            slideOutHorizontally { -it } + fadeOut()
                        } else {
                            slideInHorizontally { -it } + fadeIn() togetherWith
                            slideOutHorizontally { it } + fadeOut()
                        }.using(SizeTransform(clip = false))
                    },
                    label = "stepAnimation"
                ) { step ->
                    when (step) {
                        0 -> StepOneProfile(viewModel)
                        1 -> StepTwoGoals(viewModel)
                        2 -> StepThreePreferences(viewModel)
                    }
                }
            }

            // Navigation Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 0) {
                    BackwardButton(onClick = { viewModel.previousStep() })
                } else {
                    Spacer(modifier = Modifier.width(44.dp))
                }

                PrimaryClayButton(
                    modifier = Modifier.width(200.dp),
                    text = if (currentStep == 2) "FINISH SETUP" else "NEXT STEP",
                    onClick = {
                        if (currentStep == 2) {
                            viewModel.completeOnboarding()
                            onComplete()
                        } else {
                            viewModel.nextStep()
                        }
                    }
                )

                Spacer(modifier = Modifier.width(44.dp))
            }
        }
    }
}

@Composable
fun OnboardingStepIndicator(currentStep: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(3) { index ->
            val isActive = index == currentStep
            val isCompleted = index < currentStep
            
            val color by animateColorAsState(
                targetValue = when {
                    isActive -> PrimaryBlue
                    isCompleted -> PrimaryBlue.copy(alpha = 0.6f)
                    else -> SurfaceLighter
                },
                animationSpec = tween(500),
                label = "color"
            )
            
            val width by animateDpAsState(
                targetValue = if (isActive) 48.dp else 12.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "width"
            )

            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (isActive) {
                            Modifier.shadow(8.dp, CircleShape, spotColor = PrimaryBlue)
                        } else Modifier
                    )
            )
        }
    }
}

// ── Step 1: Profile ─────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepOneProfile(viewModel: OnboardingViewModel) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .glassPanel(CircleShape, elevation = 12.dp, backgroundColor = SurfaceLighter, innerGlow = true),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(56.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Set Up Your Profile",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.5).sp
        )
        
        Text(
            text = "Welcome to JEEPath. Let's start with your name.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            modifier = Modifier.padding(top = 12.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .glassPanel(RoundedCornerShape(20.dp), elevation = 4.dp, backgroundColor = SurfaceDark)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            OutlinedTextField(
                value = viewModel.name,
                onValueChange = { viewModel.name = it },
                placeholder = { Text("Enter Your Full Name", color = TextMuted, style = MaterialTheme.typography.bodyLarge) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = PrimaryBlue
                ),
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true
            )
        }
    }
}

// ── Step 2: JEE Target ─────────────────────────────────────────────

@Composable
fun StepTwoGoals(viewModel: OnboardingViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.Flag,
            contentDescription = null,
            tint = SecondaryCyan,
            modifier = Modifier.size(80.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Your JEE Target",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(48.dp))

        GoalOption(
            title = "JEE MAIN",
            subtitle = "Focus on JEE Main level questions & concepts",
            icon = Icons.Default.Bolt,
            isSelected = viewModel.targetExam == "jee_main",
            onClick = { viewModel.targetExam = "jee_main" },
            color = PrimaryBlue
        )

        Spacer(modifier = Modifier.height(16.dp))

        GoalOption(
            title = "JEE ADVANCED",
            subtitle = "IIT-level deep problems & advanced concepts",
            icon = Icons.Default.Stars,
            isSelected = viewModel.targetExam == "jee_advanced",
            onClick = { viewModel.targetExam = "jee_advanced" },
            color = AccentIndigo
        )

        Spacer(modifier = Modifier.height(16.dp))

        GoalOption(
            title = "BOTH (MAIN + ADVANCED)",
            subtitle = "Complete JEE preparation covering all levels",
            icon = Icons.Default.Insights,
            isSelected = viewModel.targetExam == "jee",
            onClick = { viewModel.targetExam = "jee" },
            color = SuccessGreen
        )
    }
}

@Composable
fun GoalOption(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    color: Color
) {
    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        backgroundColor = if (isSelected) color.copy(alpha = 0.1f) else SurfaceDark,
        innerGlow = isSelected
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) color else SurfaceLighter),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (isSelected) Color.White else color, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }

            Spacer(modifier = Modifier.weight(1f))

            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = color)
            }
        }
    }
}

// ── Step 3: Habits ──────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepThreePreferences(viewModel: OnboardingViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.Timer,
            contentDescription = null,
            tint = AccentIndigo,
            modifier = Modifier.size(80.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Study Habits",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Daily Solve Goal",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.align(Alignment.Start)
        )
        
        Text(
            text = "How many questions do you want to solve daily?",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(10, 20, 30, 50).forEach { goal ->
                GoalChip(
                    text = "$goal",
                    isSelected = viewModel.dailyGoal == goal,
                    onClick = { viewModel.dailyGoal = goal }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Your Class",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GoalChip(
                text = "Class 11",
                modifier = Modifier.weight(1f),
                isSelected = viewModel.classLevel == "class_11",
                onClick = { viewModel.classLevel = "class_11" }
            )
            GoalChip(
                text = "Class 12",
                modifier = Modifier.weight(1f),
                isSelected = viewModel.classLevel == "class_12",
                onClick = { viewModel.classLevel = "class_12" }
            )
        }
    }
}
