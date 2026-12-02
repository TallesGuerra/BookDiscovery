package com.example.bookdiscovery.data.mapper

import com.example.bookdiscovery.data.remote.OpenLibraryApi
import com.example.bookdiscovery.data.remote.dto.BookDocDto
import com.example.bookdiscovery.data.remote.dto.WorkDto
import com.example.bookdiscovery.domain.model.Book
import com.example.bookdiscovery.domain.model.BookDetails
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

/** "/works/OL45804W" -> "OL45804W" */
private fun String.toWorkId(): String = substringAfterLast("/")

private fun coverUrl(coverId: Long?, size: String = "M"): String? =
    coverId?.takeIf { it > 0 }?.let { "${OpenLibraryApi.COVERS_URL}$it-$size.jpg" }

fun BookDocDto.toDomain(): Book = Book(
    id = key.toWorkId(),
    title = title,
    authors = authorNames,
    coverUrl = coverUrl(coverId),
    firstPublishYear = firstPublishYear,
)

fun WorkDto.toDomain(): BookDetails = BookDetails(
    id = key.toWorkId(),
    title = title,
    description = when (val d = description) {
        is JsonPrimitive -> d.content
        is JsonObject -> d["value"]?.jsonPrimitive?.content
        else -> null
    },
    coverUrl = coverUrl(covers.firstOrNull(), size = "L"),
    subjects = subjects.take(10),
    firstPublishDate = firstPublishDate,
)
