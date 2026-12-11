package com.bookdiscovery.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class WorkDto(
    val key: String,
    val title: String,
    /** A API retorna "description" como String OU como objeto { type, value }. */
    val description: JsonElement? = null,
    val covers: List<Long> = emptyList(),
    val subjects: List<String> = emptyList(),
    @SerialName("first_publish_date") val firstPublishDate: String? = null,
    val authors: List<WorkAuthorDto> = emptyList(),
) {
    /** Códigos dos autores: "/authors/OL93286A" -> "OL93286A". */
    val authorIds: List<String>
        get() = authors.mapNotNull { it.author?.key?.substringAfterLast("/") }
}

/** Formato da API: "authors": [{ "author": { "key": "/authors/OL93286A" } }] */
@Serializable
data class WorkAuthorDto(val author: KeyDto? = null)

@Serializable
data class KeyDto(val key: String)
