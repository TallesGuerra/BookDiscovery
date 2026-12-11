package com.bookdiscovery.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bookdiscovery.data.AppResult
import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.toMessageRes
import com.bookdiscovery.ui.navigation.SearchRoute
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class SearchViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: BookRepository,
) : ViewModel() {

    /** Texto digitado na Home (vazio quando a Busca é aberta pela bottom bar). */
    private val initialQuery: String = savedStateHandle.toRoute<SearchRoute>().query

    private val _state = MutableStateFlow(SearchUiState(query = initialQuery))
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    // Começa com o texto da Home: a busca roda sozinha, sem a pessoa digitar de novo.
    private val queryFlow = MutableStateFlow(initialQuery)
    private var searchJob: Job? = null

    init {
        queryFlow
            .debounce(DEBOUNCE_MS)
            .distinctUntilChanged()
            .onEach(::search)
            .launchIn(viewModelScope)
    }

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.QueryChanged -> {
                _state.update { it.copy(query = action.query) }
                queryFlow.value = action.query
            }
            SearchAction.Retry -> search(_state.value.query)
        }
    }

    private fun search(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _state.update { it.copy(books = emptyList(), isLoading = false, errorRes = null) }
            return
        }
        searchJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorRes = null) }
            when (val result = repository.searchBooks(query)) {
                is AppResult.Success -> _state.update {
                    it.copy(books = result.data, isLoading = false)
                }
                is AppResult.Error -> _state.update {
                    it.copy(isLoading = false, errorRes = result.error.toMessageRes())
                }
            }
        }
    }

    private companion object {
        const val DEBOUNCE_MS = 500L
    }
}
