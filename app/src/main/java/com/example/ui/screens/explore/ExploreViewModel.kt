package com.example.ui.screens.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppStats
import com.example.data.model.SubjectTaxonomy
import com.example.data.model.UiState
import com.example.data.repository.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExploreData(
    val stats: AppStats = AppStats(),
    val subjects: List<SubjectTaxonomy> = emptyList()
)

class ExploreViewModel(
    private val repository: QuestionRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<ExploreData>>(UiState.Loading)
    val state: StateFlow<UiState<ExploreData>> = _state.asStateFlow()

    private val _selectedSection = MutableStateFlow("ALL")
    val selectedSection: StateFlow<String> = _selectedSection.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadCatalog(forceRefresh = false)
    }

    fun loadCatalog(forceRefresh: Boolean) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            val statsResult = repository.getAppStats(forceRefresh)
            val subjectsResult = repository.getSubjects(forceRefresh)

            val subjectsError = subjectsResult.exceptionOrNull()
            if (subjectsError != null) {
                _state.value = UiState.Error(
                    subjectsError.message ?: "Unable to load subjects from Firestore."
                )
                return@launch
            }

            val stats = statsResult.getOrElse { AppStats() }
            val subjects = subjectsResult.getOrElse { emptyList() }
            _state.value = UiState.Success(ExploreData(stats = stats, subjects = subjects))
        }
    }

    fun selectSection(section: String) {
        _selectedSection.value = section
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun findSubject(slug: String): SubjectTaxonomy? {
        val current = _state.value as? UiState.Success ?: return null
        return current.data.subjects.firstOrNull { it.subjectSlug == slug }
    }
}
