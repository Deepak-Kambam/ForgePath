package com.example.forgepath.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.forgepath.data.model.*
import com.example.forgepath.data.repository.*
import com.example.forgepath.data.repository.QuestionRepository
import com.example.forgepath.domain.engine.*

/**
 * SubjectModel & Chapter browsing ViewModel.
 */
class SubjectViewModel : ViewModel() {

    private val progressRepository = ProgressRepository

    var subjects by mutableStateOf<List<SubjectModel>>(SubjectModel.allSubjects())
        private set

    var chapters by mutableStateOf<List<Chapter>>(emptyList())
        private set

    var selectedSubject by mutableStateOf<SubjectModel?>(null)
        private set

    var classLevelFilter by mutableStateOf<String?>(null)
        private set

    var statusFilter by mutableStateOf<ChapterStatus?>(null)
        private set

    init {
        progressRepository.initializeChapters()
    }

    fun selectSubject(subject: SubjectModel) {
        selectedSubject = subject
        loadChapters(subject.id)
    }

    fun loadChapters(subjectId: String) {
        chapters = progressRepository.getFilteredChapters(
            subjectId = subjectId,
            classLevel = classLevelFilter,
            status = statusFilter
        )
    }

    fun updateClassLevelFilter(classLevel: String?) {
        classLevelFilter = classLevel
        selectedSubject?.id?.let { loadChapters(it) }
    }

    fun updateStatusFilter(status: ChapterStatus?) {
        statusFilter = status
        selectedSubject?.id?.let { loadChapters(it) }
    }

    fun getChapterById(chapterId: String): Chapter? {
        return chapters.find { it.id == chapterId }
    }
}

/**
 * Formula revision ViewModel.
 */
class FormulaViewModel : ViewModel() {

    private val formulaRepository = FormulaRepository()

    var formulas by mutableStateOf<List<Formula>>(emptyList())
        private set

    var favorites by mutableStateOf<List<Formula>>(emptyList())
        private set

    var searchQuery by mutableStateOf("")
        private set

    fun loadFormulas(subjectId: String? = null, chapterId: String? = null) {
        formulas = when {
            chapterId != null -> formulaRepository.getFormulasForChapter(chapterId)
            subjectId != null -> formulaRepository.getFormulasForSubject(subjectId)
            else -> emptyList()
        }
    }

    fun loadFavorites() {
        favorites = formulaRepository.getFavoriteFormulas()
    }

    fun toggleFavorite(formulaId: String) {
        formulaRepository.toggleFavorite(formulaId)
        // Refresh
        if (formulas.isNotEmpty()) {
            val sId = formulas.first().subjectId
            loadFormulas(subjectId = sId)
        }
        loadFavorites()
    }

    fun search(query: String, subjectId: String? = null) {
        searchQuery = query
        if (query.isBlank()) {
            subjectId?.let { loadFormulas(subjectId = it) }
        } else {
            formulas = formulaRepository.searchFormulas(query, subjectId)
        }
    }

    fun getRandomFormulas(count: Int, subjectId: String? = null): List<Formula> {
        return formulaRepository.getRandomFormulas(count, subjectId)
    }
}

/**
 * Progress dashboard ViewModel.
 */
class ProgressViewModel : ViewModel() {

    private val testRepository = TestRepository
    private val progressRepository = ProgressRepository
    private val userRepository = UserRepository
    private val scoringEngine = ScoringEngine()

    var progressState by mutableStateOf(ProgressState())
        private set

    fun loadProgress() {
        val user = userRepository.getCurrentUser() ?: return
        val stats = testRepository.getTotalStats(user.id)
        val recentResults = testRepository.getResultHistory(user.id, limit = 50)

        val weakAnalysis = scoringEngine.analyzeWeakAreas(recentResults)

        val subjectProgress = listOf("physics", "chemistry", "mathematics")
            .associateWith { progressRepository.getSubjectProgress(it) }

        val phy = progressRepository.getSubjectProgress("physics").masteryPercent
        val chem = progressRepository.getSubjectProgress("chemistry").masteryPercent
        val math = progressRepository.getSubjectProgress("mathematics").masteryPercent

        progressState = ProgressState(
            totalTests = stats.totalTests,
            totalQuestionsSolved = stats.totalQuestions,
            overallAccuracy = stats.averageAccuracy,
            totalStudyMinutes = stats.totalTimeMinutes,
            weakChapters = weakAnalysis.weakChapters,
            physicsMastery = phy,
            chemistryMastery = chem,
            mathMastery = math,
            testHistory = recentResults.take(20),
            currentStreak = user.currentStreak,
            longestStreak = user.longestStreak
        )
    }
}

