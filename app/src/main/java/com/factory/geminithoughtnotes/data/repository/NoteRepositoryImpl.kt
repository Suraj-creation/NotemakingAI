package com.factory.geminithoughtnotes.data.repository

import com.factory.geminithoughtnotes.data.local.NoteDao
import com.factory.geminithoughtnotes.data.local.NoteEntity
import com.factory.geminithoughtnotes.data.local.NoteVersionDao
import com.factory.geminithoughtnotes.data.local.NoteVersionEntity
import com.factory.geminithoughtnotes.data.local.NoteWithVersions
import com.factory.geminithoughtnotes.data.remote.datasource.GeminiRemoteDataSource
import com.factory.geminithoughtnotes.domain.model.AiSuggestion
import com.factory.geminithoughtnotes.domain.model.Note
import com.factory.geminithoughtnotes.domain.model.NoteVersion
import com.factory.geminithoughtnotes.domain.model.VersionSource
import com.factory.geminithoughtnotes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.Instant

class NoteRepositoryImpl(
    private val noteDao: NoteDao,
    private val versionDao: NoteVersionDao,
    private val remoteDataSource: GeminiRemoteDataSource
) : NoteRepository {

    override fun observeNotes(): Flow<List<Note>> = noteDao.observeNotes().map { list ->
        list.map { it.toDomain() }
    }

    override fun observeNote(noteId: Long): Flow<Pair<Note, List<NoteVersion>>?> {
        val noteFlow = noteDao.observeNoteWithVersions(noteId)
        val versionsFlow = versionDao.observeVersions(noteId)
        return combine(noteFlow, versionsFlow) { noteWithVersions, versions ->
            noteWithVersions?.let {
                it.note.toDomain() to versions.map { entity -> entity.toDomain() }
            }
        }
    }

    override suspend fun upsert(note: Note): Long {
        val entity = note.toEntity()
        return if (entity.id == 0L) {
            val newId = noteDao.insert(entity.copy(createdAt = Instant.now(), updatedAt = Instant.now()))
            newId
        } else {
            noteDao.update(entity.copy(updatedAt = Instant.now()))
            entity.id
        }
    }

    override suspend fun saveVersion(version: NoteVersion) {
        versionDao.insert(version.toEntity())
    }

    override suspend fun delete(noteId: Long) {
        noteDao.deleteById(noteId)
    }

    override suspend fun polishNote(raw: String, current: Note?): AiSuggestion {
        val apiKey = BuildConfigHolder.apiKey
        require(apiKey.isNotBlank()) { "Gemini API key missing. Add GEMINI_API_KEY to local.properties." }
        val suggestion = remoteDataSource.polishNote(
            apiKey = apiKey,
            rawContent = raw,
            previousPolished = current?.polishedContent,
            contextSummary = current?.summary
        )
        return suggestion
    }

    override suspend fun refreshNotes() {
        val apiKey = BuildConfigHolder.apiKey
        if (apiKey.isBlank()) return
        val notes = noteDao.getAll()
        notes.filter { it.aiEnabled }
            .forEach { entity ->
                val suggestion = remoteDataSource.polishNote(
                    apiKey = apiKey,
                    rawContent = entity.rawContent,
                    previousPolished = entity.polishedContent,
                    contextSummary = entity.summary
                )
                val updatedNote = entity.copy(
                    title = suggestion.suggestedTitle.ifBlank { entity.title },
                    polishedContent = suggestion.polished,
                    summary = suggestion.summary.ifBlank { entity.summary },
                    tags = if (suggestion.tags.isNotEmpty()) suggestion.tags else entity.tags,
                    updatedAt = Instant.now()
                )
                noteDao.update(updatedNote)
                versionDao.insert(
                    NoteVersionEntity(
                        noteId = updatedNote.id,
                        content = suggestion.polished,
                        summary = suggestion.summary,
                        rationale = suggestion.rationale,
                        createdAt = Instant.now(),
                        source = VersionSource.AI.name
                    )
                )
            }
    }

    private fun NoteEntity.toDomain(): Note = Note(
        id = id,
        title = title,
        rawContent = rawContent,
        polishedContent = polishedContent,
        summary = summary,
        tags = tags,
        aiEnabled = aiEnabled,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun NoteVersionEntity.toDomain(): NoteVersion = NoteVersion(
        id = id,
        noteId = noteId,
        content = content,
        summary = summary,
        rationale = rationale,
        createdAt = createdAt,
        source = VersionSource.valueOf(source)
    )

    private fun Note.toEntity(): NoteEntity = NoteEntity(
        id = id,
        title = title,
        rawContent = rawContent,
        polishedContent = polishedContent,
        summary = summary,
        tags = tags,
        aiEnabled = aiEnabled,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun NoteVersion.toEntity(): NoteVersionEntity = NoteVersionEntity(
        id = id,
        noteId = noteId,
        content = content,
        summary = summary,
        rationale = rationale,
        createdAt = createdAt,
        source = source.name
    )

    private object BuildConfigHolder {
        val apiKey: String get() = com.factory.geminithoughtnotes.BuildConfig.GEMINI_API_KEY
    }
}
