package com.factory.geminithoughtnotes.data.remote.model

import com.squareup.moshi.Json

data class GeminiRequest(
    val contents: List<GeminiContent>,
    @Json(name = "system_instruction")
    val systemInstruction: GeminiContent? = null
)

data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
    @Json(name = "promptFeedback")
    val promptFeedback: GeminiPromptFeedback? = null
)

data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null
)

data class GeminiPromptFeedback(
    val safetyRatings: List<GeminiSafetyRating>? = null
)

data class GeminiSafetyRating(
    val category: String? = null,
    val probability: String? = null
)