data class ProgressState(
    val totalTests: Int = 0,
    val totalQuestionsSolved: Int = 0,
    val overallAccuracy: Double = 0.0,
    val totalStudyMinutes: Long = 0,
    val weakChapters: List<String> = emptyList(),
    val improvementSuggestions: List<String> = emptyList(),
    val physicsMastery: Float = 0f,
    val chemistryMastery: Float = 0f,
    val mathMastery: Float = 0f,
    val testHistory: List<TestResultModel> = emptyList(),
    val currentStreak: Int = 0,
    val longestStreak: Int = 0
)

/**
 * Onboarding ViewModel.
 */
class OnboardingViewModel : ViewModel() {

    private val userRepository = UserRepository

    var name by mutableStateOf("")
    var classLevel by mutableStateOf("class_11")
    var targetExam by mutableStateOf("jee")
    var selectedSubjects by mutableStateOf(listOf("physics", "chemistry", "mathematics"))
    var dailyGoal by mutableStateOf(20)
    var currentStep by mutableStateOf(0)

    fun completeOnboarding(): UserProfile {
        return userRepository.completeOnboarding(
            name = name,
            classLevel = classLevel,
            targetExam = targetExam,
            subjects = selectedSubjects,
            dailyGoal = dailyGoal
        )
    }

    fun toggleSubject(subjectId: String) {
        selectedSubjects = if (subjectId in selectedSubjects) {
            selectedSubjects - subjectId
        } else {
            selectedSubjects + subjectId
        }
    }

    fun nextStep() {
        if (currentStep < 2) currentStep++
    }

    fun previousStep() {
        if (currentStep > 0) currentStep--
    }
}

/**
 * Bookmark ViewModel.
 */
class BookmarkViewModel : ViewModel() {

    private val bookmarkRepository = BookmarkRepository()
    private val questionRepository = QuestionRepository

    var bookmarks by mutableStateOf<List<Bookmark>>(emptyList())
        private set

    var filterType by mutableStateOf<BookmarkType?>(null)
        private set

    fun loadBookmarks(userId: String) {
        bookmarks = bookmarkRepository.getBookmarks(userId, type = filterType)
    }

    fun setFilter(type: BookmarkType?) {
        filterType = type
    }

    fun removeBookmark(bookmarkId: String, userId: String) {
        bookmarkRepository.removeBookmark(bookmarkId)
        loadBookmarks(userId)
    }
}

/**
 * Settings ViewModel.
 */
class SettingsViewModel : ViewModel() {

    private val userRepository = UserRepository

    var user by mutableStateOf(userRepository.getCurrentUser() ?: UserProfile())
        private set

    fun updateNotifications(enabled: Boolean) {
        user = userRepository.updatePreferences(enableNotifications = enabled)
    }

    fun updateDailyReminder(enabled: Boolean) {
        user = userRepository.updatePreferences(enableDailyReminder = enabled)
    }

    fun updateReminderTime(time: String) {
        user = userRepository.updatePreferences(reminderTime = time)
    }

    fun updateTargetExam(exam: String) {
        user = userRepository.updatePreferences(targetExam = exam)
    }

    fun updatePreferredDifficulty(difficulty: DifficultyLevel) {
        user = userRepository.updatePreferences(preferredDifficulty = difficulty)
    }

    fun toggleDarkMode(enabled: Boolean) {
        user = userRepository.updatePreferences(isDarkMode = enabled)
    }

    fun toggleHaptics(enabled: Boolean) {
        user = userRepository.updatePreferences(hapticFeedbackEnabled = enabled)
    }

    fun updateDailyGoal(goal: Int) {
        user = userRepository.updatePreferences(dailyGoal = goal)
    }

    fun resetProgress() {
        user = userRepository.resetProgress()
    }
}

/**
 * Daily challenge ViewModel.
 */
class DailyChallengeViewModel : ViewModel() {

    var currentChallenge by mutableStateOf<DailyChallenge?>(null)
        private set

    var challengeStatus by mutableStateOf("pending") // pending, completed
        private set

    init {
        loadDailyChallenge()
    }

    private fun loadDailyChallenge() {
        // Mocking for now
        currentChallenge = DailyChallenge(
            id = "dc_${System.currentTimeMillis() % 1000}",
            title = "Modern Physics Mastery",
            subjectId = "physics",
            subjectName = "Physics",
            chapterId = "modern_physics_01",
            difficulty = DifficultyLevel.HARD
        )
    }

    fun completeChallenge() {
        challengeStatus = "completed"
    }
}
