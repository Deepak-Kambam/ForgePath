package com.example.forgepath.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.animation.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.material3.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*

data class ForgeModule(val icon: ImageVector, val title: String, val onClick: () -> Unit = {})

@Composable
fun StudentHomeScreen(
    onNavigateToAILearn: () -> Unit,
    onNavigateToScanPath: () -> Unit,
    onNavigateToLiveLearn: () -> Unit,
    onNavigateToMasteryMode: () -> Unit,
    onNavigateToProgressPath: () -> Unit,
    onNavigateToDailyForge: () -> Unit,
    onNavigateToCertificates: () -> Unit,
    onNavigateToLeaderboard: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val dashboardScrollState = rememberLazyListState()
    var showConfetti by remember { mutableStateOf(false) }
    
    val parallaxOffset = remember { 
        derivedStateOf { 
            dashboardScrollState.firstVisibleItemScrollOffset.toFloat() + 
            (dashboardScrollState.firstVisibleItemIndex * 500f) 
        } 
    }
    
    LaunchedEffect(showConfetti) {
        if (showConfetti) {
            kotlinx.coroutines.delay(2000)
            showConfetti = false
        }
    }

    TactileBackground(parallaxOffset = parallaxOffset.value) {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier.navigationBarsPadding(),
            topBar = {
                ForgeTopBar(title = "")
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding())
            ) {
                // Main Content Area with Elastic Transitions
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            val direction = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(
                                initialOffsetX = { it * direction },
                                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)
                            ) + fadeIn(animationSpec = tween(300))).togetherWith(
                                slideOutHorizontally(
                                    targetOffsetX = { -it * direction },
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)
                                ) + fadeOut(animationSpec = tween(300))
                            ).using(SizeTransform(clip = false))
                        },
                        label = "screen_transition"
                    ) { targetTab ->
                        when (targetTab) {
                            0 -> DashboardView(
                                dashboardScrollState,
                                onNavigateToAILearn, onNavigateToScanPath, onNavigateToLiveLearn,
                                onNavigateToMasteryMode, onNavigateToProgressPath, onNavigateToDailyForge,
                                onNavigateToCertificates, onNavigateToLeaderboard,
                                onCelebrationTrigger = { showConfetti = true }
                            )
                            1 -> ForgeActivityView(onNavigateToDailyForge)
                            2 -> ProfileView(onNavigateToProgressPath, onNavigateToCertificates)
                        }
                    }
                }

                // High-Fidelity Themed Shadow Scrim (Fade-in -> Fade-out)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    PrimaryShadow.copy(alpha = 0.05f),
                                    PrimaryShadow.copy(alpha = 0.15f),
                                    PrimaryShadow.copy(alpha = 0.35f),
                                    PrimaryShadow.copy(alpha = 0.5f)
                                )
                            )
                        )
                )

                // Purely Floating Navigation (No Rectangular Canvas)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CapsuleBottomNav(
                        selectedIndex = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                }
                
                // Celebration Layer
                ConfettiSystem(trigger = showConfetti)
            }
        }
    }
}

