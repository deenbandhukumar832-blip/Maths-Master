package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AcademicSessionEntity
import com.example.data.local.BoardEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.TextbookEntity
import com.example.data.model.Medium
import com.example.data.model.bi
import com.example.ui.AppRoute
import com.example.ui.MainTab
import com.example.ui.components.DifficultyPill
import com.example.ui.components.TactileCard
import com.example.ui.theme.AmberGoldBright
import com.example.ui.theme.DeepCobalt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    profile: StudentProfileEntity,
    boards: List<BoardEntity>,
    sessions: List<AcademicSessionEntity>,
    textbooks: List<TextbookEntity>,
    chapters: List<ChapterEntity>,
    bookQuestions: List<QuestionEntity>,
    dailyQuestion: QuestionEntity?,
    onSelectClass: (Int) -> Unit,
    onSelectBoard: (String) -> Unit,
    onSelectTextbook: (String) -> Unit,
    onSelectSession: (String) -> Unit,
    onSelectMedium: (Medium) -> Unit,
    onNavigateTab: (MainTab) -> Unit,
    onNavigateRoute: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val medium = Medium.fromCode(profile.selectedMedium)
    var showClassSheet by remember { mutableStateOf(false) }
    var showBoardSheet by remember { mutableStateOf(false) }
    var showBookSheet by remember { mutableStateOf(false) }

    val selectedBoard = boards.firstOrNull { it.id == profile.selectedBoardId }
    val selectedBook = textbooks.firstOrNull { it.id == profile.selectedBookId } ?: textbooks.firstOrNull()
    val completedChapters = chapters.count { it.isCompleted }
    val solvedCount = bookQuestions.count { it.isSolved && it.isCorrectLast }
    val todayEpoch = System.currentTimeMillis() / 86_400_000L
    val dailyDone = profile.dailyChallengeCompletedDay == todayEpoch

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Gamification & Language Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatChip(Icons.Rounded.LocalFireDepartment, "${profile.streakDays}d", Color(0xFFEA580C))
                    StatChip(Icons.Rounded.Star, "${profile.xp} XP", MaterialTheme.colorScheme.primary)
                    StatChip(Icons.Rounded.MonetizationOn, "${profile.coins}", MaterialTheme.colorScheme.tertiary)
                }

                // Instant Hindi / English toggle
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .testTag("language_toggle_button")
                        .clickable {
                            onSelectMedium(if (medium == Medium.ENGLISH) Medium.HINDI else Medium.ENGLISH)
                        }
                ) {
                    Text(
                        text = if (medium == Medium.ENGLISH) "EN | हिंदी" else "हिंदी | EN",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Premium 3D Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(DeepCobalt)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_math_1796730053600),
                    contentDescription = "Maths Master 3D hero banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    DeepCobalt.copy(alpha = 0.94f),
                                    DeepCobalt.copy(alpha = 0.72f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = AmberGoldBright.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AmberGoldBright.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = bi(
                                medium,
                                "LEVEL ${profile.level} SCHOLAR • ${profile.selectedSession}",
                                "स्तर ${profile.level} विद्यार्थी • ${profile.selectedSession}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "MATHS MASTER",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = bi(
                                medium,
                                "Learn Mathematics, Solve Everything.",
                                "गणित सीखें, सब कुछ हल करें।"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }

                    Button(
                        onClick = { onNavigateTab(MainTab.BOOK) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberGoldBright,
                            contentColor = DeepCobalt
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hero_open_textbook_btn")
                    ) {
                        Text(
                            text = bi(
                                medium,
                                "Open Class ${profile.selectedClass} Book",
                                "कक्षा ${profile.selectedClass} पुस्तक खोलें"
                            ),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Academic Setup Selector Card (Class 1–12 | Board | Session | Textbook)
        item {
            TactileCard(
                bevelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bi(medium, "Your Active Syllabus", "आपका सक्रिय पाठ्यक्रम"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bi(medium, "Strict class isolation", "अलग कक्षा प्रश्न बैंक"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SelectorPill(
                        label = bi(medium, "Class", "कक्षा"),
                        value = bi(medium, "Class ${profile.selectedClass}", "कक्षा ${profile.selectedClass}"),
                        onClick = { showClassSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_class_button")
                    )
                    SelectorPill(
                        label = bi(medium, "Board", "बोर्ड"),
                        value = selectedBoard?.shortCode ?: profile.selectedBoardId,
                        onClick = { showBoardSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_board_button")
                    )
                }
                Spacer(Modifier.height(10.dp))
                SelectorPill(
                    label = bi(medium, "Textbook • Session ${profile.selectedSession}", "पाठ्यपुस्तक • सत्र ${profile.selectedSession}"),
                    value = selectedBook?.let { bi(medium, it.titleEn, it.titleHi) }
                        ?: bi(medium, "Select Textbook", "पुस्तक चुनें"),
                    onClick = { showBookSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("select_textbook_button")
                )

                if (chapters.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    val frac = if (chapters.isEmpty()) 0f else completedChapters.toFloat() / chapters.size
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = bi(
                                medium,
                                "$completedChapters / ${chapters.size} chapters completed",
                                "$completedChapters / ${chapters.size} अध्याय पूर्ण"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = bi(
                                medium,
                                "$solvedCount / ${bookQuestions.size} solved",
                                "$solvedCount / ${bookQuestions.size} हल"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { frac.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Daily Challenge Card
        if (dailyQuestion != null) {
            item {
                TactileCard(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    bevelColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
                    onClick = {
                        onNavigateRoute(AppRoute.QuestionSolver(dailyQuestion.id, isDailyChallenge = true))
                    },
                    modifier = Modifier.testTag("daily_challenge_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Text(
                                text = bi(medium, "Daily Challenge (+25 Bonus XP)", "दैनिक चुनौती (+25 बोनस XP)"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        if (dailyDone) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Completed", tint = MaterialTheme.colorScheme.secondary)
                        } else {
                            DifficultyPill(dailyQuestion.difficulty, medium)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = bi(medium, dailyQuestion.promptEn, dailyQuestion.promptHi),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Quick Actions 2x3 Tactile Grid
        item {
            Text(
                text = bi(medium, "Explore & Practice", "अभ्यास और अध्ययन"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(
                        title = bi(medium, "Textbook Chapters", "अध्याय-वार पुस्तक"),
                        subtitle = bi(medium, "${chapters.size} ordered chapters", "${chapters.size} क्रमिक अध्याय"),
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateTab(MainTab.BOOK) },
                        modifier = Modifier.weight(1f).testTag("qa_chapters")
                    )
                    QuickActionTile(
                        title = bi(medium, "Hard & Board Qs", "कठिन व बोर्ड प्रश्न"),
                        subtitle = bi(medium, "Level 4 & 5 challenges", "स्तर 4 और 5 प्रश्न"),
                        icon = Icons.Rounded.Whatshot,
                        accent = MaterialTheme.colorScheme.error,
                        onClick = { onNavigateRoute(AppRoute.HardQuestions) },
                        modifier = Modifier.weight(1f).testTag("qa_hard_questions")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(
                        title = bi(medium, "Mock Tests", "मॉडल परीक्षाएँ"),
                        subtitle = bi(medium, "Timed & auto-graded", "समयबद्ध जाँच"),
                        icon = Icons.Rounded.Quiz,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = { onNavigateTab(MainTab.TESTS) },
                        modifier = Modifier.weight(1f).testTag("qa_mock_tests")
                    )
                    QuickActionTile(
                        title = bi(medium, "AI Math Teacher", "AI गणित शिक्षक"),
                        subtitle = bi(medium, "Hints & step doubts", "संकेत व शंका समाधान"),
                        icon = Icons.Rounded.AutoAwesome,
                        accent = Color(0xFF4338CA),
                        onClick = { onNavigateTab(MainTab.TUTOR) },
                        modifier = Modifier.weight(1f).testTag("qa_ai_tutor")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(
                        title = bi(medium, "Saved Questions", "सहेजे गए प्रश्न"),
                        subtitle = bi(medium, "Quick revision list", "त्वरित पुनरावृत्ति"),
                        icon = Icons.Rounded.Bookmark,
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = { onNavigateRoute(AppRoute.SavedQuestions) },
                        modifier = Modifier.weight(1f).testTag("qa_saved")
                    )
                    QuickActionTile(
                        title = bi(medium, "Progress & Admin", "प्रगति और एडमिन"),
                        subtitle = bi(medium, "Stats, badges & CMS", "रिपोर्ट व सामग्री"),
                        icon = Icons.Rounded.School,
                        accent = Color(0xFF0D9488),
                        onClick = { onNavigateTab(MainTab.PROGRESS) },
                        modifier = Modifier.weight(1f).testTag("qa_progress")
                    )
                }
            }
        }

        // Featured Class 10 BSEB Prototype Spotlight (or jump to next chapters)
        item {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = bi(medium, "Jump Into a Chapter", "सीधे अध्याय शुरू करें"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = bi(medium, "See all", "सभी देखें"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onNavigateTab(MainTab.BOOK) }
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                chapters.take(5).forEach { ch ->
                    TactileCard(
                        onClick = { onNavigateRoute(AppRoute.ChapterDetail(ch.id)) },
                        modifier = Modifier.width(205.dp),
                        contentPadding = 14.dp
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = bi(medium, "CH ${ch.orderIndex} • ${ch.topicTag}", "अध्याय ${ch.orderIndex}"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = bi(medium, ch.titleEn, ch.titleHi),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = bi(medium, ch.introEn, ch.introHi),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    // Class 1–12 Modal Sheet
    if (showClassSheet) {
        ModalBottomSheet(onDismissRequest = { showClassSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    text = bi(medium, "Select Class (1 to 12)", "कक्षा चुनें (1 से 12)"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = bi(medium, "Each class has its own non-mixed syllabus and question bank.", "प्रत्येक कक्षा का अपना अलग पाठ्यक्रम और प्रश्न बैंक है।"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(270.dp)
                ) {
                    items((1..12).toList()) { cls ->
                        val active = cls == profile.selectedClass
                        TactileCard(
                            containerColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            bevelColor = if (active) DeepCobalt else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            onClick = {
                                onSelectClass(cls)
                                showClassSheet = false
                            },
                            contentPadding = 12.dp,
                            modifier = Modifier.testTag("class_option_$cls")
                        ) {
                            Text(
                                text = bi(medium, "Class $cls", "कक्षा $cls"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    cls == 10 && profile.selectedBoardId == "BSEB" -> "15 ch ★"
                                    cls == 10 || cls == 12 -> bi(medium, "Board", "बोर्ड")
                                    else -> bi(medium, "Std $cls", "स्तर $cls")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // Board & Session Sheet
    if (showBoardSheet) {
        ModalBottomSheet(onDismissRequest = { showBoardSheet = false }) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = bi(medium, "Select Board & Session", "बोर्ड और शैक्षणिक सत्र चुनें"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    sessions.forEach { s ->
                        FilterChip(
                            selected = s.id == profile.selectedSession || s.label == profile.selectedSession,
                            onClick = { onSelectSession(s.id) },
                            label = { Text(s.label) }
                        )
                    }
                }
                boards.forEach { b ->
                    val active = b.id == profile.selectedBoardId
                    TactileCard(
                        containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        onClick = {
                            onSelectBoard(b.id)
                            showBoardSheet = false
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bi(medium, b.nameEn, b.nameHi),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = bi(medium, b.descriptionEn, b.descriptionHi),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (active) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Textbook Sheet
    if (showBookSheet) {
        ModalBottomSheet(onDismissRequest = { showBookSheet = false }) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = bi(medium, "Select Textbook", "पाठ्यपुस्तक चुनें"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                textbooks.forEach { book ->
                    val active = book.id == profile.selectedBookId
                    TactileCard(
                        containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        onClick = {
                            onSelectTextbook(book.id)
                            showBookSheet = false
                        }
                    ) {
                        Text(
                            text = bi(medium, book.titleEn, book.titleHi),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${book.publisher} • ${book.session}" +
                                if (book.pdfReferenceLabel.isNotBlank()) " • PDF: ${book.pdfReferenceLabel}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun StatChip(icon: ImageVector, label: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SelectorPill(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TactileCard(
        onClick = onClick,
        bevelColor = accent.copy(alpha = 0.30f),
        contentPadding = 14.dp,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f))
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
