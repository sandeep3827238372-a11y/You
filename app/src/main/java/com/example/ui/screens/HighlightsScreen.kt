package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HighlightEntity
import com.example.data.Subject
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetaPill
import com.example.ui.components.subjectPalette
import com.example.ui.theme.BotanyColor
import com.example.ui.theme.ReviewAmber
import com.example.ui.theme.ReviewAmberBg
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg
import com.example.ui.theme.ZoologyColor

@Composable
fun HighlightsScreen(
    allHighlights: List<HighlightEntity>,
    selectedSubject: Subject,
    searchQuery: String,
    bookmarksOnly: Boolean,
    onSelectSubject: (Subject) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleBookmarksOnly: () -> Unit,
    onOpenHighlight: (Int) -> Unit,
    onToggleBookmark: (HighlightEntity) -> Unit,
    onToggleRevised: (HighlightEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val subjectItems = allHighlights.filter { it.subjectEnum == selectedSubject }
    val revisedInSubject = subjectItems.count { it.isRevised }
    val progress =
        if (subjectItems.isEmpty()) 0f else revisedInSubject.toFloat() / subjectItems.size.toFloat()

    val q = searchQuery.trim().lowercase()
    val filtered =
        subjectItems.filter { item ->
            val matchBookmark = !bookmarksOnly || item.isBookmarked
            val matchQuery =
                q.isEmpty() ||
                    item.chapter.lowercase().contains(q) ||
                    item.summary.lowercase().contains(q) ||
                    item.keyPointsJoined.lowercase().contains(q)
            matchBookmark && matchQuery
        }

    val isBotany = selectedSubject == Subject.BOTANY
    val bannerRes = if (isBotany) R.drawable.img_botany_banner else R.drawable.img_zoology_banner
    val bannerCd =
        if (isBotany) stringResource(R.string.cd_botany_banner)
        else stringResource(R.string.cd_zoology_banner)
    val accentColor = if (isBotany) BotanyColor else ZoologyColor

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "प्रमुख हाइलाइट्स",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "वनस्पति एवं जन्तु विज्ञान के महत्वपूर्ण NCERT बिंदु, ट्रिक व परीक्षा जाल",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SubjectSwitchTab(
                    label = "वनस्पति विज्ञान",
                    subtitle = "${allHighlights.count { it.subjectEnum == Subject.BOTANY }} अध्याय",
                    selected = isBotany,
                    accent = BotanyColor,
                    onClick = { onSelectSubject(Subject.BOTANY) },
                    modifier = Modifier.weight(1f).testTag("highlights_tab_botany"),
                )
                SubjectSwitchTab(
                    label = "जन्तु विज्ञान",
                    subtitle = "${allHighlights.count { it.subjectEnum == Subject.ZOOLOGY }} अध्याय",
                    selected = !isBotany,
                    accent = ZoologyColor,
                    onClick = { onSelectSubject(Subject.ZOOLOGY) },
                    modifier = Modifier.weight(1f).testTag("highlights_tab_zoology"),
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                    Image(
                        painter = painterResource(id = bannerRes),
                        contentDescription = bannerCd,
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
                                                0.0f to (if (isBotany) Color(0xEEE6F4EF) else Color(0xEEFCECEF)),
                                                0.68f to (if (isBotany) Color(0xCCE6F4EF) else Color(0xCCFCECEF)),
                                                1.0f to Color(0x22FFFFFF),
                                            )
                                    )
                                )
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = if (isBotany) "वनस्पति त्वरित दोहराव" else "जन्तु त्वरित दोहराव",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isBotany) Color(0xFF0A3A27) else Color(0xFF5A1628),
                            )
                            Text(
                                text = "${subjectItems.size} में से $revisedInSubject अध्याय दोहराए गए",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isBotany) Color(0xFF1A5740) else Color(0xFF7D243A),
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(0.75f).height(8.dp).clip(CircleShape),
                            color = accentColor,
                            trackColor = Color.White.copy(alpha = 0.8f),
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("अध्याय या विषय खोजें...") },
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
                    modifier = Modifier.weight(1f).testTag("highlights_search_input"),
                )
                FilterChip(
                    selected = bookmarksOnly,
                    onClick = onToggleBookmarksOnly,
                    label = { Text("सहेजे") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (bookmarksOnly) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    modifier = Modifier.height(52.dp).testTag("highlights_saved_chip"),
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.MenuBook,
                    title = stringResource(R.string.empty_highlights_title),
                    message = stringResource(R.string.empty_highlights_body),
                )
            }
        } else {
            items(filtered, key = { it.id }) { highlight ->
                HighlightChapterCard(
                    highlight = highlight,
                    onClick = { onOpenHighlight(highlight.id) },
                    onToggleBookmark = { onToggleBookmark(highlight) },
                    onToggleRevised = { onToggleRevised(highlight) },
                )
            }
        }
    }
}

