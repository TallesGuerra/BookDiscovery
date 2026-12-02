package com.example.bookdiscovery.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookdiscovery.core.AppResult
import com.example.bookdiscovery.domain.usecase.SearchBooksUseCase
import com.example.bookdiscovery.presentation.common.toMessageRes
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
    private val searchBooks: SearchBooksUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")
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
            when (val result = searchBooks(query)) {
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