@Composable
fun DashboardView(
    scrollState: androidx.compose.foundation.lazy.LazyListState,
    onNavigateToAILearn: () -> Unit,
    onNavigateToScanPath: () -> Unit,
    onNavigateToLiveLearn: () -> Unit,
    onNavigateToMasteryMode: () -> Unit,
    onNavigateToProgressPath: () -> Unit,
    onNavigateToDailyForge: () -> Unit,
    onNavigateToCertificates: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onCelebrationTrigger: () -> Unit = {}
) {
    val modules = listOf(
        ForgeModuleWithColor(Icons.Filled.AutoAwesome, "AI Learn", PrimaryOrange, onNavigateToAILearn),
        ForgeModuleWithColor(Icons.Filled.Camera, "Scan Path", SecondaryAmber, onNavigateToScanPath),
        ForgeModuleWithColor(Icons.Filled.LiveTv, "Live Learn", SuccessGreen, onNavigateToLiveLearn),
        ForgeModuleWithColor(Icons.Filled.Explore, "Mastery Mode", PrimaryOrange, onNavigateToMasteryMode),
        ForgeModuleWithColor(Icons.Filled.Insights, "Progress Path", SecondaryAmber, onNavigateToProgressPath),
        ForgeModuleWithColor(Icons.Filled.Build, "Daily Forge", SuccessGreen, onNavigateToDailyForge),
        ForgeModuleWithColor(Icons.Filled.WorkspacePremium, "Certificates", PrimaryOrange, onNavigateToCertificates),
        ForgeModuleWithColor(Icons.Filled.Leaderboard, "Leaderboard", SecondaryAmber, onNavigateToLeaderboard)
    )

    LazyColumn(
        state = scrollState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.Start,
        contentPadding = PaddingValues(top = 8.dp, bottom = 140.dp)
    ) {
        item {
            Text(
                "DASHBOARD",
                style = Typography.headlineLarge,
                color = DeepBlack,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(bottom = 24.dp, start = 8.dp),
                letterSpacing = (-1.5).sp
            )
        }
        // Premium AI Insight Card
        item {
            ClayPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(32.dp),
                backgroundColor = SurfaceWhite
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxSize(),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Deepak Kambam 👋",
                                style = Typography.headlineSmall,
                                color = DeepBlack,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Forge Level 42 • Ready to launch?",
                                style = Typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .claymorphism(CircleShape, backgroundColor = PrimaryOrangeTint, elevation = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔥", fontSize = 24.sp)
                        }
                    }

                    // AI Recommendation Glass Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(PrimaryOrangeTint)
                            .border(1.dp, PrimaryOrange.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp).fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).background(PrimaryOrange.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = "AI PATH SUGGESTION", style = Typography.labelSmall, color = TextMuted)
                                Text(
                                    text = "Master Orbital Mechanics +15XP",
                                    style = Typography.labelLarge,
                                    color = PrimaryOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        // 8 Core Modules Grid
        val chunkedModules = modules.chunked(2)
        items(chunkedModules) { rowModules: List<ForgeModuleWithColor> ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                rowModules.forEach { module: ForgeModuleWithColor ->
                    BentoItem(
                        text = module.title,
                        icon = module.icon,
                        onClick = module.onClick,
                        accentColor = module.accentColor,
                        tint = module.accentColor.copy(alpha = 0.08f),
                        modifier = Modifier.weight(1f).height(140.dp)
                    )
                }
                if (rowModules.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

data class ForgeModuleWithColor(val icon: ImageVector, val title: String, val accentColor: Color, val onClick: () -> Unit)


@Composable
fun ForgeActivityView(onNavigateToDailyForge: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.Start,
        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
    ) {
        item {
            Text(
                "MISSION",
                style = Typography.headlineLarge,
                color = DeepBlack,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(bottom = 24.dp, start = 8.dp),
                letterSpacing = (-1.5).sp
            )
        }

        item {
            ClayPanel(
                modifier = Modifier.fillMaxWidth().height(220.dp),
                shape = RoundedCornerShape(32.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Sync Progress", style = Typography.titleLarge, color = DeepBlack, fontWeight = FontWeight.Bold)
                    Text("Weekly mastery tracking", style = Typography.bodySmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(24.dp))
                    // Interactive High-Fidelity Bar Chart
                    var selectedBar by remember { mutableIntStateOf(-1) }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        listOf(0.4f, 0.7f, 0.5f, 0.9f, 0.6f, 0.8f, 0.45f).forEachIndexed { index, heightPercent ->
                            val isSelected = selectedBar == index
                            val animatedHeight by animateFloatAsState(
                                targetValue = if (isSelected) heightPercent * 1.2f else heightPercent,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "bar_height"
                            )
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .fillMaxHeight(animatedHeight.coerceAtMost(1f))
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(if (isSelected) PrimaryViolet else PrimaryViolet.copy(alpha = heightPercent))
                                    .hapticClickable { selectedBar = if (isSelected) -1 else index }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        item {
            BentoItem(
                text = "Resume Daily Mission",
                icon = Icons.Filled.FlashOn,
                onClick = onNavigateToDailyForge,
                modifier = Modifier.fillMaxWidth().height(140.dp),
                backgroundColor = SurfaceWhite,
                accentColor = SecondaryCoral,
                tint = SecondaryCoralTint
            )
        }
    }
}

@Composable
fun ProfileView(onNavigateToProgress: () -> Unit, onNavigateToCertificates: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.Start,
        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
    ) {
        item {
            Text(
                "PROFILE",
                style = Typography.headlineLarge,
                color = DeepBlack,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(bottom = 24.dp, start = 8.dp),
                letterSpacing = (-1.5).sp
            )
        }
        item {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .claymorphism(CircleShape, backgroundColor = SurfaceWhite, elevation = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(90.dp).background(PrimaryVioletTint, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(54.dp))
                }
            }
                Spacer(modifier = Modifier.height(20.dp))
                Text("Deepak Kambam", style = Typography.headlineSmall, color = DeepBlack, fontWeight = FontWeight.ExtraBold)
                Text("Master of Mechanics • Rank #4", style = Typography.labelLarge, color = SecondaryCoral)
                Spacer(modifier = Modifier.height(40.dp))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                BentoItem(
                    text = "Sync Mastery",
                    icon = Icons.Filled.Insights,
                    onClick = onNavigateToProgress,
                    accentColor = SuccessGreen,
                    tint = SuccessGreenTint,
                    modifier = Modifier.weight(1f).height(140.dp)
                )
                BentoItem(
                    text = "Honors",
                    icon = Icons.Filled.WorkspacePremium,
                    onClick = onNavigateToCertificates,
                    accentColor = PrimaryViolet,
                    tint = PrimaryVioletTint,
                    modifier = Modifier.weight(1f).height(140.dp)
                )
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(20.dp))
            ClayPanel(
                modifier = Modifier.fillMaxWidth().height(88.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(modifier = Modifier.padding(20.dp).fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(48.dp).background(PaperBackground, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = TextMuted)
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        Text("System Settings", style = Typography.bodyLarge, color = DeepBlack, fontWeight = FontWeight.Bold)
                        Text("Manage notifications & profile", style = Typography.bodySmall, color = TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun CapsuleBottomNav(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    val navItems = listOf(
        Pair("Home", Icons.Default.Home),
        Pair("Forge", Icons.Default.FlashOn),
        Pair("Profile", Icons.Default.Person)
    )

    ClayPanel(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(68.dp),
        shape = RoundedCornerShape(34.dp),
        elevation = 24.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEachIndexed { index, item ->
                val isSelected = selectedIndex == index
                
                // Premium animations for the icon
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.2f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                    label = "icon_scale"
                )
                
                val iconOffset by animateFloatAsState(
                    targetValue = if (isSelected) -4f else 0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                    label = "icon_offset"
                )
                
                val iconColor by animateColorAsState(
                    targetValue = if (isSelected) PrimaryOrange else TextMuted.copy(alpha = 0.5f),
                    animationSpec = tween(300),
                    label = "nav_color"
                )
                
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (isSelected) PrimaryOrange.copy(alpha = 0.08f) else Color.Transparent)
                        .hapticClickable { onTabSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = item.second,
                            contentDescription = item.first,
                            tint = iconColor,
                            modifier = Modifier
                                .size(24.dp)
                                .offset(y = iconOffset.dp)
                                .scale(iconScale)
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(4.dp)
                                    .background(PrimaryOrange, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}
