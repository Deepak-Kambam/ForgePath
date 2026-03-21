package com.example.forgepath.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.data.model.Chapter
import com.example.forgepath.data.model.ChapterStatus
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.SubjectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterListScreen(
    subjectId: String,
    viewModel: SubjectViewModel,
    onChapterClick: (String) -> Unit,
    onNavigateToMissionPath: (String) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(subjectId) {
        viewModel.loadChapters(subjectId)
    }

    val chapters = viewModel.chapters
    val selectedClass = viewModel.classLevelFilter

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }
    
    val filteredChapters = chapters.filter { 
        it.name.contains(searchQuery, ignoreCase = true) || "Chapter ${it.chapterNumber}".contains(searchQuery, ignoreCase = true) 
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathLargeTopAppBar(
                title = subjectId.uppercase(),
                onBackClick = onBack,
                actions = {
                    val isCollapsed = (scrollBehavior.state.collapsedFraction) > 0.5f
                    if (isCollapsed || isSearchExpanded) {
                        IconButton(onClick = { isSearchExpanded = !isSearchExpanded }) {
                            Icon(if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search, contentDescription = "Search", tint = PrimaryBlue)
                        }
                    }
                    IconButton(onClick = { onNavigateToMissionPath(subjectId) }) {
                        Icon(Icons.Default.Explore, contentDescription = "Story Mode", tint = PrimaryBlue)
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
                    .padding(padding)
            ) {
                // Search Bar & Filter Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Functional Animated Search Bar
                AnimatedVisibility(
                    visible = (scrollBehavior.state.collapsedFraction) < 0.5f || isSearchExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    ClayPanel(
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        backgroundColor = MaterialTheme.colorScheme.surface
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                            placeholder = { Text("Search chapters...", color = MaterialTheme.colorScheme.onSurface.copy(alpha=0.5f)) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon", tint = PrimaryBlue) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = MaterialTheme.colorScheme.onSurface.copy(alpha=0.5f), modifier = Modifier.size(20.dp))
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            ),
                            singleLine = true
                        )
                    }
                }

                // Filter Dock
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .glassPanel(CircleShape, elevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClassTab(
                            text = "CLASS 11",
                            isSelected = selectedClass == "class_11",
                            onClick = { viewModel.updateClassLevelFilter("class_11") },
                            modifier = Modifier.weight(1f)
                        )
                        ClassTab(
                            text = "CLASS 12",
                            isSelected = selectedClass == "class_12",
                            onClick = { viewModel.updateClassLevelFilter("class_12") },
                            modifier = Modifier.weight(1f)
                        )
                        ClassTab(
                            text = "ALL",
                            isSelected = selectedClass == null,
                            onClick = { viewModel.updateClassLevelFilter(null) },
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                }
            }

            // Chapter List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, start = 24.dp, end = 24.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredChapters) { chapter ->
                    ChapterCard(
                        chapter = chapter,
                        onClick = { onChapterClick(chapter.id) }
                    )
                }
            }
        }
    }
}
}

@Composable
fun ClassTab(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) PrimaryBlue else Color.Transparent,
        animationSpec = tween(400),
        label = "tab_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        animationSpec = tween(400),
        label = "tab_content"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(4.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun ChapterCard(chapter: Chapter, onClick: () -> Unit) {
    val statusColor = when (chapter.status) {
        ChapterStatus.STRONG -> SuccessGreen
        ChapterStatus.COMPLETED -> InfoBlue
        ChapterStatus.WEAK -> WarningRed
        ChapterStatus.IN_PROGRESS -> SecondaryCyan
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    }

    val statusIcon = when (chapter.status) {
        ChapterStatus.STRONG -> Icons.Default.Verified
        ChapterStatus.COMPLETED -> Icons.Default.CheckCircle
        ChapterStatus.WEAK -> Icons.Default.Warning
        ChapterStatus.IN_PROGRESS -> Icons.Default.SlowMotionVideo
        else -> Icons.Default.Lock
    }

    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(32.dp),
        elevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(statusColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chapter ${chapter.chapterNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = chapter.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp
                )

                if (chapter.solvedQuestions > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${chapter.solvedQuestions} Solved • ${chapter.averageAccuracy.toInt()}% Accuracy",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
