package com.linuxlingo.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.security.AppSecurity
import com.linuxlingo.app.ui.components.Tux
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
import com.linuxlingo.app.ui.theme.TextPrimary
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.rememberWindowInfo
import com.linuxlingo.app.viewmodel.MainViewModel
import com.linuxlingo.app.viewmodel.TerminalSession

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* optional */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LinuxLingoTheme {
                LinuxLingoApp(activity = this, onOnboarded = ::requestNotifications)
            }
        }
    }

    /** Se pide tras el onboarding, cuando el recordatorio de racha ya tiene sentido para el usuario. */
    private fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

private data class NavItem(val icon: ImageVector, val label: String)

@Composable
fun LinuxLingoApp(
    activity: ComponentActivity,
    onOnboarded: () -> Unit = {},
    viewModel: MainViewModel = viewModel()
) {
    val progress by viewModel.progress.collectAsState()
    val quizState by viewModel.quizState.collectAsState()
    val windowInfo = rememberWindowInfo()
    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, windowInfo.uiScale) {
        Density(
            density = baseDensity.density * windowInfo.uiScale,
            fontScale = baseDensity.fontScale
        )
    }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val homeListState = rememberLazyListState()
    var showQuiz by rememberSaveable { mutableStateOf(false) }
    var showLessonIntro by rememberSaveable { mutableStateOf(false) }

    // Callbacks estables para evitar recomposiciones innecesarias de la jerarquía completa
    val onSelectOption = remember(viewModel) { { index: Int -> viewModel.selectOption(index) } }
    val onCommandChange = remember(viewModel) { { text: String -> viewModel.updateCommandInput(text) } }
    val onAddToken = remember(viewModel) { { token: String -> viewModel.addAssembledToken(token) } }
    val onRemoveToken = remember(viewModel) { { idx: Int -> viewModel.removeAssembledToken(idx) } }
    val onResetTokens = remember(viewModel) { { viewModel.resetAssembledTokens() } }
    val onSubmit = remember(viewModel) { { viewModel.submitAnswer() } }
    val onRetry = remember(viewModel) { { viewModel.retryCurrentQuestion() } }
    val onNext = remember(viewModel) { { viewModel.nextQuestion() } }
    val onExit = remember(viewModel, activity) {
        {
            AppSecurity.disableSecureWindow(activity)
            viewModel.exitQuiz()
            showQuiz = false
        }
    }
    val onNextLesson = remember(viewModel, activity) {
        { nextId: String ->
            AppSecurity.disableSecureWindow(activity)
            viewModel.exitQuiz()
            showQuiz = false
            viewModel.prepareLesson(nextId)
            showLessonIntro = true
        }
    }
    val getHeartCountdownMs = remember(viewModel) { { viewModel.heartCountdownMs.value } }
    val getAchievementTitle = remember(viewModel) { { id: String -> viewModel.getAchievementTitle(id) } }
    val isNextLessonUnlocked = remember(viewModel) { { viewModel.isNextLessonUnlocked() } }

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

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        if (!progress.hasCompletedOnboarding) {
            OnboardingScreen(
                windowInfo = windowInfo,
                onComplete = { score ->
                    viewModel.completeOnboarding(score)
                    onOnboarded()
                }
            )
            return@CompositionLocalProvider
        }

        // Mientras se graba una toma no se ve la navegación: del encuadre sale con Atrás
        val recording = selectedTab == 1 && viewModel.terminalSession.activeTake != null
        val pendingLesson = viewModel.getPendingLesson()
        val pendingExpressLesson = viewModel.getPendingExpressLesson()

        if (showLessonIntro && pendingLesson != null) {
            LessonIntroScreen(
                lesson = pendingLesson,
                expressLesson = pendingExpressLesson,
                currentCrowns = viewModel.getCrowns(pendingLesson.id),
                alreadyCompleted = pendingLesson.id in progress.completedLessons,
                maxCrowns = ProgressRepository.MAX_CROWNS,
                windowInfo = windowInfo,
                onStart = { expressMode ->
                    viewModel.startLesson(pendingLesson.id, expressMode = expressMode)
                    showLessonIntro = false
                    showQuiz = true
                },
                onBack = {
                    viewModel.clearPendingLesson()
                    showLessonIntro = false
                }
            )
            return@CompositionLocalProvider
        }

        if (showQuiz && quizState.lesson != null) {
            androidx.compose.runtime.LaunchedEffect(Unit) {
                AppSecurity.enableSecureWindow(activity)
            }
            QuizScreen(
                quizState = quizState,
                hearts = progress.hearts,
                isOwnerTokenActive = progress.isOwnerTokenActive,
                currentQuestion = viewModel.currentQuestion(),
                windowInfo = windowInfo,
                onSelectOption = onSelectOption,
                onCommandChange = onCommandChange,
                onAddToken = onAddToken,
                onRemoveToken = onRemoveToken,
                onResetTokens = onResetTokens,
                onSubmit = onSubmit,
                onRetry = onRetry,
                onNext = onNext,
                onExit = onExit,
                onNextLesson = onNextLesson,
                getHeartCountdownMs = getHeartCountdownMs,
                canSubmit = viewModel.canSubmit(),
                getAchievementTitle = getAchievementTitle,
                isNextLessonUnlocked = isNextLessonUnlocked
            )
        } else if (windowInfo.useNavigationRail) {
            Row(modifier = Modifier.fillMaxSize().background(LinuxBackground).systemBarsPadding()) {
                if (!recording) NavigationRail(modifier = Modifier.fillMaxHeight(), containerColor = LinuxSurface) {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Tux(width = 44.dp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 24.dp))
                        navItems.forEachIndexed { index, item ->
                            NavigationRailItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Icon(item.icon, item.label, Modifier.size(28.dp)) },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = TextPrimary,
                                    indicatorColor = LinuxPurple,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
                MainContent(
                    selectedTab = selectedTab,
                    homeListState = homeListState,
                    progress = progress,
                    viewModel = viewModel,
                    windowInfo = windowInfo,
                    onLessonClick = { id ->
                        viewModel.prepareLesson(id)
                        showLessonIntro = true
                    },
                    onOpenMissions = {
                        viewModel.terminalSession.selectedTab = TerminalSession.TAB_MISSIONS
                        selectedTab = 1
                    },
                    showQuiz = { showQuiz = true },
                    onGoHome = { selectedTab = 0 },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            val safeBarMaxWidth = windowInfo.contentMaxWidth.takeIf { it != Dp.Unspecified } ?: 470.dp
            Scaffold(
                containerColor = LinuxBackground,
                bottomBar = {
                    if (!recording) Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LinuxSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        NavigationBar(
                            containerColor = LinuxSurface,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = safeBarMaxWidth)
                        ) {
                            navItems.forEachIndexed { index, item ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    icon = { Icon(item.icon, item.label) },
                                    label = { Text(item.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = TextPrimary,
                                        indicatorColor = LinuxPurple,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            ) { padding ->
                MainContent(
                    selectedTab = selectedTab,
                    homeListState = homeListState,
                    progress = progress,
                    viewModel = viewModel,
                    windowInfo = windowInfo,
                    onLessonClick = { id ->
                        viewModel.prepareLesson(id)
                        showLessonIntro = true
                    },
                    onOpenMissions = {
                        viewModel.terminalSession.selectedTab = TerminalSession.TAB_MISSIONS
                        selectedTab = 1
                    },
                    showQuiz = { showQuiz = true },
                    onGoHome = { selectedTab = 0 },
                    // Al consumirlo, imePadding() no vuelve a sumar la altura de la barra inferior
                    modifier = Modifier.padding(padding).consumeWindowInsets(padding)
                )
            }
        }
    }
}

private val navItems = listOf(
    NavItem(Icons.Default.Home, "Aprender"),
    NavItem(Icons.Default.Terminal, "Terminal"),
    NavItem(Icons.AutoMirrored.Filled.MenuBook, "Manual"),
    NavItem(Icons.Default.FitnessCenter, "Practicar"),
    NavItem(Icons.Default.Person, "Perfil")
)

@Composable
private fun MainContent(
    selectedTab: Int,
    homeListState: LazyListState,
    progress: com.linuxlingo.app.data.UserProgress,
    viewModel: MainViewModel,
    windowInfo: com.linuxlingo.app.ui.util.WindowInfo,
    onLessonClick: (String) -> Unit,
    onOpenMissions: () -> Unit,
    showQuiz: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reviewDueCount by viewModel.reviewDueCount.collectAsState()
    val isLessonUnlocked = remember(viewModel) { { id: String -> viewModel.isLessonUnlocked(id) } }
    val isLevelUnlocked = remember(viewModel) { { id: String -> viewModel.isLevelUnlocked(id) } }
    val getCrowns = remember(viewModel) { { id: String -> viewModel.getCrowns(id) } }

    when (selectedTab) {
        0 -> {
            val heartCountdownMs by viewModel.heartCountdownMs.collectAsState()
            val lastActiveLessonId by viewModel.lastActiveLessonId.collectAsState()
            HomeScreen(
                progress = progress,
                heartCountdownMs = heartCountdownMs,
                isLessonUnlocked = isLessonUnlocked,
                isLevelUnlocked = isLevelUnlocked,
                getCrowns = getCrowns,
                onLessonClick = onLessonClick,
                reviewDueCount = reviewDueCount,
                onStartReview = {
                    viewModel.startReview()
                    showQuiz()
                },
                onOpenMissions = onOpenMissions,
                windowInfo = windowInfo,
                lastActiveLessonId = lastActiveLessonId,
                listState = homeListState,
                modifier = modifier
            )
        }
        1 -> TerminalSandboxScreen(
            session = viewModel.terminalSession,
            progress = progress,
            onCompleteMission = remember(viewModel) { { missionId, xp -> viewModel.completeMission(missionId, xp) } },
            onCompleteIncident = remember(viewModel) { { report -> viewModel.completeDailyIncident(report) } },
            onAttemptChange = viewModel::saveIncidentAttempt,
            onSaveLesson = viewModel::saveCustomLesson,
            onDeleteLesson = viewModel::deleteCustomLesson,
            onTypingSpeedChange = viewModel::setTypingSpeed,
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
            reviewDueCount = reviewDueCount,
            onGoToLessons = onGoHome,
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
            onUpdateUsername = viewModel::updateUsername,
            onToggleUnlockLevels = viewModel::setDevUnlockAllLevels,
            onToggleUnlockLessons = viewModel::setDevUnlockAllLessons,
            onDevCompleteLevel = viewModel::devCompleteAllLessons,
            onDevResetToSequential = viewModel::devResetLessonsToSequential,
            windowInfo = windowInfo,
            modifier = modifier
        )
    }
}
