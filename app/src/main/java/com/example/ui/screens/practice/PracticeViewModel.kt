package com.example.ui.screens.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.PracticeLaunch
import com.example.data.model.Question
import com.example.data.model.SavedEntry
import com.example.data.model.sanitizeFirestoreId
import com.example.data.repository.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PracticeMode {
    TEST,
    INSTANT
}

data class EvaluationResult(
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val score: Double,
    val maxScore: Double,
    val accuracyPercent: Int,
    val negativeMarking: Boolean
)

data class PracticeUiState(
    val title: String = "Practice Set",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val flaggedIndices: Set<Int> = emptySet(),
    val bookmarkedDocIds: Set<String> = emptySet(),
    val mode: PracticeMode = PracticeMode.TEST,
    val isEvaluated: Boolean = false,
    val evaluation: EvaluationResult? = null,
    val hasMore: Boolean = false,
    val isLoadingNextChunk: Boolean = false,
    val chunkSize: Int = 10,
    val negativeMarking: Boolean = true,
    val isPyqMode: Boolean = false,
    val lastQuestionIndex: Int? = null,
    val lastExamYear: Int? = null,
    val snackbarMessage: String? = null
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentIndex)

    val hasUnsubmittedMarks: Boolean
        get() = !isEvaluated && selectedAnswers.isNotEmpty()
}

