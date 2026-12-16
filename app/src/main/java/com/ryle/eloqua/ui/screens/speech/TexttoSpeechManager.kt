
package com.ryle.eloqua.ui.screens.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale

class TextToSpeechManager(
    context: Context,
    private val onReadyChanged: (Boolean) -> Unit = {},
    private val onError: (String) -> Unit = {}
) {

    private var textToSpeech: TextToSpeech? = null

    private var isReady = false
    private var isInitialized = false
    private var isReleased = false

    private var pendingText: String? = null

    private var speechRate = 0.95f

    // ELOQUA now uses English only.
    private val selectedLanguageCode = "en"

    val ready: Boolean
        get() = isReady

    val currentLanguage: String
        get() = selectedLanguageCode

    var availableVoices: List<Voice> = emptyList()
        private set

    // Compatibility with existing code.
    val availableVoiceObjects: List<Voice>
        get() = availableVoices

    init {
        textToSpeech = TextToSpeech(
            context.applicationContext
        ) { status ->
            onInit(status)
        }
    }

    private fun onInit(status: Int) {
        if (isReleased) return

        if (status != TextToSpeech.SUCCESS) {
            isReady = false
            isInitialized = false
            onReadyChanged(false)
            onError("Unable to initialize the speech engine.")
            return
        }

        isInitialized = true

        textToSpeech?.setSpeechRate(speechRate)

        if (!applyLanguage()) {
            isReady = false
            onReadyChanged(false)
            onError(
                "English voice data is not available. Install an English voice in your Android text-to-speech settings."
            )
            return
        }

        isReady = true
        onReadyChanged(true)

        pendingText?.let { message ->
            pendingText = null
            speak(message)
        }
    }

    fun speak(text: String) {
        val message = text.trim()

        if (message.isBlank() || isReleased) return

        if (!isReady) {
            pendingText = message
            return
        }

        val engine = textToSpeech ?: return

        engine.setSpeechRate(speechRate)

        val result = engine.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "eloqua_${System.currentTimeMillis()}"
        )

        if (result == TextToSpeech.ERROR) {
            onError("Unable to speak this message.")
        }
    }

    /**
     * Compatibility with existing screens and settings.
     * Regardless of the supplied value, ELOQUA uses English.
     */
    fun setLanguage(languageCode: String): Boolean {
        if (isReleased) return false

        if (!isInitialized) {
            return true
        }

        val success = applyLanguage()

        if (!success) {
            isReady = false
            onReadyChanged(false)
            onError("No compatible English voice is installed.")
            return false
        }

        isReady = true
        onReadyChanged(true)

        return true
    }

    private fun voiceMatchesLanguage(voice: Voice): Boolean {
        return voice.locale.language.equals(
            "en",
            ignoreCase = true
        )
    }

    private fun getEnglishLocales(): List<Locale> {
        return listOf(
            Locale.forLanguageTag("en-KE"),
            Locale.forLanguageTag("en-GB"),
            Locale.forLanguageTag("en-US"),
            Locale.forLanguageTag("en")
        )
    }

    private fun sortVoices(
        voices: List<Voice>
    ): List<Voice> {
        return voices.sortedWith(
            compareBy<Voice>(
                {
                    when {
                        it.locale.country.equals("KE", true) -> 0
                        it.locale.country.equals("GB", true) -> 1
                        it.locale.country.equals("US", true) -> 2
                        else -> 3
                    }
                },
                { if (it.isNetworkConnectionRequired) 1 else 0 },
                { -it.quality },
                { it.name }
            )
        )
    }

    private fun applyLanguage(): Boolean {
        val engine = textToSpeech ?: return false

        val installedVoices = try {
            engine.voices?.toList() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val matchingVoices = sortVoices(
            installedVoices.filter { voice ->
                voiceMatchesLanguage(voice)
            }
        )

        availableVoices = matchingVoices

        if (matchingVoices.isEmpty()) {
            return false
        }

        val targetLocales = getEnglishLocales()

        for (locale in targetLocales) {

            val matchingLocaleVoice = matchingVoices.firstOrNull {
                it.locale.language.equals(locale.language, true) &&
                        (
                                locale.country.isBlank() ||
                                        it.locale.country.equals(locale.country, true)
                                )
            }

            val languageResult = try {
                engine.setLanguage(locale)
            } catch (_: Exception) {
                TextToSpeech.LANG_NOT_SUPPORTED
            }

            val localeSupported =
                languageResult >= TextToSpeech.LANG_AVAILABLE

            if (localeSupported) {

                val selectedVoice = matchingLocaleVoice
                    ?: matchingVoices.firstOrNull()

                if (selectedVoice != null) {
                    try {
                        engine.voice = selectedVoice
                    } catch (_: Exception) {
                        // Keep the engine's compatible English voice.
                    }
                }

                engine.setSpeechRate(speechRate)
                return true
            }

            if (matchingLocaleVoice != null) {
                try {
                    engine.voice = matchingLocaleVoice
                    engine.setSpeechRate(speechRate)
                    return true
                } catch (_: Exception) {
                    // Continue to the next English locale.
                }
            }
        }

        // Final fallback: another installed English voice.
        val fallbackVoice = matchingVoices.firstOrNull()
            ?: return false

        return try {
            engine.voice = fallbackVoice
            engine.setSpeechRate(speechRate)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun setSpeechRate(rate: Float) {
        speechRate = rate.coerceIn(0.5f, 2.0f)

        if (isReady) {
            textToSpeech?.setSpeechRate(speechRate)
        }
    }

    fun setVoice(voice: Voice) {
        if (!isReady || isReleased) return

        if (!voiceMatchesLanguage(voice)) {
            onError("Please select an English voice.")
            return
        }

        try {
            textToSpeech?.voice = voice
        } catch (_: Exception) {
            onError("Unable to select this voice.")
        }
    }

    fun setVoiceByName(voiceName: String) {
        val voice = availableVoices.firstOrNull {
            it.name == voiceName
        }

        if (voice == null) {
            onError("The selected voice is not available.")
            return
        }

        setVoice(voice)
    }

    fun previewVoice(voice: Voice) {
        if (!isReady || isReleased) return

        if (!voiceMatchesLanguage(voice)) {
            onError("Please select an English voice.")
            return
        }

        setVoice(voice)

        val previewText =
            "Hello. Welcome to ELOQUA. I can help you communicate."

        speak(previewText)
    }

    fun previewVoiceByName(voiceName: String) {
        val voice = availableVoices.firstOrNull {
            it.name == voiceName
        }

        if (voice == null) {
            onError("The selected voice is not available.")
            return
        }

        previewVoice(voice)
    }

    fun stop() {
        pendingText = null
        textToSpeech?.stop()
    }

    fun shutdown() {
        if (isReleased) return

        isReleased = true
        isReady = false
        isInitialized = false
        pendingText = null

        onReadyChanged(false)

        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null

        availableVoices = emptyList()
    }
}
