package com.example.domain

import com.example.data.local.QuestionEntity
import com.example.data.model.AnswerCheckResult
import com.example.data.model.QuestionType
import com.example.data.model.RubricCriterion
import com.example.data.model.parsePipe
import kotlin.math.abs
import kotlin.math.sqrt

object MathAnswerChecker {

    fun checkAnswer(question: QuestionEntity, rawInput: String): AnswerCheckResult {
        val cleaned = rawInput.trim()
        if (cleaned.isEmpty()) {
            return AnswerCheckResult(
                isCorrect = false,
                feedbackEn = "Please enter or select an answer first.",
                feedbackHi = "कृपया पहले अपना उत्तर दर्ज करें या चुनें।"
            )
        }

        val qType = QuestionType.fromName(question.questionType)
        if (qType.isSubjective) {
            return AnswerCheckResult(
                isCorrect = false,
                isPartial = true,
                feedbackEn = "Use the marking rubric below to grade your proof/steps and compare with the verified 7-part solution.",
                feedbackHi = "नीचे दिए गए अंकन रूब्रिक से अपने चरणों की जाँच करें और सत्यापित 7-चरणीय हल से मिलाएँ।"
            )
        }

        val acceptable = buildList {
            add(question.correctAnswer)
            addAll(parsePipe(question.acceptableAnswersPipe))
        }.map { normalizeExpr(it) }.distinct()

        val normInput = normalizeExpr(cleaned)

        // Direct normalized match (covers MCQs, True/False, bilingual tokens, algebraic polynomials)
        if (acceptable.any { it.equals(normInput, ignoreCase = true) }) {
            return AnswerCheckResult(
                isCorrect = true,
                feedbackEn = "Correct! Great mathematical accuracy.",
                feedbackHi = "सही उत्तर! शानदार गणितीय सटीकता।"
            )
        }

        // Numeric / fraction / radical comparison
        val userVal = parseNumericValue(cleaned)
        val expectedVal = parseNumericValue(question.correctAnswer)
            ?: parsePipe(question.acceptableAnswersPipe).firstNotNullOfOrNull { parseNumericValue(it) }

        if (userVal != null && expectedVal != null) {
            val tolerance = maxOf(0.02, abs(expectedVal) * 0.005)
            if (abs(userVal - expectedVal) <= tolerance) {
                return AnswerCheckResult(
                    isCorrect = true,
                    feedbackEn = "Correct! Equivalent numerical form verified.",
                    feedbackHi = "सही उत्तर! समतुल्य संख्यात्मक मान सत्यापित।"
                )
            }
            // Specific calculation mistake detection
            if (expectedVal != 0.0 && abs(userVal + expectedVal) <= tolerance) {
                return AnswerCheckResult(
                    isCorrect = false,
                    feedbackEn = "Almost! Check your plus/minus sign.",
                    feedbackHi = "लगभग सही! कृपया अपना धनात्मक/ऋणात्मक (+/−) चिह्न जाँचें।",
                    mistakeHintEn = "Sign mistake detected: your answer has the opposite sign.",
                    mistakeHintHi = "चिह्न त्रुटि: आपका उत्तर विपरीत चिह्न में है।"
                )
            }
            if (userVal != 0.0 && expectedVal != 0.0 && abs(userVal - (1.0 / expectedVal)) <= 0.02) {
                return AnswerCheckResult(
                    isCorrect = false,
                    feedbackEn = "Close! Your fraction appears inverted (reciprocal).",
                    feedbackHi = "करीब हैं! आपका भिन्न उल्टा (व्युत्क्रम) प्रतीत होता है।",
                    mistakeHintEn = "Check numerator vs denominator order in the formula.",
                    mistakeHintHi = "सूत्र में अंश और हर का क्रम फिर से जाँचें।"
                )
            }
            if (expectedVal != 0.0 && (abs(userVal - expectedVal * 2) <= tolerance || abs(userVal * 2 - expectedVal) <= tolerance)) {
                return AnswerCheckResult(
                    isCorrect = false,
                    feedbackEn = "Off by a factor of 2! Re-check the coefficient or ½ in the formula.",
                    feedbackHi = "2 के गुणक का अंतर है! सूत्र में 2 या ½ की गणना दोबारा जाँचें।",
                    mistakeHintEn = "Likely missed multiplying or dividing by 2.",
                    mistakeHintHi = "संभवतः 2 से गुणा या भाग करना छूट गया है।"
                )
            }
            if (abs(userVal - expectedVal) <= maxOf(0.5, abs(expectedVal) * 0.05)) {
                return AnswerCheckResult(
                    isCorrect = false,
                    feedbackEn = "Very close! Check rounding or a small arithmetic slip.",
                    feedbackHi = "बहुत करीब! कृपया सन्निकटन (rounding) या छोटी गणना जाँचें।",
                    mistakeHintEn = question.hintEn,
                    mistakeHintHi = question.hintHi
                )
            }
        }

        // Fallback algebraic polynomial order check (split by + / - terms)
        if (samePolynomialTerms(normInput, normalizeExpr(question.correctAnswer))) {
            return AnswerCheckResult(
                isCorrect = true,
                feedbackEn = "Correct! Equivalent algebraic expression.",
                feedbackHi = "सही उत्तर! समतुल्य बीजीय व्यंजक।"
            )
        }

        return AnswerCheckResult(
            isCorrect = false,
            feedbackEn = "Not quite right yet. Try using the hint before viewing the full solution.",
            feedbackHi = "अभी सही नहीं है। पूरा हल देखने से पहले संकेत (Hint) देखें।",
            mistakeHintEn = question.hintEn,
            mistakeHintHi = question.hintHi
        )
    }

