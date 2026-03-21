package com.example.forgepath.data.model

import androidx.compose.ui.graphics.Color
import com.example.forgepath.ui.theme.*

/**
 * Represents a subject in the JEEPath app.
 */
data class SubjectModel(
    val id: String = "",
    val name: String = "",
    val shortName: String = "",
    val iconName: String = "",
    val colorHex: String = "#4F8CFF",
    val totalChapters: Int = 0,
    val completedChapters: Int = 0,
    val totalQuestions: Int = 0,
    val solvedQuestions: Int = 0,
    val overallAccuracy: Double = 0.0,
    val lastPracticedAt: Long = 0L
) {
    val progressPercent: Float
        get() = if (totalChapters > 0) completedChapters.toFloat() / totalChapters else 0f
    
    val color: Color
        get() = try { Color(android.graphics.Color.parseColor(colorHex)) } catch (e: Exception) { PrimaryBlue }

    companion object {
        fun physics() = SubjectModel(
            id = "physics",
            name = "Physics",
            shortName = "PHY",
            iconName = "science",
            colorHex = "#4F8CFF"
        )
        fun chemistry() = SubjectModel(
            id = "chemistry",
            name = "Chemistry",
            shortName = "CHE",
            iconName = "biotech",
            colorHex = "#32D583"
        )
        fun mathematics() = SubjectModel(
            id = "mathematics",
            name = "Mathematics",
            shortName = "MAT",
            iconName = "calculate",
            colorHex = "#7A5CFF"
        )
        fun allSubjects() = listOf(physics(), chemistry(), mathematics())
    }
}

/**
 * Test result analytics model.
 */
data class TestResultModel(
    val id: String = "",
    val testId: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val chapterIds: List<String> = emptyList(),
    val testMode: TestMode = TestMode.PRACTICE,
    val totalQuestions: Int = 0,
    val attemptedQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val wrongAnswers: Int = 0,
    val unattemptedQuestions: Int = 0,
    val totalMarks: Int = 0,
    val obtainedMarks: Double = 0.0,
    val negativeMarksDeducted: Double = 0.0,
    val accuracyPercent: Double = 0.0,
    val totalTimeSeconds: Long = 0L,
    val averageTimePerQuestion: Double = 0.0,
    val questionResults: List<QuestionResultModel> = emptyList(),
    val chapterWisePerformance: List<ChapterPerformanceModel> = emptyList(),
    val questionTypePerformance: List<QuestionTypePerformanceModel> = emptyList(),
    val improvementSuggestions: List<String> = emptyList(),
    val completedAt: Long = System.currentTimeMillis(),
    val streakDay: Int = 0
) {
    val score: Double get() = obtainedMarks
}

data class QuestionResultModel(
    val questionId: String = "",
    val questionIndex: Int = 0,
    val isCorrect: Boolean = false,
    val isAttempted: Boolean = false,
    val isMarkedForReview: Boolean = false,
    val isBookmarked: Boolean = false,
    val selectedOptionIndex: Int? = null,
    val userAnswer: String? = null,
    val timeSpentSeconds: Int = 0,
    val marksObtained: Double = 0.0
)

data class ChapterPerformanceModel(
    val chapterId: String = "",
    val chapterName: String = "",
    val totalQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val accuracy: Double = 0.0,
    val averageTime: Double = 0.0,
    val isWeak: Boolean = false
)

data class QuestionTypePerformanceModel(
    val questionType: QuestionType = QuestionType.MCQ,
    val totalQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val accuracy: Double = 0.0,
    val averageTime: Double = 0.0
)

enum class TestMode {
    PRACTICE, EXAM, REVISION, CHALLENGE, SPEED;
    val displayName: String get() = name.lowercase().replaceFirstChar { it.uppercase() }
}
enum class TestStatus { NOT_STARTED, IN_PROGRESS, COMPLETED, ABANDONED }
enum class DifficultyLevel {
    EASY, MEDIUM, HARD;
    val displayName: String get() = name.lowercase().replaceFirstChar { it.uppercase() }
}
enum class QuestionStatus { NOT_VISITED, VISITED, ANSWERED, MARKED_FOR_REVIEW, SKIPPED }

data class UserProfile(
    val id: String = "guest_user",
    val name: String = "Seeker",
    val classLevel: String = "class_12",
    val targetExam: String = "jee",
    val preferredDifficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val xpPoints: Int = 0,
    val level: Int = 1,
    val dailyGoalQuestions: Int = 20,
    val badges: List<String> = emptyList(),
    val onboardingCompleted: Boolean = false,
    val isOnboarded: Boolean = false,
    val reminderTime: String = "08:00",
    val isDarkMode: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val preferredTestMode: TestMode = TestMode.PRACTICE,
    val updatedAt: Long = System.currentTimeMillis(),
    val lastActiveDate: Long = System.currentTimeMillis()
)

