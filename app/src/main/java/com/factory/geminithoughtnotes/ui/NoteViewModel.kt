package com.factory.geminithoughtnotes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.factory.geminithoughtnotes.domain.model.Note
import com.factory.geminithoughtnotes.domain.model.NoteVersion
import com.factory.geminithoughtnotes.domain.model.VersionSource
import com.factory.geminithoughtnotes.domain.repository.NoteRepository
import com.factory.geminithoughtnotes.ui.state.EditorUiState
import com.factory.geminithoughtnotes.ui.state.NoteSummaryUi
import com.factory.geminithoughtnotes.ui.state.NoteVersionUi
import com.factory.geminithoughtnotes.ui.state.NotesUiState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NoteViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    private val _notesUiState = MutableStateFlow(NotesUiState(isLoading = true))
    val notesUiState: StateFlow<NotesUiState> = _notesUiState.asStateFlow()

    private val _editorUiState = MutableStateFlow(EditorUiState())
    val editorUiState: StateFlow<EditorUiState> = _editorUiState.asStateFlow()

    private var noteJob: Job? = null

    private val formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a").withZone(ZoneId.systemDefault())

    init {
        observeNotes()
    }

    private fun observeNotes() {
        viewModelScope.launch {
            repository.observeNotes().collectLatest { notes ->
                _notesUiState.update {
                    it.copy(
                        notes = notes.map { note ->
                            NoteSummaryUi(
                                id = note.id,
                                title = note.title.ifBlank { "Untitled" },
                                snippet = note.polishedContent.take(120),
                                timestamp = formatter.format(note.updatedAt),
                                tags = note.tags,
                                aiEnabled = note.aiEnabled
                            )
                        },
                        isLoading = false,
                        error = null
                    )
                }
            }
        }
    }

    fun selectNote(noteId: Long?) {
        noteJob?.cancel()
        if (noteId == null) {
            _editorUiState.value = EditorUiState(createdAt = Instant.now(), updatedAt = Instant.now())
            return
        }
        noteJob = viewModelScope.launch {
            repository.observeNote(noteId).collectLatest { payload ->
                payload?.let { (note, versions) ->
                    _editorUiState.update {
                        it.copy(
                            noteId = note.id,
                            title = note.title,
                            rawContent = note.rawContent,
                            polishedContent = note.polishedContent,
                            summary = note.summary,
                            tags = note.tags,
                            tagsText = note.tags.joinToString(", "),
                            isAiEnabled = note.aiEnabled,
                            versions = versions.map(::mapVersion),
                            actionItems = emptyList(),
                            rationale = "",
                            toastMessage = null,
                            createdAt = note.createdAt,
                            updatedAt = note.updatedAt
                        )
                    }
                }
            }
        }
    }

    fun updateTitle(value: String) {
        _editorUiState.update { it.copy(title = value) }
    }

    fun updateRawContent(value: String) {
        _editorUiState.update { it.copy(rawContent = value) }
    }

    fun updatePolishedContent(value: String) {
        _editorUiState.update { it.copy(polishedContent = value) }
    }

    fun updateTags(value: String) {
        val tags = value.split(",").mapNotNull { tag -> tag.trim().takeIf { it.isNotEmpty() } }
        _editorUiState.update { it.copy(tags = tags, tagsText = value) }
    }

    fun toggleAi(enabled: Boolean) {
        _editorUiState.update { it.copy(isAiEnabled = enabled) }
    }

    fun clearToast() {
        _editorUiState.update { it.copy(toastMessage = null) }
    }

    fun requestPolish() {
        val state = _editorUiState.value
        if (state.rawContent.isBlank()) {
            _editorUiState.update { it.copy(toastMessage = "Add some thoughts first") }
            return
        }
        viewModelScope.launch {
            _editorUiState.update { it.copy(isProcessing = true, toastMessage = null) }
            runCatching {
                repository.polishNote(state.rawContent, state.noteId?.let { buildNoteFromState(state) })
            }.onSuccess { suggestion ->
                _editorUiState.update {
                    it.copy(
                        title = suggestion.suggestedTitle.ifBlank { it.title },
                        polishedContent = suggestion.polished,
                        summary = suggestion.summary,
                        actionItems = suggestion.actionItems,
                        rationale = suggestion.rationale,
                        tags = if (suggestion.tags.isNotEmpty()) suggestion.tags else it.tags,
                        tagsText = if (suggestion.tags.isNotEmpty()) suggestion.tags.joinToString(", ") else it.tagsText,
                        isProcessing = false,
                        toastMessage = "Gemini polished your note"
                    )
                }
            }.onFailure { error ->
                _editorUiState.update {
                    it.copy(
                        isProcessing = false,
                        toastMessage = error.message ?: "Unable to reach Gemini"
                    )
                }
            }
        }
    }

    fun saveNote() {
        val state = _editorUiState.value
        if (state.rawContent.isBlank() && state.polishedContent.isBlank()) {
            _editorUiState.update { it.copy(toastMessage = "Cannot save an empty note") }
            return
        }
        viewModelScope.launch {
            val now = Instant.now()
            val createdAt = state.createdAt ?: now
            val note = Note(
                id = state.noteId ?: 0L,
                title = state.title.ifBlank { deriveTitle(state.rawContent, state.polishedContent) },
                rawContent = state.rawContent,
                polishedContent = state.polishedContent.ifBlank { state.rawContent },
                summary = state.summary,
                tags = state.tags,
                aiEnabled = state.isAiEnabled,
                createdAt = createdAt,
                updatedAt = now
            )
            val noteId = repository.upsert(note)
            val version = NoteVersion(
                noteId = noteId,
                content = note.polishedContent,
                summary = note.summary,
                rationale = state.rationale.ifBlank { "Manual save" },
                createdAt = now,
                source = if (state.rationale.isBlank()) VersionSource.HUMAN else VersionSource.AI
            )
            repository.saveVersion(version)
            _editorUiState.update {
                it.copy(
                    noteId = noteId,
                    toastMessage = "Note saved",
                    rationale = "",
                    createdAt = createdAt,
                    updatedAt = now
                )
            }
            selectNote(noteId)
        }
    }

    fun deleteNote() {
        val noteId = _editorUiState.value.noteId ?: return
        viewModelScope.launch {
            repository.delete(noteId)
            _editorUiState.value = EditorUiState(toastMessage = "Note deleted")
        }
    }

    private fun mapVersion(version: NoteVersion): NoteVersionUi = NoteVersionUi(
        id = version.id,
        createdAt = formatter.format(version.createdAt),
        content = version.content,
        summary = version.summary,
        source = version.source.name
    )

    private fun deriveTitle(raw: String, polished: String): String = when {
        polished.isNotBlank() -> polished.lineSequence().firstOrNull { it.isNotBlank() }?.take(80) ?: "Untitled"
        raw.isNotBlank() -> raw.lineSequence().firstOrNull { it.isNotBlank() }?.take(80) ?: "Untitled"
        else -> "Untitled"
    }

    private fun buildNoteFromState(state: EditorUiState): Note = Note(
        id = state.noteId ?: 0L,
        title = state.title,
        rawContent = state.rawContent,
        polishedContent = state.polishedContent,
        summary = state.summary,
        tags = state.tags,
        aiEnabled = state.isAiEnabled,
        createdAt = state.createdAt ?: Instant.now(),
        updatedAt = state.updatedAt ?: Instant.now()
    )

    companion object {
        fun provideFactory(repository: NoteRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(NoteViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return NoteViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
