package com.bookdiscovery.data

import com.bookdiscovery.data.model.Book
import com.bookdiscovery.data.model.BookDetails
import com.bookdiscovery.data.remote.OpenLibraryApi
import kotlinx.coroutines.delay

/**
 * Dados fixos para desenvolver as telas sem depender da API.
 * Liga/desliga em AppModules.kt (USE_MOCK_DATA). Também serve para os @Preview.
 */
object MockBooks {

    /** Simula o tempo de resposta da rede para o loading aparecer. */
    private const val DELAY_MS = 400L

    /** Capa real do OpenLibrary (precisa de internet para aparecer). */
    private fun cover(id: Long) = "${OpenLibraryApi.COVERS_URL}$id-M.jpg"

    val books: List<Book> = listOf(
        Book("mock-1", "A Hora da Estrela", listOf("Clarice Lispector"), cover(650866), 1977),
        Book("mock-2", "Dom Casmurro", listOf("Machado de Assis"), cover(647501), 1899),
        Book("mock-3", "Grande Sertão: Veredas", listOf("João Guimarães Rosa"), cover(13909068), 1956),
        Book("mock-4", "Torto Arado", listOf("Itamar Vieira Junior"), cover(12369648), 2019),
        Book("mock-5", "Cem Anos de Solidão", listOf("Gabriel García Márquez"), cover(12627383), 1967),
        Book("mock-6", "O Pequeno Príncipe", listOf("Antoine de Saint-Exupéry"), cover(10708272), 1943),
        Book("mock-7", "1984", listOf("George Orwell"), cover(9267242), 1949),
        Book("mock-8", "Duna", listOf("Frank Herbert"), cover(11481354), 1965),
        Book("mock-9", "Fundação", listOf("Isaac Asimov"), cover(14612610), 1951),
        Book("mock-10", "Cosmos", listOf("Carl Sagan"), cover(8283901), 1980),
    )

    /** Páginas de cada livro, para o progresso da Biblioteca funcionar também no mock. */
    private val pageCounts = mapOf(
        "mock-1" to 88, "mock-2" to 256, "mock-3" to 600, "mock-4" to 264, "mock-5" to 448,
        "mock-6" to 96, "mock-7" to 416, "mock-8" to 680, "mock-9" to 320, "mock-10" to 488,
    )

    // Assuntos em português aparecem na tela; os em inglês imitam os do OpenLibrary,
    // para as buscas "subject:..." dos chips de gênero também funcionarem no mock.
    private val details: Map<String, BookDetails> = listOf(
        details("mock-1", "Um narrador acompanha a vida de Macabéa, jovem nordestina no Rio de Janeiro.", "1977",
            "Romance", "Literatura brasileira", "classic literature", "brazilian literature"),
        details("mock-2", "Bentinho relembra a juventude e o casamento com Capitu, cercado de dúvidas.", "1899",
            "Romance", "Literatura brasileira", "classic literature", "brazilian literature", "love"),
        details("mock-3", "Riobaldo narra suas travessias pelo sertão e sua relação com Diadorim.", "1956",
            "Romance", "Literatura brasileira", "classic literature", "brazilian literature", "love"),
        details("mock-4", "Duas irmãs crescem em uma fazenda no sertão baiano marcada por um segredo.", "2019",
            "Romance", "Literatura brasileira", "brazilian literature"),
        details("mock-5", "Várias gerações da família Buendía na cidade fictícia de Macondo.", "1967",
            "Romance", "Realismo mágico", "classic literature", "love"),
        details("mock-6", "Um piloto perdido no deserto conhece um pequeno príncipe vindo de outro planeta.", "1943",
            "Fantasia", "Infantojuvenil", "classic literature", "fantasy"),
        details("mock-7", "Em um Estado totalitário, Winston Smith começa a questionar o Partido.", "1949",
            "Ficção científica", "Distopia", "science fiction", "classic literature", "dystopias"),
        details("mock-8", "Paul Atreides chega ao planeta desértico Arrakis, disputado por sua especiaria.", "1965",
            "Ficção científica", "science fiction"),
        details("mock-9", "Um matemático prevê a queda do Império Galáctico e tenta encurtar a era sombria.", "1951",
            "Ficção científica", "science fiction"),
        details("mock-10", "Uma viagem pela história da ciência e pelo lugar da humanidade no universo.", "1980",
            "Ciência", "Divulgação científica"),
    ).associateBy { it.id }

    /** Filtra por título, autor ou assunto, como uma busca de verdade. */
    suspend fun search(query: String): AppResult<List<Book>> {
        delay(DELAY_MS)
        val q = query.toMockTerm()
        val result = books.filter { book ->
            book.title.lowercase().contains(q) ||
                book.authors.any { it.lowercase().contains(q) } ||
                details[book.id]?.subjects.orEmpty().any { it.lowercase().contains(q) }
        }
        return AppResult.Success(result)
    }

    /** No mock, "populares" são os clássicos. */
    suspend fun popular(): AppResult<List<Book>> = search("classic literature")

    suspend fun getDetails(id: String): AppResult<BookDetails> {
        delay(DELAY_MS)
        return details[id]?.let { AppResult.Success(it) } ?: AppResult.Error(DataError.NotFound)
    }

    /** "subject:\"brazilian literature\"" e "subject:science_fiction" viram texto simples. */
    private fun String.toMockTerm(): String = lowercase()
        .replace(Regex("""-subject:\S+"""), "") // exclusões como "-subject:fiction"
        .removePrefix("subject:")
        .replace("\"", "")
        .replace("_", " ")
        .trim()

    private fun details(
        id: String,
        description: String,
        firstPublishDate: String,
        vararg subjects: String,
    ): BookDetails {
        val book = books.first { it.id == id }
        return BookDetails(
            id = id,
            title = book.title,
            description = description,
            coverUrl = book.coverUrl,
            subjects = subjects.toList(),
            firstPublishDate = firstPublishDate,
            authors = book.authors,
            pageCount = pageCounts[id],
        )
    }
}
