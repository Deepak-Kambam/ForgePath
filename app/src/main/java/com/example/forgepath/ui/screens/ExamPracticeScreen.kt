package com.example.forgepath.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.KeyboardType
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.data.model.Question
import com.example.forgepath.data.model.QuestionStatus
import com.example.forgepath.data.model.QuestionType
import com.example.forgepath.data.model.TestMode
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.PracticeViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExamPracticeScreen(
    viewModel: PracticeViewModel,
    onComplete: () -> Unit,
    onExit: () -> Unit
) {
    val state = viewModel.practiceState
    val currentQuestion = viewModel.currentQuestion
    val palette = viewModel.questionPalette
    val timerText = viewModel.timerEngine.getFormattedTimeRemaining()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val progress = (state.currentIndex + 1).toFloat() / state.totalQuestions.toFloat()

    var showPalette by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathTopBar(
                title = "$timerText • Mission Active",
                onBackClick = onExit,
                actions = {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .glassPanel(CircleShape, elevation = 2.dp)
                            .hapticClickable { 
                                // Only toggle if not generating
                                if (!viewModel.isGenerating) showPalette = !showPalette 
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.GridView, contentDescription = "Palette", tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(20.dp))
                    }
                }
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
                // Progress Bar
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = PrimaryBlue,
                    trackColor = SurfaceLighter
                )

            // ── Question Content Area ────────────────────────────────────
            Box(modifier = Modifier.weight(1f)) {
                if (currentQuestion != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        QuestionMetadata(currentQuestion, state.currentIndex + 1, state.totalQuestions)
                        
                        Spacer(modifier = Modifier.height(16.dp))

                        // Question Text
                        Text(
                            text = currentQuestion.text,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Answer Input based on type
                        when (currentQuestion.type) {
                            QuestionType.MCQ -> MCQOptions(
                                options = currentQuestion.options ?: emptyList(),
                                selectedIndex = viewModel.selectedOptionIndex,
                                onOptionSelect = { viewModel.submitMCQAnswer(it) },
                                isPracticeMode = state.testMode == TestMode.PRACTICE,
                                correctIndex = currentQuestion.correctOptionIndex
                            )
                            QuestionType.NUMERICAL -> NumericalInput(
                                value = viewModel.userTextAnswer,
                                onValueChange = { viewModel.submitTextAnswer(it) },
                                isPracticeMode = state.testMode == TestMode.PRACTICE,
                                correctAnswer = currentQuestion.correctAnswer
                            )
                            else -> Text("Answer input for ${currentQuestion.type} coming soon.")
                        }

                        // Explanation Section (Practice Mode only)
                        AnimatedVisibility(
                            visible = viewModel.showExplanation && currentQuestion.explanation != null,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            ExplanationCard(currentQuestion)
                        }
                        
                        Spacer(modifier = Modifier.height(64.dp))
                    }
                } else if (!viewModel.isGenerating && viewModel.errorMessage != null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = WarningRed, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                "Mission Generation Failed",
                                style = MaterialTheme.typography.titleLarge,
                                color = WarningRed,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                viewModel.errorMessage ?: "Unknown error occurred.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            PrimaryClayButton(
                                text = "ABORT",
                                onClick = onExit,
                                color = PrimaryBlue,
                                modifier = Modifier.width(200.dp)
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = PrimaryBlue,
                                modifier = Modifier.size(48.dp),
                                strokeWidth = 4.dp
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                            Text(
                                "AI Analyzing JEE Papers...",
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Generating NTA-pattern standard mission",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                // ── Question Palette Overlay ──────────────────────────────
                androidx.compose.animation.AnimatedVisibility(
                    visible = showPalette,
                    enter = slideInHorizontally { it } + fadeIn(),
                    exit = slideOutHorizontally { it } + fadeOut()
                ) {
                    QuestionPalette(
                        palette = palette,
                        onItemClick = { 
                            viewModel.goToQuestion(it)
                            showPalette = false
                        },
                        onClose = { showPalette = false }
                    )
                }
            }

            // ── Bottom Navigation Bar ────────────────────────────────────
            PracticeBottomBar(
                isLast = viewModel.isLastQuestion(),
                isFirst = viewModel.isFirstQuestion(),
                onNext = { viewModel.nextQuestion() },
                onPrevious = { viewModel.previousQuestion() },
                onComplete = {
                    viewModel.completeTest()
                    onComplete()
                },
                onMarkForReview = { viewModel.toggleMarkForReview() },
                onBookmark = { viewModel.toggleBookmark() }
            )
        }
    }
}
}

// ── Shared Subview Components ───────────────────────────────────────



@Composable
fun QuestionMetadata(question: Question, current: Int, total: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .glassPanel(RoundedCornerShape(12.dp), elevation = 2.dp, backgroundColor = PrimaryBlue.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "QUESTION $current / $total",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = question.difficulty.displayName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = when(question.difficulty.displayName) {
                    "Easy" -> SuccessGreen
                    "Hard" -> WarningRed
                    else -> SecondaryCyan
                },
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        }
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
            Text(" +${question.marks}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = SuccessGreen)
            if (question.negativeMarks > 0) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(Icons.Default.RemoveCircleOutline, contentDescription = null, tint = WarningRed, modifier = Modifier.size(16.dp))
                Text(" -${question.negativeMarks}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = WarningRed)
            }
        }
    }
}

