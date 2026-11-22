package com.example.app.model.dto


data class PaginationResponse<T> (
    val content: List<T> = emptyList(),
    val page: Int = 0,
    val size: Int = 20,
    val totalCount: Long = 0L,
    val totalPages: Int = 0
)
