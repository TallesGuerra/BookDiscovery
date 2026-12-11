package com.bookdiscovery.data.local

import com.bookdiscovery.data.model.BookDetails
import com.bookdiscovery.data.model.ReadingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LibraryBookEntityTest {

    private fun details(
        authors: List<String>,
        firstPublishDate: String?,
        pageCount: Int? = null,
    ) = BookDetails(
        id = "OL1W",
        title = "Duna",
        description = null,
        coverUrl = null,
        subjects = emptyList(),
        firstPublishDate = firstPublishDate,
        authors = authors,
        pageCount = pageCount,
    )

    @Test
    fun `authors survive the round trip through the database`() {
        val book = details(listOf("Neil Gaiman", "Terry Pratchett"), "1990")
            .toLibraryEntity(ReadingStatus.WantToRead)
            .toLibraryBook()

        assertEquals(listOf("Neil Gaiman", "Terry Pratchett"), book.book.authors)
        assertEquals(ReadingStatus.WantToRead, book.status)
    }

    @Test
    fun `empty authors stay empty`() {
        val book = details(emptyList(), null).toLibraryEntity(ReadingStatus.Reading).toLibraryBook()

        assertEquals(emptyList<String>(), book.book.authors)
    }

    @Test
    fun `year is read from the api date text`() {
        val entity = details(emptyList(), "August 1, 1965").toLibraryEntity(ReadingStatus.Read)

        assertEquals(1965, entity.firstPublishYear)
    }

    @Test
    fun `page count from the api becomes the total pages`() {
        val book = details(emptyList(), null, pageCount = 322)
            .toLibraryEntity(ReadingStatus.WantToRead)
            .toLibraryBook()

        assertEquals(322, book.totalPages)
        assertEquals(0, book.currentPage)
    }

    @Test
    fun `unknown page count is saved as zero`() {
        assertEquals(0, details(emptyList(), null).toLibraryEntity(ReadingStatus.Read).totalPages)
    }

    @Test
    fun `missing date gives no year`() {
        assertNull(details(emptyList(), null).toLibraryEntity(ReadingStatus.Read).firstPublishYear)
    }
}
