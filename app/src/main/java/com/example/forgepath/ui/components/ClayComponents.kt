package com.example.forgepath.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.theme.*

// ─── Dark Premium Background with Animated Mesh ─────────────────────────────
@Composable
fun JEEPathBackground(
    modifier: Modifier = Modifier,
    parallaxOffset: Float = 0f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DarkMeshBackground(parallaxOffset = parallaxOffset)
        content()
    }
}

@Composable
fun TactileBackground(
    modifier: Modifier = Modifier,
    parallaxOffset: Float = 0f,
    content: @Composable BoxScope.() -> Unit
) = JEEPathBackground(modifier, parallaxOffset, content)

@Composable
fun DarkMeshBackground(parallaxOffset: Float = 0f) {
    val infiniteTransition = rememberInfiniteTransition(label = "mesh")
    val xOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 80f,
        animationSpec = infiniteRepeatable(tween(25000, easing = LinearEasing), RepeatMode.Reverse),
        label = "x"
    )
    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 80f,
        animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Reverse),
        label = "y"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .size(600.dp)
                .offset(
                    x = (-250 + xOffset + (parallaxOffset * 0.1f)).dp,
                    y = (-150 + yOffset + (parallaxOffset * 0.08f)).dp
                )
                .background(PrimaryBlue.copy(alpha = 0.04f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(500.dp)
                .align(Alignment.CenterEnd)
                .offset(
                    x = (120 - xOffset - (parallaxOffset * 0.12f)).dp,
                    y = (-150 + yOffset - (parallaxOffset * 0.1f)).dp
                )
                .background(SecondaryCyan.copy(alpha = 0.03f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(450.dp)
                .align(Alignment.BottomStart)
                .offset(
                    x = (-100 + xOffset + (parallaxOffset * 0.15f)).dp,
                    y = (150 - yOffset + (parallaxOffset * 0.12f)).dp
                )
                .background(AccentIndigo.copy(alpha = 0.03f), CircleShape)
        )
    }
}

// ─── Modern Glass Panel Modifier ─────────────────────────────────────────────
fun Modifier.glassPanel(
    shape: Shape = RoundedCornerShape(32.dp),
    elevation: Dp = 12.dp,
    backgroundColor: Color? = null,
    innerGlow: Boolean = false
): Modifier = composed {
    val finalBgColor = backgroundColor ?: MaterialTheme.colorScheme.surface
    val isDark = LocalDarkModeEnabled.current
    val strokeColor = if (innerGlow) PrimaryBlue.copy(alpha = 0.4f) else if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)
    
    this
        .shadow(elevation, shape, spotColor = if(isDark) Color.Black else Color.Gray.copy(alpha = 0.2f))
        .clip(shape)
        .background(finalBgColor)
        .border(1.dp, strokeColor, shape)
}

// ─── Card Panel (Dark) ──────────────────────────────────────────────────────
@Composable
fun ClayPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(32.dp),
    backgroundColor: Color? = null,
    elevation: Dp = 12.dp,
    innerGlow: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.glassPanel(shape = shape, backgroundColor = backgroundColor, elevation = elevation, innerGlow = innerGlow),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// ─── Primary Modern Button ──────────────────────────────────────────────────
@Composable
fun PrimaryClayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = PrimaryBlue,
    textColor: Color = Color.White,
    fontSize: Int = 16,
    isEnabled: Boolean = true,
    enabled: Boolean = isEnabled,
    icon: ImageVector? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonColor = if (enabled) color else color.copy(alpha = 0.3f)
    val contentColor = if (enabled) textColor else textColor.copy(alpha = 0.4f)

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "button_press"
    )

    val elev by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 8.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "button_elevation"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(elev, CircleShape, spotColor = buttonColor.copy(alpha = 0.4f))
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(buttonColor, buttonColor.copy(alpha = 0.8f))
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = fontSize.sp, letterSpacing = 0.5.sp),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

