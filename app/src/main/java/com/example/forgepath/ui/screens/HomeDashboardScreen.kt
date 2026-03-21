package com.example.forgepath.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.data.model.*
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.DashboardViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToSubjects: () -> Unit,
    onNavigateToMockTest: () -> Unit,
    onNavigateToFormulas: () -> Unit,
    onNavigateToConcepts: () -> Unit,
    onNavigateToDailyChallenge: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToSavedTests: () -> Unit,
    onNavigateToBookmarks: () -> Unit,
    onNavigateToMissionPath: (String) -> Unit
) {
    val state = viewModel.dashboardState
    val user = state.user
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathLargeTopAppBar(
                title = "Mission Control",
                actions = {
                    IconButton(onClick = { onNavigateToMissionPath("physics") }, modifier = Modifier.padding(end = 4.dp)) {
                        Icon(Icons.Default.Explore, contentDescription = "Story Hub", tint = PrimaryBlue)
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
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
                    .padding(bottom = 32.dp)
            ) {
                // ── Welcome Banner ──────────────────────────────────────────
                Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                    Text(
                        text = "HELLO, ${user.name.uppercase()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    DailyGoalCard(user, state.todayQuestionsSolved)
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    StoryMissionCard(onClick = { onNavigateToMissionPath("physics") })
                }

                Spacer(modifier = Modifier.height(32.dp))

            // ── Main Bento Grid (Subjects) ────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MY SUBJECTS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    TextButton(onClick = onNavigateToSubjects) {
                        Text("SEE ALL", style = MaterialTheme.typography.labelSmall, color = PrimaryBlue)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                
                state.subjects.take(3).forEach { subject ->
                    SubjectCard(
                        subject = subject,
                        onClick = { onNavigateToSubjects() }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // ── Smart Recommendations Section ────────────────────────────
            if (state.dailyRecommendations.isNotEmpty()) {
                RecommendationSection(
                    recommendations = state.dailyRecommendations,
                    onRecommendationClick = { onNavigateToMissionPath(it.chapterId.takeIf { id -> id.isNotBlank() } ?: it.subjectId.takeIf { id -> id.isNotBlank() } ?: "physics") }
                )
            }

            // ── Daily Quick Actions ──────────────────────────────────────
            QuickActionsSection(
                onMockTest = onNavigateToMockTest,
                onDailyChallenge = onNavigateToDailyChallenge,
                onFormulas = onNavigateToFormulas,
                onConcepts = onNavigateToConcepts
            )

            // ── Weak Areas Warning ───────────────────────────────────────
            if (state.weakChapters.isNotEmpty()) {
                WeakAreasSection(state.weakChapters, onNavigateToProgress)
            }
            
            // ── Secondary Navigation ────────────────────────────────────
            SecondaryActionsSection(
                onProgress = onNavigateToProgress,
                onSavedTests = onNavigateToSavedTests,
                onBookmarks = onNavigateToBookmarks
            )

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}
}

@Composable
fun DailyGoalCard(user: UserProfile, solvedToday: Int) {
    ClayPanel(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            val progress = (solvedToday.toFloat() / user.dailyGoalQuestions.toFloat()).coerceIn(0.01f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Flag, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("DAILY GOAL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontWeight = FontWeight.Black)
                }
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = PrimaryBlue, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            JEEPathProgressBar(progress = progress, color = PrimaryBlue, height = 8.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$solvedToday / ${user.dailyGoalQuestions} Questions Solved",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun SubjectCard(subject: SubjectModel, onClick: () -> Unit) {
    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(subject.color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Science, 
                    contentDescription = null,
                    tint = subject.color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.name.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "${subject.completedChapters}/${subject.totalChapters.coerceAtLeast(1)} Chapters",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            CircularProgressIndicator(
                progress = { subject.progressPercent },
                modifier = Modifier.size(40.dp),
                color = subject.color,
                strokeWidth = 4.dp,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
fun RecommendationSection(
    recommendations: List<DashboardRecommendation>,
    onRecommendationClick: (DashboardRecommendation) -> Unit
) {
    Column(modifier = Modifier.padding(top = 32.dp)) {
        Text(
            text = "RECOMMENDED FOR YOU",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(recommendations) { rec ->
                RecommendationCard(rec) { onRecommendationClick(rec) }
            }
        }
    }
}

@Composable
fun RecommendationCard(rec: DashboardRecommendation, onClick: () -> Unit) {
    ClayPanel(
        modifier = Modifier
            .width(260.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AccentIndigo.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = AccentIndigo, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = rec.type.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentIndigo,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = rec.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            
            Text(
                text = rec.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryClayButton(
                text = rec.actionLabel,
                onClick = onClick,
                modifier = Modifier.height(44.dp)
            )
        }
    }
}

@Composable
fun QuickActionsSection(
    onMockTest: () -> Unit,
    onDailyChallenge: () -> Unit,
    onFormulas: () -> Unit,
    onConcepts: () -> Unit
) {
    Column(modifier = Modifier.padding(24.dp)) {
        Text(
            text = "QUICK MISSIONS",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            BentoItem(
                text = "Mock Test",
                icon = Icons.AutoMirrored.Filled.EventNote,
                accentColor = PrimaryBlue,
                modifier = Modifier.weight(1f),
                onClick = onMockTest
            )
            BentoItem(
                text = "Challenge",
                icon = Icons.Default.Bolt,
                accentColor = WarningRed,
                modifier = Modifier.weight(1f),
                onClick = onDailyChallenge
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            BentoItem(
                text = "Formulas",
                icon = Icons.Default.Functions,
                accentColor = SecondaryCyan,
                modifier = Modifier.weight(1f),
                onClick = onFormulas
            )
            BentoItem(
                text = "Concepts",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                accentColor = AccentIndigo,
                modifier = Modifier.weight(1f),
                onClick = onConcepts
            )
        }
    }
}

@Composable
fun BentoItem(
    text: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ClayPanel(
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun WeakAreasSection(weakChapters: List<Chapter>, onClick: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
        ClayPanel(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            backgroundColor = WarningRed.copy(alpha = 0.05f),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = WarningRed)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("WEAK AREAS DETECTED", style = MaterialTheme.typography.labelSmall, color = WarningRed, fontWeight = FontWeight.Black)
                    Text("${weakChapters.size} Chapters need your attention", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun SecondaryActionsSection(
    onProgress: () -> Unit,
    onSavedTests: () -> Unit,
    onBookmarks: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .glassPanel(RoundedCornerShape(32.dp), elevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            ActionIcon(Icons.Default.Analytics, "Analysis", onProgress)
            ActionIcon(Icons.Default.History, "Tests", onSavedTests)
            ActionIcon(Icons.Default.Bookmark, "Saved", onBookmarks)
        }
    }
}

@Composable
fun ActionIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun StoryMissionCard(onClick: () -> Unit) {
    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        backgroundColor = PrimaryBlue.copy(alpha = 0.08f),
        innerGlow = true
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.sweepGradient(listOf(PrimaryBlue, SecondaryCyan, PrimaryBlue))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
            }
            
            Spacer(modifier = Modifier.width(20.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CONTINUE YOUR MISSION",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "JEE Mastery Path",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Conquer chapters by mastering concepts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f), modifier = Modifier.size(16.dp))
        }
    }
}
