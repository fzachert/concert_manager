package com.example.concert.model

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromString(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split("||")
    }

    @TypeConverter
    fun listToString(list: List<String>?): String? {
        if (list == null) return null
        return list.joinToString(separator = "||")
    }
}
