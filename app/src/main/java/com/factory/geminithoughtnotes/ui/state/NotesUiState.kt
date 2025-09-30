package com.factory.geminithoughtnotes.ui.state

import java.time.Instant

data class NotesUiState(
    val notes: List<NoteSummaryUi> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class NoteSummaryUi(
    val id: Long,
    val title: String,
    val snippet: String,
    val timestamp: String,
    val tags: List<String>,
    val aiEnabled: Boolean
)

data class EditorUiState(
    val noteId: Long? = null,
    val title: String = "",
    val rawContent: String = "",
    val polishedContent: String = "",
    val summary: String = "",
    val tags: List<String> = emptyList(),
    val tagsText: String = "",
    val isAiEnabled: Boolean = true,
    val versions: List<NoteVersionUi> = emptyList(),
    val isProcessing: Boolean = false,
    val actionItems: List<String> = emptyList(),
    val rationale: String = "",
    val toastMessage: String? = null,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)

data class NoteVersionUi(
    val id: Long,
    val createdAt: String,
    val content: String,
    val summary: String,
    val source: String
)
