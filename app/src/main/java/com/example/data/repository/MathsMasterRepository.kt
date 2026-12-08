package com.example.data.repository

import com.example.data.local.AcademicSessionEntity
import com.example.data.local.BadgeEntity
import com.example.data.local.BoardEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.MathsMasterDao
import com.example.data.local.PracticeAttemptEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.TestResultEntity
import com.example.data.local.TextbookEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.Medium
import com.example.data.seed.AllClassesSeeder
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class MathsMasterRepository(private val dao: MathsMasterDao) {

    suspend fun initialize() {
        AllClassesSeeder.seedIfNeeded(dao)
        touchDailyStreak()
    }

    val profile: Flow<StudentProfileEntity?> = dao.observeProfile()
    val boards: Flow<List<BoardEntity>> = dao.observeBoards()
    val sessions: Flow<List<AcademicSessionEntity>> = dao.observeSessions()
    val allTextbooks: Flow<List<TextbookEntity>> = dao.observeAllTextbooks()
    val bookmarkedQuestions: Flow<List<QuestionEntity>> = dao.observeBookmarkedQuestions()
    val recentAttempts: Flow<List<PracticeAttemptEntity>> = dao.observeRecentAttempts()
    val testResults: Flow<List<TestResultEntity>> = dao.observeTestResults()
    val badges: Flow<List<BadgeEntity>> = dao.observeBadges()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeChatMessages()
    val adminQuestions: Flow<List<QuestionEntity>> = dao.observeAdminQuestions()

    fun observeTextbooks(boardId: String, classNumber: Int): Flow<List<TextbookEntity>> =
        dao.observeTextbooks(boardId, classNumber)

    fun observeChaptersByBook(bookId: String): Flow<List<ChapterEntity>> =
        dao.observeChaptersByBook(bookId)

    fun observeChapter(chapterId: String): Flow<ChapterEntity?> =
        dao.observeChapter(chapterId)

    fun observeExercises(chapterId: String): Flow<List<ExerciseEntity>> =
        dao.observeExercises(chapterId)

    fun observeExercisesByBook(bookId: String): Flow<List<ExerciseEntity>> =
        dao.observeExercisesByBook(bookId)

    fun observeQuestionsByChapter(chapterId: String): Flow<List<QuestionEntity>> =
        dao.observeQuestionsByChapter(chapterId)

    fun observeQuestionsByBook(bookId: String): Flow<List<QuestionEntity>> =
        dao.observeQuestionsByBook(bookId)

    fun observeHardQuestions(boardId: String, classNumber: Int): Flow<List<QuestionEntity>> =
        dao.observeHardQuestions(boardId, classNumber)

    fun observeQuestion(questionId: String): Flow<QuestionEntity?> =
        dao.observeQuestion(questionId)

    fun observeAttemptsForBoardClass(boardId: String, classNumber: Int): Flow<List<PracticeAttemptEntity>> =
        dao.observeAttemptsForBoardClass(boardId, classNumber)

    suspend fun getQuestionOnce(id: String): QuestionEntity? = dao.getQuestionOnce(id)
    suspend fun getChapterOnce(id: String): ChapterEntity? = dao.getChapterOnce(id)

    suspend fun selectClass(classNumber: Int) {
        val current = dao.getProfileOnce() ?: return
        val clamped = classNumber.coerceIn(1, 12)
        val defaultBook = dao.getDefaultTextbook(current.selectedBoardId, clamped)
        dao.upsertProfile(
            current.copy(
                selectedClass = clamped,
                selectedBookId = defaultBook?.id ?: current.selectedBookId
            )
        )
    }

    suspend fun selectBoard(boardId: String) {
        val current = dao.getProfileOnce() ?: return
        val defaultBook = dao.getDefaultTextbook(boardId, current.selectedClass)
        dao.upsertProfile(
            current.copy(
                selectedBoardId = boardId,
                selectedBookId = defaultBook?.id ?: current.selectedBookId
            )
        )
    }

    suspend fun selectTextbook(bookId: String) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(selectedBookId = bookId))
    }

    suspend fun selectMedium(medium: Medium) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(selectedMedium = medium.code))
    }

    suspend fun selectSession(sessionLabel: String) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(selectedSession = sessionLabel))
    }

    suspend fun updateDisplayName(name: String) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(displayName = cleaned))
    }

    suspend fun toggleThemeOverride(mode: String) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(darkThemeOverride = mode))
    }

    suspend fun toggleBookmark(questionId: String, bookmarked: Boolean) {
        dao.setBookmarked(questionId, bookmarked)
    }

    suspend fun toggleChapterCompleted(chapterId: String, completed: Boolean) {
        dao.setChapterCompleted(chapterId, completed)
        if (completed) {
            awardRewards(xpDelta = 50, coinDelta = 15)
            unlockBadgeWithReward("bookworm", 90)
        }
    }

    suspend fun toggleExerciseCompleted(exerciseId: String, completed: Boolean) {
        dao.setExerciseCompleted(exerciseId, completed)
    }

    /**
     * Records a practice attempt with anti-guessing reward logic:
     * XP/coins are only awarded on the first verified correct solution (not repeated spam).
     */
    suspend fun recordAttempt(
        question: QuestionEntity,
        userAnswer: String,
        isCorrect: Boolean,
        mode: String,
        isDailyChallenge: Boolean = false
    ): Pair<Int, Int> {
        val wasAlreadyCorrect = question.isSolved && question.isCorrectLast
        val diff = DifficultyLevel.fromInt(question.difficulty)
        val earnedXp = when {
            isCorrect && !wasAlreadyCorrect -> diff.xpValue + if (isDailyChallenge) 25 else 0
            isCorrect -> 2 // tiny revision XP
            else -> 0
        }
        val earnedCoins = when {
            isCorrect && !wasAlreadyCorrect -> diff.coinValue + if (isDailyChallenge) 5 else 0
            else -> 0
        }

        dao.recordQuestionAttempt(question.id, isCorrect)
        dao.insertAttempt(
            PracticeAttemptEntity(
                questionId = question.id,
                chapterId = question.chapterId,
                classNumber = question.classNumber,
                boardId = question.boardId,
                userAnswer = userAnswer.take(120),
                isCorrect = isCorrect,
                earnedXp = earnedXp,
                earnedCoins = earnedCoins,
                mode = mode
            )
        )

        if (earnedXp > 0 || earnedCoins > 0) {
            awardRewards(earnedXp, earnedCoins)
        }

        if (isCorrect) {
            unlockBadgeWithReward("first_solve", 25)
            if (question.difficulty >= 4) {
                unlockBadgeWithReward("hard_conqueror", 100)
            }
            if (isDailyChallenge) {
                val today = System.currentTimeMillis() / 86_400_000L
                dao.getProfileOnce()?.let { p ->
                    dao.upsertProfile(p.copy(dailyChallengeCompletedDay = today))
                }
                unlockBadgeWithReward("daily_hero", 50)
            }
            val totalCorrect = dao.getAllQuestionsOnce().count { it.isSolved && it.isCorrectLast }
            if (totalCorrect >= 5) {
                unlockBadgeWithReward("five_streak", 60)
            }
        }

        return earnedXp to earnedCoins
    }

    suspend fun saveTestResult(result: TestResultEntity) {
        dao.insertTestResult(result)
        val xp = (result.correctCount * 15).coerceAtLeast(10)
        val coins = (result.correctCount * 3).coerceAtLeast(2)
        awardRewards(xp, coins)
        unlockBadgeWithReward("test_taker", 75)
    }

    suspend fun buildTestQuestions(
        boardId: String,
        classNumber: Int,
        chapterId: String? = null,
        exerciseId: String? = null,
        maxCount: Int = 10,
        allowMixedClasses: Boolean = false,
        hardOnly: Boolean = false
    ): List<QuestionEntity> {
        val pool = when {
            exerciseId != null -> dao.getQuestionsForExerciseOnce(exerciseId)
            chapterId != null -> dao.getQuestionsForChapterOnce(chapterId)
            allowMixedClasses -> dao.getAllQuestionsOnce()
            else -> dao.getQuestionsForBoardClass(boardId, classNumber)
        }
        val filtered = if (hardOnly) pool.filter { it.difficulty >= 4 }.ifEmpty { pool } else pool
        return filtered.shuffled().take(maxCount.coerceAtLeast(1))
    }

    suspend fun getDailyChallengeQuestion(boardId: String, classNumber: Int): QuestionEntity? {
        val list = dao.getQuestionsForBoardClass(boardId, classNumber)
        if (list.isEmpty()) return null
        val today = (System.currentTimeMillis() / 86_400_000L).toInt()
        return list[today % list.size]
    }

    // Chat persistence
    suspend fun addChatMessage(contextLabel: String, isUser: Boolean, text: String, isSampleNotice: Boolean = false) {
        dao.insertChatMessage(
            ChatMessageEntity(
                contextLabel = contextLabel,
                isUser = isUser,
                text = text,
                isSampleNotice = isSampleNotice
            )
        )
    }

    suspend fun clearChat() = dao.clearChatMessages()

    // Admin Content Management CRUD (strict Board -> Class -> Book -> Chapter -> Exercise -> Question)
    suspend fun adminAddSession(label: String): Result<Unit> {
        val cleaned = label.trim()
        if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Session label required"))
        dao.insertSession(AcademicSessionEntity(id = cleaned, label = cleaned, isActive = false))
        return Result.success(Unit)
    }

    suspend fun adminAddTextbook(
        boardId: String,
        classNumber: Int,
        titleEn: String,
        titleHi: String,
        publisher: String,
        session: String,
        pdfRefLabel: String
    ): Result<String> {
        if (titleEn.isBlank()) return Result.failure(IllegalArgumentException("Book title required"))
        val id = "adm_book_${UUID.randomUUID().toString().take(8)}"
        dao.insertTextbook(
            TextbookEntity(
                id = id,
                boardId = boardId,
                classNumber = classNumber.coerceIn(1, 12),
                titleEn = titleEn.trim(),
                titleHi = titleHi.trim().ifEmpty { titleEn.trim() },
                publisher = publisher.trim().ifEmpty { "Custom / Admin" },
                session = session.trim().ifEmpty { "2026-27" },
                pdfReferenceLabel = pdfRefLabel.trim(),
                isOfficialSyllabusAligned = true,
                isAdminAdded = true
            )
        )
        return Result.success(id)
    }

    suspend fun adminAddChapter(
        boardId: String,
        classNumber: Int,
        bookId: String,
        orderIndex: Int,
        titleEn: String,
        titleHi: String,
        topicTag: String,
        introEn: String,
        formulasPipe: String
    ): Result<String> {
        if (titleEn.isBlank()) return Result.failure(IllegalArgumentException("Chapter title required"))
        val id = "adm_ch_${UUID.randomUUID().toString().take(8)}"
        dao.insertChapter(
            ChapterEntity(
                id = id,
                bookId = bookId,
                boardId = boardId,
                classNumber = classNumber.coerceIn(1, 12),
                orderIndex = orderIndex.coerceAtLeast(1),
                titleEn = titleEn.trim(),
                titleHi = titleHi.trim().ifEmpty { titleEn.trim() },
                topicTag = topicTag.trim().ifEmpty { "Mathematics" },
                introEn = introEn.trim().ifEmpty { "Chapter added by administrator." },
                introHi = introEn.trim().ifEmpty { "प्रशासक द्वारा जोड़ा गया अध्याय।" },
                definitionsPipeEn = "",
                definitionsPipeHi = "",
                formulasPipe = formulasPipe.trim(),
                isAdminAdded = true
            )
        )
        // Auto-create default exercise
        dao.insertExercise(
            ExerciseEntity(
                id = "${id}_ex1",
                chapterId = id,
                code = "Ex $orderIndex.1",
                titleEn = "Exercise $orderIndex.1",
                titleHi = "प्रश्नावली $orderIndex.1",
                isAdminAdded = true
            )
        )
        return Result.success(id)
    }

    suspend fun adminAddExercise(chapterId: String, code: String, titleEn: String, titleHi: String): Result<String> {
        if (code.isBlank()) return Result.failure(IllegalArgumentException("Exercise code required"))
        val id = "adm_ex_${UUID.randomUUID().toString().take(8)}"
        dao.insertExercise(
            ExerciseEntity(
                id = id,
                chapterId = chapterId,
                code = code.trim(),
                titleEn = titleEn.trim().ifEmpty { code.trim() },
                titleHi = titleHi.trim().ifEmpty { code.trim() },
                isAdminAdded = true
            )
        )
        return Result.success(id)
    }

    suspend fun adminAddQuestion(question: QuestionEntity): Result<Unit> {
        if (question.promptEn.isBlank() || question.correctAnswer.isBlank()) {
            return Result.failure(IllegalArgumentException("Prompt and correct answer are required"))
        }
        val dup = dao.countDuplicateQuestion(question.chapterId, question.promptEn)
        if (dup > 0) {
            return Result.failure(IllegalStateException("Duplicate question detected in this chapter"))
        }
        dao.insertQuestion(question.copy(isAdminAdded = true))
        return Result.success(Unit)
    }

    suspend fun adminSetSolutionVerified(questionId: String, verified: Boolean) {
        dao.setSolutionVerified(questionId, verified)
    }

    suspend fun adminDeleteQuestion(questionId: String) {
        dao.deleteAdminQuestion(questionId)
    }

    private suspend fun awardRewards(xpDelta: Int, coinDelta: Int) {
        val current = dao.getProfileOnce() ?: return
        val newXp = current.xp + xpDelta
        val newLevel = (newXp / 150) + 1
        dao.upsertProfile(
            current.copy(
                xp = newXp,
                coins = current.coins + coinDelta,
                level = newLevel
            )
        )
    }

    private suspend fun unlockBadgeWithReward(badgeId: String, bonusXp: Int) {
        val changed = dao.unlockBadge(badgeId, System.currentTimeMillis())
        if (changed > 0) {
            awardRewards(xpDelta = bonusXp, coinDelta = 10)
        }
    }

    private suspend fun touchDailyStreak() {
        val current = dao.getProfileOnce() ?: return
        val today = System.currentTimeMillis() / 86_400_000L
        val diff = today - current.lastActiveEpochDay
        val newStreak = when {
            current.lastActiveEpochDay == 0L -> 1
            diff == 0L -> current.streakDays
            diff == 1L -> current.streakDays + 1
            else -> 1
        }
        if (diff != 0L || current.lastActiveEpochDay == 0L) {
            dao.upsertProfile(current.copy(streakDays = newStreak, lastActiveEpochDay = today))
        }
    }
}