data class StudyProgress(
    val id: String = "",
    val userId: String = "",
    val date: String = "",
    val totalTestsCompleted: Int = 0,
    val totalQuestionsSolved: Int = 0,
    val overallAccuracy: Double = 0.0,
    val totalStudyTimeMinutes: Long = 0L,
    val weakChapters: List<String> = emptyList(),
    val strongChapters: List<String> = emptyList(),
    val subjectProgress: Map<String, SubjectProgressData> = emptyMap(),
    val dailyStats: DailyStats = DailyStats(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class SubjectProgressData(
    val subjectId: String = "",
    val chaptersCompleted: Int = 0,
    val totalChapters: Int = 0,
    val questionsSolved: Int = 0,
    val accuracy: Double = 0.0,
    val timeSpentMinutes: Long = 0L,
    val weakChapters: List<String> = emptyList(),
    val strongChapters: List<String> = emptyList()
) {
    val masteryPercent: Float get() = if (totalChapters > 0) chaptersCompleted.toFloat() / totalChapters else 0f
}

data class DailyStats(
    val questionsSolved: Int = 0,
    val testsCompleted: Int = 0,
    val accuracy: Double = 0.0,
    val timeSpentMinutes: Int = 0,
    val goalMet: Boolean = false
)

data class Chapter(
    val id: String = "",
    val subjectId: String = "",
    val name: String = "",
    val chapterNumber: Int = 0,
    val classLevel: String = "",
    val totalQuestions: Int = 0,
    val completedQuestions: Int = 0,
    val solvedQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val timeSpentMinutes: Int = 0,
    val averageAccuracy: Double = 0.0,
    val lastPracticedAt: Long = 0L,
    val status: ChapterStatus = ChapterStatus.NOT_STARTED,
    val difficultyLevel: DifficultyLevel = DifficultyLevel.MEDIUM,
    val isWeakArea: Boolean = false,
    val physicsProperties: Map<String, String> = emptyMap()
) {
    val progressPercent: Float
        get() = if (totalQuestions > 0) completedQuestions.toFloat() / totalQuestions else 0f
}

enum class ChapterStatus { NOT_STARTED, IN_PROGRESS, COMPLETED, STRONG, REVISION_NEEDED, WEAK }

data class Formula(
    val id: String = "",
    val chapterId: String = "",
    val subjectId: String = "",
    val title: String = "",
    val formula: String = "",
    val description: String = "",
    val variables: Map<String, String> = emptyMap(),
    val units: String = "",
    val isFavorite: Boolean = false,
    val difficultyLevel: DifficultyLevel = DifficultyLevel.MEDIUM,
    val createdAt: Long = System.currentTimeMillis()
)

data class Concept(
    val id: String = "",
    val chapterId: String = "",
    val subjectId: String = "",
    val title: String = "",
    val definition: String = "",
    val keyPoints: List<String> = emptyList(),
    val examples: List<String> = emptyList(),
    val isImportant: Boolean = false,
    val examRelevance: String = "both",
    val difficultyLevel: DifficultyLevel = DifficultyLevel.MEDIUM,
    val createdAt: Long = System.currentTimeMillis()
)

data class PracticeTest(
    val id: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val chapterIds: List<String> = emptyList(),
    val questions: List<Question> = emptyList(),
    val questionCount: Int = 0,
    val totalMarks: Int = 0,
    val timeLimitMinutes: Int = 60,
    val enableNegativeMarking: Boolean = true,
    val negativeMarkingFraction: Double = 0.25,
    val enableTimer: Boolean = true,
    val testMode: TestMode = TestMode.PRACTICE,
    val status: TestStatus = TestStatus.NOT_STARTED,
    val startedAt: Long = 0L,
    val completedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

data class Question(
    val id: String = "",
    val subjectId: String = "",
    val chapterId: String = "",
    val type: QuestionType = QuestionType.MCQ,
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int? = null,
    val correctAnswer: String? = null,
    val explanation: String = "",
    val formulaUsed: String? = null,
    val topic: String = "",
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val tags: List<String> = emptyList(),
    val marks: Int = 4,
    val negativeMarks: Double = 1.0,
    val diagramUrl: String? = null
)

enum class QuestionType {
    MCQ, NUMERICAL, TRUE_FALSE, SHORT_ANSWER, LONG_ANSWER, FORMULA_RECALL;
    val displayName: String
        get() = name
}

enum class RecommendationPriority { LOW, MEDIUM, HIGH, CRITICAL }

data class StudyRecommendation(
    val id: String = "",
    val chapterId: String = "",
    val priority: RecommendationPriority = RecommendationPriority.MEDIUM,
    val reason: String = "",
    val suggestedAction: String = ""
)

data class DashboardRecommendation(
    val id: String = "",
    val type: RecommendationType = RecommendationType.PRACTICE,
    val title: String = "",
    val description: String = "",
    val chapterName: String = "",
    val actionLabel: String = "START MISSION",
    val referenceId: String = "",
    val chapterId: String = "",
    val subjectId: String = "",
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val priority: RecommendationPriority = RecommendationPriority.MEDIUM
)

enum class RecommendationType { PRACTICE, REVISION, CHALLENGE }

data class Bookmark(
    val id: String = "",
    val userId: String = "",
    val type: BookmarkType = BookmarkType.QUESTION,
    val referenceId: String = "",
    val title: String = "",
    val subjectId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class BookmarkType { QUESTION, FORMULA, CONCEPT, TEST, CHAPTER;
    val displayName: String get() = name
}

data class DailyChallenge(
    val id: String = "",
    val title: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val chapterId: String = "",
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val xpReward: Int = 500,
    val date: Long = System.currentTimeMillis()
)

data class ForgeMission(
    val id: String,
    val topic: String,
    val difficulty: Int,
    val questions: List<Question>
)
