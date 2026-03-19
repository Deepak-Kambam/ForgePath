package com.example.forgepath.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

@Composable
fun RoleSelectionScreen(onStudentSelected: () -> Unit, onFacultySelected: () -> Unit) {
    TactileBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "SELECT PATH",
                style = Typography.displaySmall ?: Typography.headlineMedium,
                color = DeepBlack,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.5).sp
            )
            Spacer(modifier = Modifier.height(48.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RoleCard(
                    icon = Icons.Filled.School,
                    title = "STUDENT",
                    onClick = onStudentSelected,
                    isStudent = true
                )

                RoleCard(
                    icon = Icons.Filled.SupervisorAccount,
                    title = "FACULTY",
                    onClick = onFacultySelected,
                    isStudent = false
                )
            }
        }
    }
}

@Composable
fun RoleCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    isStudent: Boolean
) {
    val coroutineScope = rememberCoroutineScope()
    var isClicked by remember { mutableStateOf(false) }

    val spin = animateFloatAsState(
        targetValue = if (isClicked && isStudent) 360f else 0f,
        animationSpec = tween(500, easing = LinearEasing),
        label = "spin_anim"
    )

    val boost = animateFloatAsState(
        targetValue = if (isClicked && !isStudent) -20f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "boost_anim"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "press_scale"
    )
    
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 8.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "press_elevation"
    )

    Box(
        modifier = Modifier
            .width(140.dp)
            .height(180.dp)
            .scale(scale)
            .offset(y = boost.value.dp)
            .shadow(elevation, RoundedCornerShape(32.dp), spotColor = ShadowColor.copy(alpha = 0.5f), ambientColor = ShadowColor.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(32.dp))
            .background(SurfaceWhite)
            .clickable(interactionSource = interactionSource, indication = null) {
                isClicked = true
                coroutineScope.launch {
                    delay(500)
                    onClick()
                }
            }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PrimaryVioletTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryViolet,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = title,
                style = Typography.titleMedium,
                color = DeepBlack,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
