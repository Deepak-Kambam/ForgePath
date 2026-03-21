package com.example.forgepath.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Premium Splash Screen for JEEPath.
 * Features: High-quality spring animations, gradient branding, and smooth transitions.
 * Logic: Checks if user is already onboarded via OnboardingViewModel.
 */
@Composable
fun SplashScreen(
    onSplashFinished: (Boolean) -> Unit // returns true if onboarded
) {
    var startAnimation by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1.15f else 0.85f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 120f),
        label = "scale"
    )

    val opacity by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "opacity"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2000)
        // Transition to next screen (onboarding or home)
        onSplashFinished(false) // TODO: Logic for checking onboarding status
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BaseBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Gradient Icon Logo
            val iconBrush = Brush.linearGradient(
                colors = listOf(PrimaryBlue, SecondaryCyan, AccentIndigo)
            )

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(iconBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoGraph,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Branding Elements
            Text(
                text = "JEEPath".uppercase(),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Black,
                modifier = Modifier.scale(opacity),
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your Smart JEE Companion",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.scale(opacity),
                fontWeight = FontWeight.Medium
            )
        }

        // Footer version info
        Text(
            text = "v1.0.0.hod",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .scale(opacity)
        )
    }
}
