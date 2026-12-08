package com.example.data.repository

import com.example.data.local.ChapterEntity
import com.example.data.local.QuestionEntity
import com.example.data.model.Medium
import com.example.data.model.bi
import com.example.data.model.parsePipe
import kotlinx.coroutines.delay

data class AiTutorReply(
    val text: String,
    val isPlaceholderSample: Boolean = true
)

/**
 * Single AI boundary for Maths Master.
 * When Firebase AI Logic is enabled, replace [PlaceholderAiRepository] with a
 * Firebase.ai implementation without changing ViewModels or UI screens.
 */
interface AiRepository {
    val isLiveGeminiEnabled: Boolean

    suspend fun askTutor(
        studentPrompt: String,
        classNumber: Int,
        boardCode: String,
        medium: Medium,
        chapter: ChapterEntity?,
        question: QuestionEntity?
    ): AiTutorReply

    suspend fun generateSimilarPracticeSample(
        classNumber: Int,
        boardCode: String,
        chapter: ChapterEntity?,
        medium: Medium
    ): AiTutorReply
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    override suspend fun askTutor(
        studentPrompt: String,
        classNumber: Int,
        boardCode: String,
        medium: Medium,
        chapter: ChapterEntity?,
        question: QuestionEntity?
    ): AiTutorReply {
        delay(280)
        val p = studentPrompt.lowercase()
        val chTitle = chapter?.let { bi(medium, it.titleEn, it.titleHi) }
            ?: bi(medium, "Mathematics", "गणित")

        val body = when {
            question != null && (p.contains("hint") || p.contains("संकेत")) -> {
                if (medium == Medium.HINDI) {
                    "संकेत (कक्षा $classNumber • $boardCode):\n${question.hintHi}\n\nउपयोगी सूत्र: ${question.formulaText}"
                } else {
                    "Hint (Class $classNumber • $boardCode):\n${question.hintEn}\n\nUseful formula: ${question.formulaText}"
                }
            }

            question != null && (p.contains("formula") || p.contains("सूत्र") || p.contains("why")) -> {
                if (medium == Medium.HINDI) {
                    "यह सूत्र क्यों उपयोग हुआ:\n${question.formulaText}\n\nदिया है: ${question.givenHi}\nज्ञात करना है: ${question.toFindHi}\nयह सूत्र सीधे दी गई राशियों को वांछित मान से जोड़ता है।"
                } else {
                    "Why this formula is used:\n${question.formulaText}\n\nGiven: ${question.givenEn}\nTo find: ${question.toFindEn}\nThis directly links the known values to the unknown at Class $classNumber level."
                }
            }

            question != null && (p.contains("step") || p.contains("चरण")) -> {
                val steps = parsePipe(bi(medium, question.stepsPipeEn, question.stepsPipeHi))
                val idx = Regex("\\d+").find(p)?.value?.toIntOrNull()?.minus(1)?.coerceIn(0, (steps.size - 1).coerceAtLeast(0)) ?: 0
                val chosen = steps.getOrNull(idx) ?: bi(medium, question.finalAnswerEn, question.finalAnswerHi)
                if (medium == Medium.HINDI) {
                    "चरण ${idx + 1} की सरल व्याख्या:\n$chosen\n\nसत्यापन: ${question.verificationHi}"
                } else {
                    "Plain explanation of Step ${idx + 1}:\n$chosen\n\nCheck: ${question.verificationEn}"
                }
            }

            question != null && (p.contains("hindi") || p.contains("हिंदी")) -> {
                val stepsHi = parsePipe(question.stepsPipeHi).joinToString("\n")
                "हिंदी में हल (कक्षा $classNumber • $boardCode):\n" +
                    "• दिया है: ${question.givenHi}\n" +
                    "• सूत्र: ${question.formulaText}\n" +
                    "$stepsHi\n" +
                    "• अंतिम उत्तर: ${question.finalAnswerHi}"
            }

            question != null && (p.contains("another") || p.contains("method") || p.contains("दूसरी")) -> {
                if (medium == Medium.HINDI) {
                    "वैकल्पिक दृष्टिकोण (उदाहरण):\nमुख्य सूत्र (${question.formulaText}) के बजाय आप उत्तर (${question.finalAnswerHi}) को मूल शर्त में वापस रखकर (verification method) या छोटी संख्याओं से पैटर्न जाँचकर भी समझ सकते हैं।\n\nपूर्ण वैकल्पिक विधियों के लिए लाइव Gemini AI (Firebase) आवश्यक है।"
                } else {
                    "Alternate approach (sample):\nAlongside the standard textbook formula (${question.formulaText}), you can verify by plugging ${question.finalAnswerEn} back into the original equation or sketching the relation visually.\n\nConnect Firebase AI Logic for full multi-method derivations from Gemini."
                }
            }

            p.contains("similar") || p.contains("समान") -> {
                return generateSimilarPracticeSample(classNumber, boardCode, chapter, medium)
            }

            question != null -> {
                val steps = parsePipe(bi(medium, question.stepsPipeEn, question.stepsPipeHi)).joinToString("\n")
                if (medium == Medium.HINDI) {
                    "प्रश्न व्याख्या ($chTitle • कक्षा $classNumber):\n• दिया है: ${question.givenHi}\n• ज्ञात करना है: ${question.toFindHi}\n• सूत्र: ${question.formulaText}\n\n$steps\n\nउत्तर: ${question.finalAnswerHi}"
                } else {
                    "Question walkthrough ($chTitle • Class $classNumber):\n• Given: ${question.givenEn}\n• To Find: ${question.toFindEn}\n• Formula: ${question.formulaText}\n\n$steps\n\nAnswer: ${question.finalAnswerEn}"
                }
            }

            else -> {
                val formulaLine = chapter?.let { parsePipe(it.formulasPipe).take(2).joinToString("  |  ") }
                    ?: "a = bq + r  |  x = (-b ± √D)/2a"
                if (medium == Medium.HINDI) {
                    "[नमूना उत्तर] नमस्ते! मैं कक्षा $classNumber ($boardCode) • $chTitle के लिए आपका गणित मार्गदर्शक हूँ।\n\nमुख्य सूत्र: $formulaLine\n\nआपने पूछा: \"$studentPrompt\"\nकिसी भी पाठ्यपुस्तक प्रश्न से 'AI शिक्षक से पूछें' दबाकर उसके चरण, सूत्र और हिंदी हल तुरंत देखें।"
                } else {
                    "[Sample Response] Hello! I'm scoped to Class $classNumber ($boardCode) • $chTitle.\n\nKey formulas: $formulaLine\n\nYou asked: \"$studentPrompt\"\nOpen any chapter question and tap 'Ask AI Teacher' for grounded step explanations, hints, or bilingual walkthroughs."
                }
            }
        }

        return AiTutorReply(text = body, isPlaceholderSample = true)
    }

