package com.example.bookdiscovery.domain.model

data class BookDetails(
    val id: String,
    val title: String,
    val description: String?,
    val coverUrl: String?,
    val subjects: List<String>,
    val firstPublishDate: String?,
)
