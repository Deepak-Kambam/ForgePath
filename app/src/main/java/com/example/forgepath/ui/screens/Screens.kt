package com.example.forgepath.ui.screens

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Role : Screen("role")
    object StudentHome : Screen("student_home")
    object AILearn : Screen("ai_learn")
    object ScanPath : Screen("scan_path")
    object LiveLearn : Screen("live_learn")
    object MasteryMode : Screen("mastery_mode/{topic}/{diff}/{count}") {
        fun createRoute(topic: String, diff: Int, count: Int) = "mastery_mode/$topic/$diff/$count"
    }
    object ProgressPath : Screen("progress_path")
    object DailyForge : Screen("daily_forge")
    object Certificates : Screen("certificates")
    object Leaderboard : Screen("leaderboard")
    object FacultyHome : Screen("faculty_home")
    object DeployQuiz : Screen("deploy_quiz")
    object Results : Screen("results/{score}/{total}/{history}") {
        fun createRoute(score: Int, total: Int, history: String) = "results/$score/$total/$history"
    }
}