@Composable
fun MCQOptions(
    options: List<String>,
    selectedIndex: Int?,
    onOptionSelect: (Int) -> Unit,
    isPracticeMode: Boolean,
    correctIndex: Int?
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        options.forEachIndexed { index, option ->
            val isSelected = selectedIndex == index
            val isCorrect = index == correctIndex
            
            val backgroundColor = when {
                isPracticeMode && isSelected && isCorrect -> SuccessGreen.copy(alpha = 0.1f)
                isPracticeMode && isSelected && !isCorrect -> WarningRed.copy(alpha = 0.1f)
                isSelected -> PrimaryBlue.copy(alpha = 0.1f)
                else -> null
            }

            val borderColor = when {
                isPracticeMode && isSelected && isCorrect -> SuccessGreen
                isPracticeMode && isSelected && !isCorrect -> WarningRed
                isPracticeMode && isCorrect && selectedIndex != null -> SuccessGreen.copy(alpha = 0.5f)
                isSelected -> PrimaryBlue
                else -> Color.Transparent
            }

            ClayPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = (selectedIndex == null || !isPracticeMode), onClick = { onOptionSelect(index) }),
                backgroundColor = backgroundColor,
                shape = RoundedCornerShape(24.dp),
                innerGlow = isSelected,
                elevation = if (isSelected) 8.dp else 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) borderColor else SurfaceLighter),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ('A' + index).toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontWeight = FontWeight.Black
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun NumericalInput(
    value: String,
    onValueChange: (String) -> Unit,
    isPracticeMode: Boolean,
    correctAnswer: String?
) {
    val isAnswered = value.isNotEmpty()
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ClayPanel(
            modifier = Modifier.fillMaxWidth().height(80.dp),
            backgroundColor = null
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxSize().padding(8.dp),
                textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = { Text("Enter Numerical Value", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = PrimaryBlue,
                    unfocusedLabelColor = TextSecondary
                ),
                singleLine = true
            )
        }

        if (isPracticeMode && isAnswered && correctAnswer != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Correct Answer: $correctAnswer",
                color = SuccessGreen,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ExplanationCard(question: Question) {
    Column(modifier = Modifier.padding(top = 32.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = SecondaryCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("EXPLANATION", style = MaterialTheme.typography.labelLarge, color = SecondaryCyan, fontWeight = FontWeight.Black)
        }

        Spacer(modifier = Modifier.height(12.dp))

        ClayPanel(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = null,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (question.formulaUsed != null) {
                    Text(
                        text = "Formula: ${question.formulaUsed}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                Text(
                    text = question.explanation ?: "No explanation available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
fun PracticeBottomBar(
    isLast: Boolean,
    isFirst: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onComplete: () -> Unit,
    onMarkForReview: () -> Unit,
    onBookmark: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .glassPanel(CircleShape, elevation = 16.dp)
                .padding(horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Secondary Actions
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBookmark,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Icon(Icons.Default.BookmarkBorder, contentDescription = "Bookmark", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(
                        onClick = onMarkForReview,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Icon(Icons.Default.RateReview, contentDescription = "Mark for Review", tint = AccentIndigo, modifier = Modifier.size(20.dp))
                    }
                }

                // Primary Navigation
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isFirst) {
                        TextButton(onClick = onPrevious) {
                            Text("PREV", style = MaterialTheme.typography.labelLarge, color = TextMuted, fontWeight = FontWeight.Black)
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))

                    PrimaryClayButton(
                        text = if (isLast) "FINISH" else "NEXT",
                        onClick = if (isLast) onComplete else onNext,
                        modifier = Modifier.width(100.dp).height(46.dp),
                        color = if (isLast) SuccessGreen else PrimaryBlue
                    )
                }
            }
        }
    }
}

@Composable
fun QuestionPalette(
    palette: List<com.example.forgepath.domain.engine.QuestionPaletteItem>,
    onItemClick: (Int) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onClose)
    ) {
        ClayPanel(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.85f)
                .fillMaxHeight(0.7f)
                .clickable(enabled = false) {}, // Prevent overlay click
            backgroundColor = null,
            shape = RoundedCornerShape(32.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("QUESTION PALETTE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Black)
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (palette.isEmpty()) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text("No questions loaded.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(palette) { index, item ->
                            val color = when (item.status) {
                                QuestionStatus.ANSWERED -> SuccessGreen
                                QuestionStatus.MARKED_FOR_REVIEW -> AccentIndigo
                                QuestionStatus.NOT_VISITED -> SurfaceLighter
                                else -> PrimaryBlue // VISITED / SKIPPED
                            }
                            
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(color.copy(alpha = 0.15f))
                                    .border(1.dp, color, RoundedCornerShape(10.dp))
                                    .clickable { onItemClick(index) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${index + 1}", style = MaterialTheme.typography.labelSmall, color = if (item.status == QuestionStatus.NOT_VISITED) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else color, fontWeight = FontWeight.Black)
                                if (item.isBookmarked) {
                                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = WarningRed, modifier = Modifier.size(10.dp).align(Alignment.TopEnd).padding(2.dp))
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LegendItem("Solved", SuccessGreen)
                    LegendItem("Review", AccentIndigo)
                    LegendItem("Visited", PrimaryBlue)
                    LegendItem("Pending", SurfaceLighter)
                }
            }
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 10.sp)
    }
}
