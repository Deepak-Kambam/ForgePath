package com.example.forgepath.data.repository

import com.example.forgepath.config.AppConstants
import com.example.forgepath.data.model.*

/**
 * Progress tracking repository.
 * Firebase Integration Point: Sync progress to Firestore 'progress' collection.
 * ML Integration Point: Feed progress data to ML models for predictions.
 */
object ProgressRepository {

    // In-memory storage for MVP
    private val progressMap = mutableMapOf<String, StudyProgress>()
    private val chapterProgressMap = mutableMapOf<String, Chapter>()

    init {
        initializeChapters()
    }

    /**
     * Update chapter progress after a test.
     */
    fun updateChapterProgress(
        chapterId: String,
        questionsAttempted: Int,
        questionsCorrect: Int,
        timeSpentMinutes: Int
    ): Chapter {
        val existing = chapterProgressMap[chapterId] ?: Chapter(id = chapterId)
        val updated = existing.copy(
            solvedQuestions = existing.solvedQuestions + questionsAttempted,
            correctAnswers = existing.correctAnswers + questionsCorrect,
            timeSpentMinutes = existing.timeSpentMinutes + timeSpentMinutes,
            averageAccuracy = if ((existing.solvedQuestions + questionsAttempted) > 0) {
                ((existing.correctAnswers + questionsCorrect).toDouble() / (existing.solvedQuestions + questionsAttempted)) * 100
            } else 0.0,
            lastPracticedAt = System.currentTimeMillis(),
            status = calculateChapterStatus(
                existing.solvedQuestions + questionsAttempted,
                existing.correctAnswers + questionsCorrect,
                existing.totalQuestions
            ),
            isWeakArea = ((existing.correctAnswers + questionsCorrect).toDouble() / (existing.solvedQuestions + questionsAttempted).coerceAtLeast(1)) < 0.5
        )
        chapterProgressMap[chapterId] = updated
        return updated
    }

    /**
     * Get all chapter progress for a subject.
     */
    fun getChapterProgress(subjectId: String): List<Chapter> {
        return chapterProgressMap.values.filter { it.subjectId == subjectId }.toList()
    }

    /**
     * Get subject-level progress summary.
     */
    fun getSubjectProgress(subjectId: String): SubjectProgressData {
        val chapters = chapterProgressMap.values.filter { it.subjectId == subjectId }
        return SubjectProgressData(
            subjectId = subjectId,
            chaptersCompleted = chapters.count { it.status == ChapterStatus.COMPLETED || it.status == ChapterStatus.STRONG },
            totalChapters = chapters.size,
            questionsSolved = chapters.sumOf { it.solvedQuestions },
            accuracy = chapters.map { it.averageAccuracy }.average().takeIf { !it.isNaN() } ?: 0.0,
            timeSpentMinutes = chapters.sumOf { it.timeSpentMinutes.toLong() },
            weakChapters = chapters.filter { it.isWeakArea }.map { it.id },
            strongChapters = chapters.filter { it.status == ChapterStatus.STRONG }.map { it.id }
        )
    }

    /**
     * Get overall progress across all subjects.
     */
    fun getOverallProgress(userId: String): StudyProgress {
        val subjectProgress = listOf("physics", "chemistry", "mathematics")
            .associateWith { getSubjectProgress(it) }

        return StudyProgress(
            id = userId,
            userId = userId,
            subjectProgress = subjectProgress,
            updatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Get weak chapters across all subjects.
     */
    fun getWeakChapters(): List<Chapter> {
        return chapterProgressMap.values.filter { it.isWeakArea }.toList()
    }

    /**
     * Get strong chapters across all subjects.
     */
    fun getStrongChapters(): List<Chapter> {
        return chapterProgressMap.values.filter { it.status == ChapterStatus.STRONG }.toList()
    }

    /**
     * Initialize chapter data from constants.
     */
    fun initializeChapters() {
        val allChapters = mapOf(
            "physics" to AppConstants.PHYSICS_CHAPTERS,
            "chemistry" to AppConstants.CHEMISTRY_CHAPTERS,
            "mathematics" to AppConstants.MATHEMATICS_CHAPTERS
        )

        allChapters.forEach { (subjectId, chapters) ->
            chapters.forEachIndexed { index, chapterDef ->
                // Add some dummy progress
                val randomSeed = (subjectId.hashCode() + index) % 10
                val (status, solved, correct) = when {
                    randomSeed < 3 -> Triple(ChapterStatus.NOT_STARTED, 0, 0)
                    randomSeed < 5 -> Triple(ChapterStatus.IN_PROGRESS, 12, 6)
                    randomSeed < 7 -> Triple(ChapterStatus.COMPLETED, 40, 32)
                    randomSeed < 9 -> Triple(ChapterStatus.STRONG, 50, 48)
                    else -> Triple(ChapterStatus.WEAK, 15, 4)
                }

                chapterProgressMap[chapterDef.id] = Chapter(
                    id = chapterDef.id,
                    subjectId = subjectId,
                    name = chapterDef.name,
                    classLevel = chapterDef.classLevel,
                    chapterNumber = index + 1,
                    difficultyLevel = when (chapterDef.difficultyLevel) {
                        1 -> DifficultyLevel.EASY
                        2 -> DifficultyLevel.MEDIUM
                        else -> DifficultyLevel.HARD
                    },
                    status = status,
                    solvedQuestions = solved,
                    correctAnswers = correct,
                    totalQuestions = 50,
                    averageAccuracy = if (solved > 0) (correct.toDouble() / solved) * 100 else 0.0,
                    isWeakArea = status == ChapterStatus.WEAK
                )
            }
        }
    }

    /**
     * Get all chapters for a subject.
     */
    fun getChaptersForSubject(subjectId: String): List<Chapter> {
        return chapterProgressMap.values
            .filter { it.subjectId == subjectId }
            .sortedBy { it.chapterNumber }
            .toList()
    }

    /**
     * Get filtered chapters.
     */
    fun getFilteredChapters(
        subjectId: String,
        classLevel: String? = null,
        status: ChapterStatus? = null,
        isWeakArea: Boolean? = null
    ): List<Chapter> {
        var chapters = chapterProgressMap.values.filter { it.subjectId == subjectId }

        classLevel?.let { level ->
            chapters = chapters.filter { it.classLevel == level }
        }
        status?.let { s ->
            chapters = chapters.filter { it.status == s }
        }
        isWeakArea?.let { weak ->
            chapters = chapters.filter { it.isWeakArea == weak }
        }

        return chapters.sortedBy { it.chapterNumber }.toList()
    }

    // ── Private Helpers ─────────────────────────────────────────────────

    private fun calculateChapterStatus(solved: Int, correct: Int, total: Int): ChapterStatus {
        if (solved == 0) return ChapterStatus.NOT_STARTED
        val accuracy = correct.toDouble() / solved

        return when {
            solved >= total && accuracy >= 0.8 -> ChapterStatus.STRONG
            solved >= total -> ChapterStatus.COMPLETED
            accuracy < 0.4 -> ChapterStatus.WEAK
            else -> ChapterStatus.IN_PROGRESS
        }
    }
}
