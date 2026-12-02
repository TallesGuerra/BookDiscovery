package com.example.bookdiscovery.data.remote.dto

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
)
