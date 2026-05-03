package com.example.concert.data

import com.example.concert.model.Concert
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object ExportImportUtils {
    private val gson = Gson()

    fun toJson(list: List<Concert>): String {
        return gson.toJson(list)
    }

    fun fromJson(json: String): List<Concert> {
        val type = object : TypeToken<List<Concert>>() {}.type
        return gson.fromJson(json, type)
    }
}
