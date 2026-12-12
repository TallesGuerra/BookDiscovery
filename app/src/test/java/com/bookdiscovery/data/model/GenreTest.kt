package com.bookdiscovery.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenreTest {

    private fun genre(id: String) = ALL_GENRES.first { it.id == id }

    @Test
    fun `one genre uses its own query`() {
        assertEquals("subject:horror", listOf(genre("horror")).combinedQuery())
    }

    @Test
    fun `several genres are joined with OR keeping each exclusion inside its genre`() {
        val query = listOf(genre("business"), genre("horror")).combinedQuery()

        assertEquals("((subject:business -subject:fiction) OR (subject:horror))", query)
    }

    @Test
    fun `genre ids are unique`() {
        assertTrue(ALL_GENRES.map { it.id }.toSet().size == ALL_GENRES.size)
    }
}
