package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NeetRepository
import com.example.data.QuestionEntity
import com.example.data.SubjectBreakdown
import com.example.data.TestAttemptEntity
import com.example.ui.components.MetaPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubjectBadge
import com.example.ui.components.formatDuration
import com.example.ui.components.formatShortDate
import com.example.ui.components.optionLetter
import com.example.ui.components.subjectPalette
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkippedNeutral
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg

private enum class SolutionFilter(val label: String) {
    ALL("सभी"),
    CORRECT("सही"),
    WRONG("गलत"),
    SKIPPED("छोड़े"),
    SAVED("सहेजे"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestAnalysisScreen(
    attempt: TestAttemptEntity,
    allQuestionsById: Map<Int, QuestionEntity>,
    onBack: () -> Unit,
    onRetakeTest: () -> Unit,
    onRetryMistakes: () -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit,
) {
    BackHandler(onBack = onBack)

    val orderedQuestions =
        remember(attempt, allQuestionsById) {
            NeetRepository.parseQuestionIds(attempt.questionIdsCsv).mapNotNull { allQuestionsById[it] }
        }
    val selectedAnswers =
        remember(attempt.answersEncoded) {
            NeetRepository.decodeAnswers(attempt.answersEncoded)
        }
    val breakdowns =
        remember(orderedQuestions, selectedAnswers) {
            NeetRepository.buildSubjectBreakdowns(orderedQuestions, selectedAnswers)
        }
    var solutionFilter by remember { mutableStateOf(SolutionFilter.ALL) }

    val filteredSolutions =
        orderedQuestions.filter { q ->
            val sel = selectedAnswers[q.id]
            when (solutionFilter) {
                SolutionFilter.ALL -> true
                SolutionFilter.CORRECT -> sel == q.correctIndex
                SolutionFilter.WRONG -> sel != null && sel != q.correctIndex
                SolutionFilter.SKIPPED -> sel == null
                SolutionFilter.SAVED -> q.isBookmarked
            }
        }

    val scorePct =
        if (attempt.maxScore > 0) ((attempt.score.coerceAtLeast(0) * 100f) / attempt.maxScore).toInt() else 0
    val remark =
        when {
            scorePct >= 80 -> "शानदार! शीर्ष रैंक स्तर का प्रदर्शन"
            scorePct >= 60 -> "बढ़िया प्रयास • अभ्यास जारी रखें"
            scorePct >= 40 -> "अच्छी शुरुआत • कमजोर विषय दोहराएँ"
            else -> "अच्छा अभ्यास • नीचे दिए हल जरूर पढ़ें"
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("टेस्ट विश्लेषण एवं हल", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = formatShortDate(attempt.completedAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("analysis_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    shadowElevation = 3.dp,
                ) {
                    Box(
                        modifier =
                            Modifier.fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF074A3E), EmeraldPrimary, Color(0xFF14856F))
                                    )
                                )
                                .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                color = Color(0x33FFFFFF),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = remark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD2F0E8),
                                )
                            }
                            Text(
                                text = attempt.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "${attempt.score}",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = " / ${attempt.maxScore}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color(0xFFD2F0E8),
                                        modifier = Modifier.padding(bottom = 6.dp),
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${attempt.accuracyPercent}% सटीकता",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFFFDE68A),
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Timer,
                                            contentDescription = null,
                                            tint = Color(0xFFD2F0E8),
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "समय: ${formatDuration(attempt.timeTakenSeconds)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFD2F0E8),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onRetakeTest,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("analysis_retake_button"),
                    ) {
                        Icon(Icons.Outlined.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("पुनः दें")
                    }
                    if (attempt.wrongCount + attempt.skippedCount > 0) {
                        Button(
                            onClick = onRetryMistakes,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("analysis_retry_wrong_button"),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("गलतियाँ दोहराएँ")
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "प्रश्नों का विश्लेषण",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            AccuracyDonutChart(
                                correct = attempt.correctCount,
                                wrong = attempt.wrongCount,
                                skipped = attempt.skippedCount,
                                modifier = Modifier.size(126.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                BreakdownRow(
                                    label = "सही (+4)",
                                    count = attempt.correctCount,
                                    marks = "+${attempt.correctCount * 4}",
                                    color = CorrectGreen,
                                )
                                BreakdownRow(
                                    label = "गलत (-1)",
                                    count = attempt.wrongCount,
                                    marks = "-${attempt.wrongCount}",
                                    color = WrongRed,
                                )
                                BreakdownRow(
                                    label = "छोड़े (0)",
                                    count = attempt.skippedCount,
                                    marks = "0",
                                    color = SkippedNeutral,
                                )
                            }
                        }
                    }
                }
            }

