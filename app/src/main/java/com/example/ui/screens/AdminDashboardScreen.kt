package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AcademicSessionEntity
import com.example.data.local.BoardEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.TextbookEntity
import com.example.data.model.Medium
import com.example.data.model.QuestionType
import com.example.data.model.bi
import com.example.ui.components.DifficultyPill
import com.example.ui.components.TactileCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    profile: StudentProfileEntity,
    boards: List<BoardEntity>,
    sessions: List<AcademicSessionEntity>,
    currentBooks: List<TextbookEntity>,
    currentChapters: List<ChapterEntity>,
    currentExercises: List<ExerciseEntity>,
    adminQuestions: List<QuestionEntity>,
    onBack: () -> Unit,
    onAddSession: (String) -> Unit,
    onAddTextbook: (boardId: String, cls: Int, titleEn: String, titleHi: String, publisher: String, session: String, pdfRef: String) -> Unit,
    onAddChapter: (boardId: String, cls: Int, bookId: String, order: Int, titleEn: String, titleHi: String, topic: String, introEn: String, formulas: String) -> Unit,
    onAddExercise: (chapterId: String, code: String, titleEn: String, titleHi: String) -> Unit,
    onAddQuestion: (
        boardId: String, cls: Int, bookId: String, chId: String, exId: String,
        sourceRef: String, type: String, diff: Int, promptEn: String, promptHi: String,
        optionsPipe: String, answer: String, formula: String, stepsPipe: String,
        verification: String, isVerifiedTextbook: Boolean
    ) -> Unit,
    onToggleVerified: (QuestionEntity) -> Unit,
    onDeleteQuestion: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val medium = Medium.fromCode(profile.selectedMedium)
    var tab by remember { mutableIntStateOf(0) } // 0=Question, 1=Book/PDF, 2=Chapter/Ex, 3=Sessions, 4=Manage

    val activeBookId = profile.selectedBookId
    var selectedChId by remember(currentChapters) { mutableStateOf(currentChapters.firstOrNull()?.id.orEmpty()) }
    val exercisesForCh = remember(currentExercises, selectedChId) { currentExercises.filter { it.chapterId == selectedChId } }
    var selectedExId by remember(exercisesForCh) { mutableStateOf(exercisesForCh.firstOrNull()?.id.orEmpty()) }

    // Zero-permission PDF reference picker
    var attachedPdfName by remember { mutableStateOf("") }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            attachedPdfName = uri.lastPathSegment?.substringAfterLast('/') ?: "textbook.pdf"
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(bi(medium, "Admin Content Manager", "एडमिन सामग्री प्रबंधन"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${profile.selectedBoardId} → Class ${profile.selectedClass} → ${currentBooks.firstOrNull { it.id == activeBookId }?.titleEn ?: activeBookId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                bi(medium, "+ Question", "+ प्रश्न"),
                bi(medium, "+ Textbook/PDF", "+ पुस्तक/PDF"),
                bi(medium, "+ Chapter/Ex", "+ अध्याय/प्र."),
                bi(medium, "Sessions", "सत्र"),
                bi(medium, "Verify (${adminQuestions.size})", "सत्यापन (${adminQuestions.size})")
            ).forEachIndexed { i, lbl ->
                FilterChip(selected = tab == i, onClick = { tab = i }, label = { Text(lbl) })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tab) {
                0 -> { // Add Question with full Board -> Class -> Book -> Chapter -> Exercise linkage
                    item {
                        var promptEn by remember { mutableStateOf("") }
                        var promptHi by remember { mutableStateOf("") }
                        var qType by remember { mutableStateOf(QuestionType.NUMERICAL) }
                        var difficulty by remember { mutableIntStateOf(3) }
                        var optionsPipe by remember { mutableStateOf("") }
                        var answer by remember { mutableStateOf("") }
                        var formula by remember { mutableStateOf("") }
                        var steps by remember { mutableStateOf("") }
                        var sourceRef by remember { mutableStateOf("") }
                        var verification by remember { mutableStateOf("") }
                        var isVerifiedTextbook by remember { mutableStateOf(false) }

                        TactileCard {
                            Text(bi(medium, "Link: Board → Class → Book → Chapter → Exercise", "लिंक: बोर्ड → कक्षा → पुस्तक → अध्याय → प्रश्नावली"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                currentChapters.forEach { ch ->
                                    FilterChip(
                                        selected = selectedChId == ch.id,
                                        onClick = { selectedChId = ch.id },
                                        label = { Text("Ch ${ch.orderIndex}: ${ch.titleEn.take(14)}") }
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                exercisesForCh.forEach { ex ->
                                    FilterChip(
                                        selected = selectedExId == ex.id,
                                        onClick = { selectedExId = ex.id },
                                        label = { Text(ex.code) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                QuestionType.entries.forEach { t ->
                                    FilterChip(selected = qType == t, onClick = { qType = t }, label = { Text(t.labelEn) })
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..5).forEach { lvl ->
                                    FilterChip(selected = difficulty == lvl, onClick = { difficulty = lvl }, label = { Text("L$lvl") })
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = promptEn, onValueChange = { promptEn = it }, label = { Text("Question Prompt (English)*") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = promptHi, onValueChange = { promptHi = it }, label = { Text("Question Prompt (Hindi - optional)") }, modifier = Modifier.fillMaxWidth())
                            if (qType == QuestionType.MCQ) {
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = optionsPipe, onValueChange = { optionsPipe = it }, label = { Text("MCQ Options separated by ||") }, modifier = Modifier.fillMaxWidth())
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("Correct Answer*") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = formula, onValueChange = { formula = it }, label = { Text("Relevant Formula") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = steps, onValueChange = { steps = it }, label = { Text("Steps (separate with ||)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = verification, onValueChange = { verification = it }, label = { Text("Answer Verification") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = sourceRef, onValueChange = { sourceRef = it }, label = { Text("Source Reference (e.g. BTBC Ex 4.2 Q1)") }, modifier = Modifier.fillMaxWidth())
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isVerifiedTextbook, onCheckedChange = { isVerifiedTextbook = it })
                                Text("Verified authorized textbook source", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    onAddQuestion(
                                        profile.selectedBoardId, profile.selectedClass, activeBookId, selectedChId,
                                        selectedExId.ifEmpty { "${selectedChId}_examples" },
                                        sourceRef, qType.name, difficulty, promptEn, promptHi,
                                        optionsPipe, answer, formula, steps, verification, isVerifiedTextbook
                                    )
                                    promptEn = ""; promptHi = ""; answer = ""; steps = ""
                                },
                                enabled = promptEn.isNotBlank() && answer.isNotBlank() && selectedChId.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("admin_save_question_btn")
                            ) {
                                Text("Save Question (with duplicate check)")
                            }
                        }
                    }
                }

                1 -> { // Add Textbook / attach PDF reference
                    item {
                        var titleEn by remember { mutableStateOf("") }
                        var titleHi by remember { mutableStateOf("") }
                        var publisher by remember { mutableStateOf("BTBC / NCERT") }

                        TactileCard {
                            Text("Add New Textbook (${profile.selectedBoardId} • Class ${profile.selectedClass})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Book Title (English)*") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Book Title (Hindi)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = publisher, onValueChange = { publisher = it }, label = { Text("Publisher") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null)
                                Text(if (attachedPdfName.isBlank()) "  Attach Textbook PDF Reference" else "  Attached: $attachedPdfName")
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onAddTextbook(profile.selectedBoardId, profile.selectedClass, titleEn, titleHi, publisher, profile.selectedSession, attachedPdfName)
                                    titleEn = ""; titleHi = ""; attachedPdfName = ""
                                },
                                enabled = titleEn.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Add Textbook")
                            }
                        }
                    }
                }

                2 -> { // Add Chapter & Exercise
                    item {
                        var chTitleEn by remember { mutableStateOf("") }
                        var chTitleHi by remember { mutableStateOf("") }
                        var topic by remember { mutableStateOf("Algebra") }
                        var intro by remember { mutableStateOf("") }
                        var formulas by remember { mutableStateOf("") }
                        TactileCard {
                            Text("Add Chapter to Active Book", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = chTitleEn, onValueChange = { chTitleEn = it }, label = { Text("Chapter Title (English)*") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = chTitleHi, onValueChange = { chTitleHi = it }, label = { Text("Chapter Title (Hindi)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic Tag (Algebra, Geometry...)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = intro, onValueChange = { intro = it }, label = { Text("Chapter Introduction") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = formulas, onValueChange = { formulas = it }, label = { Text("Key Formulas (separate with ||)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onAddChapter(profile.selectedBoardId, profile.selectedClass, activeBookId, currentChapters.size + 1, chTitleEn, chTitleHi, topic, intro, formulas)
                                    chTitleEn = ""; chTitleHi = ""; intro = ""; formulas = ""
                                },
                                enabled = chTitleEn.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Save Chapter #${currentChapters.size + 1}")
                            }
                        }
                    }
                    item {
                        var exCode by remember { mutableStateOf("") }
                        var exTitle by remember { mutableStateOf("") }
                        TactileCard {
                            Text("Add Exercise to Selected Chapter", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                currentChapters.forEach { ch ->
                                    FilterChip(selected = selectedChId == ch.id, onClick = { selectedChId = ch.id }, label = { Text("Ch ${ch.orderIndex}") })
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = exCode, onValueChange = { exCode = it }, label = { Text("Exercise Code (e.g. Ex 1.5)*") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = exTitle, onValueChange = { exTitle = it }, label = { Text("Exercise Title") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    onAddExercise(selectedChId, exCode, exTitle, exTitle)
                                    exCode = ""; exTitle = ""
                                },
                                enabled = exCode.isNotBlank() && selectedChId.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Add Exercise")
                            }
                        }
                    }
                }

                3 -> { // Manage Academic Sessions
                    item {
                        var label by remember { mutableStateOf("") }
                        TactileCard {
                            Text("Manage Academic Sessions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("New Session (e.g. 2027-28)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { onAddSession(label); label = "" },
                                enabled = label.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Add Session")
                            }
                            Spacer(Modifier.height(10.dp))
                            sessions.forEach { s ->
                                Text("• ${s.label}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                4 -> { // Verify / Delete custom questions
                    if (adminQuestions.isEmpty()) {
                        item {
                            TactileCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) {
                                Text("No custom admin questions added yet. Add one from the '+ Question' tab.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        items(adminQuestions, key = { it.id }) { q ->
                            TactileCard(contentPadding = 12.dp) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    DifficultyPill(q.difficulty, medium)
                                    Row {
                                        IconButton(onClick = { onToggleVerified(q) }) {
                                            Icon(
                                                Icons.Rounded.Verified,
                                                contentDescription = "Toggle solution verified",
                                                tint = if (q.isSolutionVerified) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDeleteQuestion(q.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Text(q.promptEn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Ans: ${q.correctAnswer} • ${q.boardId} Class ${q.classNumber} • ${q.sourceRef}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
