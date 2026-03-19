package com.example.forgepath.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.composed
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import com.example.forgepath.ui.theme.*

// Modern Dynamic Background with mesh-like blobs
@Composable
fun TactileBackground(
    modifier: Modifier = Modifier,
    parallaxOffset: Float = 0f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PaperBackground)
    ) {
        // Subtle Mesh Blobs for modern feel
        MeshBackground(parallaxOffset = parallaxOffset)
        content()
    }
}

@Composable
fun MeshBackground(parallaxOffset: Float = 0f) {
    val infiniteTransition = rememberInfiniteTransition(label = "mesh")
    val xOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Reverse),
        label = "x"
    )
    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Reverse),
        label = "y"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Multi-layered vibrant blobs for non-boring background
        Box(
            modifier = Modifier
                .size(600.dp)
                .offset(
                    x = (-200 + xOffset + (parallaxOffset * 0.15f)).dp, 
                    y = (-150 + yOffset + (parallaxOffset * 0.1f)).dp
                )
                .background(PrimaryVibrantTint, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(500.dp)
                .align(Alignment.CenterEnd)
                .offset(
                    x = (100 - xOffset - (parallaxOffset * 0.2f)).dp, 
                    y = (-200 + yOffset - (parallaxOffset * 0.15f)).dp
                )
                .background(SecondaryVibrantTint, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(450.dp)
                .align(Alignment.BottomStart)
                .offset(
                    x = (-100 + xOffset + (parallaxOffset * 0.25f)).dp, 
                    y = (150 - yOffset + (parallaxOffset * 0.2f)).dp
                )
                .background(TertiaryGoldTint, CircleShape)
        )
    }
}

// Claymorphism Modifier (Soft shadows, physical feel)
fun Modifier.claymorphism(
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 8.dp,
    backgroundColor: Color = SurfaceWhite
): Modifier = this
    .shadow(elevation, shape, spotColor = ShadowColor, ambientColor = ShadowColor)
    .clip(shape)
    .background(backgroundColor)
    .border(1.dp, Color.White.copy(alpha = 0.5f), shape)

@Composable
fun ClayPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    backgroundColor: Color = SurfaceWhite,
    elevation: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.claymorphism(shape = shape, backgroundColor = backgroundColor, elevation = elevation),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun BentoItem(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceWhite,
    accentColor: Color = PrimaryOrange,
    tint: Color? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "press_scale"
    )
    
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 12.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "press_elevation"
    )

    val currentBgColor by animateColorAsState(
        targetValue = if (isPressed) PaperBackground else backgroundColor,
        animationSpec = tween(200),
        label = "bg_color"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(elevation, RoundedCornerShape(28.dp), spotColor = ShadowColor)
            .clip(RoundedCornerShape(28.dp))
            .background(currentBgColor)
            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(tint ?: accentColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
            }
            Text(
                text = text,
                color = TextDark,
                style = Typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PrimaryClayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = PrimaryOrange,
    textColor: Color = Color.White,
    fontSize: Int = 16,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonColor = if (enabled) color else color.copy(alpha = 0.4f)
    val contentColor = if (enabled) textColor else textColor.copy(alpha = 0.4f)

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "button_press"
    )

    val elevation by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 16.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "button_elevation"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(elevation, RoundedCornerShape(24.dp), spotColor = buttonColor.copy(alpha = 0.4f))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(buttonColor, buttonColor.copy(alpha = 0.9f))
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            style = Typography.titleMedium.copy(fontSize = fontSize.sp),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}
@Composable
fun ForgeTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier.statusBarsPadding()
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        if (onBackClick != null) {
            Box(modifier = Modifier.align(Alignment.CenterStart)) {
                BackwardButton(onClick = onBackClick)
            }
        }
        
        Text(
            text = title,
            style = Typography.titleMedium,
            color = DeepBlack,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp
        )
    }
}

@Composable
fun BackwardButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "back_scale"
    )

    Box(
        modifier = Modifier
            .size(40.dp)
            .scale(scale)
            .claymorphism(CircleShape, elevation = 2.dp, backgroundColor = SurfaceWhite)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.ArrowBackIosNew,
            contentDescription = "Back",
            tint = DeepBlack,
            modifier = Modifier.size(18.dp).offset(x = (-1).dp) // Center optically
        )
    }
}
// Senior-grade Shimmer Modifier for Skeleton Loading
fun Modifier.shimmer(): Modifier = composed {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 1200, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val shimmerColors = listOf(
        Color.White.copy(alpha = 0.3f),
        Color.White.copy(alpha = 0.5f),
        Color.White.copy(alpha = 0.3f),
    )

    drawBehind {
        val brush = Brush.linearGradient(
            colors = shimmerColors,
            start = Offset(translateAnim - 200f, translateAnim - 200f),
            end = Offset(translateAnim, translateAnim)
        )
        drawRect(brush)
    }
}

// AI Pulse Modifier for intelligent elements
fun Modifier.aiPulse(
    color: Color = PrimaryOrange,
    shape: Shape = RoundedCornerShape(24.dp)
): Modifier = composed {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    val strokeWidth by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stroke"
    )

    this.border(strokeWidth.dp, color.copy(alpha = alpha), shape)
}

// Global Haptic Interaction Helper
fun Modifier.hapticClickable(
    interactionSource: MutableInteractionSource? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    this.clickable(
        interactionSource = interactionSource ?: remember { MutableInteractionSource() },
        indication = null,
        enabled = enabled,
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
    )
}

@Composable
fun DynamicIsland(
    status: String,
    icon: ImageVector,
    modifier: Modifier = Modifier.statusBarsPadding()
) {
    Box(
        modifier = modifier
            .padding(top = 8.dp)
            .height(36.dp)
            .widthIn(min = 120.dp)
            .clip(CircleShape)
            .background(DeepBlack)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = status,
                color = Color.White,
                style = Typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
@Composable
fun ConfettiSystem(trigger: Boolean) {
    if (!trigger) return
    
    val particles = remember { List(40) { ConfettiParticle() } }
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            // Physics-based path (gravity simulation)
            val canvasWidth = size.width
            val y = (particle.startY + (particle.speedY * progress * 1500) + (0.5f * 9.8f * progress * progress * 500)).toFloat()
            val x = (particle.startX * canvasWidth + (particle.speedX * progress * 800)).toFloat()
            val rotation = particle.rotationSpeed * progress * 360f
            
            if (y < size.height) {
                rotate(rotation, Offset(x, y)) {
                    drawRect(
                        color = particle.color,
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(12.dp.toPx(), 8.dp.toPx())
                    )
                }
            }
        }
    }
}

private class ConfettiParticle {
    val startX = (0..100).random() / 100f
    val startY = -50f
    val speedX = ((-200..200).random() / 100f)
    val speedY = ((200..600).random() / 100f)
    val color = listOf(PrimaryOrange, SecondaryAmber, SuccessGreen, TertiaryGold).random().copy(alpha = 0.8f)
    val rotationSpeed = ((-5..5).random()).toFloat()
}
