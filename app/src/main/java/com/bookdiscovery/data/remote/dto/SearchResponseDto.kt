package com.bookdiscovery.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResponseDto(
    val numFound: Int = 0,
    val docs: List<BookDocDto> = emptyList(),
)

@Serializable
data class BookDocDto(
    val key: String,
    val title: String,
    @SerialName("author_name") val authorNames: List<String> = emptyList(),
    @SerialName("cover_i") val coverId: Long? = null,
    @SerialName("first_publish_year") val firstPublishYear: Int? = null,
    /** Edição escolhida pela API conforme o parâmetro lang (vem só uma). */
    val editions: EditionsDto? = null,
)

@Serializable
data class EditionsDto(
    val docs: List<EditionDocDto> = emptyList(),
)

@Serializable
data class EditionDocDto(
    val title: String? = null,
    val language: List<String> = emptyList(),
    @SerialName("cover_i") val coverId: Long? = null,
)
