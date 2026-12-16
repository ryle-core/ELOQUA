package com.ryle.eloqua.Data

import android.content.Context
import com.ryle.eloqua.Models.EmergencyPhrase
import org.json.JSONArray
import org.json.JSONObject

class EmergencyPhraseRepository(
    context: Context,
    private val userId: String
) {
    private val preferences = context.getSharedPreferences(
        "eloqua_emergency_messages",
        Context.MODE_PRIVATE
    )

    private val storageKey = "custom_emergencies_$userId"

    fun loadEmergencies(): List<EmergencyPhrase> {
        return try {
            val json = preferences.getString(storageKey, "[]") ?: "[]"
            val array = JSONArray(json)

            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue

                    add(
                        EmergencyPhrase(
                            id = item.optString("id"),
                            text = item.optString("text"),
                            textSw = item.optString("textSw"),
                            isDefault = false,
                            isFavorite = false
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveEmergency(phrase: EmergencyPhrase) {
        if (phrase.isDefault || phrase.id.isBlank()) return

        val messages = loadEmergencies()
            .filterNot { it.id == phrase.id }
            .toMutableList()

        messages.add(phrase)
        saveAll(messages)
    }

    fun deleteEmergency(id: String) {
        val messages = loadEmergencies()
            .filterNot { it.id == id }

        saveAll(messages)
    }

    private fun saveAll(messages: List<EmergencyPhrase>) {
        val array = JSONArray()

        messages.forEach { phrase ->
            if (!phrase.isDefault) {
                val item = JSONObject().apply {
                    put("id", phrase.id)
                    put("text", phrase.text)
                    put("textSw", phrase.textSw)
                }
                array.put(item)
            }
        }

        preferences.edit()
            .putString(storageKey, array.toString())
            .apply()
    }
}
