package com.bookdiscovery.ui.search

import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.data.remote.dto.AuthorDto
import com.bookdiscovery.data.remote.dto.BookDocDto
import com.bookdiscovery.data.remote.dto.SearchResponseDto
import com.bookdiscovery.data.remote.dto.WorkDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    /** Para cada texto: 2 páginas cheias e 1 incompleta. A página em failingPage dá erro de rede. */
    private class PagedApi : OpenLibraryApi {
        val requests = mutableListOf<Pair<String, Int>>()
        var failingPage: Int? = null

        override suspend fun searchBooks(
            query: String,
            page: Int,
            limit: Int,
            sort: String?,
            lang: String,
            fields: String,
        ): SearchResponseDto {
            requests += query to page
            if (page == failingPage) throw IOException("sem rede")
            val ids = when (page) {
                1 -> 1..20
                2 -> 21..40
                3 -> 36..45 // repete 36..40 da página anterior
                else -> IntRange.EMPTY
            }
            return SearchResponseDto(
                docs = ids.map { BookDocDto(key = "/works/OL$query${it}W", title = "$query $it") },
            )
        }

        override suspend fun getWork(id: String): WorkDto = error("não usado")
        override suspend fun getAuthor(id: String): AuthorDto = error("não usado")
    }

    private val dispatcher = StandardTestDispatcher()
    private val api = PagedApi()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(query: String = "tolkien") =
        SearchViewModel(
            initialQuery = query,
            repository = BookRepository(api, ioDispatcher = dispatcher),
        ).also { advanceUntilIdle() }

    @Test
    fun `query from Home searches the first page`() = runTest(dispatcher) {
        val state = viewModel().state.value

        assertEquals(20, state.books.size)
        assertTrue(state.canLoadMore)
        assertEquals(listOf("tolkien" to 1), api.requests)
    }

    @Test
    fun `load more appends the next pages without repeated books`() = runTest(dispatcher) {
        val vm = viewModel()

        vm.onAction(SearchAction.LoadMore)
        advanceUntilIdle()
        vm.onAction(SearchAction.LoadMore)
        advanceUntilIdle()

        val state = vm.state.value
        assertEquals(45, state.books.size)
        assertEquals(state.books.size, state.books.map { it.id }.toSet().size)
        assertFalse(state.canLoadMore) // a página 3 veio incompleta
    }

    @Test
    fun `a new query starts again from page one`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(SearchAction.LoadMore)
        advanceUntilIdle()

        vm.onAction(SearchAction.QueryChanged("asimov"))
        advanceUntilIdle()

        val state = vm.state.value
        assertEquals(20, state.books.size)
        assertTrue(state.books.all { it.title.startsWith("asimov") })
        assertEquals("asimov" to 1, api.requests.last())

        // A próxima página continua a busca nova, e não a anterior.
        vm.onAction(SearchAction.LoadMore)
        advanceUntilIdle()
        assertEquals("asimov" to 2, api.requests.last())
    }

    @Test
    fun `failed page keeps the list and waits for retry`() = runTest(dispatcher) {
        val vm = viewModel()
        api.failingPage = 2

        vm.onAction(SearchAction.LoadMore)
        advanceUntilIdle()
        assertTrue(vm.state.value.loadMoreFailed)
        assertEquals(20, vm.state.value.books.size)

        // Rolar de novo não insiste sozinho.
        vm.onAction(SearchAction.LoadMore)
        advanceUntilIdle()
        assertEquals(2, api.requests.size)

        api.failingPage = null
        vm.onAction(SearchAction.RetryLoadMore)
        advanceUntilIdle()
        assertFalse(vm.state.value.loadMoreFailed)
        assertEquals(40, vm.state.value.books.size)
    }
}
