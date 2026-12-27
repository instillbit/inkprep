package com.example.ui.screens.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.SavedEntry
import com.example.data.model.UiState
import com.example.data.repository.QuestionRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedViewModel(
    private val repository: QuestionRepository,
    private val userId: String
) : ViewModel() {

    val entriesState: StateFlow<UiState<List<SavedEntry>>> = repository.observeBookmarks(userId)
        .map<List<SavedEntry>, UiState<List<SavedEntry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load saved items."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _selectedType = MutableStateFlow(SavedEntry.TYPE_BOOKMARK)
    val selectedType: StateFlow<String> = _selectedType.asStateFlow()

    fun selectType(type: String) {
        _selectedType.value = type
    }

    fun deleteEntry(entry: SavedEntry, onError: (String) -> Unit) {
        val targetId = entry.id.ifBlank { entry.questionId }
        viewModelScope.launch {
            repository.deleteSavedEntry(userId, targetId).onFailure {
                onError(it.message ?: "Could not remove saved item.")
            }
        }
    }
}
