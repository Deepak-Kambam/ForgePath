package com.example.forgepath.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forgepath.data.model.DifficultyLevel
import com.example.forgepath.data.model.TestMode
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.PracticeViewModel
import com.example.forgepath.ui.viewmodel.SubjectViewModel

/**
 * Practice Setup Screen for JEEPath.
 * Allows configuration of:
 * 1. Question Count (10-50)
 * 2. Difficulty (Easy/Medium/Hard)
 * 3. Mode (Practice/Exam)
 * 
 * All questions are generated dynamically via Gemini — no local bank toggle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeSetupScreen(
    subjectId: String,
    chapterId: String,
    practiceViewModel: PracticeViewModel,
    subjectViewModel: SubjectViewModel,
    onStartTest: () -> Unit,
    onBack: () -> Unit
) {
    val chapter = subjectViewModel.getChapterById(chapterId)
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    
    // UI Local State for Configuration
    var questionCount by remember { mutableIntStateOf(10) }
    var difficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }
    var testMode by remember { mutableStateOf(TestMode.PRACTICE) }
    var timeLimit by remember { mutableIntStateOf(30) }
    var enableNegativeMarking by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            JEEPathLargeTopAppBar(
                title = "Launch Sequence",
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
            ) {

            // Chapter Header
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = subjectId.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = chapter?.name ?: "Chapter Selection",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Questions generated dynamically to match JEE patterns",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }

            // Configuration Sections
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 1. Question Count
                ConfigSection(title = "QUESTION COUNT") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        listOf(10, 20, 30, 50).forEach { count ->
                            GoalChip(
                                text = "$count",
                                isSelected = questionCount == count,
                                onClick = { questionCount = count },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 2. Difficulty Level
                ConfigSection(title = "DIFFICULTY") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DifficultyLevel.entries.forEach { level ->
                            GoalChip(
                                text = level.displayName.uppercase(),
                                isSelected = difficulty == level,
                                onClick = { difficulty = level },
                                modifier = Modifier.weight(1f),
                                accentColor = when(level) {
                                    DifficultyLevel.EASY -> SuccessGreen
                                    DifficultyLevel.MEDIUM -> PrimaryBlue
                                    DifficultyLevel.HARD -> WarningRed
                                }
                            )
                        }
                    }
                }

                // 3. Test Mode
                ConfigSection(title = "TEST MODE") {
                    TestModeOption(
                        mode = TestMode.PRACTICE,
                        title = "Practice Mode",
                        subtitle = "Immediate feedback & explanations after each question",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        isSelected = testMode == TestMode.PRACTICE,
                        onClick = { 
                            testMode = TestMode.PRACTICE
                            enableNegativeMarking = false
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TestModeOption(
                        mode = TestMode.EXAM,
                        title = "Exam Mode",
                        subtitle = "Timed test · JEE marking scheme (+4/-1) · No peeking",
                        icon = Icons.Default.Timer,
                        isSelected = testMode == TestMode.EXAM,
                        onClick = { 
                            testMode = TestMode.EXAM
                            enableNegativeMarking = true
                        }
                    )
                }

                // 4. Time Limit (only in Exam Mode)
                AnimatedVisibility(visible = testMode == TestMode.EXAM) {
                    ConfigSection(title = "TIME LIMIT (MINUTES)") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            listOf(15, 30, 45, 60).forEach { time ->
                                GoalChip(
                                    text = "$time",
                                    isSelected = timeLimit == time,
                                    onClick = { timeLimit = time },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Start Button
                PrimaryClayButton(
                    text = if (practiceViewModel.isGenerating) "GENERATING QUESTIONS..." else "START MISSION",
                    onClick = {
                        practiceViewModel.generateTest(
                            subjectId = subjectId,
                            chapterId = chapterId,
                            chapterName = chapter?.name ?: "",
                            questionCount = questionCount,
                            difficulty = difficulty,
                            testMode = testMode,
                            timeLimitMinutes = if (testMode == TestMode.EXAM) timeLimit else 0,
                            enableNegativeMarking = enableNegativeMarking,
                            useAI = true  // Always use Gemini for dynamic question generation
                        )
                        onStartTest()
                    },
                    isEnabled = !practiceViewModel.isGenerating,
                    icon = Icons.Default.PlayArrow
                )

                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

    // Error Message from ViewModel
    practiceViewModel.errorMessage?.let { error ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            DynamicIsland(text = error, icon = Icons.Default.Error, color = WarningRed)
        }
    }
}

@Composable
fun ConfigSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        content()
    }
}

@Composable
fun TestModeOption(
    mode: TestMode,
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    ClayPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        backgroundColor = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else null,
        shape = RoundedCornerShape(32.dp),
        innerGlow = isSelected,
        elevation = if (isSelected) 12.dp else 4.dp
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else PrimaryBlue,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black
                )
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}
