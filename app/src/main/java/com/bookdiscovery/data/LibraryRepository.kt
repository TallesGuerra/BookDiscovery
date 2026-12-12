package com.bookdiscovery.data

import com.bookdiscovery.data.local.LibraryBookEntity
import com.bookdiscovery.data.local.LibraryDao
import com.bookdiscovery.data.local.toLibraryBook
import com.bookdiscovery.data.local.toLibraryEntity
import com.bookdiscovery.data.model.BookDetails
import com.bookdiscovery.data.model.LibraryBook
import com.bookdiscovery.data.model.ReadingStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Biblioteca do usuário, salva no aparelho (Room). As telas falam só com ele. */
class LibraryRepository(private val dao: LibraryDao) {

    fun observeLibrary(): Flow<List<LibraryBook>> =
        dao.observeAll().map { list -> list.map(LibraryBookEntity::toLibraryBook) }

    fun observeIsSaved(bookId: String): Flow<Boolean> = dao.observeIsSaved(bookId)

    suspend fun add(book: BookDetails, status: ReadingStatus = ReadingStatus.WantToRead) =
        dao.upsert(book.toLibraryEntity(status))

    suspend fun updateStatus(bookId: String, status: ReadingStatus) = dao.updateStatus(bookId, status)

    suspend fun updateProgress(bookId: String, page: Int) = dao.updateProgress(bookId, page)

    suspend fun remove(bookId: String) = dao.delete(bookId)
}
