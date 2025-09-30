package com.factory.geminithoughtnotes.data.remote.datasource

import com.factory.geminithoughtnotes.data.remote.GeminiService
import com.factory.geminithoughtnotes.data.remote.model.GeminiContent
import com.factory.geminithoughtnotes.data.remote.model.GeminiPart
import com.factory.geminithoughtnotes.data.remote.model.GeminiRequest
import com.factory.geminithoughtnotes.domain.model.AiSuggestion
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class GeminiRemoteDataSource(
    private val service: GeminiService,
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
) {

    suspend fun polishNote(
        apiKey: String,
        rawContent: String,
        previousPolished: String?,
        contextSummary: String?
    ): AiSuggestion {
        val instruction = buildSystemInstruction()
        val prompt = buildPrompt(rawContent, previousPolished, contextSummary)
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            systemInstruction = instruction
        )

        val response = service.generateContent(
            model = MODEL,
            apiKey = apiKey,
            request = request
        )

        val text = response.candidates.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?.trim()
            .orEmpty()

        val parsed = runCatching {
            moshi.adapter(PolishPayload::class.java).fromJson(text)
        }.getOrNull()

        return parsed?.toAiSuggestion(rawContent) ?: AiSuggestion(
            polished = text.ifBlank { rawContent.trim() },
            summary = contextSummary ?: "",
            rationale = "AI provided free-form response",
            actionItems = emptyList(),
            suggestedTitle = parsed?.title ?: deriveTitle(rawContent),
            tags = parsed?.tags ?: emptyList()
        )
    }

    private fun buildSystemInstruction(): GeminiContent = GeminiContent(
        role = "system",
        parts = listOf(
            GeminiPart(
                text = "You are an expert executive assistant and knowledge manager. You transform messy thoughts into clear, structured notes. Always respond in strict JSON matching the schema {title: string, polished: string, summary: string, rationale: string, action_items: string array, tags: string array}."
            )
        )
    )

    private fun buildPrompt(
        raw: String,
        previous: String?,
        contextSummary: String?
    ): String {
        val builder = StringBuilder()
        builder.appendLine("RawThought:" )
        builder.appendLine(raw.trim())
        previous?.takeIf { it.isNotBlank() }?.let {
            builder.appendLine("\nPreviousPolished:")
            builder.appendLine(it)
        }
        contextSummary?.takeIf { it.isNotBlank() }?.let {
            builder.appendLine("\nContextSummary:")
            builder.appendLine(it)
        }
        builder.appendLine("\nInstructions:")
        builder.appendLine("- Produce polished note in Markdown with sections for Overview, Key Points, Action Items if any.")
        builder.appendLine("- Keep tone professional, concise, and empathetic.")
        builder.appendLine("- Identify actionable tasks as short imperative sentences.")
        builder.appendLine("- Suggest 1-3 tags.")
        return builder.toString()
    }

    private fun deriveTitle(raw: String): String = raw.lines()
        .firstOrNull { it.isNotBlank() }
        ?.take(80)
        ?.replaceFirstChar { it.uppercase() }
        ?: "Untitled"

    @JsonClass(generateAdapter = true)
    data class PolishPayload(
        val title: String?,
        val polished: String,
        val summary: String?,
        val rationale: String?,
        val action_items: List<String>?,
        val tags: List<String>?
    ) {
        fun toAiSuggestion(raw: String): AiSuggestion = AiSuggestion(
            polished = polished.ifBlank { raw.trim() },
            summary = summary.orEmpty(),
            rationale = rationale.orEmpty(),
            actionItems = action_items.orEmpty(),
            suggestedTitle = title?.ifBlank { null } ?: raw.lines().firstOrNull().orEmpty(),
            tags = tags.orEmpty()
        )
    }

    companion object {
        private const val MODEL = "gemini-1.5-flash"
    }
}