            if (breakdowns.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "विषयवार प्रदर्शन",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            breakdowns.forEach { bd ->
                                SubjectBreakdownRow(bd)
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "विस्तृत हल एवं व्याख्या",
                    subtitle = "अपना उत्तर मिलाएँ और NCERT संदर्भ पढ़ें",
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SolutionFilter.entries) { filter ->
                        FilterChip(
                            selected = solutionFilter == filter,
                            onClick = { solutionFilter = filter },
                            label = { Text(filter.label) },
                            modifier = Modifier.height(48.dp).testTag("sol_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }

            items(filteredSolutions.withIndex().toList(), key = { it.value.id }) { (idx, q) ->
                SolutionReviewCard(
                    index = orderedQuestions.indexOf(q).takeIf { it >= 0 } ?: idx,
                    question = q,
                    selectedOption = selectedAnswers[q.id],
                    onToggleBookmark = { onToggleBookmark(q) },
                )
            }
        }
    }
}

@Composable
private fun AccuracyDonutChart(
    correct: Int,
    wrong: Int,
    skipped: Int,
    modifier: Modifier = Modifier,
) {
    val total = (correct + wrong + skipped).coerceAtLeast(1).toFloat()
    val correctSweep = (correct / total) * 360f
    val wrongSweep = (wrong / total) * 360f
    val skippedSweep = (skipped / total) * 360f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = Stroke(width = 24f, cap = StrokeCap.Butt)
            var start = -90f
            if (correct > 0) {
                drawArc(
                    color = CorrectGreen,
                    startAngle = start,
                    sweepAngle = correctSweep,
                    useCenter = false,
                    style = stroke,
                )
                start += correctSweep
            }
            if (wrong > 0) {
                drawArc(
                    color = WrongRed,
                    startAngle = start,
                    sweepAngle = wrongSweep,
                    useCenter = false,
                    style = stroke,
                )
                start += wrongSweep
            }
            if (skipped > 0) {
                drawArc(
                    color = SkippedNeutral,
                    startAngle = start,
                    sweepAngle = skippedSweep,
                    useCenter = false,
                    style = stroke,
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$correct/${correct + wrong + skipped}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "सही",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BreakdownRow(label: String, count: Int, marks: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
            Text(
                text = "$label: $count",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = marks,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SubjectBreakdownRow(bd: SubjectBreakdown) {
    val palette = subjectPalette(bd.subject)
    val ratio = if (bd.total > 0) bd.correct.toFloat() / bd.total.toFloat() else 0f

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SubjectBadge(subject = bd.subject)
            Text(
                text = "${bd.score}/${bd.maxScore}  •  ${bd.correct}✓ ${bd.wrong}✗ ${bd.skipped}—",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = palette.accent,
            trackColor = palette.container,
        )
    }
}

@Composable
private fun SolutionReviewCard(
    index: Int,
    question: QuestionEntity,
    selectedOption: Int?,
    onToggleBookmark: () -> Unit,
) {
    val isCorrect = selectedOption == question.correctIndex
    val isSkipped = selectedOption == null
    val statusText =
        when {
            isSkipped -> "छोड़ा (0)"
            isCorrect -> "सही (+4)"
            else -> "गलत (-1)"
        }
    val statusColor =
        when {
            isSkipped -> SkippedNeutral
            isCorrect -> CorrectGreen
            else -> WrongRed
        }
    val statusBg =
        when {
            isSkipped -> MaterialTheme.colorScheme.surfaceVariant
            isCorrect -> CorrectGreenBg
            else -> WrongRedBg
        }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                    MetaPill(text = statusText, containerColor = statusBg, contentColor = statusColor)
                    SubjectBadge(subject = question.subjectEnum, showIcon = false)
                    MetaPill(text = "${question.year}")
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (question.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (question.isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "प्रश्न ${index + 1}. ${question.questionText}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                question.options().forEachIndexed { optIdx, optText ->
                    val isRightOpt = optIdx == question.correctIndex
                    val isUserWrong = selectedOption == optIdx && !isRightOpt
                    val rowBg =
                        when {
                            isRightOpt -> CorrectGreenBg
                            isUserWrong -> WrongRedBg
                            else -> Color.Transparent
                        }
                    val rowBorder =
                        when {
                            isRightOpt -> CorrectGreen
                            isUserWrong -> WrongRed
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    val textCol =
                        when {
                            isRightOpt -> CorrectGreen
                            isUserWrong -> WrongRed
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = rowBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, rowBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = optionLetter(optIdx),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = textCol,
                            )
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textCol,
                                modifier = Modifier.weight(1f),
                            )
                            if (isRightOpt) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "सही उत्तर",
                                    tint = CorrectGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else if (isUserWrong) {
                                Icon(
                                    imageVector = Icons.Outlined.Cancel,
                                    contentDescription = "आपका गलत उत्तर",
                                    tint = WrongRed,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "व्याख्या",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = question.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "संदर्भ: ${question.ncertRef}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
