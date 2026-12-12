package com.bookdiscovery.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthorDto(
    val name: String? = null,
)
