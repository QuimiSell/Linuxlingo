package com.linuxlingo.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.security.AppSecurity
import com.linuxlingo.app.ui.screens.HomeScreen
import com.linuxlingo.app.ui.screens.LessonIntroScreen
import com.linuxlingo.app.ui.screens.LinuxCheatsheetScreen
import com.linuxlingo.app.ui.screens.OnboardingScreen
import com.linuxlingo.app.ui.screens.PracticeScreen
import com.linuxlingo.app.ui.screens.ProfileScreen
import com.linuxlingo.app.ui.screens.QuizScreen
import com.linuxlingo.app.ui.screens.TerminalSandboxScreen
import com.linuxlingo.app.ui.theme.LinuxBackground
import com.linuxlingo.app.ui.theme.LinuxLingoTheme
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxSurface
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.rememberWindowInfo
import com.linuxlingo.app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* optional */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        enableEdgeToEdge()
        setContent {
            LinuxLingoTheme {
                LinuxLingoApp(activity = this)
            }
        }
    }
}

private data class NavItem(val icon: ImageVector, val label: String)

@Composable
fun LinuxLingoApp(
    activity: ComponentActivity,
    viewModel: MainViewModel = viewModel()
) {
    val progress by viewModel.progress.collectAsState()
    val quizState by viewModel.quizState.collectAsState()
    val heartCountdownMs by viewModel.heartCountdownMs.collectAsState()
    val windowInfo = rememberWindowInfo()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showQuiz by rememberSaveable { mutableStateOf(false) }
    var showLessonIntro by rememberSaveable { mutableStateOf(false) }

    if (showQuiz) {
        BackHandler {
            AppSecurity.disableSecureWindow(activity)
            viewModel.exitQuiz()
            showQuiz = false
        }
    } else if (showLessonIntro) {
        BackHandler {
            viewModel.clearPendingLesson()
            showLessonIntro = false
        }
    } else if (selectedTab != 0) {
        BackHandler {
            selectedTab = 0
        }
    }

    if (!progress.hasCompletedOnboarding) {
        OnboardingScreen(
            windowInfo = windowInfo,
            onComplete = { score -> viewModel.completeOnboarding(score) }
        )
        return
    }

    val pendingLesson = viewModel.getPendingLesson()

    if (showLessonIntro && pendingLesson != null) {
        LessonIntroScreen(
            lesson = pendingLesson,
            currentCrowns = viewModel.getCrowns(pendingLesson.id),
            maxCrowns = ProgressRepository.MAX_CROWNS,
            windowInfo = windowInfo,
            onStart = {
                viewModel.startLesson(pendingLesson.id)
                showLessonIntro = false
                showQuiz = true
            },
            onBack = {
                viewModel.clearPendingLesson()
                showLessonIntro = false
            }
        )
        return
    }

    if (showQuiz && quizState.lesson != null) {
        androidx.compose.runtime.LaunchedEffect(Unit) {
            AppSecurity.enableSecureWindow(activity)
        }
        QuizScreen(
            quizState = quizState,
            hearts = progress.hearts,
            currentQuestion = viewModel.currentQuestion(),
            windowInfo = windowInfo,
            onSelectOption = viewModel::selectOption,
            onCommandChange = viewModel::updateCommandInput,
            onSubmit = viewModel::submitAnswer,
            onNext = viewModel::nextQuestion,
            onExit = {
                AppSecurity.disableSecureWindow(activity)
                viewModel.exitQuiz()
                showQuiz = false
            },
            onNextLesson = { nextId ->
                AppSecurity.disableSecureWindow(activity)
                viewModel.exitQuiz()
                showQuiz = false
                viewModel.prepareLesson(nextId)
                showLessonIntro = true
            },
            heartCountdownMs = heartCountdownMs,
            canSubmit = viewModel.canSubmit(),
            getAchievementTitle = viewModel::getAchievementTitle,
            isNextLessonUnlocked = viewModel::isNextLessonUnlocked
        )
    } else if (windowInfo.isTablet) {
        Row(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            NavigationRail(modifier = Modifier.fillMaxHeight(), containerColor = LinuxSurface) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🐧", modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 24.dp))
                    navItems.forEachIndexed { index, item ->
                        NavigationRailItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(item.icon, item.label, Modifier.size(28.dp)) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
            MainContent(
                selectedTab, progress, heartCountdownMs, viewModel, windowInfo,
                onLessonClick = { id ->
                    viewModel.prepareLesson(id)
                    showLessonIntro = true
                },
                showQuiz = { showQuiz = true },
                Modifier.weight(1f)
            )
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = LinuxSurface) {
                    navItems.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(item.icon, item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = LinuxPurple,
                                selectedTextColor = LinuxPurple,
                                indicatorColor = LinuxPurple.copy(0.15f),
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        ) { padding ->
            MainContent(
                selectedTab, progress, heartCountdownMs, viewModel, windowInfo,
                onLessonClick = { id ->
                    viewModel.prepareLesson(id)
                    showLessonIntro = true
                },
                showQuiz = { showQuiz = true },
                Modifier.padding(padding)
            )
        }
    }
}

private val navItems = listOf(
    NavItem(Icons.Default.Home, "Aprender"),
    NavItem(Icons.Default.Terminal, "Terminal"),
    NavItem(Icons.AutoMirrored.Filled.MenuBook, "Manual"),
    NavItem(Icons.Default.Refresh, "Practicar"),
    NavItem(Icons.Default.Person, "Perfil")
)

@Composable
private fun MainContent(
    selectedTab: Int,
    progress: com.linuxlingo.app.data.UserProgress,
    heartCountdownMs: Long,
    viewModel: MainViewModel,
    windowInfo: com.linuxlingo.app.ui.util.WindowInfo,
    onLessonClick: (String) -> Unit,
    showQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (selectedTab) {
        0 -> HomeScreen(
            progress = progress,
            heartCountdownMs = heartCountdownMs,
            isLessonUnlocked = viewModel::isLessonUnlocked,
            isLevelUnlocked = viewModel::isLevelUnlocked,
            getCrowns = viewModel::getCrowns,
            onLessonClick = onLessonClick,
            reviewDueCount = viewModel.getReviewDueCount(),
            onStartReview = {
                viewModel.startReview()
                showQuiz()
            },
            windowInfo = windowInfo,
            modifier = modifier
        )
        1 -> TerminalSandboxScreen(
            progress = progress,
            onCompleteMission = viewModel::completeMission,
            windowInfo = windowInfo,
            modifier = modifier
        )
        2 -> LinuxCheatsheetScreen(
            windowInfo = windowInfo,
            modifier = modifier
        )
        3 -> PracticeScreen(
            progress = progress,
            canPractice = viewModel.canPractice(),
            reviewDueCount = viewModel.getReviewDueCount(),
            onStartPractice = {
                viewModel.startPractice()
                showQuiz()
            },
            onStartReview = {
                viewModel.startReview()
                showQuiz()
            },
            windowInfo = windowInfo,
            modifier = modifier
        )
        4 -> ProfileScreen(
            progress = progress,
            onResetProgress = viewModel::resetProgress,
            onExportProgress = viewModel::exportProgress,
            onImportProgress = viewModel::importProgress,
            windowInfo = windowInfo,
            modifier = modifier
        )
    }
}
