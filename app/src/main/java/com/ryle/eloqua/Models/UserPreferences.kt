
package com.ryle.eloqua.Models

data class UserPreferences(
    val selectedVoiceName: String = "",
    val speechRate: Float = 1.0f,
    // Kept for compatibility with existing settings and navigation.
    // ELOQUA now uses English only.
    val selectedLanguage: String = "en",
    val preferredVoiceGender: String = "female"
)
