package com.example.data.model

enum class Medium(val code: String, val labelEn: String, val labelHi: String) {
    ENGLISH("EN", "English", "अंग्रेज़ी"),
    HINDI("HI", "Hindi", "हिंदी");

    companion object {
        fun fromCode(code: String): Medium = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class QuestionType(val labelEn: String, val labelHi: String, val isSubjective: Boolean) {
    MCQ("MCQ", "बहुविकल्पीय", false),
    FILL_BLANK("Fill in the Blank", "रिक्त स्थान", false),
    TRUE_FALSE("True / False", "सत्य / असत्य", false),
    NUMERICAL("Numerical", "संख्यात्मक", false),
    WORD_PROBLEM("Word Problem", "शब्द समस्या", false),
    APPLICATION("Application", "अनुप्रयोग", false),
    SHORT("Short Answer", "लघु उत्तरीय", true),
    LONG("Long Answer", "दीर्घ उत्तरीय", true),
    PROOF("Proof", "सिद्ध कीजिए", true);

    companion object {
        fun fromName(name: String): QuestionType = entries.firstOrNull { it.name == name } ?: NUMERICAL
    }
}

enum class DifficultyLevel(val level: Int, val labelEn: String, val labelHi: String, val xpValue: Int, val coinValue: Int) {
    VERY_EASY(1, "L1 Very Easy", "स्तर 1 अति सरल", 10, 2),
    EASY(2, "L2 Easy", "स्तर 2 सरल", 15, 3),
    MEDIUM(3, "L3 Medium", "स्तर 3 मध्यम", 25, 5),
    HARD(4, "L4 Hard", "स्तर 4 कठिन", 40, 8),
    BOARD(5, "L5 Board Level", "स्तर 5 बोर्ड स्तर", 55, 12);

    companion object {
        fun fromInt(value: Int): DifficultyLevel = entries.firstOrNull { it.level == value } ?: MEDIUM
    }
}

enum class DiagramType {
    NONE,
    RIGHT_TRIANGLE,
    COORDINATE_LINE,
    CIRCLE_TANGENT,
    AP_BARS,
    QUADRATIC_PARABOLA,
    FRUSTUM_CONE,
    PROBABILITY_DICE,
    NUMBER_LINE,
    BAR_CHART;

    companion object {
        fun fromName(name: String): DiagramType = entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class TestType(
    val labelEn: String,
    val labelHi: String,
    val defaultMinutes: Int,
    val defaultCount: Int,
    val marksPerQuestion: Double
) {
    CHAPTER("Chapter Test", "अध्याय परीक्षा", 20, 8, 2.0),
    EXERCISE("Exercise Practice", "प्रश्नावली अभ्यास", 15, 6, 2.0),
    FULL_BOOK("Full Textbook", "संपूर्ण पाठ्यपुस्तक", 45, 15, 2.0),
    WEEKLY("Weekly Test", "साप्ताहिक परीक्षा", 25, 10, 2.0),
    MONTHLY("Monthly Test", "मासिक परीक्षा", 35, 12, 2.5),
    HALF_YEARLY("Half-Yearly Exam", "अर्धवार्षिक परीक्षा", 60, 18, 3.0),
    ANNUAL("Annual Exam", "वार्षिक परीक्षा", 90, 20, 4.0),
    BOARD_MOCK("Board Mock Test", "बोर्ड मॉडल परीक्षा", 60, 20, 2.0);

    companion object {
        fun fromName(name: String): TestType = entries.firstOrNull { it.name == name } ?: CHAPTER
    }
}

data class AnswerCheckResult(
    val isCorrect: Boolean,
    val isPartial: Boolean = false,
    val feedbackEn: String,
    val feedbackHi: String,
    val mistakeHintEn: String? = null,
    val mistakeHintHi: String? = null
)

data class RubricCriterion(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val maxMarks: Double
)

data class WeakTopicSummary(
    val chapterId: String,
    val titleEn: String,
    val titleHi: String,
    val attempts: Int,
    val correct: Int,
    val accuracyPercent: Int
)

fun bi(medium: Medium, en: String, hi: String): String =
    if (medium == Medium.HINDI && hi.isNotBlank()) hi else en

fun parsePipe(raw: String): List<String> =
    if (raw.isBlank()) emptyList() else raw.split("||").map { it.trim() }.filter { it.isNotEmpty() }
