package com.example.medinfo.ui.search

import com.example.medinfo.domain.model.DrugCard
import com.example.medinfo.domain.model.DrugError

/**
 * Everything the search screen renders, in one immutable value.
 *
 * Replaces the five independent `mutableStateOf` fields the screen used to read, which allowed
 * combinations that should never happen — loading *and* showing an error, or results still on
 * screen next to an empty-state message.
 */
data class DrugSearchUiState(
    val query: String = "",
    val search: SearchState = SearchState.Idle,
) {
    val isLoading: Boolean
        get() = search is SearchState.Loading

    val canSearch: Boolean
        get() = query.isNotBlank() && !isLoading
}

sealed interface SearchState {
    /** Nothing searched yet. */
    data object Idle : SearchState

    data object Loading : SearchState

    data class Success(val drugs: List<DrugCard>) : SearchState

    /** The call succeeded but matched nothing. */
    data class Empty(val query: String) : SearchState

    data class Error(val error: DrugError) : SearchState
}
