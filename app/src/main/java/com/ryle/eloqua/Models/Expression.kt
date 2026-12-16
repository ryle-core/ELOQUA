
package com.ryle.eloqua.Models

data class Expression(
    val id: String = "",
    val label: String = "",
    val category: String = "",
    val imageRes: Int? = null,
    val imageUrl: String = "",
    val isFavorite: Boolean = false,
    val labelSw: String = ""
) {
    fun getLabel(languageCode: String): String {
        return if (languageCode == "sw" && labelSw.isNotBlank()) {
            labelSw
        } else {
            label
        }
    }
}
