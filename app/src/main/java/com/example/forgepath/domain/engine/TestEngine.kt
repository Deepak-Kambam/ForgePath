package com.example.forgepath.domain.engine

import com.example.forgepath.data.model.*
import java.util.UUID

/**
 * Core test engine that manages test session state.
 * Handles question sequencing, answer submission, marking, and completion.
 */
class TestEngine {

    private var currentTest: PracticeTest? = null
    private val questionResults = mutableListOf<QuestionResultModel>()
    private val markedForReview = mutableSetOf<Int>()
    private val bookmarkedQuestions = mutableSetOf<Int>()
    private var currentIndex = 0
    private var startTime = 0L

    /**
     * Initialize a new test session.
     */
    fun startTest(test: PracticeTest): PracticeTest {
        currentTest = test.copy(
            status = TestStatus.IN_PROGRESS,
            startedAt = System.currentTimeMillis()
        )
        questionResults.clear()
        markedForReview.clear()
        bookmarkedQuestions.clear()
        currentIndex = 0
        startTime = System.currentTimeMillis()

        // Pre-fill unanswered results
        test.questions.forEachIndexed { index, _ ->
            questionResults.add(
                QuestionResultModel(
                    questionId = test.questions[index].id,
                    questionIndex = index,
                    isCorrect = false,
                    isAttempted = false
                )
            )
        }
        return currentTest!!
    }

    /**
     * Submit an MCQ answer.
     */
    fun submitMCQAnswer(questionIndex: Int, selectedOptionIndex: Int, timeSpentSeconds: Int): QuestionResultModel {
        val question = currentTest?.questions?.getOrNull(questionIndex) ?: return QuestionResultModel()
        val isCorrect = selectedOptionIndex == question.correctOptionIndex

        val marks = if (isCorrect) {
            question.marks.toDouble()
        } else if (currentTest?.enableNegativeMarking == true) {
            -question.negativeMarks
        } else {
            0.0
        }

        val result = QuestionResultModel(
            questionId = question.id,
            questionIndex = questionIndex,
            isCorrect = isCorrect,
            isAttempted = true,
            isMarkedForReview = markedForReview.contains(questionIndex),
            isBookmarked = bookmarkedQuestions.contains(questionIndex),
            selectedOptionIndex = selectedOptionIndex,
            timeSpentSeconds = timeSpentSeconds,
            marksObtained = marks
        )

        if (questionIndex < questionResults.size) {
            questionResults[questionIndex] = result
        }
        return result
    }

    /**
     * Submit a numerical/text answer.
     */
    fun submitTextAnswer(questionIndex: Int, userAnswer: String, timeSpentSeconds: Int): QuestionResultModel {
        val question = currentTest?.questions?.getOrNull(questionIndex) ?: return QuestionResultModel()
        val isCorrect = userAnswer.trim().equals(question.correctAnswer?.trim(), ignoreCase = true)

        val marks = if (isCorrect) {
            question.marks.toDouble()
        } else if (currentTest?.enableNegativeMarking == true && userAnswer.isNotBlank()) {
            -question.negativeMarks
        } else {
            0.0
        }

        val result = QuestionResultModel(
            questionId = question.id,
            questionIndex = questionIndex,
            isCorrect = isCorrect,
            isAttempted = userAnswer.isNotBlank(),
            isMarkedForReview = markedForReview.contains(questionIndex),
            isBookmarked = bookmarkedQuestions.contains(questionIndex),
            userAnswer = userAnswer,
            timeSpentSeconds = timeSpentSeconds,
            marksObtained = marks
        )

        if (questionIndex < questionResults.size) {
            questionResults[questionIndex] = result
        }
        return result
    }

    /**
     * Mark/unmark a question for review.
     */
    fun toggleMarkForReview(questionIndex: Int): Boolean {
        return if (markedForReview.contains(questionIndex)) {
            markedForReview.remove(questionIndex)
            false
        } else {
            markedForReview.add(questionIndex)
            true
        }
    }

    /**
     * Bookmark/unbookmark a question.
     */
    fun toggleBookmark(questionIndex: Int): Boolean {
        return if (bookmarkedQuestions.contains(questionIndex)) {
            bookmarkedQuestions.remove(questionIndex)
            false
        } else {
            bookmarkedQuestions.add(questionIndex)
            true
        }
    }

    /**
     * Navigate to next question.
     */
    fun nextQuestion(): Int {
        val maxIndex = (currentTest?.questions?.size ?: 1) - 1
        if (currentIndex < maxIndex) currentIndex++
        return currentIndex
    }

    /**
     * Navigate to previous question.
     */
    fun previousQuestion(): Int {
        if (currentIndex > 0) currentIndex--
        return currentIndex
    }

    /**
     * Jump to a specific question.
     */
    fun goToQuestion(index: Int): Int {
        val maxIndex = (currentTest?.questions?.size ?: 1) - 1
        currentIndex = index.coerceIn(0, maxIndex)
        return currentIndex
    }

