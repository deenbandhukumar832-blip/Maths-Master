package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AcademicSessionEntity
import com.example.data.local.BadgeEntity
import com.example.data.local.BoardEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.PracticeAttemptEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.TestResultEntity
import com.example.data.local.TextbookEntity
import com.example.data.model.AnswerCheckResult
import com.example.data.model.Medium
import com.example.data.model.TestType
import com.example.data.model.WeakTopicSummary
import com.example.data.repository.AiRepository
import com.example.data.repository.MathsMasterRepository
import com.example.domain.MathAnswerChecker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class MainTab { HOME, BOOK, TESTS, TUTOR, PROGRESS }

sealed interface AppRoute {
    data object Root : AppRoute
    data class ChapterDetail(val chapterId: String) : AppRoute
    data class QuestionSolver(val questionId: String, val isDailyChallenge: Boolean = false) : AppRoute
    data object HardQuestions : AppRoute
    data object SavedQuestions : AppRoute
    data object ActiveTest : AppRoute
    data object TestSummary : AppRoute
    data object AdminDashboard : AppRoute
}

data class ActiveTestSession(
    val titleEn: String,
    val titleHi: String,
    val testType: TestType,
    val boardId: String,
    val classNumber: Int,
    val isMixedClass: Boolean,
    val questions: List<QuestionEntity>,
    val currentIndex: Int = 0,
    val answers: Map<String, String> = emptyMap(),
    val marksPerQuestion: Double = 2.0,
    val negativeMarking: Double = 0.0,
    val remainingSeconds: Int = 900,
    val totalSeconds: Int = 900
)

data class CompletedTestSummary(
    val result: TestResultEntity,
    val questions: List<QuestionEntity>,
    val answers: Map<String, String>,
    val correctness: Map<String, Boolean>
)

