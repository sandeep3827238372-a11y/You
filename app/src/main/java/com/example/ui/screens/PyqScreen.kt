package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NeetRepository
import com.example.data.QuestionEntity
import com.example.data.SubjectFilter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetaPill
import com.example.ui.components.SubjectBadge
import com.example.ui.components.optionLetter
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg

@Composable
fun PyqScreen(
    filteredQuestions: List<QuestionEntity>,
    subjectFilter: SubjectFilter,
    yearFilter: Int?,
    searchQuery: String,
    bookmarksOnly: Boolean,
    onSubjectChange: (SubjectFilter) -> Unit,
    onYearChange: (Int?) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleBookmarksOnly: () -> Unit,
    onToggleQuestionBookmark: (QuestionEntity) -> Unit,
    onPracticeFiltered: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pickedOptions = remember { mutableStateMapOf<Int, Int>() }
    val revealedIds = remember { mutableStateMapOf<Int, Boolean>() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "10-वर्षीय PYQ बैंक",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "2016–2025 • जीव विज्ञान, रसायन एवं भौतिकी (व्याख्या सहित)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("अध्याय, सूत्र या शब्द खोजें...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = "खोज साफ करें")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("pyq_search_input"),
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SubjectFilter.entries) { filter ->
                    FilterChip(
                        selected = subjectFilter == filter,
                        onClick = { onSubjectChange(filter) },
                        label = { Text(filter.label) },
                        modifier = Modifier.height(48.dp).testTag("pyq_subject_${filter.name.lowercase()}"),
                    )
                }
                item {
                    FilterChip(
                        selected = bookmarksOnly,
                        onClick = onToggleBookmarksOnly,
                        leadingIcon = {
                            Icon(
                                imageVector = if (bookmarksOnly) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = { Text("सहेजे गए") },
                        modifier = Modifier.height(48.dp).testTag("pyq_saved_chip"),
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = yearFilter == null,
                        onClick = { onYearChange(null) },
                        label = { Text("सभी वर्ष") },
                        modifier = Modifier.height(48.dp),
                    )
                }
                items(NeetRepository.pyqYears) { year ->
                    FilterChip(
                        selected = yearFilter == year,
                        onClick = { onYearChange(year) },
                        label = { Text("$year") },
                        modifier = Modifier.height(48.dp).testTag("pyq_year_$year"),
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${filteredQuestions.size} प्रश्न उपलब्ध",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (filteredQuestions.isNotEmpty()) {
                    Button(
                        onClick = onPracticeFiltered,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("pyq_practice_set_button"),
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("अभ्यास टेस्ट दें")
                    }
                }
            }
        }

        if (filteredQuestions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.SearchOff,
                    title = stringResource(R.string.empty_pyq_title),
                    message = stringResource(R.string.empty_pyq_body),
                )
            }
        } else {
            items(filteredQuestions, key = { it.id }) { q ->
                val picked = pickedOptions[q.id]
                val revealed = revealedIds[q.id] == true
                PyqQuestionCard(
                    question = q,
                    pickedOption = picked,
                    isSolutionVisible = revealed,
                    onPickOption = { idx ->
                        pickedOptions[q.id] = idx
                        revealedIds[q.id] = true
                    },
                    onToggleSolution = {
                        revealedIds[q.id] = !revealed
                    },
                    onToggleBookmark = { onToggleQuestionBookmark(q) },
                )
            }
        }
    }
}

@Composable
private fun PyqQuestionCard(
    question: QuestionEntity,
    pickedOption: Int?,
    isSolutionVisible: Boolean,
    onPickOption: (Int) -> Unit,
    onToggleSolution: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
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
                    SubjectBadge(subject = question.subjectEnum)
                    MetaPill(text = "NEET ${question.year}")
                    MetaPill(text = question.difficulty)
                }
                IconButton(onClick = onToggleBookmark) {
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
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = question.questionText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options().forEachIndexed { idx, optText ->
                    val isCorrect = idx == question.correctIndex
                    val isPicked = pickedOption == idx
                    val bgColor =
                        when {
                            isSolutionVisible && isCorrect -> CorrectGreenBg
                            isSolutionVisible && isPicked && !isCorrect -> WrongRedBg
                            isPicked -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                    val borderColor =
                        when {
                            isSolutionVisible && isCorrect -> CorrectGreen
                            isSolutionVisible && isPicked && !isCorrect -> WrongRed
                            isPicked -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    val textColor =
                        when {
                            isSolutionVisible && isCorrect -> CorrectGreen
                            isSolutionVisible && isPicked && !isCorrect -> WrongRed
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onPickOption(idx) },
                        color = bgColor,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, borderColor),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = optionLetter(idx),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                            )
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSolutionVisible && isCorrect) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "सही विकल्प",
                                    tint = CorrectGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            TextButton(onClick = onToggleSolution) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isSolutionVisible) "हल छिपाएँ" else "उत्तर एवं व्याख्या देखें")
            }

            AnimatedVisibility(visible = isSolutionVisible) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "सही उत्तर: (${optionLetter(question.correctIndex)}) ${question.optionAt(question.correctIndex)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = CorrectGreen,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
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
}
