package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "AiEvaluationRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class AiEvaluationResult(
    val preliminaryScore: Int,
    val strengths: String,
    val weaknesses: String,
    val suggestions: String,
    val limitations: String
)

/**
 * Real Firebase AI Logic evaluator using gemini-4-hydrogen (LOW thinking)
 * with split-timeout automatic failover to gemini-3.5-flash-lite (MINIMAL thinking).
 */
class AiEvaluationRepository {

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "preliminaryScore" to Schema.integer(description = "Preliminary score out of maxScore strictly based on the text submitted and rubric."),
            "strengths" to Schema.string(description = "Concise bullet summary of concrete strengths demonstrated in the submission."),
            "weaknesses" to Schema.string(description = "Concise bullet summary of gaps or weaknesses relative to the rubric."),
            "suggestions" to Schema.string(description = "Actionable improvement suggestions for resubmission or mastery."),
            "limitations" to Schema.string(description = "Honest statement noting any external links, binary files, or subjective skills that require human mentor review.")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = evaluationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary AI model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(AI_TAG, "Primary AI model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun evaluateSubmission(
        assignmentTitle: String,
        instructions: String,
        rubric: String,
        maxScore: Int,
        submissionText: String,
        resourceLink: String,
        attachmentLabel: String
    ): Result<AiEvaluationResult> {
        return try {
            val prompt = buildString {
                appendLine("You are an impartial, rigorous academic evaluator for Sahil Akhtar Academy.")
                appendLine("Evaluate ONLY the provided text content against the rubric. Do NOT pretend to have opened external URLs or binary attachments you cannot inspect.")
                appendLine("Assignment: $assignmentTitle")
                appendLine("Max Score: $maxScore")
                appendLine("Instructions: $instructions")
                appendLine("Rubric: $rubric")
                if (resourceLink.isNotBlank()) {
                    appendLine("External Link Provided (uninspected by AI): $resourceLink")
                }
                if (attachmentLabel.isNotBlank()) {
                    appendLine("Attachment Reference (uninspected by AI): $attachmentLabel")
                }
                appendLine("Student Submission Text:")
                appendLine(submissionText)
                appendLine()
                appendLine("Return strict JSON matching the schema. Keep preliminaryScore between 0 and $maxScore. Be transparent in 'limitations' if human mentor review is needed.")
            }

            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { buffer.append(it) }
                }
                buffer.toString()
            }

            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI evaluator returned an empty response."))
            }

            val json = JSONObject(rawJson)
            val result = AiEvaluationResult(
                preliminaryScore = json.optInt("preliminaryScore", 0).coerceIn(0, maxScore),
                strengths = json.optString("strengths", "Clear submission structure."),
                weaknesses = json.optString("weaknesses", "Add more concrete evidence aligned to the rubric."),
                suggestions = json.optString("suggestions", "Expand key reasoning before requesting mentor sign-off."),
                limitations = json.optString("limitations", "Preliminary AI assessment only. External links/files require human mentor review.")
            )
            Result.success(result)
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "AI evaluation timed out", e)
            Result.failure(Exception("Evaluation timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "AI evaluation failed", e)
            Result.failure(e)
        }
    }
}
