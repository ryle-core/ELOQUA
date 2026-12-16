
package com.ryle.eloqua.Models

data class EmergencyPhrase(
    val id: String = "",
    val text: String = "",
    val isDefault: Boolean = false,
    val isFavorite: Boolean = false,
    val textSw: String = ""
) {
    fun getText(languageCode: String): String {
        return if (languageCode == "sw" && textSw.isNotBlank()) {
            textSw
        } else {
            text
        }
    }
}
