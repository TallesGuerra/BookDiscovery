package com.bookdiscovery.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bookdiscovery.data.model.Book
import com.bookdiscovery.data.model.BookDetails
import com.bookdiscovery.data.model.LibraryBook
import com.bookdiscovery.data.model.ReadingStatus

/** Uma linha da tabela library_books. */
@Entity(tableName = "library_books")
data class LibraryBookEntity(
    @PrimaryKey val bookId: String,
    val title: String,
    val authors: String,          // lista salva como texto: "Autor 1;Autor 2"
    val coverUrl: String?,
    val firstPublishYear: Int?,
    val status: ReadingStatus,    // o Room salva o nome do enum
    val currentPage: Int,
    val totalPages: Int,          // 0 = desconhecido
    val addedAt: Long,
)

private const val AUTHORS_SEPARATOR = ";"
private val YEAR_REGEX = Regex("""\d{4}""")

internal fun LibraryBookEntity.toLibraryBook() = LibraryBook(
    book = Book(
        id = bookId,
        title = title,
        authors = authors.split(AUTHORS_SEPARATOR).filter { it.isNotBlank() },
        coverUrl = coverUrl,
        firstPublishYear = firstPublishYear,
    ),
    status = status,
    currentPage = currentPage,
    totalPages = totalPages,
)

internal fun BookDetails.toLibraryEntity(status: ReadingStatus) = LibraryBookEntity(
    bookId = id,
    title = title,
    authors = authors.joinToString(AUTHORS_SEPARATOR),
    coverUrl = coverUrl,
    firstPublishYear = firstPublishDate?.let { YEAR_REGEX.find(it)?.value?.toInt() },
    status = status,
    currentPage = 0,
    totalPages = pageCount ?: 0,
    addedAt = System.currentTimeMillis(),
)
