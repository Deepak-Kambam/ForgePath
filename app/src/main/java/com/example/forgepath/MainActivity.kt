package com.example.forgepath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.EaseInOutQuart
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.example.forgepath.ui.components.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.forgepath.ui.navigation.Screen
import com.example.forgepath.ui.screens.*
import com.example.forgepath.ui.theme.ForgePathTheme
import com.example.forgepath.ui.viewmodel.*

/**
 * JEEPath Main Activity.
 * Orchestrates the application lifecycle and high-level navigation.
 */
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
                    JEEPathAppNavigation()
                }
            }
        }
    }
}

@Composable
fun JEEPathAppNavigation() {
    val navController = rememberNavController()
    
    // Shared ViewModels
    val settingsViewModel: SettingsViewModel = viewModel()
    val practiceViewModel: PracticeViewModel = viewModel()
    val subjectViewModel: SubjectViewModel = viewModel()
    val dashboardViewModel: DashboardViewModel = viewModel()
    val onboardingViewModel: OnboardingViewModel = viewModel()

    val user = settingsViewModel.user

    CompositionLocalProvider(
        LocalDarkModeEnabled provides user.isDarkMode,
        LocalHapticEnabled provides user.hapticFeedbackEnabled
    ) {
        ForgePathTheme(darkTheme = user.isDarkMode) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Splash.route,
                    enterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { 1000 },
                            animationSpec = tween(500, easing = EaseInOutQuart)
                        ) + fadeIn(animationSpec = tween(500))
                    },
                    exitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { -1000 },
                            animationSpec = tween(500, easing = EaseInOutQuart)
                        ) + fadeOut(animationSpec = tween(500))
                    },
                    popEnterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { -1000 },
                            animationSpec = tween(500, easing = EaseInOutQuart)
                        ) + fadeIn(animationSpec = tween(500))
                    },
                    popExitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { 1000 },
                            animationSpec = tween(500, easing = EaseInOutQuart)
                        ) + fadeOut(animationSpec = tween(500))
                    }
                ) {
                    // ─── Splash ─────────────────────────────────
                    composable(Screen.Splash.route) {
                        SplashScreen(
                            onSplashFinished = {
                                navController.navigate(Screen.Onboarding.route) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    // ─── Onboarding ─────────────────────────────
                    composable(Screen.Onboarding.route) {
                        OnboardingScreen(
                            viewModel = onboardingViewModel,
                            onComplete = {
                                navController.navigate(Screen.HomeDashboard.route) {
                                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    // ─── Home Dashboard ─────────────────────────
                    composable(Screen.HomeDashboard.route) {
                        HomeDashboardScreen(
                            viewModel = dashboardViewModel,
                            onNavigateToSubjects = { navController.navigate(Screen.SubjectSelection.route) },
                            onNavigateToMockTest = { navController.navigate(Screen.MockTestConfig.route) },
                            onNavigateToFormulas = { navController.navigate(Screen.FormulaRevision.route) },
                            onNavigateToConcepts = { navController.navigate(Screen.ConceptRevision.route) },
                            onNavigateToDailyChallenge = { navController.navigate(Screen.DailyChallenge.route) },
                            onNavigateToProgress = { navController.navigate(Screen.ProgressDashboard.route) },
                            onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                            onNavigateToSavedTests = { navController.navigate(Screen.SavedTests.route) },
                            onNavigateToBookmarks = { navController.navigate(Screen.BookmarkedQuestions.route) },
                            onNavigateToMissionPath = { subjectId -> navController.navigate(Screen.MissionPath.createRoute(subjectId)) }
                        )
                    }

                    // ─── Subject Selection ──────────────────────
                    composable(Screen.SubjectSelection.route) {
                        SubjectSelectionScreen(
                            onBack = { navController.navigateUp() },
                            onSubjectSelected = { subject ->
                                navController.navigate(Screen.ChapterList.createRoute(subject))
                            }
                        )
                    }

                    // ─── Chapter List ───────────────────────────
                    composable(
                        Screen.ChapterList.route,
                        arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val subjectId = backStackEntry.arguments?.getString("subjectId") ?: "physics"
                        ChapterListScreen(
                            subjectId = subjectId,
                            viewModel = subjectViewModel,
                            onBack = { navController.navigateUp() },
                            onChapterClick = { chapterId ->
                                navController.navigate(Screen.PracticeSetup.createRoute(subjectId, chapterId))
                            },
                            onNavigateToMissionPath = { id ->
                                navController.navigate(Screen.MissionPath.createRoute(id))
                            }
                        )
                    }

                    // ─── Practice Setup ─────────────────────────
                    composable(
                        Screen.PracticeSetup.route,
                        arguments = listOf(
                            navArgument("subjectId") { type = NavType.StringType },
                            navArgument("chapterId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val subjectId = backStackEntry.arguments?.getString("subjectId") ?: "physics"
                        val chapterId = backStackEntry.arguments?.getString("chapterId") ?: ""
                        PracticeSetupScreen(
                            subjectId = subjectId,
                            chapterId = chapterId,
                            practiceViewModel = practiceViewModel,
                            subjectViewModel = subjectViewModel,
                            onBack = { navController.navigateUp() },
                            onStartTest = {
                                navController.navigate(Screen.ExamPractice.route)
                            }
                        )
                    }

                    // ─── Exam Practice ──────────────────────────
                    composable(Screen.ExamPractice.route) {
                        ExamPracticeScreen(
                            viewModel = practiceViewModel,
                            onComplete = {
                                navController.navigate(Screen.TestResultModel.route)
                            },
                            onExit = { navController.navigateUp() }
                        )
                    }

                    // ─── Test Result ────────────────────────────
                    composable(Screen.TestResultModel.route) {
                        TestResultScreen(
                            viewModel = practiceViewModel,
                            onDone = {
                                navController.navigate(Screen.HomeDashboard.route) {
                                    popUpTo(Screen.HomeDashboard.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    // Support Screens...
                    composable(Screen.DailyChallenge.route) { 
                        DailyChallengeScreen(
                            viewModel = viewModel(),
                            onBack = { navController.navigateUp() },
                            onStartChallenge = { /* Navigate or handle start challenge */ }
                        ) 
                    }
                    composable(Screen.MockTestConfig.route) { MockTestConfigScreen(onBack = { navController.navigateUp() }) }
                    composable(Screen.FormulaRevision.route) { 
                        FormulaRevisionScreen(
                            viewModel = viewModel(),
                            onBack = { navController.navigateUp() }
                        ) 
                    }
                    composable(Screen.ConceptRevision.route) { ConceptRevisionScreen(onBack = { navController.navigateUp() }) }
                    composable(Screen.ProgressDashboard.route) { 
                        ProgressDashboardScreen(
                            viewModel = viewModel(),
                            onBack = { navController.navigateUp() }
                        ) 
                    }
                    composable(Screen.SavedTests.route) { SavedTestsScreen(onBack = { navController.navigateUp() }) }
                    composable(Screen.BookmarkedQuestions.route) { BookmarkedQuestionsScreen(onBack = { navController.navigateUp() }) }
                    composable(Screen.MissionPath.route, arguments = listOf(navArgument("subjectId") { type = NavType.StringType })) { backStackEntry ->
                        val subjectId = backStackEntry.arguments?.getString("subjectId") ?: "physics"
                        MissionPathScreen(
                            subjectId = subjectId,
                            viewModel = subjectViewModel,
                            onBack = { navController.navigateUp() },
                            onChapterClick = { chapterId ->
                                navController.navigate(Screen.PracticeSetup.createRoute(subjectId, chapterId))
                            }
                        )
                    }
                    composable(Screen.Settings.route) { SettingsScreen(viewModel = settingsViewModel, onBack = { navController.navigateUp() }) }
                }
            }
        }
    }
}