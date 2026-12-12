package com.bookdiscovery.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.bookdiscovery.data.model.ReadingStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {

    /** Flow: a tela recebe a lista nova sempre que a tabela muda. */
    @Query("SELECT * FROM library_books ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<LibraryBookEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM library_books WHERE bookId = :bookId)")
    fun observeIsSaved(bookId: String): Flow<Boolean>

    @Upsert
    suspend fun upsert(book: LibraryBookEntity)

    @Query("UPDATE library_books SET status = :status WHERE bookId = :bookId")
    suspend fun updateStatus(bookId: String, status: ReadingStatus)

    @Query("UPDATE library_books SET currentPage = :page WHERE bookId = :bookId")
    suspend fun updateProgress(bookId: String, page: Int)

    @Query("DELETE FROM library_books WHERE bookId = :bookId")
    suspend fun delete(bookId: String)
}
