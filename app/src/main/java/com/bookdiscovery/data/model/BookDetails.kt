package com.bookdiscovery.data.model

data class BookDetails(
    val id: String,
    val title: String,
    val description: String?,
    val coverUrl: String?,
    val subjects: List<String>,
    val firstPublishDate: String?,
    val authors: List<String> = emptyList(),
    /** Média de páginas das edições. null = a API não informou. */
    val pageCount: Int? = null,
)
