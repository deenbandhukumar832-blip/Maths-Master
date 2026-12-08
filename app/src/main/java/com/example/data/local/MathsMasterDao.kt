package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MathsMasterDao {

    // Profile
    @Query("SELECT * FROM student_profile WHERE id = 1")
    fun observeProfile(): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profile WHERE id = 1")
    suspend fun getProfileOnce(): StudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity)

    // Academic Sessions
    @Query("SELECT * FROM academic_sessions ORDER BY label DESC")
    fun observeSessions(): Flow<List<AcademicSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<AcademicSessionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: AcademicSessionEntity)

    // Boards
    @Query("SELECT * FROM boards ORDER BY id ASC")
    fun observeBoards(): Flow<List<BoardEntity>>

    @Query("SELECT COUNT(*) FROM boards")
    suspend fun countBoards(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBoards(boards: List<BoardEntity>)

    // Textbooks
    @Query("SELECT * FROM textbooks WHERE boardId = :boardId AND classNumber = :classNumber ORDER BY isAdminAdded ASC, titleEn ASC")
    fun observeTextbooks(boardId: String, classNumber: Int): Flow<List<TextbookEntity>>

    @Query("SELECT * FROM textbooks ORDER BY classNumber ASC, boardId ASC")
    fun observeAllTextbooks(): Flow<List<TextbookEntity>>

    @Query("SELECT * FROM textbooks WHERE boardId = :boardId AND classNumber = :classNumber LIMIT 1")
    suspend fun getDefaultTextbook(boardId: String, classNumber: Int): TextbookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTextbooks(books: List<TextbookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTextbook(book: TextbookEntity)

    @Query("DELETE FROM textbooks WHERE id = :id AND isAdminAdded = 1")
    suspend fun deleteAdminTextbook(id: String)

    // Chapters
    @Query("SELECT * FROM chapters WHERE bookId = :bookId ORDER BY orderIndex ASC")
    fun observeChaptersByBook(bookId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE boardId = :boardId AND classNumber = :classNumber ORDER BY orderIndex ASC")
    fun observeChaptersByBoardAndClass(boardId: String, classNumber: Int): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :chapterId")
    fun observeChapter(chapterId: String): Flow<ChapterEntity?>

    @Query("SELECT * FROM chapters WHERE id = :chapterId")
    suspend fun getChapterOnce(chapterId: String): ChapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity)

    @Query("UPDATE chapters SET isCompleted = :completed WHERE id = :chapterId")
    suspend fun setChapterCompleted(chapterId: String, completed: Boolean)

    @Query("DELETE FROM chapters WHERE id = :id AND isAdminAdded = 1")
    suspend fun deleteAdminChapter(id: String)

    // Exercises
    @Query("SELECT * FROM exercises WHERE chapterId = :chapterId ORDER BY isSolvedExampleSet DESC, code ASC")
    fun observeExercises(chapterId: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE chapterId IN (SELECT id FROM chapters WHERE bookId = :bookId)")
    fun observeExercisesByBook(bookId: String): Flow<List<ExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity)

    @Query("UPDATE exercises SET isCompleted = :completed WHERE id = :exerciseId")
    suspend fun setExerciseCompleted(exerciseId: String, completed: Boolean)

    // Questions (strictly scoped by classNumber/bookId unless explicitly mixed)
    @Query("SELECT * FROM questions WHERE chapterId = :chapterId ORDER BY isSolvedExample DESC, difficulty ASC, id ASC")
    fun observeQuestionsByChapter(chapterId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE bookId = :bookId ORDER BY chapterId ASC, difficulty ASC")
    fun observeQuestionsByBook(bookId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE boardId = :boardId AND classNumber = :classNumber AND difficulty >= 4 ORDER BY difficulty DESC, chapterId ASC")
    fun observeHardQuestions(boardId: String, classNumber: Int): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY classNumber ASC, difficulty DESC")
    fun observeBookmarkedQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE id = :questionId")
    fun observeQuestion(questionId: String): Flow<QuestionEntity?>

    @Query("SELECT * FROM questions WHERE id = :questionId")
    suspend fun getQuestionOnce(questionId: String): QuestionEntity?

    @Query("SELECT * FROM questions WHERE boardId = :boardId AND classNumber = :classNumber")
    suspend fun getQuestionsForBoardClass(boardId: String, classNumber: Int): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE chapterId = :chapterId")
    suspend fun getQuestionsForChapterOnce(chapterId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE exerciseId = :exerciseId")
    suspend fun getQuestionsForExerciseOnce(exerciseId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions")
    suspend fun getAllQuestionsOnce(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE isAdminAdded = 1 ORDER BY id DESC")
    fun observeAdminQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT COUNT(*) FROM questions WHERE chapterId = :chapterId AND LOWER(TRIM(promptEn)) = LOWER(TRIM(:promptEn))")
    suspend fun countDuplicateQuestion(chapterId: String, promptEn: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity)

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Query("UPDATE questions SET isBookmarked = :bookmarked WHERE id = :questionId")
    suspend fun setBookmarked(questionId: String, bookmarked: Boolean)

    @Query("UPDATE questions SET isSolutionVerified = :verified WHERE id = :questionId")
    suspend fun setSolutionVerified(questionId: String, verified: Boolean)

    @Query("UPDATE questions SET isSolved = 1, isCorrectLast = :isCorrect, attemptsCount = attemptsCount + 1 WHERE id = :questionId")
    suspend fun recordQuestionAttempt(questionId: String, isCorrect: Boolean)

    @Query("DELETE FROM questions WHERE id = :id AND isAdminAdded = 1")
    suspend fun deleteAdminQuestion(id: String)

    // Practice Attempts
    @Query("SELECT * FROM practice_attempts ORDER BY timestampMs DESC LIMIT 100")
    fun observeRecentAttempts(): Flow<List<PracticeAttemptEntity>>

    @Query("SELECT * FROM practice_attempts WHERE classNumber = :classNumber AND boardId = :boardId ORDER BY timestampMs DESC")
    fun observeAttemptsForBoardClass(boardId: String, classNumber: Int): Flow<List<PracticeAttemptEntity>>

    @Insert
    suspend fun insertAttempt(attempt: PracticeAttemptEntity)

    // Test Results
    @Query("SELECT * FROM test_results ORDER BY timestampMs DESC LIMIT 50")
    fun observeTestResults(): Flow<List<TestResultEntity>>

    @Insert
    suspend fun insertTestResult(result: TestResultEntity)

    // Badges
    @Query("SELECT * FROM badges ORDER BY isUnlocked DESC, xpReward ASC")
    fun observeBadges(): Flow<List<BadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadges(badges: List<BadgeEntity>)

    @Query("UPDATE badges SET isUnlocked = 1, unlockedAtMs = :unlockedAt WHERE id = :badgeId AND isUnlocked = 0")
    suspend fun unlockBadge(badgeId: String, unlockedAt: Long): Int

    // Chat Messages
    @Query("SELECT * FROM chat_messages ORDER BY id ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()
}
