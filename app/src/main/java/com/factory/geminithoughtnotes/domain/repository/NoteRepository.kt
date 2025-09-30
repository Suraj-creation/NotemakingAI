package com.factory.geminithoughtnotes.domain.repository

import com.factory.geminithoughtnotes.domain.model.AiSuggestion
import com.factory.geminithoughtnotes.domain.model.Note
import com.factory.geminithoughtnotes.domain.model.NoteVersion
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(): Flow<List<Note>>
    fun observeNote(noteId: Long): Flow<Pair<Note, List<NoteVersion>>?>
    suspend fun upsert(note: Note): Long
    suspend fun saveVersion(version: NoteVersion)
    suspend fun delete(noteId: Long)
    suspend fun polishNote(raw: String, current: Note?): AiSuggestion
    suspend fun refreshNotes()
}
