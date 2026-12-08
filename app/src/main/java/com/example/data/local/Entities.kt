package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Aarav Kumar",
    val selectedClass: Int = 10,
    val selectedBoardId: String = "BSEB",
    val selectedMedium: String = "EN",
    val selectedSession: String = "2026-27",
    val selectedBookId: String = "bseb_c10_ganit",
    val xp: Int = 120,
    val coins: Int = 35,
    val streakDays: Int = 1,
    val lastActiveEpochDay: Long = 0L,
    val level: Int = 2,
    val dailyChallengeCompletedDay: Long = -1L,
    val darkThemeOverride: String = "SYSTEM" // SYSTEM, LIGHT, DARK
)

@Entity(tableName = "academic_sessions")
data class AcademicSessionEntity(
    @PrimaryKey val id: String,
    val label: String,
    val isActive: Boolean = false
)

@Entity(tableName = "boards")
data class BoardEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameHi: String,
    val shortCode: String,
    val descriptionEn: String,
    val descriptionHi: String
)

@Entity(
    tableName = "textbooks",
    foreignKeys = [
        ForeignKey(
            entity = BoardEntity::class,
            parentColumns = ["id"],
            childColumns = ["boardId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("boardId"), Index("classNumber")]
)
data class TextbookEntity(
    @PrimaryKey val id: String,
    val boardId: String,
    val classNumber: Int,
    val titleEn: String,
    val titleHi: String,
    val publisher: String,
    val session: String,
    val pdfReferenceLabel: String = "",
    val isOfficialSyllabusAligned: Boolean = true,
    val isAdminAdded: Boolean = false
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = TextbookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookId"), Index("boardId"), Index("classNumber")]
)
data class ChapterEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val boardId: String,
    val classNumber: Int,
    val orderIndex: Int,
    val titleEn: String,
    val titleHi: String,
    val topicTag: String,
    val introEn: String,
    val introHi: String,
    val definitionsPipeEn: String,
    val definitionsPipeHi: String,
    val formulasPipe: String,
    val isCompleted: Boolean = false,
    val isAdminAdded: Boolean = false
)

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chapterId")]
)
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val code: String,
    val titleEn: String,
    val titleHi: String,
    val isSolvedExampleSet: Boolean = false,
    val isCompleted: Boolean = false,
    val isAdminAdded: Boolean = false
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("boardId"),
        Index("classNumber"),
        Index("bookId"),
        Index("chapterId"),
        Index("exerciseId"),
        Index("difficulty")
    ]
)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val boardId: String,
    val classNumber: Int,
    val bookId: String,
    val chapterId: String,
    val exerciseId: String,
    val sourceRef: String,
    val isVerifiedTextbook: Boolean = false,
    val isSolutionVerified: Boolean = true,
    val questionType: String, // QuestionType.name
    val difficulty: Int, // 1..5
    val isSolvedExample: Boolean = false,
    val promptEn: String,
    val promptHi: String,
    val optionsPipeEn: String = "",
    val optionsPipeHi: String = "",
    val correctAnswer: String,
    val acceptableAnswersPipe: String = "",
    val hintEn: String,
    val hintHi: String,
    val givenEn: String,
    val givenHi: String,
    val toFindEn: String,
    val toFindHi: String,
    val formulaText: String,
    val stepsPipeEn: String,
    val stepsPipeHi: String,
    val finalAnswerEn: String,
    val finalAnswerHi: String,
    val verificationEn: String,
    val verificationHi: String,
    val diagramType: String = "NONE",
    val isBookmarked: Boolean = false,
    val isSolved: Boolean = false,
    val isCorrectLast: Boolean = false,
    val attemptsCount: Int = 0,
    val isAdminAdded: Boolean = false
)

@Entity(
    tableName = "practice_attempts",
    indices = [Index("questionId"), Index("chapterId"), Index("classNumber")]
)
data class PracticeAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: String,
    val chapterId: String,
    val classNumber: Int,
    val boardId: String,
    val userAnswer: String,
    val isCorrect: Boolean,
    val earnedXp: Int,
    val earnedCoins: Int,
    val mode: String, // PRACTICE, MOCK_TEST, DAILY_CHALLENGE, HARD_MODE
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_results")
data class TestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleEn: String,
    val titleHi: String,
    val testType: String,
    val boardId: String,
    val classNumber: Int,
    val isMixedClass: Boolean = false,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val maxMarks: Double,
    val scoredMarks: Double,
    val negativeMarking: Double,
    val durationSeconds: Int,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val iconKey: String,
    val xpReward: Int,
    val isUnlocked: Boolean = false,
    val unlockedAtMs: Long = 0L
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contextLabel: String,
    val isUser: Boolean,
    val text: String,
    val isSampleNotice: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)
