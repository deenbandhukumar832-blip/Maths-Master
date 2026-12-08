package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BadgeEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.PracticeAttemptEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.model.Medium
import com.example.data.model.WeakTopicSummary
import com.example.data.model.bi
import com.example.ui.components.AccuracyRingChart
import com.example.ui.components.TactileCard

@Composable
fun ProgressScreen(
    profile: StudentProfileEntity,
    chapters: List<ChapterEntity>,
    exercises: List<ExerciseEntity>,
    attempts: List<PracticeAttemptEntity>,
    badges: List<BadgeEntity>,
    weakTopics: List<WeakTopicSummary>,
    savedCount: Int,
    onUpdateName: (String) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onOpenSaved: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val medium = Medium.fromCode(profile.selectedMedium)
    var showNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    val totalAttempts = attempts.size
    val correctCount = attempts.count { it.isCorrect }
    val wrongCount = totalAttempts - correctCount
    val accuracy = if (totalAttempts == 0) 0f else correctCount.toFloat() / totalAttempts
    val completedChapters = chapters.count { it.isCompleted }
    val pendingExercises = exercises.count { !it.isCompleted && !it.isSolvedExampleSet }

    val levelBaseXp = (profile.level - 1) * 150
    val xpInLevel = (profile.xp - levelBaseXp).coerceAtLeast(0)
    val levelProgress = (xpInLevel / 150f).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Student Profile Header Card
        item {
            TactileCard(bevelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Text(
                                text = profile.displayName.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(profile.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = bi(
                                    medium,
                                    "Class ${profile.selectedClass} • ${profile.selectedBoardId} • ${profile.selectedSession}",
                                    "कक्षा ${profile.selectedClass} • ${profile.selectedBoardId} • ${profile.selectedSession}"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { showNameDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit name")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = bi(medium, "Level ${profile.level}", "स्तर ${profile.level}"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$xpInLevel / 150 XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { levelProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    MiniStat(Icons.Rounded.Star, "${profile.xp}", "XP", MaterialTheme.colorScheme.primary)
                    MiniStat(Icons.Rounded.MonetizationOn, "${profile.coins}", bi(medium, "Coins", "सिक्के"), MaterialTheme.colorScheme.tertiary)
                    MiniStat(Icons.Rounded.LocalFireDepartment, "${profile.streakDays}d", bi(medium, "Streak", "लगातार"), Color(0xFFEA580C))
                }
            }
        }

        // Accuracy & Activity Metrics
        item {
            TactileCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AccuracyRingChart(
                        progress = accuracy,
                        centerLabel = "${(accuracy * 100).toInt()}%",
                        subtitle = bi(medium, "Accuracy", "सटीकता")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        Text(bi(medium, "Learning Report", "अध्ययन रिपोर्ट"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(bi(medium, "Total Attempts: $totalAttempts", "कुल प्रयास: $totalAttempts"), style = MaterialTheme.typography.bodySmall)
                        Text(bi(medium, "Correct: $correctCount  •  Wrong: $wrongCount", "सही: $correctCount  •  गलत: $wrongCount"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        Text(bi(medium, "Chapters Completed: $completedChapters/${chapters.size}", "पूर्ण अध्याय: $completedChapters/${chapters.size}"), style = MaterialTheme.typography.bodySmall)
                        Text(bi(medium, "Pending Exercises: $pendingExercises", "लंबित प्रश्नावली: $pendingExercises"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Saved Questions & Admin Content Manager Cards
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TactileCard(
                    onClick = onOpenSaved,
                    contentPadding = 14.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.height(6.dp))
                    Text(bi(medium, "Saved ($savedCount)", "सहेजे ($savedCount)"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(bi(medium, "Revision list", "पुनरावृत्ति"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TactileCard(
                    onClick = onOpenAdmin,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    bevelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    contentPadding = 14.dp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_admin_dashboard_btn")
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(bi(medium, "Admin CMS", "एडमिन पैनल"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(bi(medium, "Add books & Qs", "पुस्तक/प्रश्न जोड़ें"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Theme preference
        item {
            TactileCard(contentPadding = 14.dp) {
                Text(bi(medium, "Appearance", "थीम"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SYSTEM" to "System", "LIGHT" to "Light", "DARK" to "Dark").forEach { (key, label) ->
                        FilterChip(
                            selected = profile.darkThemeOverride == key,
                            onClick = { onSetThemeMode(key) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        // Weak Topics Detector
        if (weakTopics.isNotEmpty()) {
            item {
                Text(bi(medium, "Focus & Weak Topics", "कमज़ोर विषय (अभ्यास करें)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(weakTopics.take(4), key = { it.chapterId }) { wt ->
                TactileCard(onClick = { onOpenChapter(wt.chapterId) }, contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(medium, wt.titleEn, wt.titleHi), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${wt.correct}/${wt.attempts} correct • ${wt.accuracyPercent}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }

        // Achievement Badges
        item {
            Text(bi(medium, "Achievement Badges", "उपलब्धि बैज"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(badges.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { badge ->
                    val icon = when (badge.iconKey) {
                        "STAR" -> Icons.Rounded.Star
                        "BOLT" -> Icons.Rounded.Bolt
                        "TROPHY" -> Icons.Rounded.EmojiEvents
                        "VERIFIED" -> Icons.Rounded.Verified
                        "FLAME" -> Icons.Rounded.LocalFireDepartment
                        else -> Icons.Rounded.Book
                    }
                    TactileCard(
                        containerColor = if (badge.isUnlocked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        contentPadding = 12.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Icon(
                                imageVector = if (badge.isUnlocked) icon else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (badge.isUnlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("+${badge.xpReward} XP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(bi(medium, badge.titleEn, badge.titleHi), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(bi(medium, badge.descriptionEn, badge.descriptionHi), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // Local Offline Sync Note
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = bi(
                        medium,
                        "Storage: Saved locally on this device (Room SQLite). Cloud backup & global leaderboards require Firebase.",
                        "संग्रहण: डेटा इस डिवाइस पर स्थानीय रूप से सुरक्षित है। क्लाउड बैकअप व लीडरबोर्ड हेतु Firebase आवश्यक है।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text(bi(medium, "Edit Student Name", "विद्यार्थी का नाम बदलें")) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    singleLine = true,
                    label = { Text(bi(medium, "Display Name", "नाम")) }
                )
            },
            confirmButton = {
                Button(onClick = { onUpdateName(draftName); showNameDialog = false }) {
                    Text(bi(medium, "Save", "सहेजें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text(bi(medium, "Cancel", "रद्द करें"))
                }
            }
        )
    }
}

@Composable
private fun MiniStat(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
