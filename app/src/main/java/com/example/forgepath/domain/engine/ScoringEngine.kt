package com.example.forgepath.domain.engine

import com.example.forgepath.data.model.*
import com.example.forgepath.config.AppConstants

/**
 * Scoring engine that handles marks calculation with JEE marking schemes.
 * Firebase-ready: Scoring logic is deterministic and can be verified server-side.
 * ML-ready: Score patterns can feed into weakness prediction models.
 */
class ScoringEngine {

    /**
     * Calculate score for a completed test with negative marking support.
     */
    fun calculateScore(
        questionResults: List<QuestionResultModel>,
        questions: List<Question>,
        enableNegativeMarking: Boolean,
        negativeMarkingFraction: Double = AppConstants.JEE_NEGATIVE_MARKING_FRACTION
    ): ScoreBreakdown {
        var totalMarks = 0
        var obtainedMarks = 0.0
        var negativeDeducted = 0.0
        var correct = 0
        var wrong = 0
        var unattempted = 0

        questionResults.forEachIndexed { index, result ->
            val question = questions.getOrNull(index) ?: return@forEachIndexed
            totalMarks += question.marks

            when {
                !result.isAttempted -> unattempted++
                result.isCorrect -> {
                    correct++
                    obtainedMarks += question.marks
                }
                else -> {
                    wrong++
                    if (enableNegativeMarking) {
                        val deduction = question.marks * negativeMarkingFraction
                        negativeDeducted += deduction
                        obtainedMarks -= deduction
                    }
                }
            }
        }

        val accuracy = if (correct + wrong > 0) {
            (correct.toDouble() / (correct + wrong)) * 100
        } else 0.0

        return ScoreBreakdown(
            totalMarks = totalMarks,
            obtainedMarks = obtainedMarks.coerceAtLeast(0.0), // Don't go negative
            rawObtainedMarks = obtainedMarks,
            negativeDeducted = negativeDeducted,
            correct = correct,
            wrong = wrong,
            unattempted = unattempted,
            accuracy = accuracy,
            percentageScore = if (totalMarks > 0) (obtainedMarks / totalMarks) * 100 else 0.0
        )
    }

    /**
     * Calculate per-question marks based on question type and exam style.
     */
    fun getQuestionMarks(questionType: QuestionType, examStyle: String): QuestionMarkScheme {
        return when (examStyle) {
            "jee" -> when (questionType) {
                QuestionType.MCQ -> QuestionMarkScheme(marks = 4, negativeMarks = 1.0)
                QuestionType.NUMERICAL -> QuestionMarkScheme(marks = 4, negativeMarks = 0.0) // No negative for numerical in JEE
                QuestionType.TRUE_FALSE -> QuestionMarkScheme(marks = 2, negativeMarks = 0.5)
                QuestionType.SHORT_ANSWER -> QuestionMarkScheme(marks = 2, negativeMarks = 0.5)
                QuestionType.LONG_ANSWER -> QuestionMarkScheme(marks = 5, negativeMarks = 0.0)
                QuestionType.FORMULA_RECALL -> QuestionMarkScheme(marks = 2, negativeMarks = 0.5)
            }

            else -> QuestionMarkScheme(marks = 1, negativeMarks = 0.0)
        }
    }

    /**
     * Analyze weak areas based on test results.
     * ML-ready: This output can feed into ML models for personalized recommendations.
     */
    fun analyzeWeakAreas(
        results: List<TestResultModel>,
        threshold: Double = 50.0 // Below this accuracy = weak
    ): WeakAreaAnalysis {
        val chapterScores = mutableMapOf<String, MutableList<Double>>()
        val typeScores = mutableMapOf<QuestionType, MutableList<Double>>()

        results.forEach { result ->
            result.chapterWisePerformance.forEach { perf ->
                chapterScores.getOrPut(perf.chapterId) { mutableListOf() }.add(perf.accuracy)
            }
            result.questionTypePerformance.forEach { perf ->
                typeScores.getOrPut(perf.questionType) { mutableListOf() }.add(perf.accuracy)
            }
        }

        val weakChapters = chapterScores
            .mapValues { it.value.average() }
            .filter { it.value < threshold }
            .toList()
            .sortedBy { it.second }
            .map { it.first }

        val strongChapters = chapterScores
            .mapValues { it.value.average() }
            .filter { it.value >= 80.0 }
            .toList()
            .sortedByDescending { it.second }
            .map { it.first }

        val weakTypes = typeScores
            .mapValues { it.value.average() }
            .filter { it.value < threshold }
            .keys.toList()

        return WeakAreaAnalysis(
            weakChapters = weakChapters,
            strongChapters = strongChapters,
            weakQuestionTypes = weakTypes,
            chapterAccuracyMap = chapterScores.mapValues { it.value.average() },
            typeAccuracyMap = typeScores.mapValues { it.value.average() }
        )
    }

    /**
     * Calculate study recommendation priority.
     * ML-ready: Can be enhanced with ML model predictions.
     */
    fun getStudyRecommendation(
        weakAreas: WeakAreaAnalysis,
        recentResults: List<TestResultModel>
    ): List<StudyRecommendation> {
        val recommendations = mutableListOf<StudyRecommendation>()

        // Priority 1: Weak chapters with declining accuracy
        weakAreas.weakChapters.take(3).forEach { chapterId ->
            recommendations.add(
                StudyRecommendation(
                    chapterId = chapterId,
                    priority = RecommendationPriority.HIGH,
                    reason = "Accuracy below 50% — needs revision",
                    suggestedAction = "Revise concepts and practice 20 questions"
                )
            )
        }

        // Priority 2: Chapters not practiced recently
        val recentChapters = recentResults.flatMap { it.chapterIds }.toSet()
        val allChapters = weakAreas.chapterAccuracyMap.keys
        val neglectedChapters = allChapters - recentChapters
        neglectedChapters.take(2).forEach { chapterId ->
            recommendations.add(
                StudyRecommendation(
                    chapterId = chapterId,
                    priority = RecommendationPriority.MEDIUM,
                    reason = "Not practiced recently",
                    suggestedAction = "Quick practice test with 10 questions"
                )
            )
        }

        return recommendations.sortedBy { it.priority.ordinal }
    }
}

/**
 * Score breakdown for a test.
 */
data class ScoreBreakdown(
    val totalMarks: Int,
    val obtainedMarks: Double,
    val rawObtainedMarks: Double,  // Before clamping to 0
    val negativeDeducted: Double,
    val correct: Int,
    val wrong: Int,
    val unattempted: Int,
    val accuracy: Double,
    val percentageScore: Double
)

data class QuestionMarkScheme(
    val marks: Int,
    val negativeMarks: Double
)

/**
 * Weak area analysis output.
 * ML-ready: This structure can be serialized and fed to ML models.
 */
data class WeakAreaAnalysis(
    val weakChapters: List<String>,
    val strongChapters: List<String>,
    val weakQuestionTypes: List<QuestionType>,
    val chapterAccuracyMap: Map<String, Double>,
    val typeAccuracyMap: Map<QuestionType, Double>
)
