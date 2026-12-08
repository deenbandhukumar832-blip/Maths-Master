package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChapterEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.TestResultEntity
import com.example.data.model.Medium
import com.example.data.model.QuestionType
import com.example.data.model.TestType
import com.example.data.model.bi
import com.example.data.model.parsePipe
import com.example.ui.ActiveTestSession
import com.example.ui.CompletedTestSummary
import com.example.ui.components.AccuracyRingChart
import com.example.ui.components.DifficultyPill
import com.example.ui.components.TactileCard
import com.example.ui.theme.MathMonoFontFamily
import kotlin.math.roundToInt

@Composable
fun TestCenterScreen(
    profile: StudentProfileEntity,
    chapters: List<ChapterEntity>,
    history: List<TestResultEntity>,
    onStartTest: (
        type: TestType,
        chapterId: String?,
        minutes: Int,
        count: Int,
        marksPerQ: Double,
        negative: Double,
        mixedClass: Boolean,
        hardOnly: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val medium = Medium.fromCode(profile.selectedMedium)
    var selectedType by remember { mutableStateOf(TestType.BOARD_MOCK) }
    var selectedChapterId by remember { mutableStateOf<String?>(null) }
    var minutes by remember { mutableFloatStateOf(20f) }
    var count by remember { mutableFloatStateOf(10f) }
    var negativeMark by remember { mutableDoubleStateOf(0.0) }
    var allowMixedClasses by remember { mutableStateOf(false) } // strictly OFF by default!
    var hardOnly by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = bi(medium, "Practice & Exam Center", "अभ्यास एवं परीक्षा केंद्र"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = bi(
                    medium,
                    "Class ${profile.selectedClass} • ${profile.selectedBoardId} • Timed & auto-graded",
                    "कक्षा ${profile.selectedClass} • ${profile.selectedBoardId} • समयबद्ध परीक्षा"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Exam Type Selector
        item {
            TactileCard(bevelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)) {
                Text(bi(medium, "1. Choose Examination Format", "1. परीक्षा का प्रकार चुनें"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TestType.entries.forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = {
                                selectedType = t
                                minutes = t.defaultMinutes.toFloat().coerceIn(5f, 90f)
                                count = t.defaultCount.toFloat().coerceIn(3f, 20f)
                            },
                            label = { Text(bi(medium, t.labelEn, t.labelHi)) }
                        )
                    }
                }

                if (selectedType == TestType.CHAPTER || selectedType == TestType.EXERCISE) {
                    Spacer(Modifier.height(10.dp))
                    Text(bi(medium, "Pick Chapter", "अध्याय चुनें"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedChapterId == null,
                            onClick = { selectedChapterId = null },
                            label = { Text(bi(medium, "All Chapters", "सभी अध्याय")) }
                        )
                        chapters.forEach { ch ->
                            FilterChip(
                                selected = selectedChapterId == ch.id,
                                onClick = { selectedChapterId = ch.id },
                                label = { Text("Ch ${ch.orderIndex}: ${bi(medium, ch.titleEn, ch.titleHi).take(18)}") }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = bi(medium, "Time Limit: ${minutes.roundToInt()} min", "समय सीमा: ${minutes.roundToInt()} मिनट"),
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(value = minutes, onValueChange = { minutes = it }, valueRange = 5f..90f)

                Text(
                    text = bi(medium, "Max Questions: ${count.roundToInt()}  (${selectedType.marksPerQuestion} marks each)", "अधिकतम प्रश्न: ${count.roundToInt()} (${selectedType.marksPerQuestion} अंक/प्रश्न)"),
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(value = count, onValueChange = { count = it }, valueRange = 3f..20f)

                Spacer(Modifier.height(8.dp))
                Text(bi(medium, "Negative Marking (per wrong answer)", "नकारात्मक अंकन"), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.0 to "Off", 0.25 to "-0.25", 0.5 to "-0.5", 1.0 to "-1.0").forEach { (v, lbl) ->
                        FilterChip(
                            selected = negativeMark == v,
                            onClick = { negativeMark = v },
                            label = { Text(lbl) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(medium, "Hard & Board Level Only (L4–L5)", "केवल कठिन व बोर्ड प्रश्न (L4–L5)"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                    Switch(checked = hardOnly, onCheckedChange = { hardOnly = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(medium, "Mixed Class Practice (Opt-in)", "मिश्रित कक्षा अभ्यास (वैकल्पिक)"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            bi(medium, "Off by default to keep Class ${profile.selectedClass} strictly isolated.", "डिफ़ॉल्ट रूप से बंद ताकि कक्षा ${profile.selectedClass} अलग रहे।"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = allowMixedClasses, onCheckedChange = { allowMixedClasses = it })
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        onStartTest(
                            selectedType,
                            if (selectedType == TestType.CHAPTER || selectedType == TestType.EXERCISE) selectedChapterId else null,
                            minutes.roundToInt(),
                            count.roundToInt(),
                            selectedType.marksPerQuestion,
                            negativeMark,
                            allowMixedClasses,
                            hardOnly
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("launch_test_button")
                ) {
                    Text(bi(medium, "Start ${selectedType.labelEn}", "${selectedType.labelHi} शुरू करें"), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Past Test History
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(bi(medium, "Recent Exam Results", "पिछले परीक्षा परिणाम"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        if (history.isEmpty()) {
            item {
                TactileCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) {
                    Text(
                        text = bi(medium, "No tests completed yet. Launch your first Chapter or Board Mock Test above!", "अभी कोई परीक्षा पूरी नहीं हुई है। ऊपर से पहली परीक्षा शुरू करें!"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(history, key = { it.id }) { res ->
                val pct = if (res.maxMarks > 0) ((res.scoredMarks / res.maxMarks) * 100).roundToInt() else 0
                TactileCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(medium, res.titleEn, res.titleHi), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "✓ ${res.correctCount}  ✗ ${res.wrongCount}  •  ${res.durationSeconds}s" +
                                    if (res.negativeMarking > 0) "  •  -${res.negativeMarking} neg" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (pct >= 60) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${"%.1f".format(res.scoredMarks)}/${res.maxMarks.toInt()} ($pct%)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveTestScreen(
    session: ActiveTestSession?,
    medium: Medium,
    onSelectIndex: (Int) -> Unit,
    onAnswerChange: (String, String) -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit
) {
    var confirmExit by remember { mutableStateOf(false) }
    var confirmSubmit by remember { mutableStateOf(false) }
    BackHandler { confirmExit = true }

    if (session == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No active test") }
        return
    }

    val q = session.questions[session.currentIndex]
    val qType = QuestionType.fromName(q.questionType)
    val optionsEn = parsePipe(q.optionsPipeEn)
    val optionsHi = parsePipe(q.optionsPipeHi).ifEmpty { optionsEn }
    val displayOpts = if (medium == Medium.HINDI) optionsHi else optionsEn
    val currentAns = session.answers[q.id].orEmpty()

    val min = session.remainingSeconds / 60
    val sec = session.remainingSeconds % 60

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = "${session.currentIndex + 1} / ${session.questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = { confirmExit = true }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit test")
                }
            },
            actions = {
                Surface(
                    color = if (session.remainingSeconds < 60) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("%02d:%02d".format(min, sec), fontFamily = MathMonoFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = { confirmSubmit = true }, modifier = Modifier.testTag("submit_test_top_btn")) {
                    Text(bi(medium, "Submit", "जमा करें"), fontWeight = FontWeight.Bold)
                }
            }
        )

        // Palette bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            session.questions.forEachIndexed { idx, item ->
                val answered = !session.answers[item.id].isNullOrBlank()
                val active = idx == session.currentIndex
                Surface(
                    shape = CircleShape,
                    color = when {
                        active -> MaterialTheme.colorScheme.primary
                        answered -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { onSelectIndex(idx) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TactileCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        DifficultyPill(q.difficulty, medium)
                        Text(
                            text = "+${session.marksPerQuestion}" + if (session.negativeMarking > 0) " / -${session.negativeMarking}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(bi(medium, q.promptEn, q.promptHi), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(14.dp))

                    if ((qType == QuestionType.MCQ || qType == QuestionType.TRUE_FALSE) && displayOpts.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            displayOpts.forEachIndexed { idx, opt ->
                                val canonical = optionsEn.getOrElse(idx) { opt }
                                val selected = currentAns == canonical
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onAnswerChange(q.id, canonical) }
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                                        RadioButton(selected = selected, onClick = { onAnswerChange(q.id, canonical) })
                                        Text(opt, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = currentAns,
                            onValueChange = { onAnswerChange(q.id, it) },
                            label = { Text(bi(medium, "Your Answer", "आपका उत्तर")) },
                            minLines = if (qType.isSubjective) 3 else 1,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { onSelectIndex(session.currentIndex - 1) },
                enabled = session.currentIndex > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text(bi(medium, "Previous", "पिछला"))
            }
            Button(
                onClick = {
                    if (session.currentIndex < session.questions.lastIndex) onSelectIndex(session.currentIndex + 1)
                    else confirmSubmit = true
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    if (session.currentIndex < session.questions.lastIndex) bi(medium, "Next", "अगला")
                    else bi(medium, "Finish & Grade", "जमा करें")
                )
            }
        }
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text(bi(medium, "Leave Test?", "परीक्षा छोड़ें?")) },
            text = { Text(bi(medium, "Your current timer and unsaved answers will be discarded.", "वर्तमान टाइमर और उत्तर हटा दिए जाएँगे।")) },
            confirmButton = { TextButton(onClick = { confirmExit = false; onExit() }) { Text(bi(medium, "Leave", "छोड़ें")) } },
            dismissButton = { TextButton(onClick = { confirmExit = false }) { Text(bi(medium, "Continue", "जारी रखें")) } }
        )
    }

    if (confirmSubmit) {
        val answered = session.answers.count { it.value.isNotBlank() }
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            title = { Text(bi(medium, "Submit Examination?", "परीक्षा जमा करें?")) },
            text = { Text(bi(medium, "Answered $answered of ${session.questions.size} questions.", "${session.questions.size} में से $answered प्रश्नों के उत्तर दिए गए हैं।")) },
            confirmButton = { Button(onClick = { confirmSubmit = false; onSubmit() }) { Text(bi(medium, "Submit", "जमा करें")) } },
            dismissButton = { TextButton(onClick = { confirmSubmit = false }) { Text(bi(medium, "Review", "समीक्षा")) } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestSummaryScreen(
    summary: CompletedTestSummary?,
    medium: Medium,
    onOpenQuestion: (String) -> Unit,
    onDone: () -> Unit
) {
    BackHandler(onBack = onDone)
    if (summary == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No result") }
        return
    }
    val res = summary.result
    val pct = if (res.maxMarks > 0) (res.scoredMarks / res.maxMarks).toFloat() else 0f

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(bi(medium, "Exam Result & Review", "परीक्षा परिणाम"), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Done") }
            }
        )
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                TactileCard(bevelColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AccuracyRingChart(
                            progress = pct,
                            centerLabel = "${(pct * 100).roundToInt()}%",
                            subtitle = bi(medium, "Score", "अंक")
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(bi(medium, res.titleEn, res.titleHi), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${"%.1f".format(res.scoredMarks)} / ${res.maxMarks.toInt()} ${bi(medium, "marks", "अंक")}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Text("✓ ${res.correctCount}  •  ✗ ${res.wrongCount}  •  — ${res.skippedCount}", style = MaterialTheme.typography.bodySmall)
                            Text("${bi(medium, "Time", "समय")}: ${res.durationSeconds / 60}m ${res.durationSeconds % 60}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            items(summary.questions, key = { it.id }) { q ->
                val userAns = summary.answers[q.id].orEmpty()
                val ok = summary.correctness[q.id] == true
                TactileCard(onClick = { onOpenQuestion(q.id) }, contentPadding = 14.dp) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = if (ok) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(medium, q.promptEn, q.promptHi), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${bi(medium, "Your answer", "आपका उत्तर")}: ${userAns.ifBlank { "Skipped" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ok) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "${bi(medium, "Correct", "सही उत्तर")}: ${bi(medium, q.finalAnswerEn, q.finalAnswerHi)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = bi(medium, "Tap to view full 7-part solution →", "पूरा 7-चरणीय हल देखने के लिए टैप करें →"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
