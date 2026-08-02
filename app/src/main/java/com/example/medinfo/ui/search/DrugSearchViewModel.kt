package com.example.medinfo.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medinfo.domain.model.DrugResult
import com.example.medinfo.domain.repository.DrugRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DrugSearchViewModel @Inject constructor(
    private val repository: DrugRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DrugSearchUiState())
    val uiState: StateFlow<DrugSearchUiState> = _uiState.asStateFlow()

    /**
     * Held so a new search cancels the one in flight. Previously every tap launched another
     * coroutine, and whichever finished last won — so a slow search for an old query could
     * overwrite the results of a newer one.
     */
    private var searchJob: Job? = null

    fun updateQuery(query: String) {
        _uiState.update { state ->
            // Clear a stale error as soon as the user starts typing again.
            val search = if (state.search is SearchState.Error) SearchState.Idle else state.search
            state.copy(query = query, search = search)
        }
    }

    fun search() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) return

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(search = SearchState.Loading) }

            val result = repository.searchByMedicineName(query)

            _uiState.update { state ->
                state.copy(
                    search = when (result) {
                        is DrugResult.Success -> if (result.data.isEmpty()) {
                            SearchState.Empty(query)
                        } else {
                            SearchState.Success(result.data)
                        }

                        is DrugResult.Failure -> SearchState.Error(result.error)
                    }
                )
            }
        }
    }

    fun clearError() {
        _uiState.update { state ->
            if (state.search is SearchState.Error) state.copy(search = SearchState.Idle) else state
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.value = DrugSearchUiState()
    }
}
