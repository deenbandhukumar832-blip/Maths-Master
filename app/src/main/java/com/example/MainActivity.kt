package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.MathsMasterDatabase
import com.example.data.model.Medium
import com.example.data.model.TestType
import com.example.data.model.bi
import com.example.data.repository.MathsMasterRepository
import com.example.data.repository.PlaceholderAiRepository
import com.example.ui.AppRoute
import com.example.ui.MainTab
import com.example.ui.MathsMasterViewModel
import com.example.ui.screens.ActiveTestScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.HardQuestionsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuestionSolverScreen
import com.example.ui.screens.SavedQuestionsScreen
import com.example.ui.screens.TestCenterScreen
import com.example.ui.screens.TestSummaryScreen
import com.example.ui.screens.TextbookScreen
import com.example.ui.screens.TutorScreen
import com.example.ui.theme.MathsMasterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = MathsMasterDatabase.getInstance(applicationContext)
        val repository = MathsMasterRepository(db.dao())
        val aiRepository = PlaceholderAiRepository()

        setContent {
            val vm: MathsMasterViewModel = viewModel(
                factory = MathsMasterViewModel.Factory(repository, aiRepository)
            )
            MathsMasterApp(vm)
        }
    }
}

private data class NavItem(
    val tab: MainTab,
    val labelEn: String,
    val labelHi: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector
)