class PracticeViewModel(
    private val repository: QuestionRepository,
    private val userId: String,
    private val launch: PracticeLaunch,
    private val chunkSize: Int,
    private val negativeMarking: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PracticeUiState(
            title = when (launch) {
                is PracticeLaunch.Topic -> launch.topicName
                is PracticeLaunch.Pyq -> launch.title
                is PracticeLaunch.Mistakes -> "Mistake Drill"
            },
            chunkSize = chunkSize,
            negativeMarking = negativeMarking,
            isPyqMode = launch is PracticeLaunch.Pyq
        )
    )
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        observeBookmarks()
        loadInitialChunk()
    }

    private fun observeBookmarks() {
        viewModelScope.launch {
            try {
                repository.observeBookmarks(userId).collect { entries ->
                    val bookmarked = entries
                        .filter { it.type == SavedEntry.TYPE_BOOKMARK }
                        .map { sanitizeFirestoreId(it.questionId) }
                        .toSet()
                    _uiState.update { it.copy(bookmarkedDocIds = bookmarked) }
                }
            } catch (_: Exception) {
                // Bookmark indicator degrades gracefully if offline/unreadable
            }
        }
    }

    fun loadInitialChunk() {
        when (launch) {
            is PracticeLaunch.Mistakes -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        questions = launch.questions.take(15),
                        currentIndex = 0,
                        selectedAnswers = emptyMap(),
                        flaggedIndices = emptySet(),
                        isEvaluated = false,
                        evaluation = null,
                        hasMore = false
                    )
                }
            }
            is PracticeLaunch.Topic -> fetchChunk(startAfterIndex = null, startAfterYear = null, isNext = false)
            is PracticeLaunch.Pyq -> fetchChunk(startAfterIndex = null, startAfterYear = null, isNext = false)
        }
    }

    fun loadNextChunk() {
        val s = _uiState.value
        if (!s.hasMore || s.isLoadingNextChunk) return
        fetchChunk(
            startAfterIndex = s.lastQuestionIndex,
            startAfterYear = s.lastExamYear,
            isNext = true
        )
    }

    private fun fetchChunk(startAfterIndex: Int?, startAfterYear: Int?, isNext: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                if (isNext) it.copy(isLoadingNextChunk = true, errorMessage = null)
                else it.copy(isLoading = true, errorMessage = null)
            }

            val result = when (launch) {
                is PracticeLaunch.Topic -> repository.getTopicChunk(
                    subjectSlug = launch.subjectSlug,
                    topicSlug = launch.topicSlug,
                    chunkSize = chunkSize,
                    startAfterQuestionIndex = startAfterIndex
                )
                is PracticeLaunch.Pyq -> repository.getPyqChunk(
                    section = launch.section,
                    examYear = launch.examYear,
                    chunkSize = chunkSize,
                    lastExamYear = startAfterYear,
                    lastQuestionIndex = startAfterIndex
                )
                is PracticeLaunch.Mistakes -> Result.failure(IllegalStateException("No pagination for mistakes"))
            }

            result.fold(
                onSuccess = { page ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingNextChunk = false,
                            questions = page.questions,
                            currentIndex = 0,
                            selectedAnswers = emptyMap(),
                            flaggedIndices = emptySet(),
                            isEvaluated = false,
                            evaluation = null,
                            hasMore = page.hasMore,
                            lastQuestionIndex = page.lastQuestionIndex,
                            lastExamYear = page.lastExamYear,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingNextChunk = false,
                            errorMessage = error.message ?: "Failed to load practice set.",
                            snackbarMessage = if (isNext) "Could not load the next set." else null
                        )
                    }
                }
            )
        }
    }

    fun selectOption(optionIndex: Int) {
        _uiState.update { state ->
            if (state.isEvaluated) return@update state
            val qIdx = state.currentIndex
            val currentSelection = state.selectedAnswers[qIdx]
            if (state.mode == PracticeMode.INSTANT && currentSelection != null) {
                return@update state
            }
            val updated = state.selectedAnswers.toMutableMap()
            if (state.mode == PracticeMode.TEST && currentSelection == optionIndex) {
                updated.remove(qIdx)
            } else {
                updated[qIdx] = optionIndex
            }
            state.copy(selectedAnswers = updated)
        }
    }

    fun toggleMode(mode: PracticeMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun jumpTo(index: Int) {
        _uiState.update { state ->
            if (index in state.questions.indices) state.copy(currentIndex = index) else state
        }
    }

    fun goPrev() {
        _uiState.update { state ->
            if (state.currentIndex > 0) state.copy(currentIndex = state.currentIndex - 1) else state
        }
    }

    fun goNext() {
        _uiState.update { state ->
            if (state.currentIndex < state.questions.lastIndex) {
                state.copy(currentIndex = state.currentIndex + 1)
            } else {
                state
            }
        }
    }

    fun toggleFlagCurrent() {
        _uiState.update { state ->
            val idx = state.currentIndex
            val updated = state.flaggedIndices.toMutableSet()
            if (!updated.add(idx)) updated.remove(idx)
            state.copy(flaggedIndices = updated)
        }
    }

    fun toggleBookmarkCurrent() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        val docId = sanitizeFirestoreId(question.id)
        val currentlyBookmarked = docId in state.bookmarkedDocIds

        viewModelScope.launch {
            val result = if (currentlyBookmarked) {
                repository.deleteSavedEntry(userId, docId)
            } else {
                repository.saveEntry(userId, question, SavedEntry.TYPE_BOOKMARK)
            }
            result.fold(
                onSuccess = {
                    _uiState.update {
                        val nextSet = it.bookmarkedDocIds.toMutableSet()
                        if (currentlyBookmarked) nextSet.remove(docId) else nextSet.add(docId)
                        it.copy(
                            bookmarkedDocIds = nextSet,
                            snackbarMessage = if (currentlyBookmarked) "Removed bookmark" else "Saved to bookmarks"
                        )
                    }
                },
                onFailure = {
                    _uiState.update { it.copy(snackbarMessage = "Could not update bookmark.") }
                }
            )
        }
    }

    fun evaluateSet() {
        val state = _uiState.value
        if (state.isEvaluated || state.questions.isEmpty()) return

        var correct = 0
        var wrong = 0
        var skipped = 0
        val wrongQuestions = mutableListOf<Question>()

        state.questions.forEachIndexed { idx, question ->
            val chosen = state.selectedAnswers[idx]
            val right = question.resolvedAnswerIndex
            when {
                chosen == null -> skipped++
                chosen == right -> correct++
                else -> {
                    wrong++
                    wrongQuestions.add(question)
                }
            }
        }

        val perCorrect = if (state.negativeMarking) 2.0 else 1.0
        val perWrong = if (state.negativeMarking) 0.66 else 0.0
        val rawScore = (correct * perCorrect) - (wrong * perWrong)
        val roundedScore = (rawScore * 100.0).roundToInt() / 100.0
        val maxScore = state.questions.size * perCorrect
        val accuracy = if (state.questions.isEmpty()) 0 else {
            ((correct.toDouble() / state.questions.size.toDouble()) * 100.0).roundToInt()
        }

        val evaluation = EvaluationResult(
            totalQuestions = state.questions.size,
            correctCount = correct,
            wrongCount = wrong,
            skippedCount = skipped,
            score = roundedScore,
            maxScore = maxScore,
            accuracyPercent = accuracy,
            negativeMarking = state.negativeMarking
        )

        _uiState.update {
            it.copy(
                isEvaluated = true,
                evaluation = evaluation
            )
        }

        val subjectSlug = when (launch) {
            is PracticeLaunch.Topic -> launch.subjectSlug
            is PracticeLaunch.Pyq -> launch.section.lowercase()
            is PracticeLaunch.Mistakes -> "mistakes"
        }
        val topicSlug = when (launch) {
            is PracticeLaunch.Topic -> launch.topicSlug
            is PracticeLaunch.Pyq -> launch.examYear?.toString() ?: "all-years"
            is PracticeLaunch.Mistakes -> "drill"
        }

        viewModelScope.launch {
            repository.recordAttempt(
                userId = userId,
                subjectSlug = subjectSlug,
                topicSlug = topicSlug,
                topicName = state.title,
                totalQuestions = state.questions.size,
                correctCount = correct,
                wrongCount = wrong,
                skippedCount = skipped,
                score = roundedScore,
                maxScore = maxScore,
                pyqSet = state.isPyqMode,
                negativeMarking = state.negativeMarking
            )
            if (wrongQuestions.isNotEmpty()) {
                repository.logMistakesBatch(userId, wrongQuestions)
            }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
