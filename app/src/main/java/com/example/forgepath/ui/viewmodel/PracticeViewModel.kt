package com.example.forgepath.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.forgepath.data.model.TestResultModel
import com.example.forgepath.data.model.*
import com.example.forgepath.data.repository.*
import com.example.forgepath.domain.engine.*
import kotlinx.coroutines.launch

/**
 * Practice ViewModel managing the entire test execution lifecycle.
 * Shared between PracticeSetupScreen, ExamPracticeScreen, and TestResultScreen.
 */
class PracticeViewModel : ViewModel() {

    private val questionRepository = QuestionRepository
    private val testRepository = TestRepository
    private val progressRepository = ProgressRepository
    private val userRepository = UserRepository

    private val testEngine = TestEngine()
    private val scoringEngine = ScoringEngine()
    val timerEngine = TimerEngine()

    // ── UI State ────────────────────────────────────────────────────────

    var practiceState by mutableStateOf(PracticeState())
        private set

    var testResult by mutableStateOf<TestResultModel?>(null)
        private set

    var currentQuestion by mutableStateOf<Question?>(null)
        private set

    var currentQuestionIndex by mutableIntStateOf(0)
        private set

    var selectedOptionIndex by mutableStateOf<Int?>(null)
        private set

    var userTextAnswer by mutableStateOf("")
        private set

    var showExplanation by mutableStateOf(false)
        private set

    var questionPalette by mutableStateOf<List<QuestionPaletteItem>>(emptyList())
        private set

    var isGenerating by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // ── Setup Phase ─────────────────────────────────────────────────────

