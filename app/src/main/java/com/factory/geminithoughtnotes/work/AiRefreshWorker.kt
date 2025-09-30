package com.factory.geminithoughtnotes.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.factory.geminithoughtnotes.GeminiThoughtNotesApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AiRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val app = applicationContext as? GeminiThoughtNotesApplication
            ?: return@withContext Result.failure()
        return@withContext runCatching {
            app.container.noteRepository.refreshNotes()
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() }
        )
    }

    companion object {
        const val WORK_NAME = "ai-note-refresh"
    }
}
