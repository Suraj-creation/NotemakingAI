package com.factory.geminithoughtnotes.domain.model

data class AiSuggestion(
    val polished: String,
    val summary: String,
    val rationale: String,
    val actionItems: List<String>,
    val suggestedTitle: String,
    val tags: List<String>
)
