package com.example.fourgactivator.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SimHistoryDao {
    @Query("SELECT * FROM sim_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<SimEntry>>

    @Insert
    suspend fun insert(entry: SimEntry)
}
