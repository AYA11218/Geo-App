package com.example.ai

import android.util.Log
import com.example.i18n.AppLanguage
import com.example.model.GeoPointData
import com.example.model.PlaceCategory
import com.example.model.formatCoordinates
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "LocalGuideAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

sealed interface AiGuideUiState {
    data object Idle : AiGuideUiState
    data object Loading : AiGuideUiState
    data class Streaming(val text: String) : AiGuideUiState
    data class Success(val text: String) : AiGuideUiState
    data class Error(val message: String) : AiGuideUiState
}

class LocalGuideAiService {

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Waymark's concise, practical local travel and mobility assistant. " +
                        "Help users with local ride guidance, gas stations, car parking, deliveries, " +
                        "short polite driver phrases, translations, and place notes. " +
                        "Keep responses clear, grounded, and easy to scan in 2–5 short sentences or bullet points. " +
                        "Always respond in the user's requested language."
                )
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency low safely.
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamLocalGuideAnswer(
        question: String,
        language: AppLanguage,
        referencePoint: GeoPointData?,
        savedPlacesCount: Int,
        onChunk: (String) -> Unit
    ): String {
        val locationContext = referencePoint?.let {
            "Current map/GPS coordinates: ${formatCoordinates(it.latitude, it.longitude)}."
        } ?: "No GPS fix yet."

        val prompt = buildString {
            appendLine("Respond ONLY in ${language.englishLabel} (${language.nativeLabel}).")
            appendLine(locationContext)
            appendLine("User has $savedPlacesCount saved location pins on their map.")
            appendLine()
            appendLine("User request: ${question.trim()}")
        }

        return runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun draftMarkerDescription(
        title: String,
        category: PlaceCategory,
        latitude: Double,
        longitude: Double,
        language: AppLanguage
    ): String {
        val prompt = "Write a helpful 1–2 sentence location note in ${language.englishLabel} " +
            "(${language.nativeLabel}) for a saved map pin titled \"$title\" in the " +
            "\"${category.name.replace('_', ' ').lowercase()}\" category at coordinates " +
            "${formatCoordinates(latitude, longitude)}. Mention practical visitor/driver reminders only; " +
            "do not invent specific street addresses, phone numbers, or business hours."

        return runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                }
            }
            accumulated.toString().trim()
        }
    }
}
