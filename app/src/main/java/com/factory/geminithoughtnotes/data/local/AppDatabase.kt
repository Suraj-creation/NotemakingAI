package com.factory.geminithoughtnotes.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.factory.geminithoughtnotes.data.local.converters.NoteTypeConverters

@Database(
    entities = [NoteEntity::class, NoteVersionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(NoteTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun noteVersionDao(): NoteVersionDao
}
