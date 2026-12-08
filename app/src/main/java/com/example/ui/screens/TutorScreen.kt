package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChatMessageEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.model.Medium
import com.example.data.model.bi
import com.example.ui.components.FirebaseAiNoticeBanner

@Composable
fun TutorScreen(
    profile: StudentProfileEntity,
    messages: List<ChatMessageEntity>,
    activeQuestion: QuestionEntity?,
    isThinking: Boolean,
    onSendPrompt: (String) -> Unit,
    onClearContext: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val medium = Medium.fromCode(profile.selectedMedium)
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val quickPrompts = listOf(
        bi(medium, "Explain this question", "यह प्रश्न समझाएँ"),
        bi(medium, "Why is this formula used?", "यह सूत्र क्यों उपयोग हुआ?"),
        bi(medium, "Explain step 2", "चरण 2 समझाएँ"),
        bi(medium, "Give me a hint", "संकेत दें"),
        bi(medium, "Solve this in Hindi", "हिंदी में हल करें"),
        bi(medium, "Show another method", "दूसरी विधि दिखाएँ"),
        bi(medium, "Give similar questions", "समान प्रश्न दें")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header with 3D Scholar Owl Avatar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.img_tutor_avatar_1796730055614),
                    contentDescription = "AI Math Teacher mascot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
                Column {
                    Text(
                        text = bi(medium, "AI Mathematics Teacher", "AI गणित शिक्षक"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bi(
                            medium,
                            "Scoped to Class ${profile.selectedClass} • ${profile.selectedBoardId}",
                            "कक्षा ${profile.selectedClass} • ${profile.selectedBoardId} पाठ्यक्रम"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (messages.isNotEmpty()) {
                IconButton(onClick = onClearHistory, modifier = Modifier.testTag("clear_chat_btn")) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear chat")
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        FirebaseAiNoticeBanner(medium = medium)

        if (activeQuestion != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bi(medium, "Active Question Context", "सक्रिय प्रश्न संदर्भ"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = bi(medium, activeQuestion.promptEn, activeQuestion.promptHi),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onClearContext, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear context", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Chat Feed
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_tutor_avatar_1796730055614),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = bi(
                                medium,
                                "Ask any Class ${profile.selectedClass} math doubt!",
                                "कक्षा ${profile.selectedClass} का कोई भी गणित प्रश्न पूछें!"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = bi(
                                medium,
                                "Tap a quick chip below or open a textbook question and press 'Ask AI Teacher' for step-by-step sample explanations.",
                                "नीचे दिए गए त्वरित विकल्प चुनें या किसी प्रश्न से 'AI शिक्षक से पूछें' दबाएँ।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (msg.isUser) 16.dp else 4.dp,
                                bottomEnd = if (msg.isUser) 4.dp else 16.dp
                            ),
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (!msg.isUser && msg.isSampleNotice) {
                                    Text(
                                        text = bi(medium, "SAMPLE RESPONSE • FIREBASE REQUIRED FOR LIVE AI", "नमूना उत्तर • लाइव AI हेतु Firebase आवश्यक"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
            if (isThinking) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(bi(medium, "Preparing explanation...", "व्याख्या तैयार हो रही है..."), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Quick prompt chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { p ->
                AssistChip(
                    onClick = { onSendPrompt(p) },
                    label = { Text(p, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(bi(medium, "Ask about a formula, step, or proof...", "सूत्र, चरण या प्रश्न पूछें...")) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("tutor_prompt_input")
            )
            FilledIconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        onSendPrompt(input)
                        input = ""
                    }
                },
                enabled = input.isNotBlank() && !isThinking,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("tutor_send_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send")
            }
        }
    }
}