    override suspend fun generateSimilarPracticeSample(
        classNumber: Int,
        boardCode: String,
        chapter: ChapterEntity?,
        medium: Medium
    ): AiTutorReply {
        delay(260)
        val chName = chapter?.let { bi(medium, it.titleEn, it.titleHi) } ?: "Mathematics"
        val text = if (medium == Medium.HINDI) {
            "[नमूना AI अभ्यास प्रश्न — पाठ्यपुस्तक प्रश्न नहीं]\nकक्षा $classNumber • $boardCode • $chName\n\n" +
                "1. अध्याय के मुख्य सूत्र का उपयोग करके एक सरल मान की गणना करें और उत्तर सत्यापित करें।\n" +
                "2. किसी एक दी गई संख्या को दोगुना करने पर परिणाम पर क्या प्रभाव पड़ेगा?\n\n" +
                "नोट: नए कस्टम AI प्रश्न बनाने के लिए Firebase AI Logic सक्षम करना आवश्यक है।"
        } else {
            "[Sample AI Practice — Not a textbook question]\nClass $classNumber • $boardCode • $chName\n\n" +
                "1. Pick a solved example from this chapter, double one given parameter, and re-solve step by step.\n" +
                "2. Write the inverse check to verify your final value satisfies the original condition.\n\n" +
                "Note: Enable Firebase AI Logic to generate fresh live Gemini practice sets."
        }
        return AiTutorReply(text = text, isPlaceholderSample = true)
    }
}
