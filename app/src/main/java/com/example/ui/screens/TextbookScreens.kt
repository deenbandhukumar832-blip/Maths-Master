package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChapterEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.TextbookEntity
import com.example.data.model.Medium
import com.example.data.model.QuestionType
import com.example.data.model.bi
import com.example.data.model.parsePipe
import com.example.ui.components.DifficultyPill
import com.example.ui.components.FormulaBox
import com.example.ui.components.SourceBadge
import com.example.ui.components.TactileCard

@Composable
fun TextbookScreen(
    profile: StudentProfileEntity,
    textbook: TextbookEntity?,
    chapters: List<ChapterEntity>,
    exercises: List<ExerciseEntity>,
    questions: List<QuestionEntity>,
    onOpenChapter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val medium = Medium.fromCode(profile.selectedMedium)
    var query by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf("ALL") }

    val topics = remember(chapters) {
        listOf("ALL") + chapters.map { it.topicTag }.distinct()
    }

    val filtered = remember(chapters, query, selectedTopic) {
        chapters.filter { ch ->
            val matchTopic = selectedTopic == "ALL" || ch.topicTag == selectedTopic
            val matchQuery = query.isBlank() ||
                ch.titleEn.contains(query, ignoreCase = true) ||
                ch.titleHi.contains(query, ignoreCase = true) ||
                ch.orderIndex.toString() == query.trim()
            matchTopic && matchQuery
        }
    }

    val exByCh = remember(exercises) { exercises.groupBy { it.chapterId } }
    val qByCh = remember(questions) { questions.groupBy { it.chapterId } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = textbook?.let { bi(medium, it.titleEn, it.titleHi) }
                    ?: bi(medium, "Class ${profile.selectedClass} Textbook", "कक्षा ${profile.selectedClass} पाठ्यपुस्तक"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${profile.selectedBoardId} • ${textbook?.publisher ?: "Syllabus"} • ${chapters.size} ${bi(medium, "Chapters in Textbook Order", "क्रमिक अध्याय")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(bi(medium, "Search chapters by name or number...", "अध्याय का नाम या संख्या खोजें...")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_search_input")
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                topics.forEach { topic ->
                    FilterChip(
                        selected = selectedTopic == topic,
                        onClick = { selectedTopic = topic },
                        label = { Text(if (topic == "ALL") bi(medium, "All", "सभी") else topic) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { ch ->
            val chExCount = exByCh[ch.id]?.count { !it.isSolvedExampleSet } ?: 0
            val chQs = qByCh[ch.id].orEmpty()
            val solved = chQs.count { it.isSolved && it.isCorrectLast }

            TactileCard(
                onClick = { onOpenChapter(ch.id) },
                bevelColor = if (ch.isCompleted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                modifier = Modifier.testTag("chapter_card_${ch.orderIndex}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (ch.isCompleted) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            )
                    ) {
                        Text(
                            text = "%02d".format(ch.orderIndex),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (ch.isCompleted) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bi(medium, ch.titleEn, ch.titleHi),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = bi(
                                medium,
                                "${ch.topicTag} • $chExCount exercises • $solved/${chQs.size} solved",
                                "${ch.topicTag} • $chExCount प्रश्नावली • $solved/${chQs.size} हल"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (ch.isCompleted) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Completed", tint = MaterialTheme.colorScheme.secondary)
                    } else {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterDetailScreen(
    chapter: ChapterEntity?,
    exercises: List<ExerciseEntity>,
    questions: List<QuestionEntity>,
    medium: Medium,
    onBack: () -> Unit,
    onToggleChapterComplete: (ChapterEntity) -> Unit,
    onToggleExerciseComplete: (ExerciseEntity) -> Unit,
    onOpenQuestion: (String) -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit,
    onStartChapterTest: (ChapterEntity) -> Unit,
    onStartExercisePractice: (ExerciseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    if (chapter == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(bi(medium, "Loading chapter...", "अध्याय लोड हो रहा है..."))
        }
        return
    }

    val sections = listOf(
        bi(medium, "1-3. Theory", "1-3. परिचय व सूत्र"),
        bi(medium, "4. Examples", "4. उदाहरण"),
        bi(medium, "5. Exercises", "5. प्रश्नावली"),
        bi(medium, "6. Easy", "6. सरल"),
        bi(medium, "7. Medium", "7. मध्यम"),
        bi(medium, "8. Hard", "8. कठिन"),
        bi(medium, "9. Board", "9. बोर्ड स्तर"),
        bi(medium, "10. Test", "10. परीक्षा")
    )
    var selectedSection by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = bi(medium, "Chapter ${chapter.orderIndex}", "अध्याय ${chapter.orderIndex}"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = bi(medium, chapter.titleEn, chapter.titleHi),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chapter_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(
                    onClick = { onToggleChapterComplete(chapter) },
                    modifier = Modifier.testTag("chapter_complete_toggle")
                ) {
                    Icon(
                        imageVector = if (chapter.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "Mark chapter completed",
                        tint = if (chapter.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        // 10-Section Horizontal Pill Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedSection == idx,
                    onClick = { selectedSection = idx },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedSection) {
                0 -> { // 1. Intro, 2. Definitions, 3. Formulas
                    item {
                        TactileCard {
                            Text(bi(medium, "1. Chapter Introduction", "1. अध्याय परिचय"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(6.dp))
                            Text(bi(medium, chapter.introEn, chapter.introHi), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    val defs = parsePipe(bi(medium, chapter.definitionsPipeEn, chapter.definitionsPipeHi))
                    if (defs.isNotEmpty()) {
                        item {
                            TactileCard {
                                Text(bi(medium, "2. Important Definitions", "2. महत्वपूर्ण परिभाषाएँ"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(8.dp))
                                defs.forEach { d ->
                                    Text("• $d", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
                                }
                            }
                        }
                    }
                    val formulas = parsePipe(chapter.formulasPipe)
                    if (formulas.isNotEmpty()) {
                        item {
                            TactileCard {
                                Text(bi(medium, "3. Mathematical Formulas", "3. गणितीय सूत्र"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    formulas.forEach { f -> FormulaBox(formula = f) }
                                }
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = { selectedSection = 2 },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(bi(medium, "View Textbook Exercises →", "प्रश्नावली देखें →"))
                        }
                    }
                }

                1 -> { // 4. Solved Examples
                    val examples = questions.filter { it.isSolvedExample }
                    if (examples.isEmpty()) {
                        item { EmptyChapterHint(bi(medium, "No solved examples in this chapter yet. Check Exercises or add via Admin.", "इस अध्याय में अभी कोई उदाहरण नहीं है। प्रश्नावली देखें।")) }
                    } else {
                        items(examples, key = { it.id }) { q ->
                            QuestionRowCard(q, medium, { onOpenQuestion(q.id) }, { onToggleBookmark(q) })
                        }
                    }
                }

                2 -> { // 5. Textbook Exercises
                    items(exercises, key = { it.id }) { ex ->
                        val exQs = questions.filter { it.exerciseId == ex.id }
                        TactileCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Checkbox(
                                        checked = ex.isCompleted,
                                        onCheckedChange = { onToggleExerciseComplete(ex) }
                                    )
                                    Column {
                                        Text(
                                            text = "${ex.code} — ${bi(medium, ex.titleEn, ex.titleHi)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = bi(medium, "${exQs.size} available problems", "${exQs.size} उपलब्ध प्रश्न"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (exQs.isNotEmpty()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = CircleShape,
                                        modifier = Modifier.clickable { onStartExercisePractice(ex) }
                                    ) {
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = "Practice exercise",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }
                            if (exQs.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                exQs.forEach { q ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                            .clickable { onOpenQuestion(q.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (q.isSolved && q.isCorrectLast) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (q.isSolved && q.isCorrectLast) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = bi(medium, q.promptEn, q.promptHi),
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            DifficultyPill(q.difficulty, medium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> { // 6. Easy (L1-2)
                    val list = questions.filter { it.difficulty <= 2 }
                    if (list.isEmpty()) item { EmptyChapterHint(bi(medium, "No Level 1–2 questions yet in this chapter.", "इस अध्याय में अभी सरल प्रश्न नहीं हैं।")) }
                    else items(list, key = { it.id }) { q -> QuestionRowCard(q, medium, { onOpenQuestion(q.id) }, { onToggleBookmark(q) }) }
                }

                4 -> { // 7. Medium (L3)
                    val list = questions.filter { it.difficulty == 3 }
                    if (list.isEmpty()) item { EmptyChapterHint(bi(medium, "No Level 3 medium questions yet in this chapter.", "इस अध्याय में अभी मध्यम प्रश्न नहीं हैं।")) }
                    else items(list, key = { it.id }) { q -> QuestionRowCard(q, medium, { onOpenQuestion(q.id) }, { onToggleBookmark(q) }) }
                }

                5 -> { // 8. Hard (L4)
                    val list = questions.filter { it.difficulty == 4 }
                    if (list.isEmpty()) item { EmptyChapterHint(bi(medium, "No Level 4 hard questions yet in this chapter.", "इस अध्याय में अभी कठिन प्रश्न नहीं हैं।")) }
                    else items(list, key = { it.id }) { q -> QuestionRowCard(q, medium, { onOpenQuestion(q.id) }, { onToggleBookmark(q) }) }
                }

                6 -> { // 9. Board-level (L5)
                    val list = questions.filter { it.difficulty == 5 }
                    if (list.isEmpty()) item { EmptyChapterHint(bi(medium, "No Level 5 board-level questions yet in this chapter.", "इस अध्याय में अभी बोर्ड-स्तरीय प्रश्न नहीं हैं।")) }
                    else items(list, key = { it.id }) { q -> QuestionRowCard(q, medium, { onOpenQuestion(q.id) }, { onToggleBookmark(q) }) }
                }

                7 -> { // 10. Chapter Test
                    item {
                        TactileCard(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            bevelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = bi(medium, "10. Chapter Test", "10. अध्याय परीक्षा"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = bi(
                                    medium,
                                    "Test your mastery of ${chapter.titleEn} with ${questions.size} timed questions and automatic evaluation.",
                                    "${chapter.titleHi} के ${questions.size} प्रश्नों के साथ समयबद्ध परीक्षा दें और तुरंत परिणाम पाएँ।"
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { onStartChapterTest(chapter) },
                                enabled = questions.isNotEmpty(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("start_chapter_test_btn")
                            ) {
                                Text(bi(medium, "Start Timed Chapter Test", "अध्याय परीक्षा शुरू करें"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuestionRowCard(
    question: QuestionEntity,
    medium: Medium,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val qType = QuestionType.fromName(question.questionType)
    TactileCard(
        onClick = onClick,
        bevelColor = if (question.isSolved && question.isCorrectLast) MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                DifficultyPill(question.difficulty, medium)
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(50)) {
                    Text(
                        text = bi(medium, qType.labelEn, qType.labelHi),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            IconButton(onClick = onToggleBookmark, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (question.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (question.isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = bi(medium, question.promptEn, question.promptHi),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SourceBadge(question.isVerifiedTextbook, question.isAdminAdded, question.sourceRef, medium)
            if (question.isSolved && question.isCorrectLast) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(bi(medium, "Solved", "हल"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HardQuestionsScreen(
    classNumber: Int,
    boardId: String,
    questions: List<QuestionEntity>,
    medium: Medium,
    onBack: () -> Unit,
    onOpenQuestion: (String) -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    var levelFilter by remember { mutableIntStateOf(0) } // 0=all 4&5, 4=hard, 5=board
    val shown = remember(questions, levelFilter) {
        when (levelFilter) {
            4 -> questions.filter { it.difficulty == 4 }
            5 -> questions.filter { it.difficulty == 5 }
            else -> questions
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Whatshot, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text(bi(medium, "Hard & Board Qs • Class $classNumber ($boardId)", "कठिन प्रश्न • कक्षा $classNumber"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            }
        )
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = levelFilter == 0, onClick = { levelFilter = 0 }, label = { Text(bi(medium, "All (${questions.size})", "सभी (${questions.size})")) })
            FilterChip(selected = levelFilter == 4, onClick = { levelFilter = 4 }, label = { Text(bi(medium, "Level 4 Hard", "स्तर 4 कठिन")) })
            FilterChip(selected = levelFilter == 5, onClick = { levelFilter = 5 }, label = { Text(bi(medium, "Level 5 Board", "स्तर 5 बोर्ड")) })
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (shown.isEmpty()) {
                item { EmptyChapterHint(bi(medium, "No Level 4–5 hard questions found for this filter. You can add more in Admin CMS.", "इस फ़िल्टर में कोई कठिन प्रश्न नहीं मिला।")) }
            } else {
                items(shown, key = { it.id }) { q ->
                    QuestionRowCard(q, medium, { onOpenQuestion(q.id) }, { onToggleBookmark(q) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedQuestionsScreen(
    questions: List<QuestionEntity>,
    medium: Medium,
    onBack: () -> Unit,
    onOpenQuestion: (String) -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(bi(medium, "Saved Questions", "सहेजे गए प्रश्न"), fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            }
        )
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (questions.isEmpty()) {
                item { EmptyChapterHint(bi(medium, "No bookmarked questions yet. Tap the bookmark icon on any question to save it for revision.", "अभी कोई प्रश्न सहेजा नहीं गया है। किसी भी प्रश्न पर बुकमार्क दबाएँ।")) }
            } else {
                items(questions, key = { it.id }) { q ->
                    QuestionRowCard(q, medium, { onOpenQuestion(q.id) }, { onToggleBookmark(q) })
                }
            }
        }
    }
}

@Composable
private fun EmptyChapterHint(text: String) {
    TactileCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
