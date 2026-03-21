package com.example.forgepath.domain.engine

import com.example.forgepath.data.model.*

/**
 * Smart study recommendation engine.
 * ML-ready: All recommendation methods can be replaced with ML model predictions.
 * Currently uses heuristic-based recommendations.
 */
class RecommendationEngine {

    /**
     * Generate daily recommendations for the dashboard.
     */
    fun generateDailyRecommendations(
        profile: UserProfile,
        subjects: List<SubjectModel>
    ): List<DashboardRecommendation> {
        return subjects.map { subject ->
            DashboardRecommendation(
                id = "rec_${subject.id}",
                type = RecommendationType.PRACTICE,
                title = "Practice ${subject.name}",
                description = "Master next 5 chapters of ${subject.name}",
                referenceId = subject.id,
                subjectId = subject.id,
                difficulty = profile.preferredDifficulty
            )
        }
    }

    /**
     * Generate personalized study recommendations based on user's history.
     */
    fun getRecommendations(
        profile: UserProfile,
        recentResults: List<TestResultModel>,
        subjectProgress: Map<String, SubjectProgressData>,
        chapters: List<Chapter>
    ): List<StudyRecommendation> {
        val recommendations = mutableListOf<StudyRecommendation>()

        // Strategy 1: Weak area focus
        recommendations.addAll(getWeakAreaRecommendations(recentResults, chapters))

        // Strategy 2: Neglected subjects/chapters
        recommendations.addAll(getNeglectedChapterRecommendations(subjectProgress, chapters))

        // Strategy 3: Difficulty progression
        recommendations.addAll(getDifficultyProgressionRecommendations(recentResults, chapters))

        // Strategy 4: Revision reminders
        recommendations.addAll(getRevisionRecommendations(recentResults, chapters))

        // Deduplicate by chapter and return top 5
        return recommendations
            .distinctBy { it.chapterId }
            .sortedBy { it.priority.ordinal }
            .take(5)
    }

    /**
     * Suggest optimal test configuration based on user's performance.
     * ML Integration Point: Can be enhanced with adaptive testing model.
     */
    fun suggestTestConfig(
        profile: UserProfile,
        chapter: Chapter,
        recentResults: List<TestResultModel>
    ): SuggestedTestConfig {
        val chapterResults = recentResults.filter { chapter.id in it.chapterIds }
        val avgAccuracy = chapterResults.map { it.accuracyPercent }.average().takeIf { !it.isNaN() } ?: 50.0

        val suggestedDifficulty = when {
            avgAccuracy >= 80 -> DifficultyLevel.HARD
            avgAccuracy >= 50 -> DifficultyLevel.MEDIUM
            else -> DifficultyLevel.EASY
        }

        val suggestedMode = when {
            chapterResults.isEmpty() -> TestMode.PRACTICE
            avgAccuracy < 40 -> TestMode.REVISION
            avgAccuracy >= 80 -> TestMode.EXAM
            else -> TestMode.PRACTICE
        }

        val suggestedCount = when {
            chapterResults.isEmpty() -> 10
            avgAccuracy < 40 -> 5  // Start small for weak areas
            avgAccuracy >= 80 -> 20 // Challenge with more questions
            else -> 10
        }

        return SuggestedTestConfig(
            difficulty = suggestedDifficulty,
            testMode = suggestedMode,
            questionCount = suggestedCount,
            timeMinutes = suggestedCount * 2, // 2 min per question default
            enableNegativeMarking = profile.targetExam in listOf("jee", "jee_main", "jee_advanced"),
            reasoning = generateConfigReasoning(avgAccuracy, suggestedDifficulty, suggestedMode)
        )
    }

    /**
     * Get the "next best chapter" to study.
     * ML Integration Point: Replace with reinforcement learning model.
     */
    fun getNextBestChapter(
        chapters: List<Chapter>,
        recentResults: List<TestResultModel>
    ): Chapter? {
        // Priority order:
        // 1. Weak chapters with some activity (needs improvement)
        // 2. Not-started chapters (new content)
        // 3. In-progress chapters (continuation)

        val weakChapters = chapters.filter { it.isWeakArea && it.status != ChapterStatus.NOT_STARTED }
        if (weakChapters.isNotEmpty()) return weakChapters.minByOrNull { it.averageAccuracy }

        val notStarted = chapters.filter { it.status == ChapterStatus.NOT_STARTED }
        if (notStarted.isNotEmpty()) return notStarted.first()

        val inProgress = chapters.filter { it.status == ChapterStatus.IN_PROGRESS }
        if (inProgress.isNotEmpty()) return inProgress.minByOrNull { it.progressPercent }

        return chapters.minByOrNull { it.averageAccuracy }
    }

