package com.ryle.eloqua.Models


data class CustomExpression(
    val id: String = "",
    val userId: String = "",
    val label: String = "",
    val category: String = "Basic needs",
    val imageUrl: String = "",
    val createdAt: Long = 0L,
    val isFavorite: Boolean = false
)
