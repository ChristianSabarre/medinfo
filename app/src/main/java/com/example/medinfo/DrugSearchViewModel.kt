package com.example.medinfo.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.medinfo.DrugRepository
import com.example.medinfo.DrugCard

class DrugSearchViewModel : ViewModel() { // ui + business logic
    private val repository = DrugRepository()
// State variables: All UI state managed here
//private set means only ViewModel can modify, UI can only read
//mutableStateOf creates observable state for Compose
    var searchQuery by mutableStateOf("")
        private set

    var drugCards by mutableStateOf<List<DrugCard>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var hasSearched by mutableStateOf(false)
        private set

    // update function, updates the search query
    fun updateSearchQuery(query: String) {
        searchQuery = query
        // Clear error when user starts typing
        if (errorMessage != null) {
            errorMessage = null
        }
    }
// input validation, func to search druuuugs
    fun searchDrugs() {
        if (searchQuery.isBlank()) {
            errorMessage = "Please enter a medicine name"
            return
        }
//Launches coroutine in ViewModel scope
//Sets loading state and clears previous errors
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            hasSearched = true

            // calls repository search func (from drug.kt to) then handles success / failure responses
            try {
                repository.searchByMedicineName(searchQuery.trim())
                    .onSuccess { cards ->
                        drugCards = cards
                        if (cards.isEmpty()) {
                            errorMessage = "No results found for '$searchQuery'. Try searching for:\n• Brand names (e.g., Tylenol, Advil)\n• Generic names (e.g., Acetaminophen, Ibuprofen)\n• Check spelling and try different variations"
                        }
                    }
                    .onFailure { exception ->
                        drugCards = emptyList()
                        errorMessage = when {
                            exception.message?.contains("Network") == true ->
                                "Network error. Please check your internet connection and try again."
                            exception.message?.contains("404") == true ->
                                "No data found for '$searchQuery'. Try a different medicine name."
                            exception.message?.contains("429") == true ->
                                "Too many requests. Please wait a moment and try again."
                            else -> "Search failed: ${exception.message}"
                        }
                    }
            } catch (e: Exception) {
                drugCards = emptyList()
                errorMessage = "Unexpected error: ${e.message}"
            } finally {
                isLoading = false
            }

        }
    }

    // to remove error msg
    fun clearError() {
        errorMessage = null
    }

    // to reset the search state
    fun clearResults() {
        drugCards = emptyList()
        hasSearched = false
        errorMessage = null
    }

    // Helper valueeeeeeeeeeeeeeeeees
    val canSearch: Boolean
        get() = searchQuery.isNotBlank() && !isLoading

    val shouldShowEmptyState: Boolean
        get() = hasSearched && drugCards.isEmpty() && !isLoading && errorMessage == null
}