// ─── Modern Elite Top Bars (Material 3) ──────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JEEPathLargeTopAppBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    LargeTopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = if ((scrollBehavior?.state?.collapsedFraction ?: 0f) > 0.5f)
                        MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                    else MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onBackground,
                    letterSpacing = if ((scrollBehavior?.state?.collapsedFraction ?: 0f) > 0.5f) (-0.5).sp else (-1.5).sp
                )
                if (subtitle != null && (scrollBehavior?.state?.collapsedFraction ?: 0f) < 0.5f) {
                    Text(
                        text = subtitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(color = PrimaryBlue, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    )
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                Box(modifier = Modifier.padding(start = 8.dp)) {
                    BackwardButton(onClick = onBackClick)
                }
            }
        },
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.largeTopAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = surfaceColor.copy(alpha = 0.95f),
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
            actionIconContentColor = MaterialTheme.colorScheme.onBackground
        ),
        modifier = Modifier.drawBehind {
            val collapsedFraction = scrollBehavior?.state?.collapsedFraction ?: 0f
            if (collapsedFraction > 0.01f) {
                drawRect(surfaceColor.copy(alpha = collapsedFraction * 0.95f))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JEEPathTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp
            )
        },
        navigationIcon = {
            if (onBackClick != null) {
                Box(modifier = Modifier.padding(start = 8.dp)) {
                    BackwardButton(onClick = onBackClick)
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.Transparent
        ),
        modifier = Modifier.statusBarsPadding()
    )
}

// Corrected Alias
@Composable
fun ForgeTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null
) = JEEPathTopBar(title, onBackClick)

@Composable
fun SubjectChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    accentColor: Color = PrimaryBlue
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) accentColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
        animationSpec = tween(250),
        label = "chip_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else Color.Transparent,
        animationSpec = tween(250),
        label = "chip_border"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .hapticClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun JEEPathProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = PrimaryBlue,
    trackColor: Color? = null,
    height: Dp = 8.dp
) {
    val finalTrackColor = trackColor ?: MaterialTheme.colorScheme.surface
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(finalTrackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .clip(RoundedCornerShape(height / 2))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(color, color.copy(alpha = 0.7f))
                    )
                )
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
            .size(44.dp)
            .scale(scale)
            .glassPanel(CircleShape, elevation = 4.dp)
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
            tint = if (LocalDarkModeEnabled.current) Color.White else PrimaryBlue,
            modifier = Modifier.size(20.dp).offset(x = (-1).dp)
        )
    }
}

// ─── Dynamic Island (Dark) ──────────────────────────────────────────────────
@Composable
fun DynamicIsland(
    status: String = "",
    text: String = status,
    icon: ImageVector,
    color: Color = PrimaryBlue,
    modifier: Modifier = Modifier.statusBarsPadding()
) {
    Box(
        modifier = modifier
            .padding(top = 12.dp)
            .height(40.dp)
            .widthIn(min = 160.dp)
            .shadow(16.dp, CircleShape, spotColor = color.copy(alpha = 0.2f))
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, color.copy(alpha = 0.15f), CircleShape)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Keep other components like Shimmer, Confetti, etc. if they were there (Wait, I'll include them to avoid data loss)
// (Since I'm overwriting the whole file, I'll copy the missing parts from previous view_file output)

// ─── Shimmer Loading ────────────────────────────────────────────────────────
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
        Color.White.copy(alpha = 0.05f),
        Color.White.copy(alpha = 0.12f),
        Color.White.copy(alpha = 0.05f),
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

@Composable
fun GoalChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryBlue
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else MaterialTheme.colorScheme.surface,
        animationSpec = tween(400),
        label = "chip_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        animationSpec = tween(400),
        label = "chip_content"
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "chip_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(56.dp)
            .glassPanel(
                shape = RoundedCornerShape(20.dp),
                elevation = if (isSelected) 8.dp else 2.dp,
                backgroundColor = if (isSelected) accentColor else MaterialTheme.colorScheme.surface,
                innerGlow = isSelected
            )
            .hapticClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )
    }
}

fun Modifier.hapticClickable(
    interactionSource: MutableInteractionSource? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    
    this.clickable(
        interactionSource = interactionSource ?: remember { MutableInteractionSource() },
        indication = null,
        enabled = enabled,
        onClick = {
            if (hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onClick()
        }
    )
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
    val color = listOf(PrimaryBlue, SecondaryCyan, AccentIndigo, SuccessGreen, ErrorRed).random().copy(alpha = 0.8f)
    val rotationSpeed = ((-5..5).random()).toFloat()
}

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: ImageVector? = null,
    color: Color = PrimaryBlue,
    modifier: Modifier = Modifier
) {
    ClayPanel(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        elevation = 8.dp,
        backgroundColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.height(12.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 22.sp),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
