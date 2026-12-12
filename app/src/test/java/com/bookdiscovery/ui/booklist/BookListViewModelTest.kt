package com.bookdiscovery.ui.booklist

import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.data.remote.dto.AuthorDto
import com.bookdiscovery.data.remote.dto.BookDocDto
import com.bookdiscovery.data.remote.dto.SearchResponseDto
import com.bookdiscovery.data.remote.dto.WorkDto
import com.bookdiscovery.ui.navigation.BookListRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class BookListViewModelTest {

    /** 2 páginas cheias e 1 incompleta (45 livros). A página em failingPage dá erro de rede. */
    private class PagedApi : OpenLibraryApi {
        val requestedPages = mutableListOf<Int>()
        var failingPage: Int? = null

        override suspend fun searchBooks(
            query: String,
            page: Int,
            limit: Int,
            sort: String?,
            lang: String,
            fields: String,
        ): SearchResponseDto {
            requestedPages += page
            if (page == failingPage) throw IOException("sem rede")
            val ids = when (page) {
                1 -> 1..20
                2 -> 21..40
                3 -> 36..45 // repete 36..40 da página anterior
                else -> IntRange.EMPTY
            }
            return SearchResponseDto(docs = ids.map { BookDocDto(key = "/works/OL${it}W", title = "Livro $it") })
        }

        override suspend fun getWork(id: String): WorkDto = error("não usado")
        override suspend fun getAuthor(id: String): AuthorDto = error("não usado")
    }

    private val api = PagedApi()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = BookListViewModel(
        route = BookListRoute(title = "Fantasia", query = "subject:fantasy"),
        repository = BookRepository(api, ioDispatcher = Dispatchers.Unconfined),
    )

    @Test
    fun `first page loads on start`() {
        val state = viewModel().state.value

        assertEquals(20, state.books.size)
        assertFalse(state.isLoading)
        assertTrue(state.canLoadMore)
    }

    @Test
    fun `load more appends the next pages without repeated books`() {
        val vm = viewModel()

        vm.onAction(BookListAction.LoadMore)
        vm.onAction(BookListAction.LoadMore)

        val state = vm.state.value
        assertEquals((1..45).map { "OL${it}W" }, state.books.map { it.id })
        assertFalse("página 3 veio incompleta: acabou", state.canLoadMore)
    }

    @Test
    fun `nothing is requested after the last page`() {
        val vm = viewModel()
        repeat(5) { vm.onAction(BookListAction.LoadMore) }

        assertEquals(listOf(1, 2, 3), api.requestedPages)
    }

    @Test
    fun `failed page keeps the list and waits for retry`() {
        api.failingPage = 2
        val vm = viewModel()

        vm.onAction(BookListAction.LoadMore)
        vm.onAction(BookListAction.LoadMore) // ignorado: falhou, espera o "Tentar novamente"

        assertTrue(vm.state.value.loadMoreFailed)
        assertEquals(20, vm.state.value.books.size)
        assertEquals(listOf(1, 2), api.requestedPages)

        api.failingPage = null
        vm.onAction(BookListAction.RetryLoadMore)

        assertFalse(vm.state.value.loadMoreFailed)
        assertEquals(40, vm.state.value.books.size)
    }
}
