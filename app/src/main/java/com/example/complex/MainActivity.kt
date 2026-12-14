package com.example.complex.ui

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.complex.ChangePasswordScreen
import com.example.complex.EditNameScreen
import com.example.complex.R
import com.example.complex.data.local.TokenManager
import java.util.Locale

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home")
    object Learning : Screen("learning")
    object Reading : Screen("reading")
    object WordPractice : Screen("word_practice")
    object Review : Screen("review")
    object Quiz : Screen("quiz")
    object Dashboard : Screen("dashboard")
    object Logout : Screen("logout")
    object EditName : Screen("edit_name")
    object ChangePassword : Screen("change_password")
    object Competition : Screen("competition")
    object Dictionary : Screen("dictionary")
}

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TokenManager.init(this)
        tts = TextToSpeech(this) { status -> if (status == TextToSpeech.SUCCESS) tts?.language = Locale.US }

        setContent {
            val navController = rememberNavController()
            val mainViewModel: MainViewModel = viewModel()
            var showNoHeartsDialog by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) { if (TokenManager.getToken() != null) mainViewModel.fetchAllData() }

            val currentUser = mainViewModel.currentUser
            val learningPath = mainViewModel.learningPath
            val dailyWord = mainViewModel.dailyWord

            val learningSteps = remember(learningPath, currentUser) {
                val steps = mutableListOf<LearningStep>()
                val pathSteps = learningPath.firstOrNull()?.steps.orEmpty()
                val completedIds = currentUser?.completedSteps.orEmpty().toSet()
                val firstIncompleteIndex = pathSteps.indexOfFirst { it._id !in completedIds }
                    .let { if (it < 0) pathSteps.size else it }

                pathSteps.forEachIndexed { index, stepDto ->
                    val isCompleted = stepDto._id in completedIds
                    val isCurrent = !isCompleted && index == firstIncompleteIndex
                    steps.add(
                        LearningStep(
                            title = stepDto.title,
                            subtitle = when {
                                isCompleted -> "Completed."
                                isCurrent -> "In progress."
                                else -> "Locked."
                            },
                            xp = "+ ${stepDto.xpReward} XP",
                            status = when {
                                isCompleted -> StepStatus.COMPLETED
                                isCurrent -> StepStatus.CURRENT
                                else -> StepStatus.LOCKED
                            },
                            icon = when(index) { 0 -> StepIcon.BOOK; 1 -> StepIcon.CHECK; 2 -> StepIcon.REVIEW; else -> StepIcon.STAR }
                        )
                    )
                }
                steps
            }

            val avatarResIds = listOf(R.drawable.avatar_1, R.drawable.avatar_2, R.drawable.avatar_3, R.drawable.avatar_4, R.drawable.avatar_5, R.drawable.avatar_6)

            if (showNoHeartsDialog) {
                AlertDialog(
                    onDismissRequest = { showNoHeartsDialog = false },
                    title = { Text("Out of Hearts!") },
                    text = { Text("You have 0 hearts. Please wait until midnight to get 5 new hearts.") },
                    confirmButton = {
                        Button(onClick = { showNoHeartsDialog = false }) { Text("OK") }
                    }
                )
            }

            NavHost(navController = navController, startDestination = if (TokenManager.getToken() != null) Screen.Home.route else Screen.Login.route) {
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginSuccess = { mainViewModel.fetchAllData(); navController.navigate(Screen.Home.route) { popUpTo(Screen.Login.route) { inclusive = true } } },
                        onNavigateToRegister = { navController.navigate(Screen.SignUp.route) }
                    )
                }
                composable(Screen.SignUp.route) {
                    SignUpScreen(
                        onBack = { navController.popBackStack() },
                        onCreateAccount = { _, _ -> mainViewModel.fetchAllData(); navController.navigate(Screen.Home.route) { popUpTo(Screen.Login.route) { inclusive = true } } },
                        onNavigateToLogin = { navController.popBackStack() }
                    )
                }
                composable(Screen.Home.route) {
                    val completedCount = currentUser?.completedSteps?.size ?: 0
                    val totalSteps = learningPath.firstOrNull()?.steps?.size ?: 4
                    val recentProgress = if (totalSteps > 0) completedCount.toFloat() / totalSteps else 0f

                    val currentXp = currentUser?.xp ?: 0
                    val currentLevel = currentUser?.level ?: 1
                    val xpInCurrentLevel = currentXp - ((currentLevel - 1) * 100)
                    val levelProgress = (xpInCurrentLevel.toFloat() / 100f).coerceIn(0f, 1f)

                    val pathTitle = learningPath.firstOrNull()?.title ?: "The Programming Process"

                    val currentStepDto = learningPath.firstOrNull()?.steps?.firstOrNull { step ->
                        !(currentUser?.completedSteps?.contains(step._id) == true)
                    } ?: learningPath.firstOrNull()?.steps?.lastOrNull()

                    val recentStepText = if (completedCount >= totalSteps) {
                        "All steps completed!"
                    } else {
                        "Current: ${currentStepDto?.title ?: "Unknown"} • Step ${completedCount + 1} of $totalSteps"
                    }

                    HomeDashboardScreen(
                        hearts = currentUser?.lives ?: 5, points = currentXp, level = currentLevel,
                        levelProgress = levelProgress,
                        streakDays = currentUser?.streak ?: 0,
                        dailyWordTitle = dailyWord?.englishWord ?: "No Word Available", dailyWordDefinition = dailyWord?.definition ?: "Please check backend data.", dailyWordExample = dailyWord?.definition ?: "",
                        recentTitle = pathTitle,
                        recentStep = recentStepText,
                        recentProgress = recentProgress,
                        onMenuClick = { navController.navigate(Screen.Dashboard.route) },
                        onTabSelected = { tab ->
                            when (tab) {
                                DashboardTab.HOME -> navController.navigate(Screen.Home.route)
                                DashboardTab.LEARNING -> navController.navigate(Screen.Learning.route)
                                DashboardTab.COMPETITION -> navController.navigate(Screen.Competition.route)
                                DashboardTab.DICTIONARY -> navController.navigate(Screen.Dictionary.route)
                            }
                        }
                    )
                }
                composable(Screen.Learning.route) {
                    val completedCount = currentUser?.completedSteps?.size ?: 0
                    val totalSteps = learningPath.firstOrNull()?.steps?.size ?: 4
                    val progress = if (totalSteps > 0) completedCount.toFloat() / totalSteps else 0f
                    val pathSteps = learningPath.firstOrNull()?.steps.orEmpty()
                    val completedIds = currentUser?.completedSteps.orEmpty().toSet()
                    val nextStepIndex = pathSteps.indexOfFirst { it._id !in completedIds }
                    val currentStep = (if (nextStepIndex < 0) totalSteps else nextStepIndex + 1).coerceAtMost(totalSteps)
                    LearningPathScreen(
                        currentStep = currentStep, learningSteps = learningSteps, progress = progress, hearts = currentUser?.lives ?: 5, points = currentUser?.xp ?: 0,
                        onDashboardClick = { navController.navigate(Screen.Dashboard.route) },
                        onTabSelected = { tab ->
                            when (tab) {
                                DashboardTab.HOME -> navController.navigate(Screen.Home.route)
                                DashboardTab.LEARNING -> navController.navigate(Screen.Learning.route)
                                DashboardTab.COMPETITION -> navController.navigate(Screen.Competition.route)
                                else -> {}
                            }
                        },
                        onStepClick = { step ->
                            val index = learningSteps.indexOf(step)
                            if (step.status != StepStatus.LOCKED) {
                                if ((currentUser?.lives ?: 0) <= 0) showNoHeartsDialog = true
                                else {
                                    when (index) {
                                        0 -> navController.navigate(Screen.Reading.route)
                                        1 -> navController.navigate(Screen.WordPractice.route)
                                        2 -> navController.navigate(Screen.Review.route)
                                        3 -> navController.navigate(Screen.Quiz.route)
                                    }
                                }
                            }
                        }
                    )
                }
                composable(Screen.Reading.route) {
                    val readingStep = learningPath.firstOrNull()?.steps?.firstOrNull()
                    ReadingScreen(
                        title = readingStep?.title ?: "The Programming Process",
                        content = readingStep?.content?.takeIf { it.isNotBlank() } ?: "Every computer program begins with a problem to solve. Developers plan an algorithm, write code, test the result, and improve the program by fixing bugs.",
                        onClose = { navController.popBackStack() },
                        onDone = { val step = learningPath.firstOrNull()?.steps?.firstOrNull(); mainViewModel.completeStep(step?._id ?: "reading", step?.xpReward ?: 30); navController.popBackStack() },
                        onSpeak = { word -> tts?.speak(word, TextToSpeech.QUEUE_FLUSH, null, null) }
                    )
                }
                composable(Screen.WordPractice.route) {
                    WordPracticeScreen(
                        onSpeak = { word -> tts?.speak(word, TextToSpeech.QUEUE_FLUSH, null, null) },
                        onClose = { navController.popBackStack() },
                        onFinishSuccess = { earnedXp -> if (earnedXp > 0) { val step = learningPath.firstOrNull()?.steps?.getOrNull(1); mainViewModel.completeStep(step?._id ?: "word_practice", earnedXp) }; navController.popBackStack() },
                        onHeartLost = { mainViewModel.loseHeart() }
                    )
                }
                composable(Screen.Review.route) {
                    ReviewScreen(
                        onClose = { navController.popBackStack() },
                        onFinish = { val step = learningPath.firstOrNull()?.steps?.getOrNull(2); mainViewModel.completeStep(step?._id ?: "review", step?.xpReward ?: 30); navController.popBackStack() },
                        onHeartLost = { mainViewModel.loseHeart() }
                    )
                }
                composable(Screen.Quiz.route) {
                    QuizScreen(
                        onClose = { navController.popBackStack() },
                        onFinish = { earnedXp -> if (earnedXp > 0) { val step = learningPath.firstOrNull()?.steps?.getOrNull(3); mainViewModel.completeStep(step?._id ?: "quiz", earnedXp) }; navController.popBackStack() },
                        onHeartLost = { mainViewModel.loseHeart() }
                    )
                }
                composable(Screen.Dashboard.route) {
                    val savedAvatar = currentUser?.avatar.orEmpty()
                    val currentAvatarIndex = savedAvatar.substringAfter("avatar_", "").toIntOrNull()?.minus(1)?.takeIf { it in avatarResIds.indices }
                        ?: avatarResIds.indexOfFirst { it.toString() == savedAvatar }.takeIf { it >= 0 }
                    ProfileDashboardScreen(
                        fullName = currentUser?.name ?: "User", email = currentUser?.email ?: "email@example.com", level = currentUser?.level ?: 1, hearts = currentUser?.lives ?: 5, points = currentUser?.xp ?: 0,
                        avatarResIds = avatarResIds, selectedAvatar = currentAvatarIndex, onAvatarSelected = { index -> mainViewModel.updateAvatar("avatar_${index + 1}") },
                        onBack = { navController.popBackStack() }, onFullNameClick = { navController.navigate(Screen.EditName.route) }, onPasswordClick = { navController.navigate(Screen.ChangePassword.route) }, onLogOut = { navController.navigate(Screen.Logout.route) }
                    )
                }
                composable(Screen.EditName.route) {
                    EditNameScreen(currentName = currentUser?.name ?: "", onBackClick = { navController.popBackStack() }, onSaveClick = { newName: String -> mainViewModel.updateName(newName); navController.popBackStack() })
                }
                composable(Screen.ChangePassword.route) {
                    ChangePasswordScreen(currentPassword = "", onBackClick = { navController.popBackStack() }, onSaveClick = { navController.popBackStack() })
                }
                composable(Screen.Logout.route) {
                    LogoutConfirmScreen(
                        streakDays = currentUser?.streak ?: 0, totalXp = currentUser?.xp ?: 0, level = currentUser?.level ?: 1,
                        onBack = { navController.popBackStack() }, onStayLoggedIn = { navController.popBackStack() },
                        onLogOut = { TokenManager.clearToken(); mainViewModel.currentUser = null; navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } } }
                    )
                }
                composable(Screen.Dictionary.route) {
                    DictionaryScreen(
                        words = learningPath.flatMap { it.words }.distinctBy { it._id ?: it.englishWord.orEmpty() },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Screen.Competition.route) {
                    CompetitionScreen(
                        mainViewModel = mainViewModel,
                        onBackToHome = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        tts?.stop(); tts?.shutdown(); super.onDestroy()
    }
}