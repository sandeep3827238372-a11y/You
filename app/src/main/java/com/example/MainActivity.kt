package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.NeetRepository
import com.example.ui.AppOverlay
import com.example.ui.MainTab
import com.example.ui.NeetViewModel
import com.example.ui.screens.HighlightDetailScreen
import com.example.ui.screens.HighlightsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PyqScreen
import com.example.ui.screens.TestAnalysisScreen
import com.example.ui.screens.TestPlayerScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.theme.NeetEssayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NeetEssayTheme {
                NeetEssayApp()
            }
        }
    }
}

private data class NavItem(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navItems =
    listOf(
        NavItem(MainTab.HOME, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        NavItem(MainTab.TESTS, Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_tests"),
        NavItem(MainTab.PYQ, Icons.Filled.HistoryEdu, Icons.Outlined.HistoryEdu, "nav_pyq"),
        NavItem(MainTab.HIGHLIGHTS, Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "nav_highlights"),
    )

@Composable
fun NeetEssayApp(vm: NeetViewModel = viewModel()) {
    val isReady by vm.isReady.collectAsStateWithLifecycle()
    val questions by vm.questions.collectAsStateWithLifecycle()
    val highlights by vm.highlights.collectAsStateWithLifecycle()
    val attempts by vm.attempts.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val overlay by vm.overlay.collectAsStateWithLifecycle()
    val activeSession by vm.activeSession.collectAsStateWithLifecycle()

    val pyqSubject by vm.pyqSubjectFilter.collectAsStateWithLifecycle()
    val pyqYear by vm.pyqYearFilter.collectAsStateWithLifecycle()
    val pyqSearch by vm.pyqSearch.collectAsStateWithLifecycle()
    val pyqBookmarksOnly by vm.pyqBookmarksOnly.collectAsStateWithLifecycle()

    val highlightSubject by vm.highlightSubject.collectAsStateWithLifecycle()
    val highlightSearch by vm.highlightSearch.collectAsStateWithLifecycle()
    val highlightBookmarksOnly by vm.highlightBookmarksOnly.collectAsStateWithLifecycle()
    val dailyPearlIndex by vm.dailyPearlIndex.collectAsStateWithLifecycle()

    val questionsById = remember(questions) { questions.associateBy { it.id } }

    if (!isReady && questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Handle full-screen overlay destinations cleanly
    when (val currentOverlay = overlay) {
        is AppOverlay.TestPlayer -> {
            val session = activeSession
            if (session != null) {
                TestPlayerScreen(
                    session = session,
                    allQuestionsById = questionsById,
                    onSelectAnswer = vm::selectAnswer,
                    onClearAnswer = vm::clearAnswer,
                    onToggleMarkReview = vm::toggleMarkForReview,
                    onToggleBookmark = vm::toggleQuestionBookmark,
                    onGoToQuestion = vm::goToQuestion,
                    onTogglePause = vm::togglePauseTest,
                    onSubmitTest = vm::submitActiveTest,
                    onExitTest = vm::dismissOverlay,
                )
                return
            }
        }
        is AppOverlay.TestAnalysis -> {
            val attempt = attempts.firstOrNull { it.id == currentOverlay.attemptId }
            if (attempt != null) {
                TestAnalysisScreen(
                    attempt = attempt,
                    allQuestionsById = questionsById,
                    onBack = vm::dismissOverlay,
                    onRetakeTest = { vm.retakeAttempt(attempt) },
                    onRetryMistakes = { vm.retryWrongFromAttempt(attempt) },
                    onToggleBookmark = vm::toggleQuestionBookmark,
                )
                return
            }
        }
        is AppOverlay.HighlightDetail -> {
            val highlight = highlights.firstOrNull { it.id == currentOverlay.highlightId }
            if (highlight != null) {
                HighlightDetailScreen(
                    highlight = highlight,
                    onBack = vm::dismissOverlay,
                    onToggleBookmark = { vm.toggleHighlightBookmark(highlight) },
                    onToggleRevised = { vm.toggleHighlightRevised(highlight) },
                )
                return
            }
        }
        AppOverlay.None -> Unit
    }

    val filteredPyqs =
        remember(questions, pyqSubject, pyqYear, pyqSearch, pyqBookmarksOnly) {
            vm.filterQuestions(questions, pyqSubject, pyqYear, pyqSearch, pyqBookmarksOnly)
        }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp

        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(
                modifier = contentModifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                    when (selectedTab) {
                        MainTab.HOME ->
                            HomeScreen(
                                questions = questions,
                                highlights = highlights,
                                attempts = attempts,
                                dailyPearlIndex = dailyPearlIndex,
                                onStartQuickMock = {
                                    NeetRepository.buildMockTemplates().firstOrNull()?.let(vm::startTemplateTest)
                                },
                                onOpenTests = { vm.selectTab(MainTab.TESTS) },
                                onOpenPyq = { vm.selectTab(MainTab.PYQ) },
                                onOpenHighlights = { subject -> vm.openHighlightsFor(subject) },
                                onOpenAttemptAnalysis = vm::openAttemptAnalysis,
                                onNextPearl = vm::nextDailyPearl,
                            )
                        MainTab.TESTS ->
                            TestsScreen(
                                questions = questions,
                                attempts = attempts,
                                onStartTemplate = vm::startTemplateTest,
                                onStartYearPaper = vm::startYearPaper,
                                onStartCustomTest = { title, selected, mins ->
                                    vm.startCustomTest(title, selected, mins)
                                },
                                onOpenAttemptAnalysis = vm::openAttemptAnalysis,
                                onDeleteAttempt = vm::deleteAttempt,
                            )
                        MainTab.PYQ ->
                            PyqScreen(
                                filteredQuestions = filteredPyqs,
                                subjectFilter = pyqSubject,
                                yearFilter = pyqYear,
                                searchQuery = pyqSearch,
                                bookmarksOnly = pyqBookmarksOnly,
                                onSubjectChange = vm::setPyqSubjectFilter,
                                onYearChange = vm::setPyqYearFilter,
                                onSearchChange = vm::setPyqSearch,
                                onToggleBookmarksOnly = vm::togglePyqBookmarksOnly,
                                onToggleQuestionBookmark = vm::toggleQuestionBookmark,
                                onPracticeFiltered = {
                                    val label =
                                        if (pyqYear != null) "PYQ $pyqYear • ${pyqSubject.label}"
                                        else "PYQ ${pyqSubject.label} अभ्यास"
                                    vm.startCustomTest(
                                        title = label,
                                        selectedQuestions = filteredPyqs.take(30),
                                        durationMinutes = (filteredPyqs.take(30).size * 1.25f).toInt().coerceAtLeast(5),
                                        mode = "PYQ_PRACTICE",
                                    )
                                },
                            )
                        MainTab.HIGHLIGHTS ->
                            HighlightsScreen(
                                allHighlights = highlights,
                                selectedSubject = highlightSubject,
                                searchQuery = highlightSearch,
                                bookmarksOnly = highlightBookmarksOnly,
                                onSelectSubject = vm::setHighlightSubject,
                                onSearchChange = vm::setHighlightSearch,
                                onToggleBookmarksOnly = vm::toggleHighlightBookmarksOnly,
                                onOpenHighlight = vm::openHighlightDetail,
                                onToggleBookmark = vm::toggleHighlightBookmark,
                                onToggleRevised = vm::toggleHighlightRevised,
                            )
                    }
                }
            }
        }

        if (isExpanded) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label,
                                    )
                                },
                                label = { Text(item.tab.label) },
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                    mainContent(Modifier.weight(1f))
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label,
                                    )
                                },
                                label = { Text(item.tab.label) },
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                mainContent(
                    Modifier.padding(innerPadding).windowInsetsPadding(WindowInsets(0))
                )
            }
        }
    }
}
