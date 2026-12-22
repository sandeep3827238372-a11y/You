package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MockTestTemplate
import com.example.data.NeetRepository
import com.example.data.QuestionEntity
import com.example.data.SubjectFilter
import com.example.data.TestAttemptEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetaPill
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestsScreen(
    questions: List<QuestionEntity>,
    attempts: List<TestAttemptEntity>,
    onStartTemplate: (MockTestTemplate) -> Unit,
    onStartYearPaper: (Int) -> Unit,
    onStartCustomTest: (String, List<QuestionEntity>, Int) -> Unit,
    onOpenAttemptAnalysis: (Long) -> Unit,
    onDeleteAttempt: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val templates = remember { NeetRepository.buildMockTemplates() }
    var showCustomSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NEET टेस्ट केंद्र",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.marking_scheme),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Button(
                    onClick = { showCustomSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp).testTag("tests_custom_builder_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("कस्टम")
                }
            }
        }

        item {
            SectionHeader(
                title = "मॉक एवं विषयवार टेस्ट",
                subtitle = "सबमिट करते ही तुरंत स्कोर विश्लेषण और विस्तृत हल",
            )
        }

        items(templates, key = { it.id }) { template ->
            MockTemplateCard(template = template, onStart = { onStartTemplate(template) })
        }

        item {
            SectionHeader(
                title = "10-वर्षीय PYQ प्रश्नपत्र",
                subtitle = "किसी भी NEET वर्ष (2016–2025) को टाइमर टेस्ट के रूप में दें",
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(NeetRepository.pyqYears) { year ->
                    val yearCount = questions.count { it.year == year }
                    Surface(
                        modifier =
                            Modifier.width(134.dp)
                                .clickable { onStartYearPaper(year) }
                                .testTag("year_paper_card_$year"),
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MetaPill(
                                text = "PYQ",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "$year",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$yearCount प्रश्न • ${yearCount * 4} अंक",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "पिछले टेस्ट का इतिहास",
                subtitle = if (attempts.isEmpty()) "आपके दिए गए टेस्ट यहाँ दिखाई देंगे" else "${attempts.size} पूर्ण किए गए टेस्ट",
            )
        }

        if (attempts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Assessment,
                    title = stringResource(R.string.empty_tests_title),
                    message = stringResource(R.string.empty_tests_body),
                )
            }
        } else {
            items(attempts, key = { it.id }) { attempt ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AttemptSummaryCard(
                        attempt = attempt,
                        onClick = { onOpenAttemptAnalysis(attempt.id) },
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { onDeleteAttempt(attempt.id) },
                        modifier = Modifier.testTag("delete_attempt_${attempt.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "टेस्ट हटाएँ",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (showCustomSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var chosenSubject by remember { mutableStateOf(SubjectFilter.ALL) }
        var questionCountFloat by remember { mutableFloatStateOf(15f) }
        val pool =
            remember(questions, chosenSubject) {
                questions.filter { q ->
                    when (chosenSubject) {
                        SubjectFilter.ALL -> true
                        SubjectFilter.BIOLOGY -> q.subject == "BOTANY" || q.subject == "ZOOLOGY"
                        SubjectFilter.BOTANY -> q.subject == "BOTANY"
                        SubjectFilter.ZOOLOGY -> q.subject == "ZOOLOGY"
                        SubjectFilter.CHEMISTRY -> q.subject == "CHEMISTRY"
                        SubjectFilter.PHYSICS -> q.subject == "PHYSICS"
                    }
                }
            }
        val maxSelectable = pool.size.coerceAtLeast(5)
        val count = questionCountFloat.toInt().coerceIn(5, maxSelectable)
        val mins = (count * 1.25f).toInt().coerceAtLeast(5)

        ModalBottomSheet(
            onDismissRequest = { showCustomSheet = false },
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "कस्टम टेस्ट बनाएँ",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "विषय चुनें",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SubjectFilter.entries) { filter ->
                        FilterChip(
                            selected = chosenSubject == filter,
                            onClick = { chosenSubject = filter },
                            label = { Text(filter.label) },
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("प्रश्नों की संख्या", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "$count प्रश्न • ${count * 4} अंक • $mins मिनट",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = questionCountFloat.coerceIn(5f, maxSelectable.toFloat()),
                        onValueChange = { questionCountFloat = it },
                        valueRange = 5f..maxSelectable.toFloat(),
                    )
                }
                Button(
                    onClick = {
                        val selected = pool.shuffled().take(count)
                        showCustomSheet = false
                        onStartCustomTest(
                            "कस्टम ${chosenSubject.label} टेस्ट",
                            selected,
                            mins,
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("custom_test_launch_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("कस्टम टेस्ट शुरू करें", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MockTemplateCard(
    template: MockTestTemplate,
    onStart: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onStart).testTag("mock_card_${template.id}"),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier =
                    Modifier.size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetaPill(
                        text = template.badge,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "${template.durationMinutes} मिनट",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${template.subtitle} • ${template.questionCount} प्रश्न",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