@OptIn(ExperimentalCoroutinesApi::class)
class MathsMasterViewModel(
    private val repository: MathsMasterRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _backStack = MutableStateFlow<List<AppRoute>>(listOf(AppRoute.Root))
    val backStack: StateFlow<List<AppRoute>> = _backStack.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _tutorQuestionContextId = MutableStateFlow<String?>(null)
    val tutorQuestionContextId: StateFlow<String?> = _tutorQuestionContextId.asStateFlow()

    private val _tutorChapterContextId = MutableStateFlow<String?>(null)
    val tutorChapterContextId: StateFlow<String?> = _tutorChapterContextId.asStateFlow()

    private val _isTutorThinking = MutableStateFlow(false)
    val isTutorThinking: StateFlow<Boolean> = _isTutorThinking.asStateFlow()

    private val _dailyQuestion = MutableStateFlow<QuestionEntity?>(null)
    val dailyQuestion: StateFlow<QuestionEntity?> = _dailyQuestion.asStateFlow()

    private val _activeTest = MutableStateFlow<ActiveTestSession?>(null)
    val activeTest: StateFlow<ActiveTestSession?> = _activeTest.asStateFlow()

    private val _lastTestSummary = MutableStateFlow<CompletedTestSummary?>(null)
    val lastTestSummary: StateFlow<CompletedTestSummary?> = _lastTestSummary.asStateFlow()

    private var timerJob: Job? = null

    val profile: StateFlow<StudentProfileEntity> = repository.profile
        .combine(flowOf(Unit)) { p, _ -> p ?: StudentProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudentProfileEntity())

    val boards: StateFlow<List<BoardEntity>> = repository.boards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<AcademicSessionEntity>> = repository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTextbooks: StateFlow<List<TextbookEntity>> = repository.allTextbooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentTextbooks: StateFlow<List<TextbookEntity>> = profile
        .flatMapLatest { repository.observeTextbooks(it.selectedBoardId, it.selectedClass) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentChapters: StateFlow<List<ChapterEntity>> = profile
        .flatMapLatest { repository.observeChaptersByBook(it.selectedBookId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentBookExercises: StateFlow<List<ExerciseEntity>> = profile
        .flatMapLatest { repository.observeExercisesByBook(it.selectedBookId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentBookQuestions: StateFlow<List<QuestionEntity>> = profile
        .flatMapLatest { repository.observeQuestionsByBook(it.selectedBookId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hardQuestions: StateFlow<List<QuestionEntity>> = profile
        .flatMapLatest { repository.observeHardQuestions(it.selectedBoardId, it.selectedClass) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedQuestions: StateFlow<List<QuestionEntity>> = repository.bookmarkedQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentAttempts: StateFlow<List<PracticeAttemptEntity>> = repository.recentAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val testResults: StateFlow<List<TestResultEntity>> = repository.testResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val badges: StateFlow<List<BadgeEntity>> = repository.badges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminQuestions: StateFlow<List<QuestionEntity>> = repository.adminQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weakTopics: StateFlow<List<WeakTopicSummary>> = combine(currentChapters, recentAttempts) { chapters, attempts ->
        val byCh = attempts.groupBy { it.chapterId }
        chapters.mapNotNull { ch ->
            val list = byCh[ch.id] ?: return@mapNotNull null
            if (list.isEmpty()) return@mapNotNull null
            val correct = list.count { it.isCorrect }
            val acc = (correct * 100) / list.size
            WeakTopicSummary(ch.id, ch.titleEn, ch.titleHi, list.size, correct, acc)
        }.sortedBy { it.accuracyPercent }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initialize()
            _isReady.value = true
            refreshDailyChallenge()
        }
    }

    private fun refreshDailyChallenge() {
        viewModelScope.launch {
            val p = profile.value
            _dailyQuestion.value = repository.getDailyChallengeQuestion(p.selectedBoardId, p.selectedClass)
        }
    }

    // Navigation helpers
    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _backStack.value = listOf(AppRoute.Root)
    }

    fun navigateTo(route: AppRoute) {
        _backStack.value = _backStack.value + route
    }

    fun navigateBack() {
        val stack = _backStack.value
        if (stack.size > 1) {
            if (stack.last() == AppRoute.ActiveTest) {
                timerJob?.cancel()
            }
            _backStack.value = stack.dropLast(1)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // Observe scoped items for detail screens
    fun observeChapter(id: String) = repository.observeChapter(id)
    fun observeExercises(chapterId: String) = repository.observeExercises(chapterId)
    fun observeQuestionsByChapter(chapterId: String) = repository.observeQuestionsByChapter(chapterId)
    fun observeQuestion(id: String) = repository.observeQuestion(id)
    fun observeChaptersByBook(bookId: String) = repository.observeChaptersByBook(bookId)

    // Profile & selectors
    fun selectClass(classNumber: Int) {
        viewModelScope.launch {
            repository.selectClass(classNumber)
            delay(80)
            refreshDailyChallenge()
        }
    }

    fun selectBoard(boardId: String) {
        viewModelScope.launch {
            repository.selectBoard(boardId)
            delay(80)
            refreshDailyChallenge()
        }
    }

    fun selectTextbook(bookId: String) {
        viewModelScope.launch { repository.selectTextbook(bookId) }
    }

    fun selectMedium(medium: Medium) {
        viewModelScope.launch { repository.selectMedium(medium) }
    }

    fun selectSession(session: String) {
        viewModelScope.launch { repository.selectSession(session) }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
            showMessage("Profile updated")
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { repository.toggleThemeOverride(mode) }
    }

    fun toggleBookmark(question: QuestionEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(question.id, !question.isBookmarked)
        }
    }

    fun toggleChapterCompleted(chapter: ChapterEntity) {
        viewModelScope.launch {
            val next = !chapter.isCompleted
            repository.toggleChapterCompleted(chapter.id, next)
            if (next) showMessage("+50 XP • Chapter marked complete!")
        }
    }

    fun toggleExerciseCompleted(exercise: ExerciseEntity) {
        viewModelScope.launch {
            repository.toggleExerciseCompleted(exercise.id, !exercise.isCompleted)
        }
    }

    // Answer checking & attempt recording
    fun checkAndRecordAnswer(
        question: QuestionEntity,
        userAnswer: String,
        isDailyChallenge: Boolean,
        onResult: (AnswerCheckResult, Int, Int) -> Unit
    ) {
        val result = MathAnswerChecker.checkAnswer(question, userAnswer)
        viewModelScope.launch {
            val (xp, coins) = repository.recordAttempt(
                question = question,
                userAnswer = userAnswer,
                isCorrect = result.isCorrect,
                mode = if (isDailyChallenge) "DAILY_CHALLENGE" else if (question.difficulty >= 4) "HARD_MODE" else "PRACTICE",
                isDailyChallenge = isDailyChallenge
            )
            onResult(result, xp, coins)
        }
    }

    fun recordSubjectiveSelfCheck(
        question: QuestionEntity,
        scoredMarks: Double,
        maxMarks: Double,
        isDailyChallenge: Boolean,
        onDone: (Int, Int) -> Unit
    ) {
        val passed = maxMarks > 0 && (scoredMarks / maxMarks) >= 0.6
        viewModelScope.launch {
            val (xp, coins) = repository.recordAttempt(
                question = question,
                userAnswer = "Rubric ${"%.1f".format(scoredMarks)}/${"%.1f".format(maxMarks)}",
                isCorrect = passed,
                mode = "PRACTICE",
                isDailyChallenge = isDailyChallenge
            )
            onDone(xp, coins)
        }
    }

    // Practice & Mock Tests
    fun startTest(
        testType: TestType,
        chapterId: String? = null,
        exerciseId: String? = null,
        customMinutes: Int = testType.defaultMinutes,
        questionCount: Int = testType.defaultCount,
        marksPerQuestion: Double = testType.marksPerQuestion,
        negativeMarking: Double = 0.0,
        allowMixedClasses: Boolean = false,
        hardOnly: Boolean = false,
        titleOverrideEn: String? = null,
        titleOverrideHi: String? = null
    ) {
        viewModelScope.launch {
            val p = profile.value
            val questions = repository.buildTestQuestions(
                boardId = p.selectedBoardId,
                classNumber = p.selectedClass,
                chapterId = chapterId,
                exerciseId = exerciseId,
                maxCount = questionCount,
                allowMixedClasses = allowMixedClasses,
                hardOnly = hardOnly
            )
            if (questions.isEmpty()) {
                showMessage("No questions available for this selection yet.")
                return@launch
            }
            val totalSec = (customMinutes.coerceIn(1, 180)) * 60
            _activeTest.value = ActiveTestSession(
                titleEn = titleOverrideEn ?: "${testType.labelEn} • Class ${p.selectedClass}",
                titleHi = titleOverrideHi ?: "${testType.labelHi} • कक्षा ${p.selectedClass}",
                testType = testType,
                boardId = p.selectedBoardId,
                classNumber = p.selectedClass,
                isMixedClass = allowMixedClasses,
                questions = questions,
                marksPerQuestion = marksPerQuestion,
                negativeMarking = negativeMarking,
                remainingSeconds = totalSec,
                totalSeconds = totalSec
            )
            startTimer()
            navigateTo(AppRoute.ActiveTest)
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _activeTest.value ?: break
                if (session.remainingSeconds <= 1) {
                    submitActiveTest()
                    break
                } else {
                    _activeTest.value = session.copy(remainingSeconds = session.remainingSeconds - 1)
                }
            }
        }
    }

    fun updateTestAnswer(questionId: String, answer: String) {
        val s = _activeTest.value ?: return
        _activeTest.value = s.copy(answers = s.answers + (questionId to answer))
    }

    fun setTestQuestionIndex(index: Int) {
        val s = _activeTest.value ?: return
        _activeTest.value = s.copy(currentIndex = index.coerceIn(0, s.questions.lastIndex))
    }

    fun submitActiveTest() {
        timerJob?.cancel()
        val s = _activeTest.value ?: return
        viewModelScope.launch {
            var correct = 0
            var wrong = 0
            var skipped = 0
            val correctness = mutableMapOf<String, Boolean>()

            for (q in s.questions) {
                val ans = s.answers[q.id]?.trim().orEmpty()
                if (ans.isEmpty()) {
                    skipped++
                    correctness[q.id] = false
                } else {
                    val res = MathAnswerChecker.checkAnswer(q, ans)
                    val ok = res.isCorrect || (res.isPartial && ans.length >= 12)
                    correctness[q.id] = ok
                    if (ok) correct++ else wrong++
                    repository.recordAttempt(q, ans, ok, "MOCK_TEST")
                }
            }

            val maxMarks = s.questions.size * s.marksPerQuestion
            val rawScore = (correct * s.marksPerQuestion) - (wrong * s.negativeMarking)
            val scored = rawScore.coerceAtLeast(0.0)
            val elapsed = (s.totalSeconds - s.remainingSeconds).coerceAtLeast(1)

            val result = TestResultEntity(
                titleEn = s.titleEn,
                titleHi = s.titleHi,
                testType = s.testType.name,
                boardId = s.boardId,
                classNumber = s.classNumber,
                isMixedClass = s.isMixedClass,
                totalQuestions = s.questions.size,
                correctCount = correct,
                wrongCount = wrong,
                skippedCount = skipped,
                maxMarks = maxMarks,
                scoredMarks = scored,
                negativeMarking = s.negativeMarking,
                durationSeconds = elapsed
            )
            repository.saveTestResult(result)
            _lastTestSummary.value = CompletedTestSummary(result, s.questions, s.answers, correctness)
            _activeTest.value = null
            // Replace ActiveTest on backstack with TestSummary
            val stack = _backStack.value.dropLastWhile { it == AppRoute.ActiveTest }
            _backStack.value = stack + AppRoute.TestSummary
        }
    }

    // AI Tutor via AiRepository
    fun openTutorWithQuestion(question: QuestionEntity, initialPrompt: String? = null) {
        _tutorQuestionContextId.value = question.id
        _tutorChapterContextId.value = question.chapterId
        _selectedTab.value = MainTab.TUTOR
        _backStack.value = listOf(AppRoute.Root)
        if (!initialPrompt.isNullOrBlank()) {
            sendTutorPrompt(initialPrompt)
        }
    }

    fun clearTutorContext() {
        _tutorQuestionContextId.value = null
        _tutorChapterContextId.value = null
    }

    fun sendTutorPrompt(prompt: String) {
        val cleaned = prompt.trim()
        if (cleaned.isEmpty() || _isTutorThinking.value) return
        viewModelScope.launch {
            val p = profile.value
            val medium = Medium.fromCode(p.selectedMedium)
            val q = _tutorQuestionContextId.value?.let { repository.getQuestionOnce(it) }
            val ch = (_tutorChapterContextId.value ?: q?.chapterId)?.let { repository.getChapterOnce(it) }
                ?: currentChapters.value.firstOrNull()
            val ctxLabel = "Class ${p.selectedClass} • ${p.selectedBoardId}" +
                (ch?.let { " • ${it.titleEn}" } ?: "")

            repository.addChatMessage(ctxLabel, isUser = true, text = cleaned)
            _isTutorThinking.value = true
            try {
                val reply = aiRepository.askTutor(
                    studentPrompt = cleaned,
                    classNumber = p.selectedClass,
                    boardCode = p.selectedBoardId,
                    medium = medium,
                    chapter = ch,
                    question = q
                )
                repository.addChatMessage(
                    contextLabel = ctxLabel,
                    isUser = false,
                    text = reply.text,
                    isSampleNotice = reply.isPlaceholderSample
                )
            } finally {
                _isTutorThinking.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch { repository.clearChat() }
    }

    // Admin Content Management
    fun adminAddSession(label: String) {
        viewModelScope.launch {
            repository.adminAddSession(label)
                .onSuccess { showMessage("Academic session '$label' saved") }
                .onFailure { showMessage(it.message ?: "Could not add session") }
        }
    }

    fun adminAddTextbook(
        boardId: String,
        classNumber: Int,
        titleEn: String,
        titleHi: String,
        publisher: String,
        session: String,
        pdfRefLabel: String
    ) {
        viewModelScope.launch {
            repository.adminAddTextbook(boardId, classNumber, titleEn, titleHi, publisher, session, pdfRefLabel)
                .onSuccess { showMessage("Textbook added to $boardId Class $classNumber") }
                .onFailure { showMessage(it.message ?: "Failed to add textbook") }
        }
    }

    fun adminAddChapter(
        boardId: String,
        classNumber: Int,
        bookId: String,
        orderIndex: Int,
        titleEn: String,
        titleHi: String,
        topicTag: String,
        introEn: String,
        formulasPipe: String
    ) {
        viewModelScope.launch {
            repository.adminAddChapter(boardId, classNumber, bookId, orderIndex, titleEn, titleHi, topicTag, introEn, formulasPipe)
                .onSuccess { showMessage("Chapter '$titleEn' added with default exercise") }
                .onFailure { showMessage(it.message ?: "Failed to add chapter") }
        }
    }

    fun adminAddExercise(chapterId: String, code: String, titleEn: String, titleHi: String) {
        viewModelScope.launch {
            repository.adminAddExercise(chapterId, code, titleEn, titleHi)
                .onSuccess { showMessage("Exercise '$code' added") }
                .onFailure { showMessage(it.message ?: "Failed to add exercise") }
        }
    }

    fun adminAddQuestion(
        boardId: String,
        classNumber: Int,
        bookId: String,
        chapterId: String,
        exerciseId: String,
        sourceRef: String,
        questionType: String,
        difficulty: Int,
        promptEn: String,
        promptHi: String,
        optionsPipeEn: String,
        correctAnswer: String,
        formulaText: String,
        stepsPipeEn: String,
        verificationEn: String,
        isVerifiedTextbook: Boolean
    ) {
        viewModelScope.launch {
            val q = QuestionEntity(
                id = "adm_q_${UUID.randomUUID().toString().take(8)}",
                boardId = boardId,
                classNumber = classNumber,
                bookId = bookId,
                chapterId = chapterId,
                exerciseId = exerciseId,
                sourceRef = sourceRef.ifBlank { "Admin Reference ($boardId Class $classNumber)" },
                isVerifiedTextbook = isVerifiedTextbook,
                isSolutionVerified = true,
                questionType = questionType,
                difficulty = difficulty.coerceIn(1, 5),
                promptEn = promptEn.trim(),
                promptHi = promptHi.trim().ifEmpty { promptEn.trim() },
                optionsPipeEn = optionsPipeEn.trim(),
                optionsPipeHi = optionsPipeEn.trim(),
                correctAnswer = correctAnswer.trim(),
                acceptableAnswersPipe = correctAnswer.trim(),
                hintEn = "Apply formula: ${formulaText.ifBlank { "chapter formula" }}",
                hintHi = "सूत्र प्रयोग करें: ${formulaText.ifBlank { "अध्याय सूत्र" }}",
                givenEn = "Values given in question prompt.",
                givenHi = "प्रश्न में दिए गए मान।",
                toFindEn = "Required solution value.",
                toFindHi = "वांछित उत्तर।",
                formulaText = formulaText.trim().ifEmpty { "Standard Chapter Identity" },
                stepsPipeEn = stepsPipeEn.trim().ifEmpty { "Step 1: Substitute given values and simplify to obtain $correctAnswer." },
                stepsPipeHi = stepsPipeEn.trim().ifEmpty { "चरण 1: दिए गए मान रखकर सरल करने पर $correctAnswer प्राप्त होता है।" },
                finalAnswerEn = correctAnswer.trim(),
                finalAnswerHi = correctAnswer.trim(),
                verificationEn = verificationEn.trim().ifEmpty { "Verified by administrator." },
                verificationHi = verificationEn.trim().ifEmpty { "प्रशासक द्वारा सत्यापित।" },
                isAdminAdded = true
            )
            repository.adminAddQuestion(q)
                .onSuccess { showMessage("Question added & linked to chapter") }
                .onFailure { showMessage(it.message ?: "Could not add question") }
        }
    }

    fun adminToggleVerified(question: QuestionEntity) {
        viewModelScope.launch {
            repository.adminSetSolutionVerified(question.id, !question.isSolutionVerified)
        }
    }

    fun adminDeleteQuestion(id: String) {
        viewModelScope.launch {
            repository.adminDeleteQuestion(id)
            showMessage("Custom question deleted")
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val repository: MathsMasterRepository,
        private val aiRepository: AiRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MathsMasterViewModel(repository, aiRepository) as T
        }
    }
}
