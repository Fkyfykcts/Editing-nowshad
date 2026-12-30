package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

private const val TAG = "AiPhotoRepository"
private const val PRIMARY_ANALYSIS_TIMEOUT_MS = 25_000L
private const val FALLBACK_ANALYSIS_TIMEOUT_MS = 35_000L
private const val IMAGE_EDIT_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiPhotoRepository {

    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "subjectSummary" to Schema.string(description = "One short sentence describing framing and subject expression."),
            "lightingAssessment" to Schema.string(description = "One short phrase describing existing lighting conditions."),
            "recommendedPromptBoost" to Schema.string(description = "Concise photographic direction to improve blending with the chosen template."),
            "suggestedIntensity" to Schema.double(description = "Recommended style intensity from 0.55 to 0.95.")
        )
    )

    private fun analysisConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = analysisSchema
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryAnalysisModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = analysisConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackAnalysisModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = analysisConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val imageEditModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runAnalysisWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_ANALYSIS_TIMEOUT_MS) { block(primaryAnalysisModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary analysis model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary analysis hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_ANALYSIS_TIMEOUT_MS) { block(fallbackAnalysisModel) }
    }

    suspend fun analyzePortrait(
        sourceBitmap: Bitmap,
        template: EditingTemplate
    ): Result<PhotoAnalysisResult> {
        return try {
            val input = content {
                image(sourceBitmap)
                text(
                    "Analyze this portrait for AI photo editing with the '${template.name}' template. " +
                        "Assess subject framing, face lighting, and give a concise direction to blend seamlessly " +
                        "while strictly preserving natural facial identity."
                )
            }
            val rawJson = runAnalysisWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(input).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI analysis returned an empty response."))
            }
            val json = JSONObject(rawJson)
            Result.success(
                PhotoAnalysisResult(
                    subjectSummary = json.optString("subjectSummary", "Portrait framing ready for transformation."),
                    lightingAssessment = json.optString("lightingAssessment", "Balanced natural light detected."),
                    recommendedPromptBoost = json.optString("recommendedPromptBoost", "Match directional rim light cleanly to face contours."),
                    suggestedIntensity = json.optDouble("suggestedIntensity", 0.85).toFloat().coerceIn(0.55f, 0.95f)
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Portrait analysis timed out", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Portrait analysis failed", e)
            Result.failure(e)
        }
    }

    suspend fun transformPortrait(
        sourceBitmap: Bitmap,
        template: EditingTemplate,
        customPrompt: String,
        adjustments: EditingAdjustments,
        analysisHint: String?
    ): Result<Bitmap> {
        return try {
            val intensityPercent = (adjustments.intensity * 100).toInt().coerceIn(20, 100)
            val instruction = buildString {
                append("Edit the provided portrait photograph into a professional cinematic image using the '${template.name}' style.\n")
                append("IDENTITY PRESERVATION (CRITICAL): Strictly preserve the original person's exact facial identity, facial structure, eyes, nose, lips, skin tone, and natural expression so they remain unmistakably the same person.\n")
                append("STYLE DIRECTION ($intensityPercent% strength): ${template.prompt}\n")
                append("BACKGROUND EFFECT: ${adjustments.backgroundEffect.promptHint}\n")
                if (!analysisHint.isNullOrBlank()) {
                    append("LIGHTING & BLEND NOTE: $analysisHint\n")
                }
                if (customPrompt.isNotBlank()) {
                    append("USER CUSTOM DIRECTION: ${customPrompt.trim()}\n")
                }
                append("Automatically harmonize lighting, ambient shadows, rim light reflections, colors, and depth of field around the subject. ")
                append("Do NOT add any text, letters, logos, or watermarks onto the generated image.")
            }

            val outputBitmap = withTimeout(IMAGE_EDIT_TIMEOUT_MS) {
                val response = imageEditModel.generateContent(
                    content {
                        image(sourceBitmap)
                        text(instruction)
                    }
                )
                response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()
                    ?.image
            }

            if (outputBitmap != null) {
                Result.success(outputBitmap)
            } else {
                Result.failure(IllegalStateException("AI model did not return an edited image. Try adjusting your prompt."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI image edit timed out after 60s", e)
            Result.failure(IllegalStateException("Image generation timed out after 60 seconds. Please try again."))
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "AI quota exceeded", e)
            Result.failure(IllegalStateException("Rate limit or quota reached. Please verify your Firebase Blaze plan or try again shortly."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI image edit failed", e)
            Result.failure(e)
        }
    }
}
