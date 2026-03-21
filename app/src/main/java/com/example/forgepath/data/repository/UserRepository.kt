package com.example.forgepath.data.repository

import com.example.forgepath.data.model.*

/**
 * User profile and authentication repository.
 * Firebase Integration Point: Use Firebase Auth + Firestore 'users' collection.
 */
object UserRepository {

    // In-memory storage for MVP
    private var currentUser: UserProfile? = UserProfile(
        id = "user_123",
        name = "Aspirant",
        targetExam = "JEE",
        dailyGoalQuestions = 20,
        currentStreak = 4,
        longestStreak = 12,
        isDarkMode = true,
        hapticFeedbackEnabled = true,
        isOnboarded = true
    )

    /**
     * Create or update user profile.
     * Firebase Integration: Write to 'users' collection.
     */
    fun saveProfile(profile: UserProfile): UserProfile {
        currentUser = profile.copy(updatedAt = System.currentTimeMillis())
        return currentUser!!
    }

    /**
     * Get current user profile.
     * Firebase Integration: Read from 'users' collection using Auth UID.
     */
    fun getCurrentUser(): UserProfile? = currentUser

    /**
     * Create guest profile for MVP.
     */
    fun createGuestProfile(name: String = "Student"): UserProfile {
        val profile = UserProfile(
            id = "guest_${System.currentTimeMillis()}",
            name = name,
            isOnboarded = false
        )
        currentUser = profile
        return profile
    }

    /**
     * Complete onboarding setup.
     */
    fun completeOnboarding(
        name: String,
        classLevel: String,
        targetExam: String,
        subjects: List<String>,
        dailyGoal: Int
    ): UserProfile {
        val updated = (currentUser ?: createGuestProfile()).copy(
            name = name,
            classLevel = classLevel,
            targetExam = targetExam,
            dailyGoalQuestions = dailyGoal,
            isOnboarded = true,
            updatedAt = System.currentTimeMillis()
        )
        currentUser = updated
        return updated
    }

    /**
     * Update streak data.
     */
    fun updateStreak(streakData: com.example.forgepath.domain.engine.StreakUpdate): UserProfile {
        val updated = currentUser?.copy(
            currentStreak = streakData.currentStreak,
            longestStreak = streakData.longestStreak,
            lastActiveDate = streakData.lastActiveDate,
            updatedAt = System.currentTimeMillis()
        ) ?: return createGuestProfile()
        currentUser = updated
        return updated
    }

    /**
     * Update study statistics after test completion.
     */
    fun updateStats(
        testsCompleted: Int = 0,
        questionsSolved: Int = 0,
        accuracy: Double = 0.0,
        studyTimeMinutes: Long = 0
    ): UserProfile {
        val user = currentUser ?: return createGuestProfile()
        // No stats in UserProfile, we assume tests are handled via StudyProgress
        val updated = user.copy(
            updatedAt = System.currentTimeMillis()
        )
        currentUser = updated
        return updated
    }

    /**
     * Update user preferences.
     */
    fun updatePreferences(
        enableNotifications: Boolean? = null,
        enableDailyReminder: Boolean? = null,
        reminderTime: String? = null,
        preferredDifficulty: DifficultyLevel? = null,
        preferredTestMode: TestMode? = null,
        targetExam: String? = null,
        isDarkMode: Boolean? = null,
        hapticFeedbackEnabled: Boolean? = null,
        dailyGoal: Int? = null
    ): UserProfile {
        val user = currentUser ?: return createGuestProfile()
        val updated = user.copy(
            reminderTime = reminderTime ?: user.reminderTime,
            preferredDifficulty = preferredDifficulty ?: user.preferredDifficulty,
            preferredTestMode = preferredTestMode ?: user.preferredTestMode,
            targetExam = targetExam ?: user.targetExam,
            isDarkMode = isDarkMode ?: user.isDarkMode,
            hapticFeedbackEnabled = hapticFeedbackEnabled ?: user.hapticFeedbackEnabled,
            dailyGoalQuestions = dailyGoal ?: user.dailyGoalQuestions,
            updatedAt = System.currentTimeMillis()
        )
        currentUser = updated
        return updated
    }

    /**
     * Check if user is onboarded.
     */
    fun isOnboarded(): Boolean = currentUser?.isOnboarded == true

    /**
     * Reset all progress.
     */
    fun resetProgress(): UserProfile {
        val user = currentUser ?: return createGuestProfile()
        val reset = user.copy(
            currentStreak = 0,
            updatedAt = System.currentTimeMillis()
        )
        currentUser = reset
        return reset
    }
}
