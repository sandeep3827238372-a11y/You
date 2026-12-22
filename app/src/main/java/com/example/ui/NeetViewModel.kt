package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveTestSession
import com.example.data.HighlightEntity
import com.example.data.MockTestTemplate
import com.example.data.NeetEssayDatabase
import com.example.data.NeetRepository
import com.example.data.QuestionEntity
import com.example.data.Subject
import com.example.data.SubjectFilter
import com.example.data.TestAttemptEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    HOME("होम"),
    TESTS("टेस्ट"),
    PYQ("PYQs"),
    HIGHLIGHTS("नोट्स"),
}

sealed interface AppOverlay {
    data object None : AppOverlay
    data object TestPlayer : AppOverlay
    data class TestAnalysis(val attemptId: Long) : AppOverlay
    data class HighlightDetail(val highlightId: Int) : AppOverlay
}

class NeetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NeetRepository

    val questions: StateFlow<List<QuestionEntity>>
    val highlights: StateFlow<List<HighlightEntity>>
    val attempts: StateFlow<List<TestAttemptEntity>>

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _overlay = MutableStateFlow<AppOverlay>(AppOverlay.None)
    val overlay: StateFlow<AppOverlay> = _overlay.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveTestSession?>(null)
    val activeSession: StateFlow<ActiveTestSession?> = _activeSession.asStateFlow()

    // PYQ filter state
    private val _pyqSubjectFilter = MutableStateFlow(SubjectFilter.ALL)
    val pyqSubjectFilter: StateFlow<SubjectFilter> = _pyqSubjectFilter.asStateFlow()

    private val _pyqYearFilter = MutableStateFlow<Int?>(null)
    val pyqYearFilter: StateFlow<Int?> = _pyqYearFilter.asStateFlow()

    private val _pyqSearch = MutableStateFlow("")
    val pyqSearch: StateFlow<String> = _pyqSearch.asStateFlow()

    private val _pyqBookmarksOnly = MutableStateFlow(false)
    val pyqBookmarksOnly: StateFlow<Boolean> = _pyqBookmarksOnly.asStateFlow()

    // Highlights filter state
    private val _highlightSubject = MutableStateFlow(Subject.BOTANY)
    val highlightSubject: StateFlow<Subject> = _highlightSubject.asStateFlow()

    private val _highlightSearch = MutableStateFlow("")
    val highlightSearch: StateFlow<String> = _highlightSearch.asStateFlow()

    private val _highlightBookmarksOnly = MutableStateFlow(false)
    val highlightBookmarksOnly: StateFlow<Boolean> = _highlightBookmarksOnly.asStateFlow()

    private val _dailyPearlIndex = MutableStateFlow(0)
    val dailyPearlIndex: StateFlow<Int> = _dailyPearlIndex.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private var timerJob: Job? = null

    init {
        val db = NeetEssayDatabase.getInstance(application)
        repository = NeetRepository(db.neetDao())

        questions =
            repository.allQuestions.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )
        highlights =
            repository.allHighlights.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )
        attempts =
            repository.allAttempts.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun openHighlightsFor(subject: Subject) {
        _highlightSubject.value = subject
        _highlightBookmarksOnly.value = false
        _selectedTab.value = MainTab.HIGHLIGHTS
    }

    fun nextDailyPearl() {
        val total = NeetRepository.dailyPearls.size
        _dailyPearlIndex.value = (_dailyPearlIndex.value + 1) % total
    }

    fun setPyqSubjectFilter(filter: SubjectFilter) {
        _pyqSubjectFilter.value = filter
    }

    fun setPyqYearFilter(year: Int?) {
        _pyqYearFilter.value = year
    }

    fun setPyqSearch(query: String) {
        _pyqSearch.value = query
    }

    fun togglePyqBookmarksOnly() {
        _pyqBookmarksOnly.update { !it }
    }

    fun setHighlightSubject(subject: Subject) {
        _highlightSubject.value = subject
    }

    fun setHighlightSearch(query: String) {
        _highlightSearch.value = query
    }

    fun toggleHighlightBookmarksOnly() {
        _highlightBookmarksOnly.update { !it }
    }

    fun openHighlightDetail(highlightId: Int) {
        _overlay.value = AppOverlay.HighlightDetail(highlightId)
    }

    fun openAttemptAnalysis(attemptId: Long) {
        _overlay.value = AppOverlay.TestAnalysis(attemptId)
    }

    fun dismissOverlay() {
        if (_overlay.value is AppOverlay.TestPlayer) {
            stopTimer()
            _activeSession.value = null
        }
        _overlay.value = AppOverlay.None
    }

    fun toggleQuestionBookmark(question: QuestionEntity) {
        viewModelScope.launch {
            repository.setQuestionBookmark(question.id, !question.isBookmarked)
        }
    }

    fun toggleHighlightBookmark(highlight: HighlightEntity) {
        viewModelScope.launch {
            repository.setHighlightBookmark(highlight.id, !highlight.isBookmarked)
        }
    }

    fun toggleHighlightRevised(highlight: HighlightEntity) {
        viewModelScope.launch {
            repository.setHighlightRevised(highlight.id, !highlight.isRevised)
        }
    }

    fun deleteAttempt(attemptId: Long) {
        viewModelScope.launch {
            repository.deleteAttempt(attemptId)
            if ((_overlay.value as? AppOverlay.TestAnalysis)?.attemptId == attemptId) {
                _overlay.value = AppOverlay.None
            }
        }
    }

    // ==================== TEST ENGINE ====================

    fun startTemplateTest(template: MockTestTemplate) {
        val pool = filterQuestions(questions.value, template.subjectFilter, template.yearFilter)
        val picked =
            if (template.subjectFilter == SubjectFilter.ALL && template.yearFilter == null) {
                // Balanced selection across Botany, Zoology, Chemistry, Physics
                val perSubj = (template.questionCount / 4).coerceAtLeast(1)
                val balanced =
                    Subject.entries.flatMap { s ->
                        pool.filter { it.subjectEnum == s }.shuffled().take(perSubj)
                    }
                val remaining =
                    (pool - balanced.toSet()).shuffled().take((template.questionCount - balanced.size).coerceAtLeast(0))
                (balanced + remaining).sortedBy { it.subjectEnum.ordinal }
            } else {
                pool.shuffled().take(template.questionCount)
            }
        if (picked.isEmpty()) return
        beginSession(
            title = template.title,
            mode = template.mode,
            questionsList = picked,
            durationMinutes = template.durationMinutes,
        )
    }

    fun startYearPaper(year: Int) {
        val pool = questions.value.filter { it.year == year }.sortedBy { it.subjectEnum.ordinal }
        if (pool.isEmpty()) return
        beginSession(
            title = "NEET $year PYQ पेपर",
            mode = "YEAR_PAPER",
            questionsList = pool,
            durationMinutes = (pool.size * 1.25f).toInt().coerceAtLeast(12),
        )
    }

    fun startCustomTest(
        title: String,
        selectedQuestions: List<QuestionEntity>,
        durationMinutes: Int,
        mode: String = "CUSTOM",
    ) {
        if (selectedQuestions.isEmpty()) return
        beginSession(
            title = title,
            mode = mode,
            questionsList = selectedQuestions,
            durationMinutes = durationMinutes.coerceAtLeast(5),
        )
    }

    fun retakeAttempt(attempt: TestAttemptEntity) {
        val map = questions.value.associateBy { it.id }
        val qList = NeetRepository.parseQuestionIds(attempt.questionIdsCsv).mapNotNull { map[it] }
        if (qList.isEmpty()) return
        beginSession(
            title = attempt.title,
            mode = attempt.mode,
            questionsList = qList,
            durationMinutes = (attempt.durationSeconds / 60).coerceAtLeast(5),
        )
    }

    fun retryWrongFromAttempt(attempt: TestAttemptEntity) {
        val map = questions.value.associateBy { it.id }
        val selected = NeetRepository.decodeAnswers(attempt.answersEncoded)
        val wrongOrSkipped =
            NeetRepository.parseQuestionIds(attempt.questionIdsCsv)
                .mapNotNull { map[it] }
                .filter { q ->
                    val ans = selected[q.id]
                    ans == null || ans != q.correctIndex
                }
        if (wrongOrSkipped.isEmpty()) return
        beginSession(
            title = "गलतियाँ दोहराएँ • ${attempt.title}",
            mode = "RETRY",
            questionsList = wrongOrSkipped,
            durationMinutes = (wrongOrSkipped.size * 1.25f).toInt().coerceAtLeast(5),
        )
    }

    private fun beginSession(
        title: String,
        mode: String,
        questionsList: List<QuestionEntity>,
        durationMinutes: Int,
    ) {
        val durationSec = durationMinutes * 60
        _activeSession.value =
            ActiveTestSession(
                title = title,
                mode = mode,
                questions = questionsList,
                durationSeconds = durationSec,
                remainingSeconds = durationSec,
                currentIndex = 0,
                selectedAnswers = emptyMap(),
                markedForReview = emptySet(),
                visitedIndices = setOf(0),
                isPaused = false,
            )
        _overlay.value = AppOverlay.TestPlayer
        startTimer()
    }

    private fun startTimer() {
        stopTimer()
        timerJob =
            viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val current = _activeSession.value ?: break
                    if (current.isPaused) continue
                    if (current.remainingSeconds <= 1) {
                        _activeSession.update { it?.copy(remainingSeconds = 0) }
                        submitActiveTest()
                        break
                    } else {
                        _activeSession.update { it?.copy(remainingSeconds = it.remainingSeconds - 1) }
                    }
                }
            }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun togglePauseTest() {
        _activeSession.update { it?.copy(isPaused = !it.isPaused) }
    }

    fun goToQuestion(index: Int) {
        _activeSession.update { session ->
            if (session == null || index !in session.questions.indices) return@update session
            session.copy(currentIndex = index, visitedIndices = session.visitedIndices + index)
        }
    }

    fun selectAnswer(questionId: Int, optionIndex: Int) {
        _activeSession.update { session ->
            session?.copy(selectedAnswers = session.selectedAnswers + (questionId to optionIndex))
        }
    }

    fun clearAnswer(questionId: Int) {
        _activeSession.update { session ->
            session?.copy(selectedAnswers = session.selectedAnswers - questionId)
        }
    }

    fun toggleMarkForReview(questionId: Int) {
        _activeSession.update { session ->
            if (session == null) return@update null
            val updated =
                if (questionId in session.markedForReview) session.markedForReview - questionId
                else session.markedForReview + questionId
            session.copy(markedForReview = updated)
        }
    }

    fun submitActiveTest() {
        val session = _activeSession.value ?: return
        stopTimer()

        var correct = 0
        var wrong = 0
        var skipped = 0
        session.questions.forEach { q ->
            val sel = session.selectedAnswers[q.id]
            when {
                sel == null -> skipped++
                sel == q.correctIndex -> correct++
                else -> wrong++
            }
        }
        val attempted = correct + wrong
        val score = (correct * 4) - wrong
        val maxScore = session.questions.size * 4
        val accuracy = if (attempted == 0) 0 else ((correct * 100f) / attempted).toInt()
        val timeTaken = (session.durationSeconds - session.remainingSeconds).coerceAtLeast(1)

        val attempt =
            TestAttemptEntity(
                title = session.title,
                mode = session.mode,
                totalQuestions = session.questions.size,
                correctCount = correct,
                wrongCount = wrong,
                skippedCount = skipped,
                score = score,
                maxScore = maxScore,
                accuracyPercent = accuracy,
                timeTakenSeconds = timeTaken,
                durationSeconds = session.durationSeconds,
                questionIdsCsv = session.questions.joinToString(",") { it.id.toString() },
                answersEncoded = NeetRepository.encodeAnswers(session.selectedAnswers, session.questions),
                completedAt = System.currentTimeMillis(),
            )

        viewModelScope.launch {
            val insertedId = repository.saveAttempt(attempt)
            _activeSession.value = null
            _overlay.value = AppOverlay.TestAnalysis(insertedId)
        }
    }

    fun filterQuestions(
        source: List<QuestionEntity>,
        subjectFilter: SubjectFilter,
        yearFilter: Int?,
        searchQuery: String = "",
        bookmarksOnly: Boolean = false,
    ): List<QuestionEntity> {
        val q = searchQuery.trim().lowercase()
        return source.filter { item ->
            val matchSubject =
                when (subjectFilter) {
                    SubjectFilter.ALL -> true
                    SubjectFilter.BIOLOGY ->
                        item.subjectEnum == Subject.BOTANY || item.subjectEnum == Subject.ZOOLOGY
                    SubjectFilter.BOTANY -> item.subjectEnum == Subject.BOTANY
                    SubjectFilter.ZOOLOGY -> item.subjectEnum == Subject.ZOOLOGY
                    SubjectFilter.CHEMISTRY -> item.subjectEnum == Subject.CHEMISTRY
                    SubjectFilter.PHYSICS -> item.subjectEnum == Subject.PHYSICS
                }
            val matchYear = yearFilter == null || item.year == yearFilter
            val matchBookmark = !bookmarksOnly || item.isBookmarked
            val matchQuery =
                q.isEmpty() ||
                    item.questionText.lowercase().contains(q) ||
                    item.chapter.lowercase().contains(q) ||
                    item.explanation.lowercase().contains(q)
            matchSubject && matchYear && matchBookmark && matchQuery
        }
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