    fun subjectiveRubric(difficulty: Int): List<RubricCriterion> {
        return if (difficulty >= 4) {
            listOf(
                RubricCriterion("given", "Given & Diagram / Assumption", "दिया है व आकृति / मान्यता", 1.0),
                RubricCriterion("formula", "Correct Theorem / Formula", "सही प्रमेय / सूत्र", 1.0),
                RubricCriterion("steps", "Logical Stepwise Working", "तर्कसंगत क्रमिक चरण", 2.0),
                RubricCriterion("final", "Conclusion & Verification", "निष्कर्ष व सत्यापन", 1.0)
            )
        } else {
            listOf(
                RubricCriterion("formula", "Formula & Setup", "सूत्र व प्रारंभिक चरण", 1.0),
                RubricCriterion("steps", "Accurate Calculation", "सही गणना", 1.0),
                RubricCriterion("final", "Final Answer with Units", "इकाई सहित अंतिम उत्तर", 1.0)
            )
        }
    }

    private fun normalizeExpr(input: String): String {
        return input.trim()
            .lowercase()
            .replace("₹", "")
            .replace("°", "")
            .replace("cm²", "")
            .replace("cm³", "")
            .replace("cm", "")
            .replace("sq. units", "")
            .replace("units", "")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("−", "-")
            .replace("–", "-")
            .replace("×", "*")
            .replace("÷", "/")
            .replace(" ", "")
            .replace(",", "")
            .removeSuffix("m")
            .takeIf { it.isNotEmpty() } ?: input.trim().lowercase()
    }

    private fun parseNumericValue(raw: String): Double? {
        val s = raw.trim()
            .lowercase()
            .replace("₹", "")
            .replace("°", "")
            .replace("cm²", "")
            .replace("cm³", "")
            .replace("cm", "")
            .replace("sq. units", "")
            .replace("units", "")
            .replace(" ", "")
            .replace(",", "")
            .replace("−", "-")
            .replace("–", "-")
            .removePrefix("x=")
            .removePrefix("y=")
            .removeSuffix("m")

        s.toDoubleOrNull()?.let { return it }

        // Simple fraction a/b
        if (s.count { it == '/' } == 1 && !s.contains("√") && !s.contains("sqrt")) {
            val parts = s.split("/")
            val num = parts[0].toDoubleOrNull()
            val den = parts[1].toDoubleOrNull()
            if (num != null && den != null && den != 0.0) return num / den
        }

        // Simple radical k√n or k*sqrt(n) or √n/d
        val radicalRegex = Regex("^(-?\\d*\\.?\\d*)\\*?(?:√|sqrt\\(?)(\\d+\\.?\\d*)\\)?(?:/(\\d+\\.?\\d*))?$")
        val match = radicalRegex.matchEntire(s)
        if (match != null) {
            val coeffStr = match.groupValues[1]
            val coeff = when (coeffStr) {
                "", "+" -> 1.0
                "-" -> -1.0
                else -> coeffStr.toDoubleOrNull() ?: return null
            }
            val radicand = match.groupValues[2].toDoubleOrNull() ?: return null
            val denom = match.groupValues[3].takeIf { it.isNotEmpty() }?.toDoubleOrNull() ?: 1.0
            if (denom == 0.0 || radicand < 0.0) return null
            return coeff * sqrt(radicand) / denom
        }

        return null
    }

    private fun samePolynomialTerms(a: String, b: String): Boolean {
        if (!a.contains("x") || !b.contains("x")) return false
        val termsA = splitSignedTerms(a).sorted()
        val termsB = splitSignedTerms(b).sorted()
        return termsA.isNotEmpty() && termsA == termsB
    }

    private fun splitSignedTerms(expr: String): List<String> {
        val normalized = expr.replace("-", "+-")
        return normalized.split("+").filter { it.isNotBlank() }
    }
}