@Composable
private fun MathsMasterApp(vm: MathsMasterViewModel) {
    val isReady by vm.isReady.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val boards by vm.boards.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val textbooks by vm.currentTextbooks.collectAsStateWithLifecycle()
    val chapters by vm.currentChapters.collectAsStateWithLifecycle()
    val exercises by vm.currentBookExercises.collectAsStateWithLifecycle()
    val bookQuestions by vm.currentBookQuestions.collectAsStateWithLifecycle()
    val hardQuestions by vm.hardQuestions.collectAsStateWithLifecycle()
    val bookmarked by vm.bookmarkedQuestions.collectAsStateWithLifecycle()
    val attempts by vm.recentAttempts.collectAsStateWithLifecycle()
    val testHistory by vm.testResults.collectAsStateWithLifecycle()
    val badges by vm.badges.collectAsStateWithLifecycle()
    val weakTopics by vm.weakTopics.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val adminQuestions by vm.adminQuestions.collectAsStateWithLifecycle()
    val dailyQuestion by vm.dailyQuestion.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val backStack by vm.backStack.collectAsStateWithLifecycle()
    val snackbarMsg by vm.snackbarMessage.collectAsStateWithLifecycle()
    val isTutorThinking by vm.isTutorThinking.collectAsStateWithLifecycle()
    val tutorQuestionId by vm.tutorQuestionContextId.collectAsStateWithLifecycle()
    val activeTest by vm.activeTest.collectAsStateWithLifecycle()
    val lastTestSummary by vm.lastTestSummary.collectAsStateWithLifecycle()

    val medium = Medium.fromCode(profile.selectedMedium)
    val currentRoute = backStack.lastOrNull() ?: AppRoute.Root
    val showPrimaryNav = currentRoute == AppRoute.Root
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMsg) {
        if (!snackbarMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            vm.clearSnackbar()
        }
    }

    val navItems = remember {
        listOf(
            NavItem(MainTab.HOME, "Home", "होम", Icons.Filled.Home, Icons.Outlined.Home),
            NavItem(MainTab.BOOK, "Book", "पुस्तक", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
            NavItem(MainTab.TESTS, "Tests", "परीक्षा", Icons.Filled.Quiz, Icons.Outlined.Quiz),
            NavItem(MainTab.TUTOR, "AI Tutor", "शिक्षक", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
            NavItem(MainTab.PROGRESS, "Progress", "प्रगति", Icons.Filled.Insights, Icons.Outlined.Insights)
        )
    }

    MathsMasterTheme(
        darkThemeOverride = profile.darkThemeOverride,
        useHindiTypography = medium == Medium.HINDI
    ) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            if (!isReady) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Surface
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showPrimaryNav && !useRail) {
                            NavigationBar {
                                navItems.forEach { item ->
                                    val selected = selectedTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.filledIcon else item.outlinedIcon,
                                                contentDescription = bi(medium, item.labelEn, item.labelHi)
                                            )
                                        },
                                        label = { Text(bi(medium, item.labelEn, item.labelHi), maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showPrimaryNav && useRail) {
                            NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                navItems.forEach { item ->
                                    val selected = selectedTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.filledIcon else item.outlinedIcon,
                                                contentDescription = bi(medium, item.labelEn, item.labelHi)
                                            )
                                        },
                                        label = { Text(bi(medium, item.labelEn, item.labelHi), maxLines = 1) }
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 840.dp)
                            ) {
                                when (val route = currentRoute) {
                                    AppRoute.Root -> when (selectedTab) {
                                        MainTab.HOME -> HomeScreen(
                                            profile = profile,
                                            boards = boards,
                                            sessions = sessions,
                                            textbooks = textbooks,
                                            chapters = chapters,
                                            bookQuestions = bookQuestions,
                                            dailyQuestion = dailyQuestion,
                                            onSelectClass = vm::selectClass,
                                            onSelectBoard = vm::selectBoard,
                                            onSelectTextbook = vm::selectTextbook,
                                            onSelectSession = vm::selectSession,
                                            onSelectMedium = vm::selectMedium,
                                            onNavigateTab = vm::selectTab,
                                            onNavigateRoute = vm::navigateTo
                                        )

                                        MainTab.BOOK -> TextbookScreen(
                                            profile = profile,
                                            textbook = textbooks.firstOrNull { it.id == profile.selectedBookId } ?: textbooks.firstOrNull(),
                                            chapters = chapters,
                                            exercises = exercises,
                                            questions = bookQuestions,
                                            onOpenChapter = { vm.navigateTo(AppRoute.ChapterDetail(it)) }
                                        )

                                        MainTab.TESTS -> TestCenterScreen(
                                            profile = profile,
                                            chapters = chapters,
                                            history = testHistory,
                                            onStartTest = { type, chId, mins, cnt, marks, neg, mixed, hard ->
                                                vm.startTest(
                                                    testType = type,
                                                    chapterId = chId,
                                                    customMinutes = mins,
                                                    questionCount = cnt,
                                                    marksPerQuestion = marks,
                                                    negativeMarking = neg,
                                                    allowMixedClasses = mixed,
                                                    hardOnly = hard
                                                )
                                            }
                                        )

                                        MainTab.TUTOR -> {
                                            val ctxQ = tutorQuestionId?.let { id ->
                                                vm.observeQuestion(id).collectAsStateWithLifecycle(initialValue = null).value
                                            }
                                            TutorScreen(
                                                profile = profile,
                                                messages = chatMessages,
                                                activeQuestion = ctxQ,
                                                isThinking = isTutorThinking,
                                                onSendPrompt = vm::sendTutorPrompt,
                                                onClearContext = vm::clearTutorContext,
                                                onClearHistory = vm::clearChatHistory
                                            )
                                        }

                                        MainTab.PROGRESS -> ProgressScreen(
                                            profile = profile,
                                            chapters = chapters,
                                            exercises = exercises,
                                            attempts = attempts,
                                            badges = badges,
                                            weakTopics = weakTopics,
                                            savedCount = bookmarked.size,
                                            onUpdateName = vm::updateDisplayName,
                                            onSetThemeMode = vm::setThemeMode,
                                            onOpenSaved = { vm.navigateTo(AppRoute.SavedQuestions) },
                                            onOpenChapter = { vm.navigateTo(AppRoute.ChapterDetail(it)) },
                                            onOpenAdmin = { vm.navigateTo(AppRoute.AdminDashboard) }
                                        )
                                    }

                                    is AppRoute.ChapterDetail -> {
                                        val ch by vm.observeChapter(route.chapterId).collectAsStateWithLifecycle(initialValue = null)
                                        val chEx by vm.observeExercises(route.chapterId).collectAsStateWithLifecycle(initialValue = emptyList())
                                        val chQs by vm.observeQuestionsByChapter(route.chapterId).collectAsStateWithLifecycle(initialValue = emptyList())
                                        ChapterDetailScreen(
                                            chapter = ch,
                                            exercises = chEx,
                                            questions = chQs,
                                            medium = medium,
                                            onBack = vm::navigateBack,
                                            onToggleChapterComplete = vm::toggleChapterCompleted,
                                            onToggleExerciseComplete = vm::toggleExerciseCompleted,
                                            onOpenQuestion = { vm.navigateTo(AppRoute.QuestionSolver(it)) },
                                            onToggleBookmark = vm::toggleBookmark,
                                            onStartChapterTest = { chapter ->
                                                vm.startTest(
                                                    testType = TestType.CHAPTER,
                                                    chapterId = chapter.id,
                                                    questionCount = 10,
                                                    customMinutes = 15,
                                                    titleOverrideEn = "Ch ${chapter.orderIndex}: ${chapter.titleEn} Test",
                                                    titleOverrideHi = "अध्याय ${chapter.orderIndex}: ${chapter.titleHi} परीक्षा"
                                                )
                                            },
                                            onStartExercisePractice = { ex ->
                                                vm.startTest(
                                                    testType = TestType.EXERCISE,
                                                    exerciseId = ex.id,
                                                    questionCount = 10,
                                                    customMinutes = 12,
                                                    titleOverrideEn = "${ex.code} Practice",
                                                    titleOverrideHi = "${ex.code} अभ्यास"
                                                )
                                            }
                                        )
                                    }

                                    is AppRoute.QuestionSolver -> {
                                        val q by vm.observeQuestion(route.questionId).collectAsStateWithLifecycle(initialValue = null)
                                        QuestionSolverScreen(
                                            question = q,
                                            initialMedium = medium,
                                            isDailyChallenge = route.isDailyChallenge,
                                            onBack = vm::navigateBack,
                                            onToggleBookmark = vm::toggleBookmark,
                                            onCheckAnswer = vm::checkAndRecordAnswer,
                                            onRecordSubjective = vm::recordSubjectiveSelfCheck,
                                            onAskTutor = { question, prompt -> vm.openTutorWithQuestion(question, prompt) }
                                        )
                                    }

                                    AppRoute.HardQuestions -> HardQuestionsScreen(
                                        classNumber = profile.selectedClass,
                                        boardId = profile.selectedBoardId,
                                        questions = hardQuestions,
                                        medium = medium,
                                        onBack = vm::navigateBack,
                                        onOpenQuestion = { vm.navigateTo(AppRoute.QuestionSolver(it)) },
                                        onToggleBookmark = vm::toggleBookmark
                                    )

                                    AppRoute.SavedQuestions -> SavedQuestionsScreen(
                                        questions = bookmarked,
                                        medium = medium,
                                        onBack = vm::navigateBack,
                                        onOpenQuestion = { vm.navigateTo(AppRoute.QuestionSolver(it)) },
                                        onToggleBookmark = vm::toggleBookmark
                                    )

                                    AppRoute.ActiveTest -> ActiveTestScreen(
                                        session = activeTest,
                                        medium = medium,
                                        onSelectIndex = vm::setTestQuestionIndex,
                                        onAnswerChange = vm::updateTestAnswer,
                                        onSubmit = vm::submitActiveTest,
                                        onExit = vm::navigateBack
                                    )

                                    AppRoute.TestSummary -> TestSummaryScreen(
                                        summary = lastTestSummary,
                                        medium = medium,
                                        onOpenQuestion = { vm.navigateTo(AppRoute.QuestionSolver(it)) },
                                        onDone = vm::navigateBack
                                    )

                                    AppRoute.AdminDashboard -> AdminDashboardScreen(
                                        profile = profile,
                                        boards = boards,
                                        sessions = sessions,
                                        currentBooks = textbooks,
                                        currentChapters = chapters,
                                        currentExercises = exercises,
                                        adminQuestions = adminQuestions,
                                        onBack = vm::navigateBack,
                                        onAddSession = vm::adminAddSession,
                                        onAddTextbook = vm::adminAddTextbook,
                                        onAddChapter = vm::adminAddChapter,
                                        onAddExercise = vm::adminAddExercise,
                                        onAddQuestion = vm::adminAddQuestion,
                                        onToggleVerified = vm::adminToggleVerified,
                                        onDeleteQuestion = vm::adminDeleteQuestion
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
