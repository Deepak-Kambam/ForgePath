package com.example.forgepath.domain.engine

import com.example.forgepath.data.model.UserProfile
import java.text.SimpleDateFormat
import java.util.*

/**
 * Daily streak tracking engine.
 * Firebase-ready: Streak state persisted via UserProfile.
 * Handles streak continuation, reset, and milestone tracking.
 */
class StreakEngine {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    /**
     * Update streak based on today's activity.
     * Returns updated streak count and whether a new milestone was reached.
     */
    fun updateStreak(profile: UserProfile): StreakUpdate {
        val todayMillis = getTodayStartOfDay()
        val yesterdayMillis = getYesterdayStartOfDay()
        val lastActiveStartOfDay = getStartOfDay(profile.lastActiveDate)

        val currentStreak: Int
        val isNewMilestone: Boolean

        when (profile.lastActiveDate) {
            todayMillis -> {
                // Already logged today, no change
                currentStreak = profile.currentStreak
                isNewMilestone = false
            }
            yesterdayMillis -> {
                // Consecutive day — extend streak
                currentStreak = profile.currentStreak + 1
                isNewMilestone = isMilestone(currentStreak) && !isMilestone(profile.currentStreak)
            }
            else -> {
                // Streak broken — reset to 1
                currentStreak = 1
                isNewMilestone = false
            }
        }

        val longestStreak = maxOf(profile.longestStreak, currentStreak)

        return StreakUpdate(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            lastActiveDate = System.currentTimeMillis(),
            isNewMilestone = isNewMilestone,
            milestoneMessage = if (isNewMilestone) getMilestoneMessage(currentStreak) else null,
            streakEmoji = getStreakEmoji(currentStreak),
            streakTitle = getStreakTitle(currentStreak)
        )
    }

    /**
     * Check if the streak is at risk (last active was yesterday, today not yet active).
     */
    fun isStreakAtRisk(profile: UserProfile): Boolean {
        val yesterdayMillis = getYesterdayStartOfDay()
        val todayMillis = getTodayStartOfDay()
        val lastActiveStartOfDay = getStartOfDay(profile.lastActiveDate)
        return lastActiveStartOfDay == yesterdayMillis
    }

    /**
     * Check if the streak is already broken.
     */
    fun isStreakBroken(profile: UserProfile): Boolean {
        val todayMillis = getTodayStartOfDay()
        val yesterdayMillis = getYesterdayStartOfDay()
        val lastActiveStartOfDay = getStartOfDay(profile.lastActiveDate)
        return lastActiveStartOfDay != todayMillis && lastActiveStartOfDay != yesterdayMillis
    }

    /**
     * Get days until streak milestone.
     */
    fun daysToNextMilestone(currentStreak: Int): Int {
        val milestones = listOf(3, 7, 14, 21, 30, 50, 75, 100, 150, 200, 365)
        return milestones.firstOrNull { it > currentStreak }?.let { it - currentStreak } ?: 0
    }

    // ── Private Helpers ─────────────────────────────────────────────────

    private fun getTodayStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getYesterdayStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    private fun getStartOfDay(timeInMillis: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun isMilestone(streak: Int): Boolean {
        return streak in listOf(3, 7, 14, 21, 30, 50, 75, 100, 150, 200, 365)
    }

    private fun getMilestoneMessage(streak: Int): String = when (streak) {
        3 -> "🎯 3-Day Streak! You're building a habit!"
        7 -> "🔥 1 Week Streak! Consistency is key!"
        14 -> "⭐ 2 Weeks! You're on fire!"
        21 -> "💪 21-Day Streak! Habit formed!"
        30 -> "🏆 30-Day Streak! One month champion!"
        50 -> "👑 50-Day Streak! Half century of excellence!"
        75 -> "🚀 75-Day Streak! Unstoppable!"
        100 -> "💎 100-Day Streak! Century of dedication!"
        150 -> "🌟 150 Days! Legend status!"
        200 -> "🏅 200 Days! Elite performer!"
        365 -> "🎉 365 Days! A full year of learning!"
        else -> "🎯 Streak milestone reached!"
    }

    private fun getStreakEmoji(streak: Int): String = when {
        streak >= 100 -> "💎"
        streak >= 50 -> "👑"
        streak >= 30 -> "🔥"
        streak >= 14 -> "⭐"
        streak >= 7 -> "💪"
        streak >= 3 -> "📚"
        else -> "📖"
    }

    private fun getStreakTitle(streak: Int): String = when {
        streak >= 100 -> "Diamond Scholar"
        streak >= 50 -> "Champion Learner"
        streak >= 30 -> "Dedicated Student"
        streak >= 14 -> "Consistent Practitioner"
        streak >= 7 -> "Active Learner"
        streak >= 3 -> "Getting Started"
        else -> "New Explorer"
    }
}

/**
 * Streak update result.
 */
data class StreakUpdate(
    val currentStreak: Int,
    val longestStreak: Int,
    val lastActiveDate: Long,
    val isNewMilestone: Boolean,
    val milestoneMessage: String?,
    val streakEmoji: String,
    val streakTitle: String
)
