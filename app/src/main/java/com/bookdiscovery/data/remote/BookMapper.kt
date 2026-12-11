package com.bookdiscovery.data.remote

import com.bookdiscovery.data.model.Book
import com.bookdiscovery.data.model.BookDetails
import com.bookdiscovery.data.remote.dto.BookDocDto
import com.bookdiscovery.data.remote.dto.EditionDocDto
import com.bookdiscovery.data.remote.dto.WorkDto
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

/** "/works/OL45804W" -> "OL45804W" */
private fun String.toWorkId(): String = substringAfterLast("/")

private fun coverUrl(coverId: Long?, size: String = "M"): String? =
    coverId?.takeIf { it > 0 }?.let { "${OpenLibraryApi.COVERS_URL}$it-$size.jpg" }

/** A edição em português que a API mandou junto da obra, se existir. */
internal fun BookDocDto.portugueseEdition(): EditionDocDto? =
    editions?.docs?.firstOrNull()?.takeIf { "por" in it.language }

/** Usa título e capa da edição em português quando houver; senão, os da obra original. */
fun BookDocDto.toDomain(): Book {
    val pt = portugueseEdition()
    return Book(
        id = key.toWorkId(),
        title = pt?.title ?: title,
        authors = authorNames,
        coverUrl = coverUrl(pt?.coverId ?: coverId),
        firstPublishYear = firstPublishYear,
    )
}

/**
 * @param authors nomes buscados à parte, porque a obra só traz o código de cada autor.
 * @param portugueseEdition para mostrar o mesmo título e capa em português da lista.
 * @param pageCount vem da busca, porque a obra não traz o número de páginas.
 */
fun WorkDto.toDomain(
    authors: List<String> = emptyList(),
    portugueseEdition: EditionDocDto? = null,
    pageCount: Int? = null,
): BookDetails = BookDetails(
    id = key.toWorkId(),
    title = portugueseEdition?.title ?: title,
    description = when (val d = description) {
        is JsonPrimitive -> d.content
        is JsonObject -> d["value"]?.jsonPrimitive?.content
        else -> null
    },
    coverUrl = coverUrl(portugueseEdition?.coverId ?: covers.firstOrNull(), size = "L"),
    subjects = subjects.take(10),
    firstPublishDate = firstPublishDate,
    authors = authors,
    pageCount = pageCount?.takeIf { it > 0 },
)
