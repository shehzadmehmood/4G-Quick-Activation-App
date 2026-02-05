package com.example.fourgactivator.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ussd_codes")
data class UssdCode(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val sequenceOrder: Int
)
