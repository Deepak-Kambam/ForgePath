package com.example.forgepath.ui.screens

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object ProfileSetup : Screen("profile_setup")
    object HomeDashboard : Screen("home_dashboard")
    object SubjectSelection : Screen("subject_selection")
    object ChapterList : Screen("chapter_list/{subject}") {
        fun createRoute(subject: String) = "chapter_list/$subject"
    }
    object PracticeSetup : Screen("practice_setup/{subject}/{chapter}") {
        fun createRoute(subject: String, chapter: String) = "practice_setup/$subject/$chapter"
    }
    object ExamPractice : Screen("exam_practice/{subject}/{chapter}/{diff}/{count}/{mode}") {
        fun createRoute(subject: String, chapter: String, diff: Int, count: Int, mode: String) =
            "exam_practice/$subject/$chapter/$diff/$count/$mode"
    }
    object DailyChallenge : Screen("daily_challenge")
    object MockTestConfig : Screen("mock_test_config")
    object FormulaRevision : Screen("formula_revision")
    object FormulaFlashcard : Screen("formula_flashcard/{subject}") {
        fun createRoute(subject: String) = "formula_flashcard/$subject"
    }
    object ConceptRevision : Screen("concept_revision")
    object TestResultModel : Screen("test_result/{score}/{total}/{history}") {
        fun createRoute(score: Int, total: Int, history: String) = "test_result/$score/$total/$history"
    }
    object ProgressDashboard : Screen("progress_dashboard")
    object SavedTests : Screen("saved_tests")
    object BookmarkedQuestions : Screen("bookmarked_questions")
    object Settings : Screen("settings")
}
