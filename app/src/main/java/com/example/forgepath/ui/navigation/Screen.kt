package com.example.forgepath.ui.navigation

/**
 * JEEPath navigation routes.
 * Defines all screens in the app and their navigation routes.
 */
sealed class Screen(val route: String) {
    // ── Onboarding Flow ─────────────────────────────────────────────────
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object ProfileSetup : Screen("profile_setup")

    // ── Main Dashboard ──────────────────────────────────────────────────
    data object HomeDashboard : Screen("home_dashboard")

    // ── SubjectModel & Chapter Flow ──────────────────────────────────────────
    data object SubjectSelection : Screen("subject_selection")
    data object ChapterList : Screen("chapter_list/{subjectId}") {
        fun createRoute(subjectId: String) = "chapter_list/$subjectId"
    }

    // ── Practice Flow ───────────────────────────────────────────────────
    data object PracticeSetup : Screen("practice_setup/{subjectId}/{chapterId}") {
        fun createRoute(subjectId: String, chapterId: String) = "practice_setup/$subjectId/$chapterId"
    }
    data object ExamPractice : Screen("exam_practice")  // Test data passed via shared ViewModel
    data object TestResultModel : Screen("test_result")      // Results from shared ViewModel

    // ── Daily Challenge ─────────────────────────────────────────────────
    data object DailyChallenge : Screen("daily_challenge")

    // ── Mock Tests ──────────────────────────────────────────────────────
    data object MockTestConfig : Screen("mock_test_config")

    // ── Formula & Concept Revision ──────────────────────────────────────
    data object FormulaRevision : Screen("formula_revision")
    data object FormulaFlashcard : Screen("formula_flashcard/{subjectId}/{chapterId}") {
        fun createRoute(subjectId: String, chapterId: String) = "formula_flashcard/$subjectId/$chapterId"
    }
    data object ConceptRevision : Screen("concept_revision")

    // ── Progress & History ──────────────────────────────────────────────
    data object ProgressDashboard : Screen("progress_dashboard")
    data object SavedTests : Screen("saved_tests")
    data object BookmarkedQuestions : Screen("bookmarked_questions")
    data object MissionPath : Screen("mission_path/{subjectId}") {
        fun createRoute(subjectId: String) = "mission_path/$subjectId"
    }


    // ── Settings ────────────────────────────────────────────────────────
    data object Settings : Screen("settings")
}
