package com.example.medinfo.ui.search

import com.example.medinfo.FakeDrugRepository
import com.example.medinfo.MainDispatcherRule
import com.example.medinfo.domain.model.DrugError
import com.example.medinfo.domain.model.DrugResult
import com.example.medinfo.drugCard
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DrugSearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeDrugRepository()
    private fun viewModel() = DrugSearchViewModel(repository)

    @Test
    fun `starts idle with an empty query`() {
        val state = viewModel().uiState.value

        assertEquals("", state.query)
        assertEquals(SearchState.Idle, state.search)
        assertFalse(state.canSearch)
    }

    @Test
    fun `cannot search while the query is blank`() = runTest {
        val viewModel = viewModel()

        viewModel.updateQuery("   ")
        assertFalse(viewModel.uiState.value.canSearch)

        viewModel.search()
        advanceUntilIdle()

        assertEquals(0, repository.searchCount)
        assertEquals(SearchState.Idle, viewModel.uiState.value.search)
    }

    @Test
    fun `successful search emits results`() = runTest {
        val cards = listOf(drugCard(id = "ibuprofen"))
        repository.nextResult = DrugResult.Success(cards)

        val viewModel = viewModel()
        viewModel.updateQuery("ibuprofen")
        viewModel.search()
        advanceUntilIdle()

        val search = viewModel.uiState.value.search
        assertTrue(search is SearchState.Success)
        assertEquals(cards, (search as SearchState.Success).drugs)
    }

    @Test
    fun `query is trimmed before it reaches the repository`() = runTest {
        val viewModel = viewModel()
        viewModel.updateQuery("  aspirin  ")
        viewModel.search()
        advanceUntilIdle()

        assertEquals("aspirin", repository.lastQuery)
    }

    @Test
    fun `empty result set maps to the empty state, not an error`() = runTest {
        repository.nextResult = DrugResult.Success(emptyList())

        val viewModel = viewModel()
        viewModel.updateQuery("notadrug")
        viewModel.search()
        advanceUntilIdle()

        val search = viewModel.uiState.value.search
        assertTrue(search is SearchState.Empty)
        assertEquals("notadrug", (search as SearchState.Empty).query)
    }

    @Test
    fun `failure is surfaced as a typed error`() = runTest {
        repository.nextResult = DrugResult.Failure(DrugError.RateLimited)

        val viewModel = viewModel()
        viewModel.updateQuery("aspirin")
        viewModel.search()
        advanceUntilIdle()

        val search = viewModel.uiState.value.search
        assertTrue(search is SearchState.Error)
        assertEquals(DrugError.RateLimited, (search as SearchState.Error).error)
    }

    @Test
    fun `typing clears a previous error but keeps other states`() = runTest {
        repository.nextResult = DrugResult.Failure(DrugError.Network)

        val viewModel = viewModel()
        viewModel.updateQuery("aspirin")
        viewModel.search()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.search is SearchState.Error)

        viewModel.updateQuery("aspirins")

        assertEquals(SearchState.Idle, viewModel.uiState.value.search)
    }

    @Test
    fun `a new search cancels the one in flight`() = runTest {
        repository.nextResult = DrugResult.Success(listOf(drugCard(id = "first")))

        val viewModel = viewModel()
        viewModel.updateQuery("first")
        viewModel.search()

        // Second search is requested before the first coroutine has had a chance to run.
        repository.nextResult = DrugResult.Success(listOf(drugCard(id = "second")))
        viewModel.updateQuery("second")
        viewModel.search()
        advanceUntilIdle()

        val search = viewModel.uiState.value.search as SearchState.Success
        assertEquals("second", search.drugs.single().id)
        assertEquals(1, repository.searchCount)
    }

    @Test
    fun `clearSearch resets to the initial state`() = runTest {
        repository.nextResult = DrugResult.Success(listOf(drugCard()))

        val viewModel = viewModel()
        viewModel.updateQuery("ibuprofen")
        viewModel.search()
        advanceUntilIdle()

        viewModel.clearSearch()

        assertEquals(DrugSearchUiState(), viewModel.uiState.value)
    }
}
