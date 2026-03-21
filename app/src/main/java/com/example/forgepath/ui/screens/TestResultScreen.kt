package com.example.forgepath.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.data.model.TestResultModel
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.PracticeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestResultScreen(
    viewModel: PracticeViewModel,
    onDone: () -> Unit
) {
    val result = viewModel.testResult ?: return
    val weakChapters = result.chapterWisePerformance.filter { it.isWeak }.map { it.chapterId }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathLargeTopAppBar(
                title = "Study Report",
                subtitle = "Mission Analysis",
                onBackClick = onDone,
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
                Spacer(modifier = Modifier.height(24.dp))

                // Score Visualizer
                ScoreVisualizer(result)

                Spacer(modifier = Modifier.height(32.dp))

                // Key Metrics Grid
                MetricsGrid(result)

                Spacer(modifier = Modifier.height(32.dp))

                // Topic Breakdown
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "TOPIC PERFORMANCE",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    for (stats in result.chapterWisePerformance) {
                        ChapterResultCard(stats.chapterId, stats)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Recommendations
                if (weakChapters.isNotEmpty()) {
                    FocusCard(weakChapters)
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Done Button
                PrimaryClayButton(
                    text = "RETURN TO MISSION CONTROL",
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                )
            }
        }
    }
}

@Composable
fun ScoreVisualizer(result: TestResultModel) {
    val trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        contentAlignment = Alignment.Center
    ) {
        // Deep Glass Orb
        Box(
            modifier = Modifier
                .size(240.dp)
                .glassPanel(CircleShape, elevation = 24.dp)
        )

        // Progress Rings
        Canvas(modifier = Modifier.size(200.dp)) {
            // Inner Glow Track
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )
            // Accuracy Progress
            drawArc(
                brush = Brush.sweepGradient(listOf(SecondaryCyan, PrimaryBlue, SecondaryCyan)),
                startAngle = -90f,
                sweepAngle = (result.accuracyPercent.toFloat() / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Score Text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${result.obtainedMarks.toInt()}",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 72.sp),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Black,
                letterSpacing = (-2).sp
            )
            Text(
                text = "POINTS",
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryBlue,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
fun MetricsGrid(result: TestResultModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StatCard(
            label = "ACCURACY",
            value = "${result.accuracyPercent.toInt()}%",
            icon = Icons.Default.GpsFixed,
            color = SuccessGreen,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "SPEED",
            value = "${(result.totalQuestions / (result.totalTimeSeconds / 60.0).coerceAtLeast(1.0)).toInt()}Q/M",
            icon = Icons.Default.Speed,
            color = SecondaryCyan,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "PRECISION",
            value = "${result.correctAnswers}/${result.attemptedQuestions}",
            icon = Icons.Default.Bolt,
            color = PrimaryBlue,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ChapterResultCard(id: String, stats: com.example.forgepath.data.model.ChapterPerformanceModel) {
    val chapterName = id.replace("_", " ").uppercase()

    ClayPanel(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PrimaryBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
            }
            
            Spacer(modifier = Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = chapterName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Black, maxLines = 1)
                Spacer(modifier = Modifier.height(10.dp))
                JEEPathProgressBar(
                    progress = (stats.accuracy / 100f).toFloat(),
                    color = if(stats.isWeak) WarningRed else PrimaryBlue,
                    height = 6.dp
                )
            }
            
            Spacer(modifier = Modifier.width(20.dp))
            
            Text(
                text = "${stats.accuracy.toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = if(stats.isWeak) WarningRed else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun FocusCard(weakChapters: List<String>) {
    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        backgroundColor = WarningRed.copy(alpha = 0.15f),
        shape = RoundedCornerShape(32.dp),
        innerGlow = true
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PriorityHigh, contentDescription = null, tint = WarningRed)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "REVISION REQUIRED",
                    style = MaterialTheme.typography.labelLarge,
                    color = WarningRed,
                    fontWeight = FontWeight.Black
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Focus on the following chapters to improve your score:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            for (chapterId in weakChapters.take(2)) {
                Text(
                    text = "• ${chapterId.replace("_", " ").uppercase()}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
