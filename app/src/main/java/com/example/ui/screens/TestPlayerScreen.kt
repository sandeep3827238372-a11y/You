package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActiveTestSession
import com.example.data.QuestionEntity
import com.example.ui.components.MetaPill
import com.example.ui.components.SubjectBadge
import com.example.ui.components.formatDuration
import com.example.ui.components.optionLetter
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.ReviewAmber
import com.example.ui.theme.ReviewAmberBg
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestPlayerScreen(
    session: ActiveTestSession,
    allQuestionsById: Map<Int, QuestionEntity>,
    onSelectAnswer: (Int, Int) -> Unit,
    onClearAnswer: (Int) -> Unit,
    onToggleMarkReview: (Int) -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onSubmitTest: () -> Unit,
    onExitTest: () -> Unit,
) {
    var showPalette by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler { showExitDialog = true }

    val baseQuestion = session.questions[session.currentIndex]
    val question = allQuestionsById[baseQuestion.id] ?: baseQuestion
    val selectedOption = session.selectedAnswers[question.id]
    val isMarked = question.id in session.markedForReview
    val answeredCount = session.selectedAnswers.size
    val total = session.questions.size
    val isLowTime = session.remainingSeconds <= 120

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                        )
                        Text(
                            text = "प्रश्न ${session.currentIndex + 1}/$total  •  $answeredCount हल किए",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { showExitDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "टेस्ट छोड़ें",
                        )
                    }
                },
                actions = {
                    Surface(
                        color = if (isLowTime) WrongRedBg else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.clickable { onTogglePause() }.testTag("test_timer_pill"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (session.isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Timer,
                                contentDescription = stringResource(R.string.cd_timer),
                                tint = if (isLowTime) WrongRed else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = formatDuration(session.remainingSeconds),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isLowTime) WrongRed else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    IconButton(
                        onClick = { showPalette = true },
                        modifier = Modifier.testTag("test_palette_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GridView,
                            contentDescription = stringResource(R.string.cd_palette),
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { onGoToQuestion(session.currentIndex - 1) },
                        enabled = session.currentIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "पिछला प्रश्न")
                    }

                    OutlinedButton(
                        onClick = { showSubmitDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("test_submit_button"),
                    ) {
                        Text("सबमिट ($answeredCount/$total)")
                    }

                    Button(
                        onClick = {
                            if (session.currentIndex < total - 1) {
                                onGoToQuestion(session.currentIndex + 1)
                            } else {
                                showSubmitDialog = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("test_next_button"),
                    ) {
                        Text(if (session.currentIndex < total - 1) "अगला" else "समाप्त")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LinearProgressIndicator(
                progress = { (session.currentIndex + 1).toFloat() / total.toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            if (session.isPaused) {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onTogglePause() },
                    color = ReviewAmberBg,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.Pause, contentDescription = null, tint = ReviewAmber)
                            Text(
                                text = "टाइमर रुका हुआ है — जारी रखने के लिए टैप करें",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF5C2F00),
                            )
                        }
                        Icon(Icons.Outlined.PlayArrow, contentDescription = "जारी रखें", tint = ReviewAmber)
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            SubjectBadge(subject = question.subjectEnum)
                            MetaPill(text = "NEET ${question.year}")
                            MetaPill(text = "+4 / -1")
                        }
                        IconButton(onClick = { onToggleBookmark(question) }) {
                            Icon(
                                imageVector = if (question.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_bookmark),
                                tint = if (question.isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = question.chapter,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "प्रश्न ${session.currentIndex + 1}. ${question.questionText}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options().forEachIndexed { idx, optText ->
                    val isSelected = selectedOption == idx
                    Surface(
                        modifier =
                            Modifier.fillMaxWidth()
                                .clickable { onSelectAnswer(question.id, idx) }
                                .testTag("option_card_${optionLetter(idx).lowercase()}"),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border =
                            BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier.size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = optionLetter(idx),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { onToggleMarkReview(question.id) },
                    modifier = Modifier.height(48.dp).testTag("test_mark_review_button"),
                ) {
                    Icon(
                        imageVector = if (isMarked) Icons.Filled.Flag else Icons.Outlined.Flag,
                        contentDescription = null,
                        tint = if (isMarked) ReviewAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isMarked) "पुनर्विचार हेतु चिह्नित" else "पुनर्विचार हेतु चिह्नित करें",
                        color = if (isMarked) ReviewAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                TextButton(
                    onClick = { onClearAnswer(question.id) },
                    enabled = selectedOption != null,
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("उत्तर हटाएँ")
                }
            }
        }
    }

    if (showPalette) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = { showPalette = false }, sheetState = sheetState) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("प्रश्न पैलेट", style = MaterialTheme.typography.headlineMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    LegendDot(color = CorrectGreen, label = "हल")
                    LegendDot(color = ReviewAmber, label = "पुनर्विचार")
                    LegendDot(color = WrongRed, label = "छोड़ा")
                    LegendDot(color = MaterialTheme.colorScheme.surfaceVariant, label = "अदेखा")
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 52.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().height(260.dp),
                ) {
                    itemsIndexed(session.questions) { idx, q ->
                        val answered = session.selectedAnswers.containsKey(q.id)
                        val marked = q.id in session.markedForReview
                        val visited = idx in session.visitedIndices
                        val bg =
                            when {
                                marked -> ReviewAmberBg
                                answered -> CorrectGreenBg
                                visited -> WrongRedBg
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        val fg =
                            when {
                                marked -> ReviewAmber
                                answered -> CorrectGreen
                                visited -> WrongRed
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        val isCurrent = idx == session.currentIndex
                        Box(
                            modifier =
                                Modifier.size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .border(
                                        width = if (isCurrent) 2.dp else 1.dp,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable {
                                        onGoToQuestion(idx)
                                        showPalette = false
                                    },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showSubmitDialog) {
        val skippedCount = total - answeredCount
        val reviewCount = session.markedForReview.size
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("टेस्ट सबमिट करें?") },
            text = {
                Text(
                    "हल किए गए: $answeredCount\nछोड़े गए: $skippedCount\nपुनर्विचार हेतु: $reviewCount\n\nसबमिट करते ही आपको तुरंत NEET स्कोर विश्लेषण और सभी प्रश्नों के हल दिखाई देंगे।"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        onSubmitTest()
                    },
                    modifier = Modifier.testTag("confirm_submit_test_button"),
                ) {
                    Text("सबमिट और विश्लेषण")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) { Text("टेस्ट जारी रखें") }
            },
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("टेस्ट से बाहर निकलें?") },
            text = { Text("सबमिट किए बिना बाहर निकलने पर आपका वर्तमान सत्र सहेजा नहीं जाएगा।") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExitTest()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WrongRed),
                ) {
                    Text("बाहर निकलें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("रुकें") }
            },
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
