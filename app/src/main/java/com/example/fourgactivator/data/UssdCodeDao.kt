package com.example.fourgactivator.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UssdCodeDao {
    @Query("SELECT * FROM ussd_codes ORDER BY sequenceOrder ASC")
    fun getAllCodes(): Flow<List<UssdCode>>

    @Query("SELECT * FROM ussd_codes ORDER BY sequenceOrder ASC")
    suspend fun getAllCodesList(): List<UssdCode>

    @Insert
    suspend fun insert(code: UssdCode)

    @Delete
    suspend fun delete(code: UssdCode)
    
    @Query("DELETE FROM ussd_codes")
    suspend fun deleteAll()
    
    @Query("SELECT COUNT(*) FROM ussd_codes")
    suspend fun getCount(): Int
}