@Composable
private fun SubjectSwitchTab(
    label: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(64.dp).clickable(onClick = onClick),
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HighlightChapterCard(
    highlight: HighlightEntity,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleRevised: () -> Unit,
) {
    val palette = subjectPalette(highlight.subjectEnum)
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    MetaPill(
                        text = highlight.weightage,
                        containerColor = palette.container,
                        contentColor = palette.accent,
                    )
                    MetaPill(text = highlight.priority)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleRevised) {
                        Icon(
                            imageVector = if (highlight.isRevised) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = stringResource(R.string.cd_revised),
                            tint = if (highlight.isRevised) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (highlight.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark),
                            tint = if (highlight.isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(
                text = highlight.chapter,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = highlight.unit,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = highlight.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "${highlight.keyPoints.size} प्रमुख NCERT बिंदु • खोलकर पढ़ें",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighlightDetailScreen(
    highlight: HighlightEntity,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleRevised: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val palette = subjectPalette(highlight.subjectEnum)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(highlight.subjectEnum.label + " विज्ञान हाइलाइट") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("highlight_detail_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (highlight.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark),
                            tint = if (highlight.isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = palette.container,
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetaPill(
                                text = highlight.weightage,
                                containerColor = Color.White.copy(alpha = 0.75f),
                                contentColor = palette.accent,
                            )
                            MetaPill(
                                text = highlight.priority,
                                containerColor = Color.White.copy(alpha = 0.75f),
                                contentColor = palette.accent,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = highlight.chapter,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = highlight.unit,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = highlight.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            item {
                Text(
                    text = "महत्वपूर्ण NCERT बिंदु",
                    style = MaterialTheme.typography.headlineMedium,
                )
            }

            items(highlight.keyPoints.withIndex().toList()) { (index, point) ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier.size(26.dp).clip(CircleShape).background(palette.container),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = point,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ReviewAmberBg,
                    shape = MaterialTheme.shapes.large,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Psychology,
                                contentDescription = null,
                                tint = ReviewAmber,
                            )
                            Text(
                                text = "याद रखने की ट्रिक",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF5C2F00),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = highlight.mnemonic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF422200),
                        )
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = WrongRedBg,
                    shape = MaterialTheme.shapes.large,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = WrongRed,
                            )
                            Text(
                                text = "सामान्य NEET परीक्षा जाल",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF6B1111),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = highlight.examTrap,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF501010),
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = onToggleRevised,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = if (highlight.isRevised) MaterialTheme.colorScheme.secondaryContainer else palette.accent,
                            contentColor = if (highlight.isRevised) MaterialTheme.colorScheme.onSecondaryContainer else Color.White,
                        ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("highlight_mark_revised_button"),
                ) {
                    Icon(
                        imageVector = if (highlight.isRevised) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (highlight.isRevised) "अध्याय दोहरा लिया गया ✓" else "अध्याय दोहराया गया चिह्नित करें",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
