
package com.ryle.eloqua.ui.screens.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

class SpeechToTextManager(
    context: Context,
    private val onResult: (String) -> Unit,
    private val onPartialResult: (String) -> Unit = {},
    private val onError: (String) -> Unit = {},
    private val onListeningChanged: (Boolean) -> Unit = {}
) {

    private val appContext = context.applicationContext

    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false
    private var isRequestActive = false
    private var isReleased = false

    private val selectedLanguageCode = "en"
    private var lastPartialResult = ""

    val isAvailable: Boolean
        get() = !isReleased &&
                SpeechRecognizer.isRecognitionAvailable(appContext)

    val currentLanguage: String
        get() = selectedLanguageCode

    // Kept for compatibility with existing callers.
    // ELOQUA now supports English only.
    fun setLanguage(languageCode: String): Boolean {
        if (isReleased) return false

        val normalizedCode = languageCode.trim().lowercase(Locale.ROOT)

        if (normalizedCode != "en") {
            onError("ELOQUA currently supports English speech recognition only.")
            return false
        }

        return true
    }

    private fun updateListeningState(listening: Boolean) {
        if (isListening != listening) {
            isListening = listening
            onListeningChanged(listening)
        }
    }

    private fun finishRequest() {
        isRequestActive = false
        updateListeningState(false)
    }

    private fun getBestCandidate(results: Bundle?): String? {
        val matches = results?.getStringArrayList(
            SpeechRecognizer.RESULTS_RECOGNITION
        ) ?: return null

        if (matches.isEmpty()) return null

        val confidenceScores = results.getFloatArray(
            SpeechRecognizer.CONFIDENCE_SCORES
        )

        val bestIndex = if (
            confidenceScores != null &&
            confidenceScores.size == matches.size
        ) {
            confidenceScores.indices
                .filter {
                    confidenceScores[it].isFinite() &&
                            confidenceScores[it] >= 0f
                }
                .maxByOrNull { confidenceScores[it] } ?: 0
        } else {
            0
        }

        return matches.getOrNull(bestIndex)
            ?.trim()
            ?.replace(Regex("\\s+"), " ")
            ?.takeIf { it.isNotEmpty() }
    }

    private val recognitionListener = object : RecognitionListener {

        override fun onReadyForSpeech(params: Bundle?) {
            updateListeningState(true)
        }

        override fun onBeginningOfSpeech() {
            updateListeningState(true)
        }

        override fun onRmsChanged(rmsdB: Float) = Unit

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            updateListeningState(false)
        }

        override fun onError(error: Int) {
            finishRequest()
            lastPartialResult = ""

            if (!isReleased) {
                this@SpeechToTextManager.onError(getErrorMessage(error))
            }
        }

        override fun onResults(results: Bundle?) {
            finishRequest()

            val recognizedText = getBestCandidate(results)
            lastPartialResult = ""

            if (recognizedText != null) {
                onResult(recognizedText)
            } else {
                this@SpeechToTextManager.onError(
                    "No speech was recognized. Please try again."
                )
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            if (isReleased) return

            val partialText = getBestCandidate(partialResults) ?: return

            if (partialText != lastPartialResult) {
                lastPartialResult = partialText
                onPartialResult(partialText)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    fun startListening() {
        if (isReleased || isRequestActive) return

        if (!isAvailable) {
            onError(
                "No speech recognition service is available. " +
                        "Install or enable a speech recognition service on your phone."
            )
            return
        }

        try {
            if (speechRecognizer == null) {
                speechRecognizer =
                    SpeechRecognizer.createSpeechRecognizer(appContext)

                speechRecognizer?.setRecognitionListener(recognitionListener)
            }

            val languageTag = "en-KE"

            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            ).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )

                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    languageTag
                )

                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                    languageTag
                )

                putExtra(
                    RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                    true
                )

                putExtra(
                    RecognizerIntent.EXTRA_MAX_RESULTS,
                    5
                )

                putExtra(
                    RecognizerIntent.EXTRA_PROMPT,
                    "Speak naturally in English."
                )

                // Do not force offline recognition.
                // The installed recognition provider may use its online service.
            }

            lastPartialResult = ""
            isRequestActive = true

            speechRecognizer?.startListening(intent)

        } catch (exception: SecurityException) {
            finishRequest()
            onError("Microphone permission is required.")

        } catch (exception: Exception) {
            finishRequest()
            onError(
                "Unable to start speech recognition. Check your phone's recognition service."
            )
        }
    }

    fun stopListening() {
        if (isReleased || !isRequestActive) return

        try {
            speechRecognizer?.stopListening()
        } catch (exception: Exception) {
            finishRequest()
        }
    }

    fun cancelListening() {
        if (isReleased) return

        try {
            speechRecognizer?.cancel()
        } catch (exception: Exception) {
            // Recognition may already have stopped.
        }

        lastPartialResult = ""
        finishRequest()
    }

    fun destroy() {
        if (isReleased) return

        isReleased = true
        isRequestActive = false
        isListening = false

        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (exception: Exception) {
            // Safely release recognition resources.
        }

        speechRecognizer = null
        onListeningChanged(false)
    }

    private fun getErrorMessage(error: Int): String {
        return when (error) {
            SpeechRecognizer.ERROR_AUDIO ->
                "There was an audio recording problem."

            SpeechRecognizer.ERROR_CLIENT ->
                "Speech recognition was interrupted. Please try again."

            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                "Microphone permission is required."

            SpeechRecognizer.ERROR_NETWORK ->
                "Network connection problem. Please try again."

            SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                "Speech recognition timed out."

            SpeechRecognizer.ERROR_NO_MATCH ->
                "No speech was recognized. Please try again."

            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                "Speech recognition is busy. Please wait."

            SpeechRecognizer.ERROR_SERVER ->
                "Speech recognition service is unavailable."

            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                "No speech was detected."

            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ->
                "Your phone's recognition service does not support English."

            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                "The English recognition model is not available on your phone."

            else ->
                "Something went wrong with speech recognition. Error code: $error"
        }
    }
}
