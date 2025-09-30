package com.factory.geminithoughtnotes.domain.model

import java.time.Instant

data class Note(
    val id: Long = 0,
    val title: String,
    val rawContent: String,
    val polishedContent: String,
    val summary: String,
    val tags: List<String>,
    val aiEnabled: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class NoteVersion(
    val id: Long = 0,
    val noteId: Long,
    val content: String,
    val summary: String,
    val rationale: String,
    val createdAt: Instant,
    val source: VersionSource
)

enum class VersionSource { HUMAN, AI }
