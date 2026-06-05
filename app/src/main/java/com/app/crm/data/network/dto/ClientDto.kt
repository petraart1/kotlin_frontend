package com.app.crm.data.network.dto

data class PageResponse<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)

data class ClientRequest(
    val name: String,
    val phone: String
)

data class ClientResponse(
    val id: String,
    val name: String,
    val phone: String
)