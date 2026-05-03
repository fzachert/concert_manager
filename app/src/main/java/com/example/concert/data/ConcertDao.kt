package com.example.concert.data

import androidx.room.*
import com.example.concert.model.Concert

@Dao
interface ConcertDao {
    @Query("SELECT * FROM concerts ORDER BY dateMillis")
    suspend fun getAll(): List<Concert>

    @Query("SELECT * FROM concerts WHERE dateMillis BETWEEN :from AND :to ORDER BY dateMillis")
    suspend fun getBetween(from: Long, to: Long): List<Concert>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(concert: Concert): Long

    @Update
    suspend fun update(concert: Concert)

    @Delete
    suspend fun delete(concert: Concert)
}
