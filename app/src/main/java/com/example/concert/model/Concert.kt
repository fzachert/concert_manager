package com.example.concert.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "concerts")
data class Concert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val attending: Boolean,
    val venue: String,
    val genre: String,
    val bands: List<String>,
    val platform: String?,
    val ticketLink: String?,
    val infoLink: String?,
    val timezoneId: String? = null
)