    /**
     * Complete the test and generate results.
     */
    fun completeTest(): TestResultModel {
        val test = currentTest ?: return TestResultModel()
        val completedAt = System.currentTimeMillis()

        val attempted = questionResults.count { it.isAttempted }
        val correct = questionResults.count { it.isCorrect }
        val wrong = attempted - correct
        val unattempted = questionResults.size - attempted
        val totalTime = (completedAt - startTime) / 1000
        val avgTime = if (attempted > 0) totalTime.toDouble() / attempted else 0.0
        val accuracy = if (attempted > 0) (correct.toDouble() / attempted) * 100 else 0.0
        val obtainedMarks = questionResults.sumOf { it.marksObtained }
        val negativeDeducted = questionResults.filter { it.marksObtained < 0 }.sumOf { -it.marksObtained }

        val chapterPerformance = generateChapterPerformance(test.questions)
        val typePerformance = generateQuestionTypePerformance(test.questions)
        val suggestions = generateSuggestions(accuracy, chapterPerformance, typePerformance)

        currentTest = test.copy(
            status = TestStatus.COMPLETED,
            completedAt = completedAt
        )

        return TestResultModel(
            id = UUID.randomUUID().toString(),
            testId = test.id,
            userId = test.userId,
            subjectId = test.subjectId,
            chapterIds = test.chapterIds,
            testMode = test.testMode,
            totalQuestions = questionResults.size,
            attemptedQuestions = attempted,
            correctAnswers = correct,
            wrongAnswers = wrong,
            unattemptedQuestions = unattempted,
            totalMarks = test.totalMarks,
            obtainedMarks = obtainedMarks,
            negativeMarksDeducted = negativeDeducted,
            accuracyPercent = accuracy,
            totalTimeSeconds = totalTime,
            averageTimePerQuestion = avgTime,
            questionResults = questionResults.toList(),
            chapterWisePerformance = chapterPerformance,
            questionTypePerformance = typePerformance,
            improvementSuggestions = suggestions,
            completedAt = completedAt
        )
    }

    /**
     * Get question palette status for UI.
     */
    fun getQuestionPaletteStatus(): List<QuestionPaletteItem> {
        return questionResults.mapIndexed { index, result ->
            QuestionPaletteItem(
                index = index,
                status = when {
                    result.isAttempted && result.isMarkedForReview -> QuestionStatus.MARKED_FOR_REVIEW // Using simplified mapping
                    result.isAttempted -> QuestionStatus.ANSWERED
                    result.isMarkedForReview -> QuestionStatus.MARKED_FOR_REVIEW
                    index == currentIndex -> QuestionStatus.VISITED
                    else -> QuestionStatus.NOT_VISITED
                },
                isBookmarked = bookmarkedQuestions.contains(index)
            )
        }
    }

    fun getTest() = currentTest
    fun isLastQuestion() = currentIndex == (currentTest?.questions?.size ?: 1) - 1
    fun isFirstQuestion() = currentIndex == 0
    fun getAttemptedCount() = questionResults.count { it.isAttempted }
    fun getCorrectCount() = questionResults.count { it.isCorrect }

    private fun generateChapterPerformance(questions: List<Question>): List<ChapterPerformanceModel> {
        return questions.groupBy { it.chapterId }.map { (chapterId, chapterQuestions) ->
            val indices = chapterQuestions.map { q -> questions.indexOf(q) }
            val chapterResults = indices.mapNotNull { questionResults.getOrNull(it) }
            val attempted = chapterResults.count { it.isAttempted }
            val correct = chapterResults.count { it.isCorrect }

            ChapterPerformanceModel(
                chapterId = chapterId,
                chapterName = chapterId,
                totalQuestions = chapterQuestions.size,
                correctAnswers = correct,
                accuracy = if (attempted > 0) (correct.toDouble() / attempted) * 100 else 0.0,
                averageTime = if (attempted > 0) chapterResults.sumOf { it.timeSpentSeconds } / attempted.toDouble() else 0.0,
                isWeak = attempted > 0 && (correct.toDouble() / attempted) < 0.5
            )
        }
    }

    private fun generateQuestionTypePerformance(questions: List<Question>): List<QuestionTypePerformanceModel> {
        return questions.groupBy { it.type }.map { (type, typeQuestions) ->
            val indices = typeQuestions.map { q -> questions.indexOf(q) }
            val typeResults = indices.mapNotNull { questionResults.getOrNull(it) }
            val attempted = typeResults.count { it.isAttempted }
            val correct = typeResults.count { it.isCorrect }

            QuestionTypePerformanceModel(
                questionType = type,
                totalQuestions = typeQuestions.size,
                correctAnswers = correct,
                accuracy = if (attempted > 0) (correct.toDouble() / attempted) * 100 else 0.0,
                averageTime = if (attempted > 0) typeResults.sumOf { it.timeSpentSeconds } / attempted.toDouble() else 0.0
            )
        }
    }

    private fun generateSuggestions(
        accuracy: Double,
        chapterPerf: List<ChapterPerformanceModel>,
        typePerf: List<QuestionTypePerformanceModel>
    ): List<String> {
        val suggestions = mutableListOf<String>()
        if (accuracy < 50) suggestions.add("Focus on fundamental concepts.")
        else if (accuracy < 75) suggestions.add("Practice more questions from weak chapters.")
        else suggestions.add("Try harder questions to push your limits.")
        return suggestions
    }
}

/**
 * Question palette item for UI rendering.
 */
data class QuestionPaletteItem(
    val index: Int,
    val status: QuestionStatus,
    val isBookmarked: Boolean = false
)