    /**
     * Generate questions and create a test session.
     */
    fun generateTest(
        subjectId: String,
        chapterId: String,
        chapterName: String,
        questionCount: Int,
        difficulty: DifficultyLevel,
        testMode: TestMode,
        timeLimitMinutes: Int,
        enableNegativeMarking: Boolean,
        questionTypes: List<QuestionType> = listOf(QuestionType.MCQ),
        useAI: Boolean = false
    ) {
        viewModelScope.launch {
            isGenerating = true
            errorMessage = null

            try {
                val questions = if (useAI) {
                    questionRepository.generateAIQuestions(
                        chapterId = chapterId,
                        subjectId = subjectId,
                        chapterName = chapterName,
                        difficulty = difficulty,
                        questionCount = questionCount,
                        questionTypes = questionTypes
                    )
                } else {
                    questionRepository.getQuestionsForChapter(
                        chapterId = chapterId,
                        difficulty = difficulty,
                        limit = questionCount
                    )
                }

                if (questions.isEmpty()) {
                    // Fallback to AI if local bank is empty
                    val aiQuestions = questionRepository.generateAIQuestions(
                        chapterId = chapterId,
                        subjectId = subjectId,
                        chapterName = chapterName,
                        difficulty = difficulty,
                        questionCount = questionCount,
                        questionTypes = questionTypes
                    )
                    if (aiQuestions.isEmpty()) {
                        errorMessage = "Unable to generate questions. Please check your internet connection."
                        isGenerating = false
                        return@launch
                    }
                    startTest(subjectId, chapterId, aiQuestions, testMode, timeLimitMinutes, enableNegativeMarking)
                } else {
                    startTest(subjectId, chapterId, questions, testMode, timeLimitMinutes, enableNegativeMarking)
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            }
            isGenerating = false
        }
    }

    /**
     * Start a test with pre-loaded questions.
     */
    fun startTest(
        subjectId: String,
        chapterId: String,
        questions: List<Question>,
        testMode: TestMode,
        timeLimitMinutes: Int,
        enableNegativeMarking: Boolean
    ) {
        val userId = userRepository.getCurrentUser()?.id ?: "guest"

        val test = testRepository.createTest(
            userId = userId,
            subjectId = subjectId,
            chapterIds = listOf(chapterId),
            questions = questions,
            testMode = testMode,
            timeLimitMinutes = timeLimitMinutes,
            enableNegativeMarking = enableNegativeMarking
        )

        testEngine.startTest(test)

        // Start timer
        if (timeLimitMinutes > 0) {
            timerEngine.startCountdown(timeLimitMinutes)
        } else {
            timerEngine.startCountUp()
        }

        // Start question timer
        timerEngine.startQuestionTimer()

        // Update state
        currentQuestionIndex = 0
        currentQuestion = questions.firstOrNull()
        selectedOptionIndex = null
        userTextAnswer = ""
        showExplanation = false
        testResult = null
        errorMessage = null

        practiceState = PracticeState(
            isTestActive = true,
            testMode = testMode,
            totalQuestions = questions.size,
            currentIndex = 0,
            subjectId = subjectId,
            chapterId = chapterId
        )

        updatePalette()
    }

    // ── Test Execution Phase ────────────────────────────────────────────

    /**
     * Submit MCQ answer.
     */
    fun submitMCQAnswer(optionIndex: Int) {
        selectedOptionIndex = optionIndex
        val time = timerEngine.getQuestionTime()
        testEngine.submitMCQAnswer(currentQuestionIndex, optionIndex, time)
        updatePalette()

        // In practice/revision mode, show explanation immediately
        val mode = practiceState.testMode
        if (mode == TestMode.PRACTICE || mode == TestMode.REVISION) {
            showExplanation = true
        }
    }

    /**
     * Submit text/numerical answer.
     */
    fun submitTextAnswer(answer: String) {
        userTextAnswer = answer
        val time = timerEngine.getQuestionTime()
        testEngine.submitTextAnswer(currentQuestionIndex, answer, time)
        updatePalette()

        val mode = practiceState.testMode
        if (mode == TestMode.PRACTICE || mode == TestMode.REVISION) {
            showExplanation = true
        }
    }

    /**
     * Navigate to next question.
     */
    fun nextQuestion() {
        val newIndex = testEngine.nextQuestion()
        navigateToQuestion(newIndex)
    }

    /**
     * Navigate to previous question.
     */
    fun previousQuestion() {
        val newIndex = testEngine.previousQuestion()
        navigateToQuestion(newIndex)
    }

    /**
     * Jump to a specific question.
     */
    fun goToQuestion(index: Int) {
        val newIndex = testEngine.goToQuestion(index)
        navigateToQuestion(newIndex)
    }

    /**
     * Toggle mark for review.
     */
    fun toggleMarkForReview() {
        testEngine.toggleMarkForReview(currentQuestionIndex)
        updatePalette()
    }

    /**
     * Toggle bookmark.
     */
    fun toggleBookmark() {
        testEngine.toggleBookmark(currentQuestionIndex)
        updatePalette()
    }

    /**
     * Toggle explanation visibility.
     */
    fun toggleExplanation() {
        showExplanation = !showExplanation
    }

    /**
     * Complete the test and generate results.
     */
    fun completeTest() {
        timerEngine.pause()
        val result = testEngine.completeTest()
        testResult = result

        // Save result
        testRepository.saveResult(result)

        // Update progress
        progressRepository.updateChapterProgress(
            chapterId = practiceState.chapterId,
            questionsAttempted = result.attemptedQuestions,
            questionsCorrect = result.correctAnswers,
            timeSpentMinutes = (result.totalTimeSeconds / 60).toInt()
        )

        // Update user stats
        userRepository.updateStats(
            testsCompleted = 1,
            questionsSolved = result.totalQuestions,
            accuracy = result.accuracyPercent,
            studyTimeMinutes = result.totalTimeSeconds / 60
        )

        practiceState = practiceState.copy(isTestActive = false, isCompleted = true)
    }

    // ── Helpers ─────────────────────────────────────────────────────────

    private fun navigateToQuestion(index: Int) {
        val test = testEngine.getTest() ?: return
        currentQuestionIndex = index
        currentQuestion = test.questions.getOrNull(index)
        selectedOptionIndex = null
        userTextAnswer = ""
        showExplanation = false
        timerEngine.startQuestionTimer()
        updatePalette()

        practiceState = practiceState.copy(currentIndex = index)
    }

    private fun updatePalette() {
        questionPalette = testEngine.getQuestionPaletteStatus()
    }

    fun isLastQuestion(): Boolean = testEngine.isLastQuestion()
    fun isFirstQuestion(): Boolean = testEngine.isFirstQuestion()
    fun getAttemptedCount(): Int = testEngine.getAttemptedCount()
    fun getCorrectCount(): Int = testEngine.getCorrectCount()
    fun getTotalQuestions(): Int = testEngine.getTest()?.questions?.size ?: 0

    /**
     * Reset for a new test.
     */
    fun resetTest() {
        timerEngine.reset()
        testResult = null
        currentQuestion = null
        currentQuestionIndex = 0
        selectedOptionIndex = null
        userTextAnswer = ""
        showExplanation = false
        questionPalette = emptyList()
        errorMessage = null
        isGenerating = false
        practiceState = PracticeState()
    }
}

/**
 * Practice session UI state.
 */
data class PracticeState(
    val isTestActive: Boolean = false,
    val isCompleted: Boolean = false,
    val testMode: TestMode = TestMode.PRACTICE,
    val totalQuestions: Int = 0,
    val currentIndex: Int = 0,
    val subjectId: String = "",
    val chapterId: String = ""
)