    /**
     * Calculate difficulty distribution for a balanced mock test.
     */
    fun getDifficultyDistribution(
        totalQuestions: Int,
        targetDifficulty: DifficultyLevel
    ): Map<DifficultyLevel, Int> {
        return when (targetDifficulty) {
            DifficultyLevel.EASY -> mapOf(
                DifficultyLevel.EASY to (totalQuestions * 0.6).toInt(),
                DifficultyLevel.MEDIUM to (totalQuestions * 0.3).toInt(),
                DifficultyLevel.HARD to (totalQuestions * 0.1).toInt()
            )
            DifficultyLevel.MEDIUM -> mapOf(
                DifficultyLevel.EASY to (totalQuestions * 0.25).toInt(),
                DifficultyLevel.MEDIUM to (totalQuestions * 0.5).toInt(),
                DifficultyLevel.HARD to (totalQuestions * 0.25).toInt()
            )
            DifficultyLevel.HARD -> mapOf(
                DifficultyLevel.EASY to (totalQuestions * 0.1).toInt(),
                DifficultyLevel.MEDIUM to (totalQuestions * 0.3).toInt(),
                DifficultyLevel.HARD to (totalQuestions * 0.6).toInt()
            )
        }
    }

    // ── Private Helpers ─────────────────────────────────────────────────

    private fun getWeakAreaRecommendations(
        results: List<TestResultModel>,
        chapters: List<Chapter>
    ): List<StudyRecommendation> {
        val weakPerformance = results
            .flatMap { it.chapterWisePerformance }
            .filter { it.isWeak }
            .groupBy { it.chapterId }
            .mapValues { it.value.map { p -> p.accuracy }.average() }

        return weakPerformance
            .toList()
            .sortedBy { it.second }
            .take(3)
            .map { (chapterId, accuracy) ->
                StudyRecommendation(
                    chapterId = chapterId,
                    priority = RecommendationPriority.HIGH,
                    reason = "Accuracy ${String.format("%.0f", accuracy)}% — needs revision",
                    suggestedAction = "Revise concepts and practice 15 questions"
                )
            }
    }

    private fun getNeglectedChapterRecommendations(
        subjectProgress: Map<String, SubjectProgressData>,
        chapters: List<Chapter>
    ): List<StudyRecommendation> {
        val notStarted = chapters.filter { it.status == ChapterStatus.NOT_STARTED }
        return notStarted.take(2).map { chapter ->
            StudyRecommendation(
                chapterId = chapter.id,
                priority = RecommendationPriority.MEDIUM,
                reason = "Not yet started — begin learning",
                suggestedAction = "Start with concept revision, then 5 easy questions"
            )
        }
    }

    private fun getDifficultyProgressionRecommendations(
        results: List<TestResultModel>,
        chapters: List<Chapter>
    ): List<StudyRecommendation> {
        val strongChapters = chapters.filter {
            it.status == ChapterStatus.STRONG || (it.averageAccuracy > 80 && it.solvedQuestions > 10)
        }

        return strongChapters.take(1).map { chapter ->
            StudyRecommendation(
                chapterId = chapter.id,
                priority = RecommendationPriority.LOW,
                reason = "Strong chapter — try harder questions",
                suggestedAction = "Attempt hard questions or timed exam mode"
            )
        }
    }

    private fun getRevisionRecommendations(
        results: List<TestResultModel>,
        chapters: List<Chapter>
    ): List<StudyRecommendation> {
        val completedChapters = chapters.filter { it.status == ChapterStatus.COMPLETED }
        // Suggest revision for chapters completed long ago
        val oldCompleted = completedChapters.filter {
            val daysSinceLastPractice = (System.currentTimeMillis() - it.lastPracticedAt) / (1000 * 60 * 60 * 24)
            daysSinceLastPractice > 7
        }

        return oldCompleted.take(2).map { chapter ->
            StudyRecommendation(
                chapterId = chapter.id,
                priority = RecommendationPriority.MEDIUM,
                reason = "Completed but not revised recently",
                suggestedAction = "Quick 10-question revision test"
            )
        }
    }

    private fun generateConfigReasoning(
        accuracy: Double,
        difficulty: DifficultyLevel,
        mode: TestMode
    ): String {
        return when {
            accuracy < 40 -> "Your accuracy is low. Starting with ${difficulty.displayName} in ${mode.displayName} for focused improvement."
            accuracy < 60 -> "Good foundation. ${difficulty.displayName} difficulty in ${mode.displayName} to strengthen concepts."
            accuracy < 80 -> "Solid performance. Stepping up to ${difficulty.displayName} in ${mode.displayName}."
            else -> "Excellent! Challenge yourself with ${difficulty.displayName} in ${mode.displayName}."
        }
    }
}

/**
 * Suggested test configuration from the recommendation engine.
 */
data class SuggestedTestConfig(
    val difficulty: DifficultyLevel,
    val testMode: TestMode,
    val questionCount: Int,
    val timeMinutes: Int,
    val enableNegativeMarking: Boolean,
    val reasoning: String
)
