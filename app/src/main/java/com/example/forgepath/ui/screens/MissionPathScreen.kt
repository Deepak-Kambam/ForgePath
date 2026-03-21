package com.example.forgepath.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.data.model.*
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.SubjectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionPathScreen(
    subjectId: String,
    viewModel: SubjectViewModel,
    onBack: () -> Unit,
    onChapterClick: (String) -> Unit
) {
    val chapters = viewModel.chapters
    val subject = viewModel.selectedSubject ?: SubjectModel.physics()
    
    LaunchedEffect(subjectId) {
        viewModel.loadChapters(subjectId)
    }

    Scaffold(
        topBar = {
            JEEPathTopBar(
                title = "${subject.name.uppercase()} MISSION HUB",
                onBackClick = onBack
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        TactileBackground {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (chapters.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = subject.color)
                    }
                } else {
                    MissionMap(
                        chapters = chapters,
                        themeColor = subject.color,
                        onChapterClick = onChapterClick
                    )
                }
            }
        }
    }
}

@Composable
private fun MissionMap(
    chapters: List<Chapter>,
    themeColor: Color,
    onChapterClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp, top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "GALAXY EXPLORATION",
                    style = MaterialTheme.typography.labelLarge,
                    color = themeColor,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Complete practice sessions to secure planets",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        }

        itemsIndexed(chapters) { index, chapter ->
            val isEven = index % 2 == 0
            val isCompleted = chapter.status == ChapterStatus.COMPLETED
            val isLocked = index > chapters.count { it.status == ChapterStatus.COMPLETED }
            
            MissionNode(
                chapter = chapter,
                isEven = isEven,
                isCompleted = isCompleted,
                isLocked = isLocked,
                themeColor = themeColor,
                isLast = index == chapters.size - 1,
                onChapterClick = { if (!isLocked) onChapterClick(chapter.id) }
            )
        }
    }
}

@Composable
private fun MissionNode(
    chapter: Chapter,
    isEven: Boolean,
    isCompleted: Boolean,
    isLocked: Boolean,
    themeColor: Color,
    isLast: Boolean,
    onChapterClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp),
            horizontalArrangement = if (isEven) Arrangement.Start else Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isEven) {
                ChapterBriefing(chapter, isLocked, themeColor, TextAlign.End)
                Spacer(modifier = Modifier.width(16.dp))
            }
            
            PlanetNode(
                status = chapter.status,
                isLocked = isLocked,
                themeColor = themeColor,
                onClick = onChapterClick
            )
            
            if (isEven) {
                Spacer(modifier = Modifier.width(16.dp))
                ChapterBriefing(chapter, isLocked, themeColor, TextAlign.Start)
            }
        }
        
        if (!isLast) {
            PathLink(isEven, themeColor, isLocked)
        }
    }
}

@Composable
fun PlanetNode(
    status: ChapterStatus,
    isLocked: Boolean,
    themeColor: Color,
    onClick: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "pulse")
    val scale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (!isLocked && status != ChapterStatus.COMPLETED) 1.15f else 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .size(80.dp)
            .scale(scale)
            .padding(4.dp)
            .shadow(if (isLocked) 0.dp else 12.dp, CircleShape, spotColor = themeColor)
            .clip(CircleShape)
            .background(
                if (isLocked) SolidColor(MaterialTheme.colorScheme.surfaceVariant)
                else if (status == ChapterStatus.COMPLETED) SolidColor(themeColor)
                else Brush.radialGradient(listOf(themeColor, themeColor.copy(alpha = 0.8f)))
            )
            .border(
                3.dp, 
                if (isLocked) Color.Transparent else Color.White.copy(alpha = 0.3f), 
                CircleShape
            )
            .clickable(enabled = !isLocked, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = when {
                isLocked -> Icons.Default.Lock
                status == ChapterStatus.COMPLETED -> Icons.Default.Check
                else -> Icons.Default.RocketLaunch
            },
            contentDescription = null,
            tint = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun ChapterBriefing(chapter: Chapter, isLocked: Boolean, themeColor: Color, textAlign: TextAlign) {
    Column(
        modifier = Modifier.widthIn(max = 160.dp),
        horizontalAlignment = if (textAlign == TextAlign.Start) Alignment.Start else Alignment.End
    ) {
        Text(
            text = "MISSION ${chapter.id.uppercase().take(4)}",
            style = MaterialTheme.typography.labelSmall,
            color = if (isLocked) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f) else themeColor,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Text(
            text = chapter.name,
            style = MaterialTheme.typography.titleMedium,
            color = if (isLocked) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f) else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            textAlign = textAlign,
            maxLines = 2
        )
        if (!isLocked) {
           Text(
               text = if (chapter.status == ChapterStatus.COMPLETED) "PLANET SECURED" else "OBJECTIVE: PRACTICE",
               style = MaterialTheme.typography.labelSmall,
               color = if (chapter.status == ChapterStatus.COMPLETED) SuccessGreen else WarningAmber,
               fontSize = 11.sp,
               fontWeight = FontWeight.ExtraBold
           )
        }
    }
}

@Composable
fun PathLink(isEven: Boolean, themeColor: Color, isLocked: Boolean) {
    Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        val stroke = Stroke(
            width = 4.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f)
        )
        val color = if (isLocked) Color.Gray.copy(alpha = 0.2f) else themeColor.copy(alpha = 0.4f)
        
        // Use consistent planet alignment
        val startX = if (isEven) size.width * 0.25f + 40.dp.toPx() else size.width * 0.75f - 40.dp.toPx()
        val endX = if (isEven) size.width * 0.75f - 40.dp.toPx() else size.width * 0.25f + 40.dp.toPx()
        
        // Corrected for padding in nodes
        val nodePadding = 48.dp.toPx()
        val pStartX = if (isEven) nodePadding + 40.dp.toPx() else size.width - nodePadding - 40.dp.toPx()
        val pEndX = if (isEven) size.width - nodePadding - 40.dp.toPx() else nodePadding + 40.dp.toPx()

        val path = Path().apply {
            moveTo(pStartX, 0f)
            cubicTo(
                pStartX, size.height * 0.5f,
                pEndX, size.height * 0.5f,
                pEndX, size.height
            )
        }
        drawPath(path, color, style = stroke)
    }
}
