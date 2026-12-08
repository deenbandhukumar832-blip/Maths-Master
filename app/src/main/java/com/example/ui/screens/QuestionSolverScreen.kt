package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.QuestionEntity
import com.example.data.model.AnswerCheckResult
import com.example.data.model.DiagramType
import com.example.data.model.Medium
import com.example.data.model.QuestionType
import com.example.data.model.bi
import com.example.data.model.parsePipe
import com.example.domain.MathAnswerChecker
import com.example.ui.components.DifficultyPill
import com.example.ui.components.FormulaBox
import com.example.ui.components.MathDiagramCanvas
import com.example.ui.components.SourceBadge
import com.example.ui.components.TactileCard
import com.example.ui.theme.MathMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionSolverScreen(
    question: QuestionEntity?,
    initialMedium: Medium,
    isDailyChallenge: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit,
    onCheckAnswer: (QuestionEntity, String, Boolean, (AnswerCheckResult, Int, Int) -> Unit) -> Unit,
    onRecordSubjective: (QuestionEntity, Double, Double, Boolean, (Int, Int) -> Unit) -> Unit,
    onAskTutor: (QuestionEntity, String) -> Unit
) {
    BackHandler(onBack = onBack)

    if (question == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading question...")
        }
        return
    }

    var localMedium by remember(initialMedium) { mutableStateOf(initialMedium) }
    var userInput by remember(question.id) { mutableStateOf("") }
    var showHint by remember(question.id) { mutableStateOf(false) }
    var showSolution by remember(question.id) { mutableStateOf(question.isSolvedExample) }
    var checkResult by remember(question.id) { mutableStateOf<AnswerCheckResult?>(null) }
    var rewardBanner by remember(question.id) { mutableStateOf<String?>(null) }
    val rubricChecks = remember(question.id) { mutableStateMapOf<String, Boolean>() }

    val qType = QuestionType.fromName(question.questionType)
    val optionsEn = parsePipe(question.optionsPipeEn)
    val optionsHi = parsePipe(question.optionsPipeHi).ifEmpty { optionsEn }
    val displayOptions = if (localMedium == Medium.HINDI) optionsHi else optionsEn
    val steps = parsePipe(bi(localMedium, question.stepsPipeEn, question.stepsPipeHi))
    val rubric = remember(question.difficulty) { MathAnswerChecker.subjectiveRubric(question.difficulty) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = if (isDailyChallenge) bi(localMedium, "Daily Challenge", "दैनिक चुनौती")
                    else bi(localMedium, "Class ${question.classNumber} • Solution Studio", "कक्षा ${question.classNumber} • हल स्टूडियो"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("solver_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.clickable {
                        localMedium = if (localMedium == Medium.ENGLISH) Medium.HINDI else Medium.ENGLISH
                    }
                ) {
                    Text(
                        text = if (localMedium == Medium.ENGLISH) "हिंदी" else "EN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                IconButton(onClick = { onToggleBookmark(question) }) {
                    Icon(
                        imageVector = if (question.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (question.isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Question Prompt Card
            item {
                TactileCard(bevelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        DifficultyPill(question.difficulty, localMedium)
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(50)) {
                            Text(
                                text = bi(localMedium, qType.labelEn, qType.labelHi),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SourceBadge(question.isVerifiedTextbook, question.isAdminAdded, question.sourceRef, localMedium)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = bi(localMedium, question.promptEn, question.promptHi),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    val diagram = DiagramType.fromName(question.diagramType)
                    if (diagram != DiagramType.NONE) {
                        Spacer(Modifier.height(12.dp))
                        MathDiagramCanvas(diagramType = diagram, medium = localMedium)
                    }
                }
            }

            // Student Answer Checker / Subjective Rubric
            item {
                TactileCard {
                    Text(
                        text = if (qType.isSubjective)
                            bi(localMedium, "Subjective Working & Marking Rubric", "व्यक्तिनिष्ठ हल और अंकन रूब्रिक")
                        else
                            bi(localMedium, "Check Your Answer", "अपना उत्तर जाँचें"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))

                    if ((qType == QuestionType.MCQ || qType == QuestionType.TRUE_FALSE) && displayOptions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            displayOptions.forEachIndexed { idx, opt ->
                                val canonical = optionsEn.getOrElse(idx) { opt }
                                val selected = userInput == canonical
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { userInput = canonical }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        RadioButton(selected = selected, onClick = { userInput = canonical })
                                        Text(opt, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = userInput,
                            onValueChange = { userInput = it },
                            label = {
                                Text(
                                    if (qType.isSubjective) bi(localMedium, "Write your proof / key steps...", "अपने मुख्य चरण लिखें...")
                                    else bi(localMedium, "Enter value, fraction (3/8), or expression", "मान, भिन्न (3/8) या व्यंजक लिखें")
                                )
                            },
                            minLines = if (qType.isSubjective) 3 else 1,
                            singleLine = !qType.isSubjective,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("answer_input_field")
                        )
                        if (!qType.isSubjective) {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                listOf("√", "²", "/", "-", "x", "π").forEach { sym ->
                                    AssistChip(
                                        onClick = { userInput += sym },
                                        label = { Text(sym, fontFamily = MathMonoFontFamily, fontWeight = FontWeight.Bold) }
                                    )
                                }
                            }
                        }
                    }

                    if (qType.isSubjective) {
                        Spacer(Modifier.height(10.dp))
                        rubric.forEach { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { rubricChecks[item.id] = !(rubricChecks[item.id] ?: false) }
                            ) {
                                Checkbox(
                                    checked = rubricChecks[item.id] ?: false,
                                    onCheckedChange = { rubricChecks[item.id] = it }
                                )
                                Text(
                                    text = bi(localMedium, item.titleEn, item.titleHi),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${item.maxMarks.toInt()}m",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showHint = !showHint },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hint_button")
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(bi(localMedium, "Hint", "संकेत"))
                        }
                        Button(
                            onClick = {
                                if (qType.isSubjective) {
                                    val maxM = rubric.sumOf { it.maxMarks }
                                    val got = rubric.filter { rubricChecks[it.id] == true }.sumOf { it.maxMarks }
                                    onRecordSubjective(question, got, maxM, isDailyChallenge) { xp, coins ->
                                        showSolution = true
                                        rewardBanner = if (xp > 0) "+$xp XP  •  +$coins Coins (Self-check ${got.toInt()}/${maxM.toInt()})"
                                        else "Self-check saved: ${got.toInt()}/${maxM.toInt()} marks"
                                    }
                                } else {
                                    onCheckAnswer(question, userInput, isDailyChallenge) { res, xp, coins ->
                                        checkResult = res
                                        if (res.isCorrect) {
                                            showSolution = true
                                            rewardBanner = if (xp > 0) "+$xp XP  •  +$coins Coins earned!" else "Revised correctly!"
                                        } else {
                                            rewardBanner = null
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("check_answer_button")
                        ) {
                            Text(
                                if (qType.isSubjective) bi(localMedium, "Save Self-Grade", "अंक सहेजें")
                                else bi(localMedium, "Check Answer", "उत्तर जाँचें")
                            )
                        }
                    }

                    AnimatedVisibility(visible = showHint) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Text(
                                text = "💡 ${bi(localMedium, question.hintEn, question.hintHi)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    checkResult?.let { res ->
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = if (res.isCorrect) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (res.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (res.isCorrect) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                                )
                                Column {
                                    Text(
                                        text = bi(localMedium, res.feedbackEn, res.feedbackHi),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val mHint = bi(localMedium, res.mistakeHintEn.orEmpty(), res.mistakeHintHi.orEmpty())
                                    if (mHint.isNotBlank()) {
                                        Text(mHint, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }

                    rewardBanner?.let { banner ->
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🎉 $banner",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // Toggle 7-Part Step-by-Step Solution
            item {
                OutlinedButton(
                    onClick = { showSolution = !showSolution },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("toggle_solution_button")
                ) {
                    Icon(
                        imageVector = if (showSolution) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (showSolution) bi(localMedium, "Hide 7-Part Step-by-Step Solution", "7-चरणीय हल छुपाएँ")
                        else bi(localMedium, "Show 7-Part Step-by-Step Solution", "7-चरणीय विस्तृत हल देखें")
                    )
                }
            }

            if (showSolution) {
                item {
                    TactileCard(
                        bevelColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = bi(localMedium, "Verified 7-Part Solution", "सत्यापित 7-चरणीय हल"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(10.dp))
                        SolutionBlock(bi(localMedium, "1. Given Information", "1. दिया गया है"), bi(localMedium, question.givenEn, question.givenHi))
                        SolutionBlock(bi(localMedium, "2. What Needs to Be Found", "2. ज्ञात करना है"), bi(localMedium, question.toFindEn, question.toFindHi))
                        Spacer(Modifier.height(6.dp))
                        FormulaBox(
                            formula = question.formulaText,
                            label = bi(localMedium, "3. Relevant Formula", "3. प्रयुक्त सूत्र")
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = bi(localMedium, "4 & 5. Step-by-Step Calculation & Explanation", "4 व 5. क्रमिक गणना और व्याख्या"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        steps.forEachIndexed { idx, step ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                            ) {
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = bi(localMedium, "6. Final Answer", "6. अंतिम उत्तर"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = bi(localMedium, question.finalAnswerEn, question.finalAnswerHi),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = MathMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        SolutionBlock(
                            bi(localMedium, "7. Verification of Answer", "7. उत्तर का सत्यापन"),
                            bi(localMedium, question.verificationEn, question.verificationHi)
                        )
                    }
                }
            }

            // Ask AI Mathematics Teacher Quick Chips
            item {
                TactileCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = bi(localMedium, "Ask AI Math Teacher about this question", "इस प्रश्न के बारे में AI शिक्षक से पूछें"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    val prompts = listOf(
                        bi(localMedium, "Explain this question", "यह प्रश्न समझाएँ"),
                        bi(localMedium, "Why is this formula used?", "यह सूत्र क्यों उपयोग हुआ?"),
                        bi(localMedium, "Explain step 2", "चरण 2 समझाएँ"),
                        bi(localMedium, "Solve this in Hindi", "हिंदी में हल करें"),
                        bi(localMedium, "Show another method", "दूसरी विधि दिखाएँ"),
                        bi(localMedium, "Give similar questions", "समान प्रश्न दें")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        prompts.forEach { p ->
                            AssistChip(
                                onClick = { onAskTutor(question, p) },
                                label = { Text(p, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SolutionBlock(title: String, body: String) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}
