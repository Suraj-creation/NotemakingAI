package com.factory.geminithoughtnotes

import android.app.Application
import androidx.room.Room
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.NetworkType
import androidx.work.WorkManager
import com.factory.geminithoughtnotes.data.local.AppDatabase
import com.factory.geminithoughtnotes.data.remote.GeminiServiceFactory
import com.factory.geminithoughtnotes.data.remote.datasource.GeminiRemoteDataSource
import com.factory.geminithoughtnotes.data.repository.NoteRepositoryImpl
import com.factory.geminithoughtnotes.domain.repository.NoteRepository
import com.factory.geminithoughtnotes.work.AiRefreshWorker
import java.util.concurrent.TimeUnit

class GeminiThoughtNotesApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.scheduleBackgroundRefresh()
    }
}

class AppContainer(private val application: Application) {
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "gemini-thought-notes.db"
        ).fallbackToDestructiveMigration()
            .build()
    }

    private val remoteDataSource: GeminiRemoteDataSource by lazy {
        GeminiRemoteDataSource(
            service = GeminiServiceFactory.create()
        )
    }

    val noteRepository: NoteRepository by lazy {
        NoteRepositoryImpl(
            noteDao = database.noteDao(),
            versionDao = database.noteVersionDao(),
            remoteDataSource = remoteDataSource
        )
    }

    fun scheduleBackgroundRefresh() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val workRequest = PeriodicWorkRequestBuilder<AiRefreshWorker>(12, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(application).enqueueUniquePeriodicWork(
            AiRefreshWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
