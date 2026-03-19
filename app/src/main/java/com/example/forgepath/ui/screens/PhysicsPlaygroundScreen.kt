package com.example.forgepath.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.forgepath.ui.components.*
import com.example.forgepath.ui.theme.*
import com.example.forgepath.ui.viewmodel.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.forgepath.data.model.Question
import com.example.forgepath.data.model.QuestionType
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll


@Composable
fun PhysicsPlaygroundScreen(
    topic: String = "Physics",
    difficulty: Int = 1,
    count: Int = 3,
    onMissionComplete: (Int, Int, String) -> Unit,
    viewModel: ForgeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val score by viewModel.score.collectAsState()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    
    var timer by remember { mutableStateOf(45) }
    val markedQuestions = remember { mutableStateListOf<Int>() }

    // If we don't have a mission yet, generate one immediately if triggered from non-scan route
    LaunchedEffect(Unit) {
        if (uiState !is ForgeUiState.Success) {
            viewModel.generateMission("", null, topic, difficulty, count)
        }
    }

    val mission = (uiState as? ForgeUiState.Success)?.mission
    val questions = mission?.questions ?: emptyList()

    // Support completion with history string
    val completeMission: () -> Unit = {
        onMissionComplete(score, questions.size, viewModel.getHistoryString())
    }

    LaunchedEffect(timer) {
        if (timer > 0) {
            delay(1000L)
            timer -= 1
        }
    }

    TactileBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Progress
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "QUESTION ${currentQuestionIndex + 1}/${questions.size}",
                        color = PrimaryOrange,
                        style = Typography.labelLarge
                    )
                    Text(
                        topic,
                        color = TextMuted,
                        style = Typography.labelSmall
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (markedQuestions.contains(currentQuestionIndex)) {
                        Text("📌 MARKED", color = SecondaryAmber, style = Typography.labelSmall)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("Time: $timer", color = if (timer < 10) WarningRed else TextDark)
                }
            }

            Spacer(Modifier.height(16.dp))

            if (questions.isNotEmpty()) {
                // Question Box
                ClayPanel(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(
                        text = questions[currentQuestionIndex].text,
                        color = TextDark,
                        style = Typography.bodyLarge,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                // Options Row or Answer Box
                val currentQuestion = questions[currentQuestionIndex]
                var showReveal by remember(currentQuestionIndex) { mutableStateOf(false) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (currentQuestion.type) {
                        QuestionType.MCQ -> {
                            currentQuestion.options?.forEachIndexed { index, option ->
                                PrimaryClayButton(
                                    text = option,
                                    onClick = {
                                        val isCorrect = index == currentQuestion.correctIndex
                                        viewModel.submitAnswer(isCorrect, currentQuestionIndex == questions.size - 1)
                                        if (currentQuestionIndex == questions.size - 1) {
                                            completeMission()
                                        }
                                    },
                                    color = Color.White,
                                    textColor = TextDark,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        QuestionType.SHORT, QuestionType.LONG -> {
                            ClayPanel(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                                backgroundColor = SurfaceWhite.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Box(Modifier.padding(16.dp)) {
                                    if (showReveal) {
                                        Column {
                                            Text("IDEAL RESPONSE:", style = Typography.labelSmall, color = PrimaryOrange)
                                            Spacer(Modifier.height(8.dp))
                                            Text(currentQuestion.idealAnswer ?: "No answer provided.", style = Typography.bodyMedium)
                                            if (currentQuestion.type == QuestionType.LONG) {
                                                Spacer(Modifier.height(12.dp))
                                                currentQuestion.structure?.forEach { point ->
                                                    Text("• $point", style = Typography.labelMedium, color = TextMuted)
                                                }
                                            }
                                        }
                                    } else {
                                        Text("Draft your conceptual explanation here...", color = TextMuted)
                                    }
                                }
                            }
                            
                            PrimaryClayButton(
                                text = if (showReveal) "PROCEED MISSION" else "REVEAL IDEAL ANSWER",
                                onClick = {
                                    if (showReveal) {
                                        viewModel.submitAnswer(true, currentQuestionIndex == questions.size - 1)
                                        if (currentQuestionIndex == questions.size - 1) {
                                            completeMission()
                                        }
                                    } else {
                                        showReveal = true
                                    }
                                },
                                color = if (showReveal) PrimaryOrange else SecondaryAmber,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                 Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                     CircularProgressIndicator(color = PrimaryOrange)
                 }
            }

            Spacer(modifier = Modifier.weight(1f))

            // NAVIGATION CONTROLS
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // BACK
                PrimaryClayButton(
                    text = "BACK",
                    onClick = { viewModel.previousQuestion() },
                    enabled = currentQuestionIndex > 0,
                    color = SurfaceWhite,
                    textColor = TextDark,
                    modifier = Modifier.weight(1f)
                )

                // MARK
                PrimaryClayButton(
                    text = if (markedQuestions.contains(currentQuestionIndex)) "UNMARK" else "MARK",
                    onClick = {
                        if (markedQuestions.contains(currentQuestionIndex)) {
                            markedQuestions.remove(currentQuestionIndex)
                        } else {
                            markedQuestions.add(currentQuestionIndex)
                        }
                    },
                    color = SecondaryAmber,
                    modifier = Modifier.weight(1f)
                )

                // NEXT
                PrimaryClayButton(
                    text = if (currentQuestionIndex == questions.size - 1) "FINISH" else "NEXT",
                    onClick = {
                        if (currentQuestionIndex < questions.size - 1) {
                            viewModel.skipQuestion()
                        } else {
                            // Force sync of history before completion
                            while(viewModel.answerHistory.value.size < questions.size) {
                                viewModel.skipQuestion()
                            }
                            completeMission()
                        }
                    },
                    color = PrimaryOrange,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

