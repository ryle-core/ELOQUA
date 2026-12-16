package com.ryle.eloqua.Models

data class FavoriteItem(
    val id: String = "",
    val type: String = "phrase", // "expression", "phrase", or "emergency"
    val labelOrText: String = "",
    val imageUrl: String = ""
)