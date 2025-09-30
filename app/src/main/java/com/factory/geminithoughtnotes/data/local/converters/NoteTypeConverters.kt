package com.factory.geminithoughtnotes.data.local.converters

import androidx.room.TypeConverter
import java.time.Instant

class NoteTypeConverters {
    @TypeConverter
    fun fromEpoch(epoch: Long?): Instant? = epoch?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun toEpoch(instant: Instant?): Long? = instant?.toEpochMilli()

    @TypeConverter
    fun fromStringList(value: String?): List<String> = value?.split("|")?.filter { it.isNotBlank() } ?: emptyList()

    @TypeConverter
    fun toStringList(list: List<String>?): String = list?.joinToString("|") ?: ""
}
