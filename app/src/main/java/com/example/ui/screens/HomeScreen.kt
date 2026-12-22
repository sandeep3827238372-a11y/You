package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyPearl
import com.example.data.HighlightEntity
import com.example.data.NeetRepository
import com.example.data.QuestionEntity
import com.example.data.Subject
import com.example.data.TestAttemptEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetaPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubjectBadge
import com.example.ui.components.formatDuration
import com.example.ui.components.formatShortDate
import com.example.ui.theme.BotanyColor
import com.example.ui.theme.BotanyContainer
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PhysicsColor
import com.example.ui.theme.PhysicsContainer
import com.example.ui.theme.ZoologyColor
import com.example.ui.theme.ZoologyContainer

@Composable
fun HomeScreen(
    questions: List<QuestionEntity>,
    highlights: List<HighlightEntity>,
    attempts: List<TestAttemptEntity>,
    dailyPearlIndex: Int,
    onStartQuickMock: () -> Unit,
    onOpenTests: () -> Unit,
    onOpenPyq: () -> Unit,
    onOpenHighlights: (Subject) -> Unit,
    onOpenAttemptAnalysis: (Long) -> Unit,
    onNextPearl: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalAttempts = attempts.size
    val avgAccuracy =
        if (attempts.isEmpty()) 0 else attempts.map { it.accuracyPercent }.average().toInt()
    val bestScorePct =
        if (attempts.isEmpty()) 0
        else attempts.maxOf { if (it.maxScore > 0) ((it.score.coerceAtLeast(0) * 100) / it.maxScore) else 0 }
    val revisedCount = highlights.count { it.isRevised }
    val revisedProgress =
        if (highlights.isEmpty()) 0f else revisedCount.toFloat() / highlights.size.toFloat()
    val currentPearl = NeetRepository.dailyPearls[dailyPearlIndex % NeetRepository.dailyPearls.size]

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            HeroBannerCard(
                questionCount = questions.size,
                highlightCount = highlights.size,
                onStartQuickMock = onStartQuickMock,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatMiniCard(
                    label = "दिए गए टेस्ट",
                    value = "$totalAttempts",
                    caption = "सहेजे गए",
                    modifier = Modifier.weight(1f),
                )
                StatMiniCard(
                    label = "औसत सटीकता",
                    value = if (totalAttempts == 0) "--" else "$avgAccuracy%",
                    caption = "+4 / -1 नियम",
                    modifier = Modifier.weight(1f),
                )
                StatMiniCard(
                    label = "सर्वश्रेष्ठ अंक",
                    value = if (totalAttempts == 0) "--" else "$bestScorePct%",
                    caption = "उच्चतम स्कोर",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            SectionHeader(
                title = stringResource(R.string.section_quick_actions),
                subtitle = "जीव विज्ञान, रसायन और भौतिकी की संपूर्ण तैयारी",
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        title = "मॉक टेस्ट",
                        subtitle = "टाइमर + विश्लेषण",
                        icon = Icons.Outlined.Quiz,
                        accent = EmeraldPrimary,
                        container = MaterialTheme.colorScheme.primaryContainer,
                        onClick = onOpenTests,
                        modifier = Modifier.weight(1f).testTag("home_mock_tests_tile"),
                    )
                    QuickActionTile(
                        title = "10-वर्ष PYQs",
                        subtitle = "2016–2025 प्रश्न",
                        icon = Icons.Outlined.HistoryEdu,
                        accent = PhysicsColor,
                        container = PhysicsContainer,
                        onClick = onOpenPyq,
                        modifier = Modifier.weight(1f).testTag("home_pyq_tile"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        title = "वनस्पति नोट्स",
                        subtitle = "${highlights.count { it.subjectEnum == Subject.BOTANY }} प्रमुख अध्याय",
                        icon = Icons.Outlined.Eco,
                        accent = BotanyColor,
                        container = BotanyContainer,
                        onClick = { onOpenHighlights(Subject.BOTANY) },
                        modifier = Modifier.weight(1f).testTag("home_botany_tile"),
                    )
                    QuickActionTile(
                        title = "जन्तु नोट्स",
                        subtitle = "${highlights.count { it.subjectEnum == Subject.ZOOLOGY }} प्रमुख अध्याय",
                        icon = Icons.Outlined.Biotech,
                        accent = ZoologyColor,
                        container = ZoologyContainer,
                        onClick = { onOpenHighlights(Subject.ZOOLOGY) },
                        modifier = Modifier.weight(1f).testTag("home_zoology_tile"),
                    )
                }
            }
        }

        item {
            Surface(
                modifier =
                    Modifier.fillMaxWidth()
                        .clickable { onOpenHighlights(Subject.BOTANY) }
                        .testTag("home_revision_card"),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "जीव विज्ञान हाइलाइट्स प्रगति",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${highlights.size} में से $revisedCount प्रमुख अध्याय दोहराए गए",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        MetaPill(
                            text = "${(revisedProgress * 100).toInt()}%",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { revisedProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }
        }

        item {
            DailyPearlCard(pearl = currentPearl, onNext = onNextPearl)
        }

        item {
            SectionHeader(
                title = stringResource(R.string.section_recent_tests),
                subtitle = "विस्तृत चार्ट व हल देखने के लिए टैप करें",
                trailing = {
                    if (attempts.isNotEmpty()) {
                        TextButton(onClick = onOpenTests) {
                            Text("सभी देखें")
                        }
                    }
                },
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
            items(attempts.take(3), key = { it.id }) { attempt ->
                AttemptSummaryCard(
                    attempt = attempt,
                    onClick = { onOpenAttemptAnalysis(attempt.id) },
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    questionCount: Int,
    highlightCount: Int,
    onStartQuickMock: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(222.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_neet),
                contentDescription = stringResource(R.string.cd_app_hero),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colorStops =
                                    arrayOf(
                                        0.0f to Color(0xEC074A3E),
                                        0.64f to Color(0xCC0B6E5C),
                                        1.0f to Color(0x280B6E5C),
                                    )
                            )
                        )
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Surface(
                        color = Color(0x33FFFFFF),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "NEET हिंदी माध्यम • 2016–2025",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD2F0E8),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "NEET Essay",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$questionCount PYQs • $highlightCount NCERT हाइलाइट्स • लाइव टेस्ट",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE6F6F2),
                    )
                }

                Button(
                    onClick = onStartQuickMock,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = EmeraldPrimary,
                        ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.height(48.dp).testTag("home_start_mock_button"),
                ) {
                    Text(
                        text = "त्वरित मॉक टेस्ट शुरू करें",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(98.dp).clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(container),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DailyPearlCard(pearl: DailyPearl, onNext: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.section_daily_pearl),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("home_next_pearl_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "अगला NCERT सूत्र",
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            AnimatedContent(
                targetState = pearl,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "daily_pearl_transition",
            ) { current ->
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SubjectBadge(subject = current.subject, showIcon = false)
                        Text(
                            text = current.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = current.fact,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
fun AttemptSummaryCard(
    attempt: TestAttemptEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier =
                    Modifier.size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (attempt.accuracyPercent >= 65) CorrectGreenBg
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${attempt.score}",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (attempt.accuracyPercent >= 65) CorrectGreen else MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "/${attempt.maxScore}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attempt.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatShortDate(attempt.completedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MetaPill(text = "${attempt.accuracyPercent}% सटीकता")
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
                            text = formatDuration(attempt.timeTakenSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "विश्लेषण खोलें",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
