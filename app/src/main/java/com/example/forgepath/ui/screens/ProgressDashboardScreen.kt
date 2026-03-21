package com.example.forgepath.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.data.model.TestResultModel
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.ProgressViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressDashboardScreen(
    viewModel: ProgressViewModel,
    onBack: () -> Unit
) {
    val state = viewModel.progressState
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    LaunchedEffect(Unit) {
        viewModel.loadProgress()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathLargeTopAppBar(
                title = "Performance Analysis",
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
                    .padding(bottom = 48.dp)
            ) {
                // ── Modern Analytics Header ─────────────────────────────────────────
                ModernAnalyticsHeader(state)

                Spacer(modifier = Modifier.height(24.dp))

                // ── Performance Trend ──────────────────────────────────────
                PerformanceTrendChart()

                Spacer(modifier = Modifier.height(32.dp))

                // ── Mastery Heatmap ─────────────────────────────────────────
                MasterySection(state)

                Spacer(modifier = Modifier.height(32.dp))

                // ── Recent Test Missions ────────────────────────────────────
                RecentHistorySection(state.testHistory)
            }
        }
    }
}

@Composable
fun ModernAnalyticsHeader(state: com.example.forgepath.ui.viewmodel.ProgressState) {
    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(32.dp),
        backgroundColor = PrimaryBlue.copy(alpha = if (LocalDarkModeEnabled.current) 0.15f else 0.05f)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MISSION PERFORMANCE SCORE",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "${(state.overallAccuracy * 25 + state.totalQuestionsSolved * 2).toInt()}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Black
                    )
                }
                
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = state.overallAccuracy.toFloat() / 100f,
                        modifier = Modifier.size(80.dp),
                        color = PrimaryBlue,
                        strokeWidth = 8.dp,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = "${state.overallAccuracy.toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnalyticsMiniChip(Icons.Default.Timer, "${(state.totalQuestionsSolved * 0.8).toInt()}m", "Training")
                AnalyticsMiniChip(Icons.AutoMirrored.Filled.FactCheck, "${state.totalQuestionsSolved}", "Solved")
                AnalyticsMiniChip(Icons.Default.LocalFireDepartment, "${state.currentStreak}D", "Streak")
            }
        }
    }
}
@Composable
fun PerformanceTrendChart() {
    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(32.dp),
        backgroundColor = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "WEEKLY TRAINING ACTIVITY",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            val points = listOf(10f, 40f, 25f, 60f, 45f, 85f, 70f)
            val maxPoint = 100f
            
            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            val lineStrokeColor = PrimaryBlue
            val surface = MaterialTheme.colorScheme.surface

            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val stepX = width / (points.size - 1)
                
                // Draw grid lines
                for (i in 1..3) {
                    val y = height * (i / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                
                // Path for the curve
                val path = Path()
                points.forEachIndexed { index, value ->
                    val x = index * stepX
                    val y = height - (value / maxPoint) * height
                    if (index == 0) path.moveTo(x, y)
                    else {
                        val prevX = (index - 1) * stepX
                        val prevY = height - (points[index - 1] / maxPoint) * height
                        path.cubicTo(
                            prevX + stepX / 2f, prevY,
                            x - stepX / 2f, y,
                            x, y
                        )
                    }
                }
                
                // Draw shadow/gradient under path
                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineStrokeColor.copy(alpha = 0.3f), Color.Transparent),
                        startY = 0f,
                        endY = height
                    )
                )
                
                // Draw the main line
                drawPath(
                    path = path,
                    color = lineStrokeColor,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
                
                // Draw data points
                points.forEachIndexed { index, value ->
                    val x = index * stepX
                    val y = height - (value / maxPoint) * height
                    drawCircle(
                        color = surface,
                        radius = 6.dp.toPx(),
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = lineStrokeColor,
                        radius = 4.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyticsMiniChip(icon: ImageVector, value: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(32.dp).clip(CircleShape).background(PrimaryBlue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(14.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = value, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 10.sp)
        }
    }
}

// Removed local StatBox, now using StatCard from ClayComponents.kt

@Composable
fun MasterySection(state: com.example.forgepath.ui.viewmodel.ProgressState) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            text = "SUBJECT MASTERY",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        ClayPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Physics
                MasteryBar("PHYSICS", state.physicsMastery, PrimaryBlue)
                Spacer(modifier = Modifier.height(32.dp))
                // Chemistry
                MasteryBar("CHEMISTRY", state.chemistryMastery, SuccessGreen)
                Spacer(modifier = Modifier.height(32.dp))
                // Mathematics
                MasteryBar("MATHEMATICS", state.mathMastery, AccentIndigo)
            }
        }
    }
}

@Composable
fun MasteryBar(label: String, progress: Float, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text(text = "${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Black)
        }
        Spacer(modifier = Modifier.height(12.dp))
        JEEPathProgressBar(
            progress = progress,
            color = color,
            height = 8.dp
        )
    }
}

@Composable
fun RecentHistorySection(history: List<TestResultModel>) {
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)) {
        Text(
            text = "RECENT MISSIONS",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        if (history.isEmpty()) {
            EmptyStateHistory()
        } else {
            history.take(5).forEach { result ->
                HistoryCard(result)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun HistoryCard(result: TestResultModel) {
    ClayPanel(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            }
            
            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.testMode.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Score: ${result.score.toInt()}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${result.accuracyPercent.toInt()}% Acc",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (result.accuracyPercent >= 70) SuccessGreen else WarningRed,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${result.totalTimeSeconds / 60}m used",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun EmptyStateHistory() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Inbox, contentDescription = null, tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No missions attempted yet.\nStart your first practice session!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
            textAlign = TextAlign.Center
        )
    }
}
