package com.example.forgepath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseInOutQuart
import androidx.navigation.compose.*
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.forgepath.ui.screens.*
import com.example.forgepath.ui.theme.ForgePathTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ForgePathTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route,
                        enterTransition = { 
                            slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(500, easing = EaseInOutQuart)) + fadeIn(animationSpec = tween(500))
                        },
                        exitTransition = { 
                            slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(500, easing = EaseInOutQuart)) + fadeOut(animationSpec = tween(500))
                        },
                        popEnterTransition = { 
                            slideInHorizontally(initialOffsetX = { -1000 }, animationSpec = tween(500, easing = EaseInOutQuart)) + fadeIn(animationSpec = tween(500))
                        },
                        popExitTransition = { 
                            slideOutHorizontally(targetOffsetX = { 1000 }, animationSpec = tween(500, easing = EaseInOutQuart)) + fadeOut(animationSpec = tween(500))
                        }
                    ) {
                        // S1: Splash
                        composable(Screen.Splash.route) {
                            SplashScreen(
                                onNavigateToLogin = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Splash.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // S2: Login
                        composable(Screen.Login.route) {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate(Screen.Role.route)
                                }
                            )
                        }

                        // S3: Role Selection
                        composable(Screen.Role.route) {
                            RoleSelectionScreen(
                                onStudentSelected = {
                                    navController.navigate(Screen.StudentHome.route) {
                                        popUpTo(Screen.Role.route) { inclusive = true }
                                    }
                                },
                                onFacultySelected = {
                                    navController.navigate(Screen.FacultyHome.route) {
                                        popUpTo(Screen.Role.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // S4: Student Home
                        composable(Screen.StudentHome.route) {
                            StudentHomeScreen(
                                onNavigateToAILearn = { navController.navigate(Screen.AILearn.route) },
                                onNavigateToScanPath = { navController.navigate(Screen.ScanPath.route) },
                                onNavigateToLiveLearn = { navController.navigate(Screen.LiveLearn.route) },
                                onNavigateToMasteryMode = { navController.navigate(Screen.MasteryMode.route) },
                                onNavigateToProgressPath = { navController.navigate(Screen.ProgressPath.route) },
                                onNavigateToDailyForge = { navController.navigate(Screen.DailyForge.route) },
                                onNavigateToCertificates = { navController.navigate(Screen.Certificates.route) },
                                onNavigateToLeaderboard = { navController.navigate(Screen.Leaderboard.route) }
                            )
                        }

                        // S5: Faculty Home
                        composable(Screen.FacultyHome.route) {
                            FacultyHomeScreen(
                                onNavigateToDeployQuiz = { navController.navigate(Screen.DeployQuiz.route) }
                            )
                        }

                        // S6: Deploy Quiz
                        composable(Screen.DeployQuiz.route) {
                            DeployQuizScreen()
                        }

                        // S7: AI Learn
                        composable(Screen.AILearn.route) {
                            AILearnScreen(onBack = { navController.navigateUp() })
                        }

                        // S8: Scan Path
                        composable(Screen.ScanPath.route) {
                            ScanPhysicsScreen(onScanSuccess = { topic, diff, count ->
                                navController.navigate(Screen.MasteryMode.createRoute(topic, diff, count))
                            })
                        }

                        // S9: Live Learn
                        composable(Screen.LiveLearn.route) {
                            LiveQuizScreen(
                                onSyncSuccess = { navController.navigateUp() },
                                onSyncFail = { navController.navigateUp() }
                            )
                        }

                        // S10: Mastery Mode
                        composable(
                            Screen.MasteryMode.route,
                            arguments = listOf(
                                navArgument("topic") { type = NavType.StringType },
                                navArgument("diff") { type = NavType.IntType },
                                navArgument("count") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val topic = backStackEntry.arguments?.getString("topic") ?: "Physics"
                            val diff = backStackEntry.arguments?.getInt("diff") ?: 1
                            val count = backStackEntry.arguments?.getInt("count") ?: 3
                            PhysicsPlaygroundScreen(
                                topic = topic,
                                difficulty = diff,
                                count = count,
                                onMissionComplete = { score, total, history ->
                                    navController.navigate(Screen.Results.createRoute(score, total, history))
                                }
                            )
                        }

                        // S11: Progress Path
                        composable(Screen.ProgressPath.route) {
                            ProgressPathScreen(onBack = { navController.navigateUp() })
                        }

                        // S12: Daily Forge
                        composable(Screen.DailyForge.route) {
                            DailyForgeScreen(onBack = { navController.navigateUp() })
                        }

                        // S13: Certificates Placeholder
                        composable(Screen.Certificates.route) {
                            CertificateScreen(
                                onBackToHome = {
                                    navController.navigate(Screen.StudentHome.route) {
                                        popUpTo(Screen.StudentHome.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // S14: Leaderboard
                        composable(Screen.Leaderboard.route) {
                            LeaderboardScreen(onBack = { navController.navigateUp() })
                        }

                        composable(
                            Screen.Results.route,
                            arguments = listOf(
                                navArgument("score") { type = NavType.IntType },
                                navArgument("total") { type = NavType.IntType },
                                navArgument("history") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val score = backStackEntry.arguments?.getInt("score") ?: 0
                            val total = backStackEntry.arguments?.getInt("total") ?: 0
                            val history = backStackEntry.arguments?.getString("history") ?: ""
                            ResultsScreen(
                                score = score,
                                total = total,
                                history = history,
                                onNavigateToCertificate = { navController.navigate(Screen.Certificates.route) },
                                onBack = { navController.navigateUp() }
                            )
                        }
                    }
                }
            }
        }
    }
}