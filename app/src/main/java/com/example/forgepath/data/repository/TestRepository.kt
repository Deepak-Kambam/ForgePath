package com.example.forgepath.data.repository

import com.example.forgepath.config.AppConstants
import com.example.forgepath.data.model.*
import java.util.UUID

/**
 * Test repository managing test session lifecycle.
 * Firebase Integration Point: Persist test sessions and results to Firestore.
 */
object TestRepository {

    // In-memory storage for MVP. Replace with Room + Firebase.
    private val testHistory = mutableListOf<PracticeTest>()
    private val resultHistory = mutableListOf<TestResultModel>()

    init {
        // Add dummy results for dashboard
        val now = System.currentTimeMillis()
        resultHistory.add(TestResultModel(
            id = "r1", userId = "user_123", subjectId = "physics", chapterIds = listOf("phy_motion_straight"), 
            totalQuestions = 20, correctAnswers = 15, accuracyPercent = 85.0, totalTimeSeconds = 1200, 
            completedAt = now - 86400000, streakDay = 4
        ))
        resultHistory.add(TestResultModel(
            id = "r2", userId = "user_123", subjectId = "chemistry", chapterIds = listOf("chem_atomic_structure"), 
            totalQuestions = 25, correctAnswers = 22, accuracyPercent = 92.0, totalTimeSeconds = 1500, 
            completedAt = now - 172800000, streakDay = 1
        ))
        resultHistory.add(TestResultModel(
            id = "r3", userId = "user_123", subjectId = "mathematics", chapterIds = listOf("math_trigonometric"), 
            totalQuestions = 15, correctAnswers = 14, accuracyPercent = 95.0, totalTimeSeconds = 1800, 
            completedAt = now - 259200000, streakDay = 1
        ))
    }

    /**
     * Create a new practice test session.
     */
    fun createTest(
        userId: String,
        subjectId: String,
        chapterIds: List<String>,
        questions: List<Question>,
        testMode: TestMode,
        timeLimitMinutes: Int,
        enableNegativeMarking: Boolean
    ): PracticeTest {
        val test = PracticeTest(
            id = UUID.randomUUID().toString(),
            userId = userId,
            subjectId = subjectId,
            chapterIds = chapterIds,
            testMode = testMode,
            questionCount = questions.size,
            timeLimitMinutes = timeLimitMinutes,
            questions = questions,
            enableNegativeMarking = enableNegativeMarking,
            negativeMarkingFraction = if (enableNegativeMarking) AppConstants.JEE_NEGATIVE_MARKING_FRACTION else 0.0,
            enableTimer = timeLimitMinutes > 0,
            status = TestStatus.NOT_STARTED,
            createdAt = System.currentTimeMillis()
        )
        testHistory.add(test)
        return test
    }

    /**
     * Save test result.
     * Firebase Integration: Write to 'results' collection.
     */
    fun saveResult(result: TestResultModel) {
        resultHistory.add(result)
    }

    /**
     * Get test history for a user.
     */
    fun getTestHistory(userId: String, limit: Int = 20): List<PracticeTest> {
        return testHistory
            .filter { it.userId == userId }
            .sortedByDescending { it.createdAt }
            .take(limit)
    }

    /**
     * Get result history for a user.
     */
    fun getResultHistory(userId: String, limit: Int = 20): List<TestResultModel> {
        return resultHistory
            .filter { it.userId == userId }
            .sortedByDescending { it.completedAt }
            .take(limit)
    }

    /**
     * Get results for a specific subject.
     */
    fun getResultsForSubject(userId: String, subjectId: String): List<TestResultModel> {
        return resultHistory.filter { it.userId == userId && it.subjectId == subjectId }
    }

    /**
     * Get last incomplete test (for "Resume" feature).
     */
    fun getLastIncompleteTest(userId: String): PracticeTest? {
        return testHistory
            .filter { it.userId == userId && it.status == TestStatus.IN_PROGRESS }
            .maxByOrNull { it.startedAt }
    }

    /**
     * Get recent results for dashboard stats.
     */
    fun getRecentResults(userId: String, days: Int = 7): List<TestResultModel> {
        val cutoff = System.currentTimeMillis() - (days.toLong() * 24 * 60 * 60 * 1000)
        return resultHistory.filter { it.userId == userId && it.completedAt >= cutoff }
    }

    /**
     * Get total statistics.
     */
    fun getTotalStats(userId: String): TestStats {
        val userResults = resultHistory.filter { it.userId == userId }
        return TestStats(
            totalTests = userResults.size,
            totalQuestions = userResults.sumOf { it.totalQuestions },
            totalCorrect = userResults.sumOf { it.correctAnswers },
            averageAccuracy = userResults.map { it.accuracyPercent }.average().takeIf { !it.isNaN() } ?: 0.0,
            totalTimeMinutes = userResults.sumOf { it.totalTimeSeconds } / 60
        )
    }
}

data class TestStats(
    val totalTests: Int,
    val totalQuestions: Int,
    val totalCorrect: Int,
    val averageAccuracy: Double,
    val totalTimeMinutes: Long
)
