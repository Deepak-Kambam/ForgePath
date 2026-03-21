package com.example.forgepath.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.forgepath.data.model.*
import com.example.forgepath.data.repository.*
import com.example.forgepath.domain.engine.*
import kotlinx.coroutines.launch

/**
 * Main dashboard ViewModel for Home/Mission Control.
 */
class DashboardViewModel : ViewModel() {

    private val userRepository = UserRepository
    private val testRepository = TestRepository
    private val progressRepository = ProgressRepository
    private val recommendationEngine = RecommendationEngine()

    var dashboardState by mutableStateOf(DashboardState())
        private set

    fun loadDashboard() {
        viewModelScope.launch {
            val user = userRepository.getCurrentUser() ?: return@launch
            val stats = testRepository.getTotalStats(user.id)
            
            // Get subjects with progress
            val subjects = SubjectModel.allSubjects().map { subject ->
                val progress = progressRepository.getSubjectProgress(subject.id)
                subject.copy(
                    totalChapters = progress.totalChapters,
                    completedChapters = progress.chaptersCompleted,
                    totalQuestions = progress.questionsSolved,
                    overallAccuracy = progress.accuracy
                )
            }

            // Get recommendations
            val suggestions = recommendationEngine.generateDailyRecommendations(user, subjects)

            dashboardState = DashboardState(
                user = user,
                subjects = subjects,
                recentActivity = testRepository.getResultHistory(user.id, limit = 5),
                dailyRecommendations = suggestions,
                totalProgress = if (subjects.isNotEmpty()) subjects.sumOf { it.completedChapters }.toFloat() / subjects.sumOf { it.totalChapters } else 0f,
                streak = user.currentStreak,
                dailyGoalProgress = (stats.totalQuestions % 20) / 20f,
                isLoading = false
            )
        }
    }
}

data class DashboardState(
    val user: UserProfile = UserProfile(),
    val subjects: List<SubjectModel> = emptyList(),
    val recentActivity: List<TestResultModel> = emptyList(),
    val dailyRecommendations: List<DashboardRecommendation> = emptyList(),
    val weakChapters: List<Chapter> = emptyList(),
    val todayQuestionsSolved: Int = 0,
    val totalProgress: Float = 0f,
    val streak: Int = 0,
    val dailyGoalProgress: Float = 0f,
    val isLoading: Boolean = true
)
